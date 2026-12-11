package plus.ruoyi.business.base.dao;

import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.domain.bo.CheckInAdminQueryBo;
import plus.ruoyi.common.mybatis.core.dao.IBaseDao;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.time.LocalDate;
import java.util.List;

/** 每日打卡数据访问。 */
public interface ICheckInDao extends IBaseDao<CheckIn> {
    /** 按租户和日期构建查询，租户条件不可缺省。 */
    PlusLambdaQuery<CheckIn> buildQueryWrapper(String tenantId, LocalDate date);

    /** 构建后台打卡记录管理查询条件，显式限定租户并按业务日期精确筛选。 */
    PlusLambdaQuery<CheckIn> buildAdminQueryWrapper(CheckInAdminQueryBo bo, String tenantId);

    /** 查询当天记录，停用或删除记录仍占用当天打卡机会。 */
    CheckIn findToday(String tenantId, Long userId, LocalDate date);

    /** 按匿名场景标识查询当天有效打卡记录，用于摸摸头定位。 */
    CheckIn findBySceneId(String tenantId, LocalDate date, String sceneId);

    /** 查询区域内可展示的记录，最多返回指定数量。 */
    List<CheckIn> listRegion(String tenantId, LocalDate date, String regionId, int limit);

    /** 查询租户当天全部有效打卡记录，用于区域人气、动物分布及后台统计。 */
    List<CheckIn> listTodayAll(String tenantId, LocalDate date);

    /** 查询用户指定日期区间内的有效打卡记录，按打卡日期升序返回。 */
    List<CheckIn> listUserHistory(String tenantId, Long userId, LocalDate startDate, LocalDate endDate);

    /** 查询用户在当前租户下的全部有效打卡记录，按打卡日期倒序返回。 */
    List<CheckIn> listUserAllRecords(String tenantId, Long userId);

    /** 查询租户近期有效打卡记录，用于后台趋势统计。 */
    List<CheckIn> listRecentDays(String tenantId, LocalDate startDate, LocalDate endDate);

    /** 原子递增指定打卡记录的摸摸头次数。 */
    int incrementPatCount(String tenantId, Long checkInId);

    /** 统计租户累计有效打卡总次数。 */
    long countTotal(String tenantId);

    /** 仅供开发测试重置本人当天记录，显式限定租户、用户和日期。 */
    int deleteTodayForDevelopment(String tenantId, Long userId, LocalDate date);
}
