package plus.ruoyi.business.base.dao;

import plus.ruoyi.business.base.domain.UserWorkSchedule;
import plus.ruoyi.common.mybatis.core.dao.IBaseDao;

/** 用户上下班时间配置数据访问。 */
public interface IUserWorkScheduleDao extends IBaseDao<UserWorkSchedule> {
    /** 按租户与用户查询上下班时间配置，不存在返回空。 */
    UserWorkSchedule findByUser(String tenantId, Long userId);
}
