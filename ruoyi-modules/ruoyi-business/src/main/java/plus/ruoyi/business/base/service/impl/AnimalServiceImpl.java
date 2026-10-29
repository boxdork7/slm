package plus.ruoyi.business.base.service.impl;

import cn.hutool.core.collection.CollUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import plus.ruoyi.business.api.app.NearbyAnimalVo;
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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 动物精灵图服务实现
 *
 * @author 抓蛙师
 * @date 2026-10-29
 */
@Service
@RequiredArgsConstructor
public class AnimalServiceImpl implements IAnimalService {

    /** 草原可展示范围，避开天空、山峰和左右边缘，避免精灵图被裁切。 */
    private static final int MIN_POSITION_X = 14;
    private static final int MAX_POSITION_X = 86;
    private static final int MIN_POSITION_Y = 48;
    private static final int MAX_POSITION_Y = 88;
    /** 同屏动物的最小间距，兼顾近大远小的显示效果。 */
    private static final int MIN_POSITION_GAP_X = 16;
    private static final int MIN_POSITION_GAP_Y = 10;
    private static final int POSITION_GENERATION_ATTEMPTS = 30;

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

    @Override
    public List<NearbyAnimalVo> listNearbyAnimals() {
        List<Animal> animals = animalDao.listEnabledAnimals();
        List<NearbyAnimalVo> result = new ArrayList<>(animals.size());
        List<ScenePosition> usedPositions = new ArrayList<>(animals.size());
        for (int index = 0; index < animals.size(); index++) {
            Animal animal = animals.get(index);
            ScenePosition position = generateScenePosition(usedPositions);
            result.add(new NearbyAnimalVo(
                animal.getId(), animal.getAnimalName(), animal.getSpriteImg(), animal.getFrameColumns(),
                animal.getFrameRows(), animal.getFrameInterval(), ThreadLocalRandom.current().nextBoolean() ? "left" : "right",
                position.x(), position.y(), index, index * 120
            ));
        }
        return result;
    }

    /** 每次请求都重新生成散布位置；优先保证动物之间不会挤在同一处。 */
    private ScenePosition generateScenePosition(List<ScenePosition> usedPositions) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        ScenePosition candidate = null;
        for (int attempt = 0; attempt < POSITION_GENERATION_ATTEMPTS; attempt++) {
            candidate = new ScenePosition(
                random.nextInt(MIN_POSITION_X, MAX_POSITION_X + 1),
                random.nextInt(MIN_POSITION_Y, MAX_POSITION_Y + 1)
            );
            if (hasEnoughSpacing(candidate, usedPositions)) {
                usedPositions.add(candidate);
                return candidate;
            }
        }

        // 动物数量超出可容纳范围时仍保留随机结果，避免所有动物退回到固定坐标。
        usedPositions.add(candidate);
        return candidate;
    }

    private boolean hasEnoughSpacing(ScenePosition candidate, List<ScenePosition> usedPositions) {
        return usedPositions.stream().noneMatch(position ->
            Math.abs(position.x() - candidate.x()) < MIN_POSITION_GAP_X
                && Math.abs(position.y() - candidate.y()) < MIN_POSITION_GAP_Y
        );
    }

    private record ScenePosition(int x, int y) {
    }
}
