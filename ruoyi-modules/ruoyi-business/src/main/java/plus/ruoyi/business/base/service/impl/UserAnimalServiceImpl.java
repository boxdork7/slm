package plus.ruoyi.business.base.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import plus.ruoyi.business.base.dao.IAnimalDao;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.bo.AnimalBo;
import plus.ruoyi.business.base.domain.bo.UserAnimalBo;
import plus.ruoyi.business.base.domain.vo.AnimalVo;
import plus.ruoyi.business.base.domain.vo.UserAnimalVo;
import plus.ruoyi.business.base.service.IUserAnimalService;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.core.utils.MapstructUtils;
import plus.ruoyi.common.core.utils.StringUtils;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 用户动物档案后台管理，沿用租户隔离和素材库，不触碰打卡记录。 */
@Service
@RequiredArgsConstructor
public class UserAnimalServiceImpl implements IUserAnimalService {
    private final IUserAnimalDao userAnimalDao;
    private final IAnimalDao animalDao;

    @Override
    public PageResult<UserAnimalVo> page(UserAnimalBo bo, PageQuery pageQuery) {
        PageResult<UserAnimalVo> result = userAnimalDao.page(userAnimalDao.buildQueryWrapper(bo), pageQuery)
            .convert(UserAnimalVo.class);
        fillAnimals(result.getRecords());
        return result;
    }

    @Override
    public UserAnimalVo get(Long id) {
        UserAnimalVo result = MapstructUtils.convert(requireProfile(id), UserAnimalVo.class);
        fillAnimals(List.of(result));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(UserAnimalBo bo) {
        UserAnimal profile = requireProfile(bo.getId());
        if (bo.getAnimalId() == null || (!"0".equals(bo.getStatus()) && !"1".equals(bo.getStatus()))) {
            throw ServiceException.of("请选择有效的绑定动物和档案状态");
        }
        // 允许停用失效素材的档案；重新启用或更换素材时必须校验素材可用。
        if ("1".equals(bo.getStatus()) || !Objects.equals(profile.getAnimalId(), bo.getAnimalId())) {
            Animal animal = animalDao.getById(bo.getAnimalId());
            if (!isAvailable(animal) || !Objects.equals(profile.getTenantId(), animal.getTenantId())) {
                throw ServiceException.of("请选择当前租户已启用的有效动物素材");
            }
        }
        // 白名单赋值，忽略请求中的用户、租户、创建时间等字段。
        UserAnimal update = new UserAnimal();
        update.setId(profile.getId());
        update.setAnimalId(bo.getAnimalId());
        update.setStatus(bo.getStatus());
        update.setRemark(Objects.requireNonNullElse(bo.getRemark(), ""));
        return userAnimalDao.updateById(update);
    }

    @Override
    public List<AnimalVo> listAnimalOptions() {
        return MapstructUtils.convert(animalDao.list(animalDao.buildQueryWrapper(new AnimalBo())), AnimalVo.class);
    }

    private UserAnimal requireProfile(Long id) {
        UserAnimal profile = id == null ? null : userAnimalDao.getById(id);
        if (profile == null || !"0".equals(profile.getIsDeleted())) {
            throw ServiceException.of("用户动物档案不存在");
        }
        return profile;
    }

    private void fillAnimals(List<UserAnimalVo> profiles) {
        if (profiles.isEmpty()) {
            return;
        }
        Map<Long, Animal> animals = animalDao.listByIds(profiles.stream().map(UserAnimalVo::getAnimalId).distinct().toList())
            .stream().collect(Collectors.toMap(Animal::getId, Function.identity()));
        for (UserAnimalVo profile : profiles) {
            Animal animal = animals.get(profile.getAnimalId());
            profile.setAnimalAvailable(isAvailable(animal));
            if (animal != null) {
                profile.setAnimalName(animal.getAnimalName());
                profile.setSpriteImg(animal.getSpriteImg());
                profile.setFrameColumns(animal.getFrameColumns());
                profile.setFrameRows(animal.getFrameRows());
                profile.setFrameInterval(animal.getFrameInterval());
            }
        }
    }

    private boolean isAvailable(Animal animal) {
        return animal != null && "1".equals(animal.getStatus()) && StringUtils.isNotBlank(animal.getSpriteImg());
    }
}
