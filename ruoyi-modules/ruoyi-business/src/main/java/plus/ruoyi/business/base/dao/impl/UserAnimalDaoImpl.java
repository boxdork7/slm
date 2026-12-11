package plus.ruoyi.business.base.dao.impl;

import org.springframework.stereotype.Repository;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.bo.UserAnimalBo;
import plus.ruoyi.business.base.mapper.UserAnimalMapper;
import plus.ruoyi.common.core.utils.StringUtils;
import plus.ruoyi.common.mybatis.core.dao.impl.BaseDaoImpl;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

/** 用户动物档案数据访问实现。 */
@Repository
public class UserAnimalDaoImpl extends BaseDaoImpl<UserAnimalMapper, UserAnimal> implements IUserAnimalDao {
    @Override
    public PlusLambdaQuery<UserAnimal> buildQueryWrapper(UserAnimalBo bo) {
        PlusLambdaQuery<UserAnimal> query = PlusLambdaQuery.<UserAnimal>of()
            .eq(UserAnimal::getIsDeleted, "0")
            .eq(UserAnimal::getId, bo.getId())
            .eq(UserAnimal::getUserId, bo.getUserId())
            .eq(UserAnimal::getAnimalId, bo.getAnimalId())
            .eq(UserAnimal::getStatus, bo.getStatus())
            .between(UserAnimal::getCreateTime, bo.getParams().get("beginCreateTime"), bo.getParams().get("endCreateTime"));
        if (StringUtils.isNotBlank(bo.getSearchValue())) {
            query.and(q -> q.likeCast(UserAnimal::getUserId, bo.getSearchValue())
                .or().like(UserAnimal::getRemark, bo.getSearchValue()));
        }
        return query.orderByDesc(UserAnimal::getCreateTime).orderByDesc(UserAnimal::getId);
    }

    @Override
    public PlusLambdaQuery<UserAnimal> buildQueryWrapper(String tenantId, Long userId) {
        return PlusLambdaQuery.<UserAnimal>of().eq(UserAnimal::getTenantId, tenantId).eq(UserAnimal::getUserId, userId);
    }

    @Override
    public UserAnimal findByUser(String tenantId, Long userId) {
        return getOne(buildQueryWrapper(tenantId, userId));
    }

    @Override
    public long countActiveProfiles(String tenantId) {
        return count(PlusLambdaQuery.<UserAnimal>of()
            .eq(UserAnimal::getTenantId, tenantId)
            .eq(UserAnimal::getStatus, "1")
            .eq(UserAnimal::getIsDeleted, "0"));
    }
}
