package plus.ruoyi.business.base.dao;

import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.common.mybatis.core.dao.IBaseDao;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.time.LocalDate;
import java.util.List;

/** 每日打卡数据访问。 */
public interface ICheckInDao extends IBaseDao<CheckIn> {
    /** 按租户和日期构建查询，租户条件不可缺省。 */
    PlusLambdaQuery<CheckIn> buildQueryWrapper(String tenantId, LocalDate date);
    /** 查询当天记录，停用或删除记录仍占用当天打卡机会。 */
    CheckIn findToday(String tenantId, Long userId, LocalDate date);
    /** 查询区域内可展示的记录，最多返回指定数量。 */
    List<CheckIn> listRegion(String tenantId, LocalDate date, String regionId, int limit);
    /** 仅供开发测试重置本人当天记录，显式限定租户、用户和日期。 */
    int deleteTodayForDevelopment(String tenantId, Long userId, LocalDate date);
}
