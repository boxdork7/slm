package plus.ruoyi.business.base.dao.impl;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Repository;
import plus.ruoyi.business.base.dao.ICheckInPatDao;
import plus.ruoyi.business.base.domain.CheckInPat;
import plus.ruoyi.business.base.mapper.CheckInPatMapper;
import plus.ruoyi.common.mybatis.core.dao.impl.BaseDaoImpl;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 草原打卡摸摸头数据访问实现；所有查询均显式携带租户条件。 */
@Repository
public class CheckInPatDaoImpl extends BaseDaoImpl<CheckInPatMapper, CheckInPat> implements ICheckInPatDao {

    @Override
    public PlusLambdaQuery<CheckInPat> buildQueryWrapper(String tenantId, Long checkInId, Long fromUserId) {
        return PlusLambdaQuery.<CheckInPat>of()
            .eq(CheckInPat::getTenantId, tenantId)
            .eq(CheckInPat::getCheckInId, checkInId)
            .eq(CheckInPat::getFromUserId, fromUserId);
    }

    @Override
    public boolean existsPat(String tenantId, Long checkInId, Long fromUserId) {
        return count(buildQueryWrapper(tenantId, checkInId, fromUserId).eq(CheckInPat::getIsDeleted, "0")) > 0;
    }

    @Override
    public Set<Long> listPattedCheckInIds(String tenantId, Long fromUserId, List<Long> checkInIds) {
        if (CollUtil.isEmpty(checkInIds)) {
            return Collections.emptySet();
        }
        return list(PlusLambdaQuery.<CheckInPat>of()
            .select(CheckInPat::getCheckInId)
            .eq(CheckInPat::getTenantId, tenantId)
            .eq(CheckInPat::getFromUserId, fromUserId)
            .eq(CheckInPat::getIsDeleted, "0")
            .in(CheckInPat::getCheckInId, checkInIds))
            .stream()
            .map(CheckInPat::getCheckInId)
            .collect(Collectors.toSet());
    }

    @Override
    public long countReceivedByUser(String tenantId, Long targetUserId) {
        return count(PlusLambdaQuery.<CheckInPat>of()
            .eq(CheckInPat::getTenantId, tenantId)
            .eq(CheckInPat::getTargetUserId, targetUserId)
            .eq(CheckInPat::getIsDeleted, "0"));
    }

    @Override
    public long countGivenByUser(String tenantId, Long fromUserId) {
        return count(PlusLambdaQuery.<CheckInPat>of()
            .eq(CheckInPat::getTenantId, tenantId)
            .eq(CheckInPat::getFromUserId, fromUserId)
            .eq(CheckInPat::getIsDeleted, "0"));
    }

    @Override
    public long countByDate(String tenantId, LocalDate date) {
        return count(PlusLambdaQuery.<CheckInPat>of()
            .eq(CheckInPat::getTenantId, tenantId)
            .eq(CheckInPat::getCheckInDate, date)
            .eq(CheckInPat::getIsDeleted, "0"));
    }
}
