package plus.ruoyi.business.base.dao.impl;

import org.springframework.stereotype.Repository;
import plus.ruoyi.business.base.dao.IUserWorkScheduleDao;
import plus.ruoyi.business.base.domain.UserWorkSchedule;
import plus.ruoyi.business.base.mapper.UserWorkScheduleMapper;
import plus.ruoyi.common.mybatis.core.dao.impl.BaseDaoImpl;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

/** 用户上下班时间配置数据访问实现。 */
@Repository
public class UserWorkScheduleDaoImpl extends BaseDaoImpl<UserWorkScheduleMapper, UserWorkSchedule> implements IUserWorkScheduleDao {
    @Override
    public UserWorkSchedule findByUser(String tenantId, Long userId) {
        return getOne(PlusLambdaQuery.<UserWorkSchedule>of()
            .eq(UserWorkSchedule::getTenantId, tenantId)
            .eq(UserWorkSchedule::getUserId, userId)
            .eq(UserWorkSchedule::getIsDeleted, "0"));
    }
}
