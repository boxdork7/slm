package plus.ruoyi.business.base.dao.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Repository;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.domain.bo.CheckInAdminQueryBo;
import plus.ruoyi.business.base.mapper.CheckInMapper;
import plus.ruoyi.common.core.utils.StringUtils;
import plus.ruoyi.common.mybatis.core.dao.impl.BaseDaoImpl;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/** 显式租户过滤也覆盖关闭租户拦截器时的隔离。 */
@Repository
public class CheckInDaoImpl extends BaseDaoImpl<CheckInMapper, CheckIn> implements ICheckInDao {
    @Override
    public int deleteTodayForDevelopment(String tenantId, Long userId, LocalDate date) {
        return delete(buildQueryWrapper(tenantId, date).eq(CheckIn::getUserId, userId));
    }

    @Override
    public PlusLambdaQuery<CheckIn> buildQueryWrapper(String tenantId, LocalDate date) {
        return PlusLambdaQuery.<CheckIn>of().eq(CheckIn::getTenantId, tenantId).eq(CheckIn::getCheckInDate, date);
    }

    @Override
    public PlusLambdaQuery<CheckIn> buildAdminQueryWrapper(CheckInAdminQueryBo bo, String tenantId) {
        Map<String, Object> params = bo.getParams();
        LocalDate beginDate = parseLocalDateParam(params == null ? null : params.get("beginCheckInDate"));
        LocalDate endDate = parseLocalDateParam(params == null ? null : params.get("endCheckInDate"));
        PlusLambdaQuery<CheckIn> query = PlusLambdaQuery.<CheckIn>of()
            .eq(StringUtils.isNotBlank(tenantId), CheckIn::getTenantId, tenantId)
            .eq(CheckIn::getIsDeleted, "0")
            .eq(CheckIn::getUserId, bo.getUserId())
            .eq(CheckIn::getAnimalId, bo.getAnimalId())
            .eq(CheckIn::getRegionId, bo.getRegionId())
            .eq(CheckIn::getMoodCode, bo.getMoodCode())
            .eq(CheckIn::getStatus, bo.getStatus())
            .eq(CheckIn::getCheckInDate, bo.getCheckInDate())
            .ge(beginDate != null, CheckIn::getCheckInDate, beginDate)
            .le(endDate != null, CheckIn::getCheckInDate, endDate);
        if (StringUtils.isNotBlank(bo.getSearchValue())) {
            query.and(q -> q.likeCast(CheckIn::getUserId, bo.getSearchValue())
                .or().like(CheckIn::getPublicNickname, bo.getSearchValue())
                .or().like(CheckIn::getAnimalName, bo.getSearchValue())
                .or().like(CheckIn::getMoodNote, bo.getSearchValue()));
        }
        return query.orderByDesc(CheckIn::getCheckInDate).orderByDesc(CheckIn::getCheckInTime).orderByDesc(CheckIn::getId);
    }

    /** 将日期或日期时间字符串安全解析为 LocalDate，避免非东八区 JVM 下的时区偏移。 */
    private LocalDate parseLocalDateParam(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        String text = StringUtils.trim(value.toString());
        if (StringUtils.isBlank(text)) {
            return null;
        }
        String datePart = text.length() >= 10 ? text.substring(0, 10) : text;
        try {
            return LocalDate.parse(datePart);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    @Override
    public CheckIn findToday(String tenantId, Long userId, LocalDate date) {
        return getOne(buildQueryWrapper(tenantId, date).eq(CheckIn::getUserId, userId));
    }

    @Override
    public CheckIn findBySceneId(String tenantId, LocalDate date, String sceneId) {
        return getOne(buildQueryWrapper(tenantId, date)
            .eq(CheckIn::getSceneId, sceneId)
            .eq(CheckIn::getStatus, "1")
            .eq(CheckIn::getIsDeleted, "0"));
    }

    @Override
    public List<CheckIn> listRegion(String tenantId, LocalDate date, String regionId, int limit) {
        return list(buildQueryWrapper(tenantId, date).eq(CheckIn::getRegionId, regionId)
            .eq(CheckIn::getStatus, "1").eq(CheckIn::getIsDeleted, "0")
            .orderByAsc(CheckIn::getId).last("LIMIT " + Math.clamp(limit, 1, 200)));
    }

    @Override
    public List<CheckIn> listTodayAll(String tenantId, LocalDate date) {
        return list(buildQueryWrapper(tenantId, date)
            .eq(CheckIn::getStatus, "1")
            .eq(CheckIn::getIsDeleted, "0")
            .orderByAsc(CheckIn::getId));
    }

    @Override
    public List<CheckIn> listUserHistory(String tenantId, Long userId, LocalDate startDate, LocalDate endDate) {
        return list(PlusLambdaQuery.<CheckIn>of()
            .eq(CheckIn::getTenantId, tenantId)
            .eq(CheckIn::getUserId, userId)
            .eq(CheckIn::getStatus, "1")
            .eq(CheckIn::getIsDeleted, "0")
            .ge(CheckIn::getCheckInDate, startDate)
            .le(CheckIn::getCheckInDate, endDate)
            .orderByAsc(CheckIn::getCheckInDate));
    }

    @Override
    public List<CheckIn> listUserAllRecords(String tenantId, Long userId) {
        return list(PlusLambdaQuery.<CheckIn>of()
            .eq(CheckIn::getTenantId, tenantId)
            .eq(CheckIn::getUserId, userId)
            .eq(CheckIn::getStatus, "1")
            .eq(CheckIn::getIsDeleted, "0")
            .orderByDesc(CheckIn::getCheckInDate));
    }

    @Override
    public List<CheckIn> listRecentDays(String tenantId, LocalDate startDate, LocalDate endDate) {
        return list(PlusLambdaQuery.<CheckIn>of()
            .select(CheckIn::getCheckInDate, CheckIn::getRegionId, CheckIn::getMoodCode, CheckIn::getPatCount)
            .eq(CheckIn::getTenantId, tenantId)
            .eq(CheckIn::getStatus, "1")
            .eq(CheckIn::getIsDeleted, "0")
            .ge(CheckIn::getCheckInDate, startDate)
            .le(CheckIn::getCheckInDate, endDate));
    }

    @Override
    public int incrementPatCount(String tenantId, Long checkInId) {
        LambdaUpdateWrapper<CheckIn> wrapper = new LambdaUpdateWrapper<CheckIn>()
            .eq(CheckIn::getTenantId, tenantId)
            .eq(CheckIn::getId, checkInId)
            .setSql("pat_count = coalesce(pat_count, 0) + 1");
        return baseMapper.update(null, wrapper);
    }

    @Override
    public long countTotal(String tenantId) {
        return count(PlusLambdaQuery.<CheckIn>of()
            .eq(CheckIn::getTenantId, tenantId)
            .eq(CheckIn::getStatus, "1")
            .eq(CheckIn::getIsDeleted, "0"));
    }
}
