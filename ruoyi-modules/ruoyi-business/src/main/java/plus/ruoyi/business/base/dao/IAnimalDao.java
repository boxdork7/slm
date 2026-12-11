package plus.ruoyi.business.base.dao;

import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.bo.AnimalBo;
import plus.ruoyi.common.mybatis.core.dao.IBaseDao;
import plus.ruoyi.common.mybatis.core.query.PlusLambdaQuery;

import java.util.List;

/**
 * 动物精灵图DAO接口
 *
 * @author 抓蛙师
 */
public interface IAnimalDao extends IBaseDao<Animal> {

    /**
     * 根据业务对象构建查询条件。
     *
     * @param bo 查询参数
     * @return 查询条件
     */
    PlusLambdaQuery<Animal> buildQueryWrapper(AnimalBo bo);

    /**
     * 查询用于首页展示的已启用动物，并按排序值稳定排序。
     *
     * @return 已启用动物列表
     */
    List<Animal> listEnabledAnimals();

    /**
     * 按显式租户查询已启用且具备有效精灵图的动物列表，防止租户拦截关闭时越权。
     *
     * @param tenantId 租户ID
     * @return 可展示且可领养的动物列表
     */
    List<Animal> listEnabledAnimals(String tenantId);
}
