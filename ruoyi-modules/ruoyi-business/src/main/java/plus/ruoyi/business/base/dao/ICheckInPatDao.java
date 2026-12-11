package plus.ruoyi.business.base.dao;

import plus.ruoyi.business.base.domain.CheckInPat;
import plus.ruoyi.common.mybatis.core.dao.IBaseDao;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** 草原打卡摸摸头数据访问。 */
public interface ICheckInPatDao extends IBaseDao<CheckInPat> {

    /** 按租户与目标打卡记录构建查询条件。 */
    PlusLambdaQuery<CheckInPat> buildQueryWrapper(String tenantId, Long checkInId, Long fromUserId);

    /** 判断指定用户今天是否已对目标打卡记录摸摸头。 */
    boolean existsPat(String tenantId, Long checkInId, Long fromUserId);

    /** 查询指定用户今天在给定打卡记录集合中已摸摸头的记录ID集合。 */
    Set<Long> listPattedCheckInIds(String tenantId, Long fromUserId, List<Long> checkInIds);

    /** 统计用户累计收到的摸摸头次数。 */
    long countReceivedByUser(String tenantId, Long targetUserId);

    /** 统计用户累计送出的摸摸头次数。 */
    long countGivenByUser(String tenantId, Long fromUserId);

    /** 统计租户某日的摸摸头总次数。 */
    long countByDate(String tenantId, LocalDate date);
}
