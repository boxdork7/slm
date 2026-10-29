package plus.ruoyi.business.base.service;

import plus.ruoyi.business.api.app.NearbyAnimalVo;
import plus.ruoyi.business.base.domain.bo.AnimalBo;
import plus.ruoyi.business.base.domain.vo.AnimalVo;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;

import java.util.Collection;
import java.util.List;

/**
 * 动物精灵图服务接口
 *
 * @author 抓蛙师
 */
public interface IAnimalService {

    /**
     * 根据ID查询动物精灵图详情。
     *
     * @param id 动物精灵图主键ID
     * @return 动物精灵图详情；不存在时返回空对象
     */
    AnimalVo get(Long id);

    /**
     * 按条件查询动物精灵图列表。
     *
     * @param bo 查询条件
     * @return 匹配的动物精灵图列表
     */
    List<AnimalVo> list(AnimalBo bo);

    /**
     * 分页查询动物精灵图。
     *
     * @param bo 查询条件
     * @param pageQuery 分页参数
     * @return 动物精灵图分页结果
     */
    PageResult<AnimalVo> page(AnimalBo bo, PageQuery pageQuery);

    /**
     * 新增动物精灵图。
     *
     * @param bo 动物精灵图表单数据
     * @return 新增记录主键ID
     */
    Long add(AnimalBo bo);

    /**
     * 修改动物精灵图。
     *
     * @param bo 动物精灵图表单数据
     * @return 受影响记录数；记录不存在时抛出业务异常
     */
    int update(AnimalBo bo);

    /**
     * 批量逻辑删除动物精灵图。
     *
     * @param ids 待删除主键ID集合
     * @return 受影响记录数；集合为空时抛出业务异常
     */
    int batchDelete(Collection<Long> ids);

    /**
     * 查询首页可渲染的已启用动物精灵图。
     *
     * @return 含精灵图与动画参数的首页渲染数据，未配置动物时返回空列表
     */
    List<NearbyAnimalVo> listNearbyAnimals();
}
