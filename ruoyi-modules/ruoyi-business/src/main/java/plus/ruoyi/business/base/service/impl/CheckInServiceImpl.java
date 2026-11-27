package plus.ruoyi.business.base.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.lock.annotation.Lock4j;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import plus.ruoyi.business.api.app.CheckInRegionVo;
import plus.ruoyi.business.api.app.CheckInStatusVo;
import plus.ruoyi.business.api.app.NearbyAnimalVo;
import plus.ruoyi.business.api.app.UserAnimalVo;
import plus.ruoyi.business.base.dao.IAnimalDao;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.bo.CheckInBo;
import plus.ruoyi.business.base.service.ICheckInService;
import plus.ruoyi.common.core.domain.model.LoginUser;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.core.utils.DateUtils;
import plus.ruoyi.common.core.utils.MapstructUtils;
import plus.ruoyi.common.core.utils.StringUtils;
import plus.ruoyi.common.satoken.utils.LoginHelper;
import plus.ruoyi.common.tenant.helper.TenantHelper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/** 打卡写入使用数据库唯一约束兜底，重复键异常必须在事务回滚后读取获胜记录。 */
@Service
@RequiredArgsConstructor
public class CheckInServiceImpl implements ICheckInService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");
    private static final List<CheckInRegionVo> REGIONS = List.of(
        new CheckInRegionVo("public", "公共草原"),
        new CheckInRegionVo("cn-11", "北京"), new CheckInRegionVo("cn-12", "天津"),
        new CheckInRegionVo("cn-13", "河北"), new CheckInRegionVo("cn-14", "山西"),
        new CheckInRegionVo("cn-15", "内蒙古"), new CheckInRegionVo("cn-21", "辽宁"),
        new CheckInRegionVo("cn-22", "吉林"), new CheckInRegionVo("cn-23", "黑龙江"),
        new CheckInRegionVo("cn-31", "上海"), new CheckInRegionVo("cn-32", "江苏"),
        new CheckInRegionVo("cn-33", "浙江"), new CheckInRegionVo("cn-34", "安徽"),
        new CheckInRegionVo("cn-35", "福建"), new CheckInRegionVo("cn-36", "江西"),
        new CheckInRegionVo("cn-37", "山东"), new CheckInRegionVo("cn-41", "河南"),
        new CheckInRegionVo("cn-42", "湖北"), new CheckInRegionVo("cn-43", "湖南"),
        new CheckInRegionVo("cn-44", "广东"), new CheckInRegionVo("cn-45", "广西"),
        new CheckInRegionVo("cn-46", "海南"), new CheckInRegionVo("cn-50", "重庆"),
        new CheckInRegionVo("cn-51", "四川"), new CheckInRegionVo("cn-52", "贵州"),
        new CheckInRegionVo("cn-53", "云南"), new CheckInRegionVo("cn-54", "西藏"),
        new CheckInRegionVo("cn-61", "陕西"), new CheckInRegionVo("cn-62", "甘肃"),
        new CheckInRegionVo("cn-63", "青海"), new CheckInRegionVo("cn-64", "宁夏"),
        new CheckInRegionVo("cn-65", "新疆"), new CheckInRegionVo("cn-71", "台湾"),
        new CheckInRegionVo("cn-81", "香港"), new CheckInRegionVo("cn-82", "澳门")
    );

    private final ICheckInDao checkInDao;
    private final IUserAnimalDao userAnimalDao;
    private final IAnimalDao animalDao;
    private final PlatformTransactionManager transactionManager;

    @Override
    public CheckInStatusVo getTodayCheckIn() {
        LoginUser user = currentUser();
        LocalDate date = today(DateUtils.getNowDate());
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            CheckIn record = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
            if (record != null) {
                return status(record, false);
            }
            UserAnimal profile = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
            Animal animal = profile == null ? null : animalDao.getById(profile.getAnimalId());
            return new CheckInStatusVo(false, date, null, null,
                animal == null ? null : animalView(profile, animal), false);
        });
    }

    @Override
    @Lock4j(keys = {"T(plus.ruoyi.common.satoken.utils.LoginHelper).getTenantId()", "T(plus.ruoyi.common.satoken.utils.LoginHelper).getUserId()"},
        expire = 60000, acquireTimeout = 10000)
    public CheckInStatusVo addCheckIn(CheckInBo bo) {
        LoginUser user = currentUser();
        validateRegion(bo.getRegionId());
        // 数据库 datetime 精度为秒，避免首次响应与入库后回读出现四舍五入差异。
        Date now = Date.from(DateUtils.getNowDate().toInstant().truncatedTo(ChronoUnit.SECONDS));
        LocalDate date = today(now);
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            TransactionTemplate transaction = new TransactionTemplate(transactionManager);
            transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            // 唯一约束处理跨实例、锁过期以及午夜前后请求；重读必须使用新的事务快照。
            for (int attempt = 0; attempt < 2; attempt++) {
                try {
                    return transaction.execute(ignored -> createCheckIn(user, bo, date, now));
                } catch (DuplicateKeyException duplicate) {
                    CheckIn existing = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
                    if (existing != null) {
                        return status(existing, false);
                    }
                    if (attempt == 1) {
                        throw ServiceException.of("打卡繁忙，请重试");
                    }
                }
            }
            throw ServiceException.of("打卡繁忙，请重试");
        });
    }

    private CheckInStatusVo createCheckIn(LoginUser user, CheckInBo bo, LocalDate date, Date now) {
        CheckIn existing = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
        if (existing != null) {
            return status(existing, false);
        }
        UserAnimal profile = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
        if (profile == null) {
            List<Animal> materials = animalDao.listEnabledAnimals();
            if (materials.isEmpty()) {
                throw ServiceException.of("草原尚未配置动物，请联系管理员");
            }
            Animal material = materials.get(bucket(user.getTenantId() + ":" + user.getUserId(), materials.size()));
            profile = new UserAnimal();
            profile.setTenantId(user.getTenantId());
            profile.setUserId(user.getUserId());
            profile.setAnimalId(material.getId());
            profile.setStatus("1");
            profile.setIsDeleted("0");
            userAnimalDao.insert(profile);
        }
        if (!"1".equals(profile.getStatus()) || !"0".equals(profile.getIsDeleted())) {
            throw ServiceException.of("动物档案已停用，请联系管理员");
        }
        Animal animal = animalDao.getById(profile.getAnimalId());
        if (animal == null || !"1".equals(animal.getStatus()) || StringUtils.isBlank(animal.getSpriteImg())) {
            throw ServiceException.of("绑定动物暂不可用，请联系管理员");
        }
        CheckIn record = MapstructUtils.convert(bo, CheckIn.class);
        record.setTenantId(user.getTenantId());
        record.setUserId(user.getUserId());
        record.setCheckInDate(date);
        record.setCheckInTime(now);
        record.setUserAnimalId(profile.getId());
        record.setAnimalId(animal.getId());
        record.setPublicNickname(maskNickname(user.getNickName()));
        record.setSpriteImg(animal.getSpriteImg());
        record.setFrameColumns(Math.clamp(Objects.requireNonNullElse(animal.getFrameColumns(), 3), 1, 20));
        record.setFrameRows(Math.clamp(Objects.requireNonNullElse(animal.getFrameRows(), 2), 1, 20));
        record.setFrameInterval(Math.clamp(Objects.requireNonNullElse(animal.getFrameInterval(), 280), 80, 5000));
        String seed = user.getTenantId() + ":" + date + ":" + bo.getRegionId() + ":" + user.getUserId();
        record.setDirection(bucket(seed + ":direction", 2) == 0 ? "left" : "right");
        record.setPositionX(14 + bucket(seed + ":x", 73));
        record.setPositionY(48 + bucket(seed + ":y", 41));
        record.setFrameOffset(bucket(seed + ":frame", record.getFrameColumns() * record.getFrameRows()));
        record.setAnimationDelay(bucket(seed + ":delay", 1200));
        record.setStatus("1");
        record.setIsDeleted("0");
        checkInDao.insert(record);
        return status(record, true);
    }

    @Override
    public List<NearbyAnimalVo> listNearbyAnimals(String regionId) {
        LoginUser user = currentUser();
        validateRegion(regionId);
        LocalDate date = today(DateUtils.getNowDate());
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            List<CheckIn> records = new ArrayList<>(checkInDao.listRegion(user.getTenantId(), date, regionId, 200));
            CheckIn own = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
            if (own != null && regionId.equals(own.getRegionId()) && "1".equals(own.getStatus())
                && "0".equals(own.getIsDeleted()) && records.stream().noneMatch(r -> r.getId().equals(own.getId()))) {
                if (records.size() == 200) {
                    records.removeLast();
                }
                records.add(own);
            }
            return records.stream().map(record -> new NearbyAnimalVo(
                DigestUtil.sha256Hex(record.getTenantId() + ":" + record.getId()).substring(0, 24),
                record.getPublicNickname(), record.getSpriteImg(), record.getFrameColumns(), record.getFrameRows(),
                record.getFrameInterval(), record.getDirection(), record.getPositionX(), record.getPositionY(),
                record.getFrameOffset(), record.getAnimationDelay(), record.getUserId().equals(user.getUserId())
            )).toList();
        });
    }

    @Override
    public List<CheckInRegionVo> listCheckInRegions() {
        return REGIONS;
    }

    private LoginUser currentUser() {
        LoginUser user = LoginHelper.getLoginUser();
        if (user == null || user.getUserId() == null || StringUtils.isBlank(user.getTenantId())) {
            throw ServiceException.of("请先登录");
        }
        return user;
    }

    private void validateRegion(String regionId) {
        if (REGIONS.stream().noneMatch(region -> region.value().equals(regionId))) {
            throw ServiceException.of("请选择有效的草原区域");
        }
    }

    private UserAnimalVo animalView(UserAnimal profile, Animal animal) {
        return new UserAnimalVo(profile.getId(), animal.getAnimalName(), animal.getSpriteImg(),
            animal.getFrameColumns(), animal.getFrameRows(), animal.getFrameInterval());
    }

    private CheckInStatusVo status(CheckIn record, boolean created) {
        return new CheckInStatusVo(true, record.getCheckInDate(), record.getCheckInTime(), record.getRegionId(),
            new UserAnimalVo(record.getUserAnimalId(), "我的动物", record.getSpriteImg(),
                record.getFrameColumns(), record.getFrameRows(), record.getFrameInterval()), created);
    }

    static LocalDate today(Date time) {
        return time.toInstant().atZone(BUSINESS_ZONE).toLocalDate();
    }

    static int bucket(String seed, int size) {
        return (int) (Long.parseLong(DigestUtil.sha256Hex(seed).substring(0, 8), 16) % size);
    }

    static String maskNickname(String nickname) {
        if (StringUtils.isBlank(nickname)) {
            return "打工人***";
        }
        int first = nickname.codePointAt(0);
        return (Character.isLetterOrDigit(first) ? new String(Character.toChars(first)) : "打工人") + "***";
    }
}
