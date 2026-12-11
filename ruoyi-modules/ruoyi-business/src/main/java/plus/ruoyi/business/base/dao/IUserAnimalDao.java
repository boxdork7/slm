package plus.ruoyi.business.base.dao;

import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.bo.UserAnimalBo;
import plus.ruoyi.common.mybatis.core.dao.IBaseDao;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

/** 用户动物数据访问。 */
public interface IUserAnimalDao extends IBaseDao<UserAnimal> {
    /** 构建后台查询条件，仅查询未删除档案。 */
    PlusLambdaQuery<UserAnimal> buildQueryWrapper(UserAnimalBo bo);
    /** 按租户及用户查询固定档案，包含停用记录。 */
    PlusLambdaQuery<UserAnimal> buildQueryWrapper(String tenantId, Long userId);
    /** 获取固定档案，不存在返回空。 */
    UserAnimal findByUser(String tenantId, Long userId);
    /** 统计当前租户有效且未删除的用户动物档案总数。 */
    long countActiveProfiles(String tenantId);
}
