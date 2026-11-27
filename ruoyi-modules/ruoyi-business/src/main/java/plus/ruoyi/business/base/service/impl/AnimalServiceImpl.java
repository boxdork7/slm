package plus.ruoyi.business.base.service.impl;

import cn.hutool.core.collection.CollUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import plus.ruoyi.business.base.dao.IAnimalDao;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.bo.AnimalBo;
import plus.ruoyi.business.base.domain.vo.AnimalVo;
import plus.ruoyi.business.base.service.IAnimalService;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.core.utils.MapstructUtils;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.util.Collection;
import java.util.List;

/**
 * 动物精灵图服务实现
 *
 * @author 抓蛙师
 * @date 2026-10-29
 */
@Service
@RequiredArgsConstructor
public class AnimalServiceImpl implements IAnimalService {

    private final IAnimalDao animalDao;

    @Override
    public AnimalVo get(Long id) {
        return MapstructUtils.convert(animalDao.getById(id), AnimalVo.class);
    }

    @Override
    public List<AnimalVo> list(AnimalBo bo) {
        PlusLambdaQuery<Animal> wrapper = animalDao.buildQueryWrapper(bo);
        return MapstructUtils.convert(animalDao.list(wrapper), AnimalVo.class);
    }

    @Override
    public PageResult<AnimalVo> page(AnimalBo bo, PageQuery pageQuery) {
        PlusLambdaQuery<Animal> wrapper = animalDao.buildQueryWrapper(bo);
        return animalDao.page(wrapper, pageQuery).convert(AnimalVo.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(AnimalBo bo) {
        Animal entity = MapstructUtils.convert(bo, Animal.class);
        animalDao.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(AnimalBo bo) {
        if (bo.getId() == null) {
            throw ServiceException.of("动物精灵图ID不能为空");
        }
        if (!animalDao.exists(bo.getId())) {
            throw ServiceException.of("动物精灵图不存在");
        }
        return animalDao.updateById(MapstructUtils.convert(bo, Animal.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchDelete(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw ServiceException.of("ID集合不能为空");
        }
        return animalDao.deleteByIds(ids);
    }

}
