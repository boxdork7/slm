package plus.ruoyi.business.base.dao.impl;

import org.springframework.stereotype.Repository;
import plus.ruoyi.business.base.dao.IAnimalDao;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.bo.AnimalBo;
import plus.ruoyi.business.base.mapper.AnimalMapper;
import plus.ruoyi.common.core.utils.StringUtils;
import plus.ruoyi.common.mybatis.core.dao.impl.BaseDaoImpl;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.util.List;
import java.util.Map;

/**
 * 动物精灵图数据访问实现
 *
 * @author 抓蛙师
 */
@Repository
public class AnimalDaoImpl extends BaseDaoImpl<AnimalMapper, Animal> implements IAnimalDao {

    @Override
    public PlusLambdaQuery<Animal> buildQueryWrapper(AnimalBo bo) {
        Map<String, Object> params = bo.getParams();
        PlusLambdaQuery<Animal> lqw = PlusLambdaQuery.of();
        lqw.eq(Animal::getId, bo.getId());
        lqw.like(Animal::getAnimalName, bo.getAnimalName());
        lqw.eq(Animal::getStatus, bo.getStatus());
        lqw.between(Animal::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));

        String searchValue = bo.getSearchValue();
        if (StringUtils.isNotBlank(searchValue)) {
            lqw.and(w -> w
                .likeCast(Animal::getId, searchValue)
                .or().like(Animal::getAnimalName, searchValue)
                .or().like(Animal::getSpriteImg, searchValue)
                .or().like(Animal::getRemark, searchValue)
                .or().likeCast(Animal::getFrameColumns, searchValue)
                .or().likeCast(Animal::getFrameRows, searchValue)
                .or().likeCast(Animal::getFrameInterval, searchValue)
                .or().likeCast(Animal::getSortOrder, searchValue)
                .or().likeCast(Animal::getCreateTime, searchValue)
            );
        }
        lqw.orderByAsc(Animal::getSortOrder).orderByDesc(Animal::getId);
        return lqw;
    }

    @Override
    public List<Animal> listEnabledAnimals() {
        return listEnabledAnimals(null);
    }

    @Override
    public List<Animal> listEnabledAnimals(String tenantId) {
        return list(PlusLambdaQuery.<Animal>of()
            .eq(StringUtils.isNotBlank(tenantId), Animal::getTenantId, tenantId)
            .eq(Animal::getStatus, "1")
            .isNotNull(Animal::getSpriteImg)
            .ne(Animal::getSpriteImg, "")
            .orderByAsc(Animal::getSortOrder)
            .orderByDesc(Animal::getId));
    }
}
