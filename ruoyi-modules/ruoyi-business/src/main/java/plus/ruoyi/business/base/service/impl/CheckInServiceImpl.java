package plus.ruoyi.business.base.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.lock.annotation.Lock4j;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import plus.ruoyi.business.api.app.AnimalAlmanacVo;
import plus.ruoyi.business.api.app.CheckInHistoryVo;
import plus.ruoyi.business.api.app.CheckInPatVo;
import plus.ruoyi.business.api.app.CheckInRegionStatVo;
import plus.ruoyi.business.api.app.CheckInRegionVo;
import plus.ruoyi.business.api.app.CheckInStatusVo;
import plus.ruoyi.business.api.app.NearbyAnimalVo;
import plus.ruoyi.business.api.app.RanchBadgeVo;
import plus.ruoyi.business.api.app.RanchSummaryVo;
import plus.ruoyi.business.api.app.UserAnimalVo;
import plus.ruoyi.business.api.app.WorkScheduleVo;
import plus.ruoyi.business.base.dao.IAnimalDao;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.dao.ICheckInPatDao;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.dao.IUserWorkScheduleDao;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.domain.CheckInMood;
import plus.ruoyi.business.base.domain.CheckInPat;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.UserWorkSchedule;
import plus.ruoyi.business.base.domain.bo.AnimalAdoptBo;
import plus.ruoyi.business.base.domain.bo.CheckInBo;
import plus.ruoyi.business.base.domain.bo.CheckInMoodBo;
import plus.ruoyi.business.base.domain.bo.CheckInPatBo;
import plus.ruoyi.business.base.domain.bo.WorkScheduleBo;
import plus.ruoyi.business.base.service.ICheckInService;
import plus.ruoyi.common.core.domain.model.LoginUser;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.core.utils.DateUtils;
import plus.ruoyi.common.core.utils.MapstructUtils;
import plus.ruoyi.common.core.utils.StringUtils;
import plus.ruoyi.common.satoken.utils.LoginHelper;
import plus.ruoyi.common.tenant.helper.TenantHelper;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** 打卡写入使用数据库唯一约束兜底，重复键异常必须在事务回滚后读取获胜记录。 */
@Service
@RequiredArgsConstructor
public class CheckInServiceImpl implements ICheckInService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter TIME_HM_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final Pattern WORK_TIME_PATTERN = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");
    private static final int MAX_MOOD_NOTE_LENGTH = 30;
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
    private static final Map<String, String> REGION_LABELS = REGIONS.stream()
        .collect(Collectors.toMap(CheckInRegionVo::value, CheckInRegionVo::label));

    private final ICheckInDao checkInDao;
    private final ICheckInPatDao checkInPatDao;
    private final IUserAnimalDao userAnimalDao;
    private final IUserWorkScheduleDao userWorkScheduleDao;
    private final IAnimalDao animalDao;
    private final PlatformTransactionManager transactionManager;

    @Override
    public CheckInStatusVo getTodayCheckIn() {
        LoginUser user = currentUser();
        LocalDate date = today(DateUtils.getNowDate());
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            List<CheckIn> allRecords = safeList(checkInDao.listUserAllRecords(user.getTenantId(), user.getUserId()));
            int totalDays = allRecords.size();
            int currentStreak = calculateCurrentStreak(allRecords, date);
            UserWorkSchedule schedule = userWorkScheduleDao.findByUser(user.getTenantId(), user.getUserId());
            CheckIn record = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
            if (isActiveCheckIn(record)) {
                return status(record, schedule, false, currentStreak, totalDays);
            }
            UserAnimal profile = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
            Animal animal = isActiveProfile(profile) ? animalDao.getById(profile.getAnimalId()) : null;
            UserAnimalVo animalVo = isAvailableAnimal(animal) ? animalView(profile, animal) : null;
            return new CheckInStatusVo(false, date, null, null,
                animalVo, false,
                CheckInMood.WORK.getCode(), null, 0, currentStreak, totalDays, profile != null,
                schedule != null,
                schedule == null ? null : schedule.getWorkStartTime(),
                schedule == null ? null : schedule.getWorkEndTime(),
                isReminderEnabled(schedule),
                false,
                null);
        });
    }

    @Override
    public WorkScheduleVo getWorkSchedule() {
        LoginUser user = currentUser();
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            UserWorkSchedule schedule = userWorkScheduleDao.findByUser(user.getTenantId(), user.getUserId());
            if (schedule == null) {
                return new WorkScheduleVo(false, null, null, true);
            }
            return new WorkScheduleVo(
                true,
                schedule.getWorkStartTime(),
                schedule.getWorkEndTime(),
                isReminderEnabled(schedule)
            );
        });
    }

    @Override
    @Lock4j(keys = {"T(plus.ruoyi.common.satoken.utils.LoginHelper).getTenantId()", "T(plus.ruoyi.common.satoken.utils.LoginHelper).getUserId()"},
        expire = 30000, acquireTimeout = 5000)
    public WorkScheduleVo saveWorkSchedule(WorkScheduleBo bo) {
        LoginUser user = currentUser();
        if (bo == null) {
            throw ServiceException.of("请设置上下班时间");
        }
        String startTime = StringUtils.trim(bo.getWorkStartTime());
        String endTime = StringUtils.trim(bo.getWorkEndTime());
        validateWorkScheduleTimes(startTime, endTime);
        String reminderFlag = Boolean.FALSE.equals(bo.getReminderEnabled()) ? "0" : "1";
        LocalDate date = today(DateUtils.getNowDate());

        return TenantHelper.dynamic(user.getTenantId(), () -> {
            UserWorkSchedule saved = upsertWorkSchedule(user.getTenantId(), user.getUserId(), startTime, endTime, reminderFlag);
            CheckIn todayRecord = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
            if (isActiveCheckIn(todayRecord)) {
                CheckIn update = new CheckIn();
                update.setId(todayRecord.getId());
                update.setWorkStartTime(startTime);
                update.setWorkEndTime(endTime);
                checkInDao.updateById(update);
            }
            return new WorkScheduleVo(true, saved.getWorkStartTime(), saved.getWorkEndTime(), isReminderEnabled(saved));
        });
    }

    @Override
    @Lock4j(keys = {"T(plus.ruoyi.common.satoken.utils.LoginHelper).getTenantId()", "T(plus.ruoyi.common.satoken.utils.LoginHelper).getUserId()"},
        expire = 60000, acquireTimeout = 10000)
    public UserAnimalVo adoptAnimal(AnimalAdoptBo bo) {
        LoginUser user = currentUser();
        if (bo == null || bo.getAnimalId() == null) {
            throw ServiceException.of("请选择要领养的动物");
        }
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            UserAnimal existing = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
            if (existing != null) {
                if (!isActiveProfile(existing)) {
                    throw ServiceException.of("动物档案已停用，请联系管理员");
                }
                throw ServiceException.of("你已经领养过专属牧场搭档啦，绑定后不可自助更换");
            }
            Animal animal = resolveAdoptableAnimal(user.getTenantId(), bo.getAnimalId());
            TransactionTemplate transaction = new TransactionTemplate(transactionManager);
            transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            try {
                UserAnimal created = transaction.execute(ignored -> {
                    UserAnimal doubleCheck = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
                    if (doubleCheck != null) {
                        if (!isActiveProfile(doubleCheck)) {
                            throw ServiceException.of("动物档案已停用，请联系管理员");
                        }
                        throw ServiceException.of("你已经领养过专属牧场搭档啦，绑定后不可自助更换");
                    }
                    UserAnimal profile = new UserAnimal();
                    profile.setTenantId(user.getTenantId());
                    profile.setUserId(user.getUserId());
                    profile.setAnimalId(animal.getId());
                    profile.setStatus("1");
                    profile.setIsDeleted("0");
                    userAnimalDao.insert(profile);
                    return profile;
                });
                return animalView(created, animal);
            } catch (DuplicateKeyException duplicate) {
                UserAnimal winner = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
                if (winner != null && Objects.equals(winner.getAnimalId(), animal.getId())) {
                    return animalView(winner, animal);
                }
                throw ServiceException.of("你已经领养过专属牧场搭档啦，绑定后不可自助更换");
            }
        });
    }

    @Override
    @Lock4j(keys = {"T(plus.ruoyi.common.satoken.utils.LoginHelper).getTenantId()", "T(plus.ruoyi.common.satoken.utils.LoginHelper).getUserId()"},
        expire = 60000, acquireTimeout = 10000)
    public CheckInStatusVo addCheckIn(CheckInBo bo) {
        LoginUser user = currentUser();
        validateRegion(bo.getRegionId());
        CheckInMood mood = validateMood(bo.getMoodCode());
        String moodNote = sanitizeMoodNote(bo.getMoodNote());
        String inlineStart = StringUtils.trim(bo.getWorkStartTime());
        String inlineEnd = StringUtils.trim(bo.getWorkEndTime());
        if (StringUtils.isNotBlank(inlineStart) || StringUtils.isNotBlank(inlineEnd)) {
            validateWorkScheduleTimes(inlineStart, inlineEnd);
        }
        // 数据库 datetime 精度为秒，避免首次响应与入库后回读出现四舍五入差异。
        Date now = Date.from(DateUtils.getNowDate().toInstant().truncatedTo(ChronoUnit.SECONDS));
        LocalDate date = today(now);
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            TransactionTemplate transaction = new TransactionTemplate(transactionManager);
            transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            // 唯一约束处理跨实例、锁过期以及午夜前后请求；重读必须使用新的事务快照。
            for (int attempt = 0; attempt < 2; attempt++) {
                try {
                    return transaction.execute(ignored -> createCheckIn(user, bo, mood, moodNote, inlineStart, inlineEnd, date, now));
                } catch (DuplicateKeyException duplicate) {
                    CheckIn existing = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
                    if (existing != null) {
                        if (!isActiveCheckIn(existing)) {
                            throw ServiceException.of("今日打卡记录已停用，无法重复打卡");
                        }
                        return buildStatusWithStats(user.getTenantId(), user.getUserId(), existing, false, date);
                    }
                    if (attempt == 1) {
                        throw ServiceException.of("打卡繁忙，请重试");
                    }
                }
            }
            throw ServiceException.of("打卡繁忙，请重试");
        });
    }

    @Override
    @Lock4j(keys = {"T(plus.ruoyi.common.satoken.utils.LoginHelper).getTenantId()", "T(plus.ruoyi.common.satoken.utils.LoginHelper).getUserId()"},
        expire = 30000, acquireTimeout = 5000)
    public CheckInStatusVo checkOut() {
        LoginUser user = currentUser();
        Date now = Date.from(DateUtils.getNowDate().toInstant().truncatedTo(ChronoUnit.SECONDS));
        LocalDate date = today(now);
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            CheckIn existing = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
            if (!isActiveCheckIn(existing)) {
                throw ServiceException.of("请先完成今日上工打卡，再打下班卡");
            }
            if (existing.getCheckOutTime() != null) {
                return buildStatusWithStats(user.getTenantId(), user.getUserId(), existing, false, date);
            }
            CheckIn update = new CheckIn();
            update.setId(existing.getId());
            update.setCheckOutTime(now);
            checkInDao.updateById(update);
            existing.setCheckOutTime(now);
            return buildStatusWithStats(user.getTenantId(), user.getUserId(), existing, false, date);
        });
    }

    @Override
    public CheckInStatusVo updateTodayMood(CheckInMoodBo bo) {
        LoginUser user = currentUser();
        CheckInMood mood = validateMood(bo.getMoodCode());
        String moodNote = sanitizeMoodNote(bo.getMoodNote());
        LocalDate date = today(DateUtils.getNowDate());
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            CheckIn existing = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
            if (existing == null || !"1".equals(existing.getStatus()) || !"0".equals(existing.getIsDeleted())) {
                throw ServiceException.of("请先完成今日打卡，再更新工位状态");
            }
            CheckIn update = new CheckIn();
            update.setId(existing.getId());
            update.setMoodCode(mood.getCode());
            update.setMoodNote(moodNote == null ? "" : moodNote);
            checkInDao.updateById(update);
            existing.setMoodCode(mood.getCode());
            existing.setMoodNote(moodNote);
            return buildStatusWithStats(user.getTenantId(), user.getUserId(), existing, false, date);
        });
    }

    @Override
    @Lock4j(keys = {"T(plus.ruoyi.common.satoken.utils.LoginHelper).getTenantId()", "T(plus.ruoyi.common.satoken.utils.LoginHelper).getUserId()", "#bo.sceneId"},
        expire = 30000, acquireTimeout = 5000)
    public CheckInPatVo patAnimal(CheckInPatBo bo) {
        LoginUser user = currentUser();
        String sceneId = StringUtils.trim(bo.getSceneId());
        if (StringUtils.isBlank(sceneId)) {
            throw ServiceException.of("请选择要互动的动物");
        }
        LocalDate date = today(DateUtils.getNowDate());
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            CheckIn target = resolveTargetBySceneId(user.getTenantId(), date, sceneId, bo.getRegionId());
            if (target == null) {
                throw ServiceException.of("这只动物已经下工离开草原啦");
            }
            int currentCount = Objects.requireNonNullElse(target.getPatCount(), 0);
            if (Objects.equals(target.getUserId(), user.getUserId())) {
                return new CheckInPatVo(sceneId, currentCount, false, true, "摸了摸自己的头，今天也要元气满满呀");
            }
            if (checkInPatDao.existsPat(user.getTenantId(), target.getId(), user.getUserId())) {
                return new CheckInPatVo(sceneId, currentCount, false, false, "今天已经摸过它的头啦");
            }
            TransactionTemplate transaction = new TransactionTemplate(transactionManager);
            transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            try {
                int updatedCount = Objects.requireNonNullElse(transaction.execute(ignored -> {
                    CheckInPat pat = new CheckInPat();
                    pat.setTenantId(user.getTenantId());
                    pat.setCheckInId(target.getId());
                    pat.setCheckInDate(date);
                    pat.setFromUserId(user.getUserId());
                    pat.setTargetUserId(target.getUserId());
                    pat.setIsDeleted("0");
                    checkInPatDao.insert(pat);
                    checkInDao.incrementPatCount(user.getTenantId(), target.getId());
                    CheckIn refreshed = checkInDao.getById(target.getId());
                    return refreshed == null
                        ? currentCount + 1
                        : Objects.requireNonNullElse(refreshed.getPatCount(), currentCount + 1);
                }), currentCount + 1);
                return new CheckInPatVo(sceneId, updatedCount, true, false, "摸摸头成功，给同行牛马充了点电");
            } catch (DuplicateKeyException duplicate) {
                CheckIn latest = checkInDao.getById(target.getId());
                int latestCount = latest == null ? currentCount : Objects.requireNonNullElse(latest.getPatCount(), currentCount);
                return new CheckInPatVo(sceneId, latestCount, false, false, "今天已经摸过它的头啦");
            }
        });
    }

    private CheckInStatusVo createCheckIn(LoginUser user, CheckInBo bo, CheckInMood mood, String moodNote,
                                          String inlineStart, String inlineEnd, LocalDate date, Date now) {
        CheckIn existing = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
        if (existing != null) {
            if (!isActiveCheckIn(existing)) {
                throw ServiceException.of("今日打卡记录已停用，无法重复打卡");
            }
            return buildStatusWithStats(user.getTenantId(), user.getUserId(), existing, false, date);
        }
        UserWorkSchedule schedule = userWorkScheduleDao.findByUser(user.getTenantId(), user.getUserId());
        if (schedule == null && StringUtils.isNotBlank(inlineStart) && StringUtils.isNotBlank(inlineEnd)) {
            UserWorkSchedule createdSchedule = new UserWorkSchedule();
            createdSchedule.setTenantId(user.getTenantId());
            createdSchedule.setUserId(user.getUserId());
            createdSchedule.setWorkStartTime(inlineStart);
            createdSchedule.setWorkEndTime(inlineEnd);
            createdSchedule.setReminderEnabled("1");
            createdSchedule.setIsDeleted("0");
            userWorkScheduleDao.insert(createdSchedule);
            schedule = createdSchedule;
        }
        UserAnimal profile = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
        if (profile == null) {
            Animal material;
            if (bo.getAnimalId() != null) {
                material = resolveAdoptableAnimal(user.getTenantId(), bo.getAnimalId());
            } else {
                List<Animal> materials = animalDao.listEnabledAnimals(user.getTenantId());
                if (materials.isEmpty()) {
                    throw ServiceException.of("草原尚未配置动物，请联系管理员");
                }
                material = materials.get(bucket(user.getTenantId() + ":" + user.getUserId(), materials.size()));
            }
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
        long checkInId = IdWorker.getId();
        record.setId(checkInId);
        record.setTenantId(user.getTenantId());
        record.setUserId(user.getUserId());
        record.setCheckInDate(date);
        record.setCheckInTime(now);
        record.setWorkStartTime(schedule != null ? schedule.getWorkStartTime() : (StringUtils.isNotBlank(inlineStart) ? inlineStart : null));
        record.setWorkEndTime(schedule != null ? schedule.getWorkEndTime() : (StringUtils.isNotBlank(inlineEnd) ? inlineEnd : null));
        record.setUserAnimalId(profile.getId());
        record.setAnimalId(animal.getId());
        record.setAnimalName(StringUtils.isNotBlank(animal.getAnimalName()) ? animal.getAnimalName() : "草原小伙伴");
        record.setSceneId(computeSceneId(user.getTenantId(), checkInId));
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
        record.setMoodCode(mood.getCode());
        record.setMoodNote(moodNote);
        record.setPatCount(0);
        record.setStatus("1");
        record.setIsDeleted("0");
        checkInDao.insert(record);
        return buildStatusWithStats(user.getTenantId(), user.getUserId(), record, true, date);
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
            if (records.isEmpty()) {
                return List.of();
            }
            List<Long> checkInIds = records.stream().map(CheckIn::getId).filter(Objects::nonNull).toList();
            Set<Long> pattedIds = safeSet(checkInPatDao.listPattedCheckInIds(user.getTenantId(), user.getUserId(), checkInIds));
            return records.stream().map(record -> new NearbyAnimalVo(
                resolveSceneId(record),
                record.getPublicNickname(),
                record.getSpriteImg(),
                record.getFrameColumns(),
                record.getFrameRows(),
                record.getFrameInterval(),
                record.getDirection(),
                record.getPositionX(),
                record.getPositionY(),
                record.getFrameOffset(),
                record.getAnimationDelay(),
                record.getUserId().equals(user.getUserId()),
                StringUtils.isNotBlank(record.getAnimalName()) ? record.getAnimalName() : "草原小伙伴",
                formatTimeHm(record.getCheckInTime()),
                StringUtils.isNotBlank(record.getMoodCode()) ? record.getMoodCode() : CheckInMood.WORK.getCode(),
                StringUtils.isBlank(record.getMoodNote()) ? null : record.getMoodNote(),
                Objects.requireNonNullElse(record.getPatCount(), 0),
                pattedIds.contains(record.getId())
            )).toList();
        });
    }

    @Override
    public List<CheckInRegionVo> listCheckInRegions() {
        return REGIONS;
    }

    @Override
    public List<CheckInRegionStatVo> listRegionStats() {
        LoginUser user = currentUser();
        LocalDate date = today(DateUtils.getNowDate());
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            List<CheckIn> todayAll = safeList(checkInDao.listTodayAll(user.getTenantId(), date));
            CheckIn own = checkInDao.findToday(user.getTenantId(), user.getUserId(), date);
            String ownRegionId = isActiveCheckIn(own) ? own.getRegionId() : null;
            Map<String, Integer> counts = new HashMap<>();
            for (CheckIn record : todayAll) {
                counts.merge(record.getRegionId(), 1, Integer::sum);
            }
            return REGIONS.stream()
                .map(region -> new CheckInRegionStatVo(
                    region.value(),
                    region.label(),
                    counts.getOrDefault(region.value(), 0),
                    region.value().equals(ownRegionId)
                ))
                .sorted(Comparator
                    .comparing((CheckInRegionStatVo item) -> !item.checkedInHere())
                    .thenComparing(Comparator.comparingInt(CheckInRegionStatVo::todayCount).reversed())
                    .thenComparing(item -> !"public".equals(item.regionId())))
                .toList();
        });
    }

    @Override
    public RanchSummaryVo getMyRanchSummary() {
        LoginUser user = currentUser();
        LocalDate date = today(DateUtils.getNowDate());
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            UserAnimal profile = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
            Animal animal = isActiveProfile(profile) ? animalDao.getById(profile.getAnimalId()) : null;
            UserAnimalVo animalVo = isAvailableAnimal(animal) ? animalView(profile, animal) : null;

            List<CheckIn> allRecords = safeList(checkInDao.listUserAllRecords(user.getTenantId(), user.getUserId()));
            int totalDays = allRecords.size();
            int currentStreak = calculateCurrentStreak(allRecords, date);
            int longestStreak = calculateLongestStreak(allRecords);
            long totalPatsReceived = checkInPatDao.countReceivedByUser(user.getTenantId(), user.getUserId());
            long totalPatsGiven = checkInPatDao.countGivenByUser(user.getTenantId(), user.getUserId());

            Map<String, Long> regionFreq = allRecords.stream()
                .filter(r -> StringUtils.isNotBlank(r.getRegionId()))
                .collect(Collectors.groupingBy(CheckIn::getRegionId, Collectors.counting()));
            int visitedRegions = regionFreq.size();
            String favoriteRegionId = regionFreq.entrySet().stream()
                .max(Map.Entry.<String, Long>comparingByValue()
                    .thenComparing(entry -> "public".equals(entry.getKey()) ? 1 : 0))
                .map(Map.Entry::getKey)
                .orElse("public");

            String workerTitle = resolveWorkerTitle(totalDays);
            List<RanchBadgeVo> badges = buildBadges(allRecords, totalDays, longestStreak, visitedRegions, totalPatsReceived, totalPatsGiven);
            return new RanchSummaryVo(
                animalVo,
                totalDays,
                currentStreak,
                longestStreak,
                totalPatsReceived,
                totalPatsGiven,
                visitedRegions,
                favoriteRegionId,
                resolveRegionName(favoriteRegionId),
                workerTitle,
                badges
            );
        });
    }

    @Override
    public List<CheckInHistoryVo> listMyCheckInHistory(String yearMonth) {
        LoginUser user = currentUser();
        YearMonth targetMonth = parseYearMonth(yearMonth, today(DateUtils.getNowDate()));
        LocalDate start = targetMonth.atDay(1);
        LocalDate end = targetMonth.atEndOfMonth();
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            List<CheckIn> records = safeList(checkInDao.listUserHistory(user.getTenantId(), user.getUserId(), start, end));
            return records.stream().map(record -> new CheckInHistoryVo(
                record.getCheckInDate(),
                record.getCheckInTime(),
                record.getCheckOutTime(),
                record.getWorkStartTime(),
                record.getWorkEndTime(),
                record.getRegionId(),
                resolveRegionName(record.getRegionId()),
                StringUtils.isNotBlank(record.getAnimalName()) ? record.getAnimalName() : "草原小伙伴",
                record.getSpriteImg(),
                record.getFrameColumns(),
                record.getFrameRows(),
                record.getFrameInterval(),
                StringUtils.isNotBlank(record.getMoodCode()) ? record.getMoodCode() : CheckInMood.WORK.getCode(),
                StringUtils.isBlank(record.getMoodNote()) ? null : record.getMoodNote(),
                Objects.requireNonNullElse(record.getPatCount(), 0)
            )).toList();
        });
    }

    @Override
    public List<AnimalAlmanacVo> listAnimalAlmanac() {
        LoginUser user = currentUser();
        LocalDate date = today(DateUtils.getNowDate());
        return TenantHelper.dynamic(user.getTenantId(), () -> {
            List<Animal> enabledAnimals = safeList(animalDao.listEnabledAnimals(user.getTenantId()));
            UserAnimal profile = userAnimalDao.findByUser(user.getTenantId(), user.getUserId());
            Long myAnimalId = isActiveProfile(profile) ? profile.getAnimalId() : null;
            List<CheckIn> todayAll = safeList(checkInDao.listTodayAll(user.getTenantId(), date));
            Map<Long, Integer> todayCounts = new HashMap<>();
            for (CheckIn record : todayAll) {
                if (record.getAnimalId() != null) {
                    todayCounts.merge(record.getAnimalId(), 1, Integer::sum);
                }
            }
            return enabledAnimals.stream()
                .map(animal -> new AnimalAlmanacVo(
                    animal.getId(),
                    animal.getAnimalName(),
                    animal.getSpriteImg(),
                    Math.clamp(Objects.requireNonNullElse(animal.getFrameColumns(), 3), 1, 20),
                    Math.clamp(Objects.requireNonNullElse(animal.getFrameRows(), 2), 1, 20),
                    Math.clamp(Objects.requireNonNullElse(animal.getFrameInterval(), 280), 80, 5000),
                    animal.getRemark(),
                    Objects.equals(animal.getId(), myAnimalId),
                    todayCounts.getOrDefault(animal.getId(), 0)
                ))
                .toList();
        });
    }

    @Override
    public String resolveRegionName(String regionId) {
        if (StringUtils.isBlank(regionId)) {
            return "公共草原";
        }
        return REGION_LABELS.getOrDefault(regionId, regionId);
    }

    private CheckIn resolveTargetBySceneId(String tenantId, LocalDate date, String sceneId, String regionId) {
        CheckIn direct = checkInDao.findBySceneId(tenantId, date, sceneId);
        if (direct != null) {
            return direct;
        }
        // 兼容历史未落库 scene_id 的当日记录，仅在当天有效记录内比对哈希。
        List<CheckIn> candidates = StringUtils.isNotBlank(regionId) && REGION_LABELS.containsKey(regionId)
            ? safeList(checkInDao.listRegion(tenantId, date, regionId, 200))
            : safeList(checkInDao.listTodayAll(tenantId, date));
        return candidates.stream()
            .filter(item -> sceneId.equals(resolveSceneId(item)))
            .findFirst()
            .orElse(null);
    }

    private CheckInStatusVo buildStatusWithStats(String tenantId, Long userId, CheckIn record, boolean created, LocalDate today) {
        List<CheckIn> allRecords = safeList(checkInDao.listUserAllRecords(tenantId, userId));
        if (allRecords.stream().noneMatch(item -> Objects.equals(item.getCheckInDate(), record.getCheckInDate()))) {
            allRecords = new ArrayList<>(allRecords);
            allRecords.add(record);
        }
        int totalDays = allRecords.size();
        int currentStreak = calculateCurrentStreak(allRecords, today);
        UserWorkSchedule schedule = userWorkScheduleDao.findByUser(tenantId, userId);
        return status(record, schedule, created, currentStreak, totalDays);
    }

    private UserWorkSchedule upsertWorkSchedule(String tenantId, Long userId, String startTime, String endTime, String reminderFlag) {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        try {
            return transaction.execute(ignored -> {
                UserWorkSchedule existing = userWorkScheduleDao.findByUser(tenantId, userId);
                if (existing != null) {
                    UserWorkSchedule update = new UserWorkSchedule();
                    update.setId(existing.getId());
                    update.setWorkStartTime(startTime);
                    update.setWorkEndTime(endTime);
                    update.setReminderEnabled(reminderFlag);
                    userWorkScheduleDao.updateById(update);
                    existing.setWorkStartTime(startTime);
                    existing.setWorkEndTime(endTime);
                    existing.setReminderEnabled(reminderFlag);
                    return existing;
                }
                UserWorkSchedule created = new UserWorkSchedule();
                created.setTenantId(tenantId);
                created.setUserId(userId);
                created.setWorkStartTime(startTime);
                created.setWorkEndTime(endTime);
                created.setReminderEnabled(reminderFlag);
                created.setIsDeleted("0");
                userWorkScheduleDao.insert(created);
                return created;
            });
        } catch (DuplicateKeyException duplicate) {
            UserWorkSchedule existing = userWorkScheduleDao.findByUser(tenantId, userId);
            if (existing == null) {
                throw ServiceException.of("保存上下班时间失败，请重试");
            }
            UserWorkSchedule update = new UserWorkSchedule();
            update.setId(existing.getId());
            update.setWorkStartTime(startTime);
            update.setWorkEndTime(endTime);
            update.setReminderEnabled(reminderFlag);
            userWorkScheduleDao.updateById(update);
            existing.setWorkStartTime(startTime);
            existing.setWorkEndTime(endTime);
            existing.setReminderEnabled(reminderFlag);
            return existing;
        }
    }

    private void validateWorkScheduleTimes(String startTime, String endTime) {
        if (StringUtils.isBlank(startTime) || !WORK_TIME_PATTERN.matcher(startTime).matches()) {
            throw ServiceException.of("上班时间格式不正确，请使用 HH:mm");
        }
        if (StringUtils.isBlank(endTime) || !WORK_TIME_PATTERN.matcher(endTime).matches()) {
            throw ServiceException.of("下班时间格式不正确，请使用 HH:mm");
        }
        if (startTime.equals(endTime)) {
            throw ServiceException.of("上班时间与下班时间不能相同");
        }
    }

    private boolean isReminderEnabled(UserWorkSchedule schedule) {
        return schedule == null || !"0".equals(schedule.getReminderEnabled());
    }

    private LoginUser currentUser() {
        LoginUser user = LoginHelper.getLoginUser();
        if (user == null || user.getUserId() == null || StringUtils.isBlank(user.getTenantId())) {
            throw ServiceException.of("请先登录");
        }
        return user;
    }

    private void validateRegion(String regionId) {
        if (!REGION_LABELS.containsKey(regionId)) {
            throw ServiceException.of("请选择有效的草原区域");
        }
    }

    private CheckInMood validateMood(String moodCode) {
        CheckInMood mood = CheckInMood.resolve(moodCode);
        if (mood == null) {
            throw ServiceException.of("请选择有效的工位状态");
        }
        return mood;
    }

    static String sanitizeMoodNote(String rawNote) {
        if (StringUtils.isBlank(rawNote)) {
            return null;
        }
        String cleaned = rawNote.replaceAll("[\\r\\n\\t]+", " ").trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        if (cleaned.length() > MAX_MOOD_NOTE_LENGTH) {
            return cleaned.substring(0, MAX_MOOD_NOTE_LENGTH);
        }
        return cleaned;
    }

    private boolean isActiveCheckIn(CheckIn record) {
        return record != null && "1".equals(record.getStatus()) && "0".equals(record.getIsDeleted());
    }

    private boolean isActiveProfile(UserAnimal profile) {
        return profile != null && "1".equals(profile.getStatus()) && "0".equals(profile.getIsDeleted());
    }

    private boolean isAvailableAnimal(Animal animal) {
        return animal != null
            && "1".equals(animal.getStatus())
            && !"1".equals(animal.getIsDeleted())
            && StringUtils.isNotBlank(animal.getSpriteImg());
    }

    private Animal resolveAdoptableAnimal(String tenantId, Long animalId) {
        Animal animal = animalId == null ? null : animalDao.getById(animalId);
        if (!isAvailableAnimal(animal)
            || (StringUtils.isNotBlank(animal.getTenantId()) && !Objects.equals(tenantId, animal.getTenantId()))) {
            throw ServiceException.of("所选动物暂不可领养，请换一只草原搭档");
        }
        return animal;
    }

    private UserAnimalVo animalView(UserAnimal profile, Animal animal) {
        return new UserAnimalVo(
            profile.getId(),
            StringUtils.isNotBlank(animal.getAnimalName()) ? animal.getAnimalName() : "草原小伙伴",
            animal.getSpriteImg(),
            Math.clamp(Objects.requireNonNullElse(animal.getFrameColumns(), 3), 1, 20),
            Math.clamp(Objects.requireNonNullElse(animal.getFrameRows(), 2), 1, 20),
            Math.clamp(Objects.requireNonNullElse(animal.getFrameInterval(), 280), 80, 5000)
        );
    }

    private CheckInStatusVo status(CheckIn record, UserWorkSchedule schedule, boolean created, int streakDays, int totalDays) {
        String animalName = record.getAnimalName();
        if (StringUtils.isBlank(animalName) && record.getAnimalId() != null) {
            Animal animal = animalDao.getById(record.getAnimalId());
            if (animal != null && StringUtils.isNotBlank(animal.getAnimalName())) {
                animalName = animal.getAnimalName();
            }
        }
        if (StringUtils.isBlank(animalName)) {
            animalName = "草原小伙伴";
        }
        String workStartTime = StringUtils.isNotBlank(record.getWorkStartTime())
            ? record.getWorkStartTime()
            : (schedule == null ? null : schedule.getWorkStartTime());
        String workEndTime = StringUtils.isNotBlank(record.getWorkEndTime())
            ? record.getWorkEndTime()
            : (schedule == null ? null : schedule.getWorkEndTime());
        boolean scheduleConfigured = schedule != null
            || (StringUtils.isNotBlank(workStartTime) && StringUtils.isNotBlank(workEndTime));
        return new CheckInStatusVo(
            true,
            record.getCheckInDate(),
            record.getCheckInTime(),
            record.getRegionId(),
            new UserAnimalVo(record.getUserAnimalId(), animalName, record.getSpriteImg(),
                record.getFrameColumns(), record.getFrameRows(), record.getFrameInterval()),
            created,
            StringUtils.isNotBlank(record.getMoodCode()) ? record.getMoodCode() : CheckInMood.WORK.getCode(),
            StringUtils.isBlank(record.getMoodNote()) ? null : record.getMoodNote(),
            Objects.requireNonNullElse(record.getPatCount(), 0),
            streakDays,
            totalDays,
            true,
            scheduleConfigured,
            workStartTime,
            workEndTime,
            isReminderEnabled(schedule),
            record.getCheckOutTime() != null,
            record.getCheckOutTime()
        );
    }

    static int calculateCurrentStreak(List<CheckIn> records, LocalDate today) {
        if (records == null || records.isEmpty()) {
            return 0;
        }
        Set<LocalDate> dates = records.stream()
            .map(CheckIn::getCheckInDate)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        LocalDate cursor = dates.contains(today) ? today : today.minusDays(1);
        if (!dates.contains(cursor)) {
            return 0;
        }
        int streak = 0;
        while (dates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    static int calculateLongestStreak(List<CheckIn> records) {
        if (records == null || records.isEmpty()) {
            return 0;
        }
        List<LocalDate> sortedDates = records.stream()
            .map(CheckIn::getCheckInDate)
            .filter(Objects::nonNull)
            .distinct()
            .sorted()
            .toList();
        int longest = 0;
        int current = 0;
        LocalDate prev = null;
        for (LocalDate date : sortedDates) {
            if (prev != null && prev.plusDays(1).equals(date)) {
                current++;
            } else {
                current = 1;
            }
            if (current > longest) {
                longest = current;
            }
            prev = date;
        }
        return longest;
    }

    static String resolveWorkerTitle(int totalDays) {
        if (totalDays >= 100) {
            return "传奇草原主";
        }
        if (totalDays >= 30) {
            return "首席放牧官";
        }
        if (totalDays >= 14) {
            return "草原资深牛马";
        }
        if (totalDays >= 5) {
            return "熟练打工兽";
        }
        if (totalDays >= 1) {
            return "见习小牧民";
        }
        return "待上工萌新";
    }

    static List<RanchBadgeVo> buildBadges(List<CheckIn> records, int totalDays, int longestStreak,
                                          int visitedRegions, long totalPatsReceived, long totalPatsGiven) {
        int earlyBirdCount = 0;
        int nightOwlCount = 0;
        for (CheckIn record : records) {
            if (record.getCheckInTime() == null) {
                continue;
            }
            int hour = record.getCheckInTime().toInstant().atZone(BUSINESS_ZONE).getHour();
            if (hour < 9) {
                earlyBirdCount++;
            }
            if (hour >= 21 || hour < 4) {
                nightOwlCount++;
            }
        }
        return List.of(
            new RanchBadgeVo("first_step", "初入草原", "完成首次上工打卡", "work_badge",
                totalDays >= 1, Math.min(totalDays, 1), 1),
            new RanchBadgeVo("streak_3", "全勤新人", "连续上工达到 3 天", "calendar",
                longestStreak >= 3, Math.min(longestStreak, 3), 3),
            new RanchBadgeVo("streak_7", "牧场常驻", "连续上工达到 7 天", "flame",
                longestStreak >= 7, Math.min(longestStreak, 7), 7),
            new RanchBadgeVo("early_bird", "早八战神", "在 09:00 前完成上工打卡", "alarm",
                earlyBirdCount >= 1, Math.min(earlyBirdCount, 1), 1),
            new RanchBadgeVo("night_owl", "星夜守护", "在 21:00 后仍在草原上工", "moon",
                nightOwlCount >= 1, Math.min(nightOwlCount, 1), 1),
            new RanchBadgeVo("popular_pet", "草原人气王", "累计收到 5 次摸摸头", "heart",
                totalPatsReceived >= 5, (int) Math.min(totalPatsReceived, 5), 5),
            new RanchBadgeVo("warm_neighbor", "热心邻里", "累计给同行牛马摸摸头 5 次", "coffee",
                totalPatsGiven >= 5, (int) Math.min(totalPatsGiven, 5), 5),
            new RanchBadgeVo("wanderer", "草原游侠", "在 3 个不同草原留下上工足迹", "fish",
                visitedRegions >= 3, Math.min(visitedRegions, 3), 3)
        );
    }

    private YearMonth parseYearMonth(String yearMonth, LocalDate fallbackDate) {
        if (StringUtils.isBlank(yearMonth)) {
            return YearMonth.from(fallbackDate);
        }
        try {
            return YearMonth.parse(yearMonth.trim());
        } catch (DateTimeParseException ex) {
            throw ServiceException.of("月份格式不正确，请使用 yyyy-MM");
        }
    }

    private String resolveSceneId(CheckIn record) {
        if (StringUtils.isNotBlank(record.getSceneId())) {
            return record.getSceneId();
        }
        return computeSceneId(record.getTenantId(), record.getId());
    }

    static String computeSceneId(String tenantId, Long checkInId) {
        return DigestUtil.sha256Hex(tenantId + ":" + checkInId).substring(0, 24);
    }

    private String formatTimeHm(Date time) {
        if (time == null) {
            return "";
        }
        return TIME_HM_FORMATTER.format(time.toInstant().atZone(BUSINESS_ZONE));
    }

    private <T> List<T> safeList(List<T> input) {
        return input == null ? List.of() : input;
    }

    private <T> Set<T> safeSet(Set<T> input) {
        return input == null ? new HashSet<>() : input;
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
