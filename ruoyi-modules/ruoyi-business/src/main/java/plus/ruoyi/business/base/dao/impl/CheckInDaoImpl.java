package plus.ruoyi.business.base.dao.impl;

import org.springframework.stereotype.Repository;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.mapper.CheckInMapper;
import plus.ruoyi.common.mybatis.core.dao.impl.BaseDaoImpl;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.time.LocalDate;
import java.util.List;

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
    public CheckIn findToday(String tenantId, Long userId, LocalDate date) {
        return getOne(buildQueryWrapper(tenantId, date).eq(CheckIn::getUserId, userId));
    }

    @Override
    public List<CheckIn> listRegion(String tenantId, LocalDate date, String regionId, int limit) {
        return list(buildQueryWrapper(tenantId, date).eq(CheckIn::getRegionId, regionId)
            .eq(CheckIn::getStatus, "1").eq(CheckIn::getIsDeleted, "0")
            .orderByAsc(CheckIn::getId).last("LIMIT " + Math.clamp(limit, 1, 200)));
    }
}
