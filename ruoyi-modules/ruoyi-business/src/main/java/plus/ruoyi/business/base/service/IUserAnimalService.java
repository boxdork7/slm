package plus.ruoyi.business.base.service;

import plus.ruoyi.business.base.domain.bo.UserAnimalBo;
import plus.ruoyi.business.base.domain.vo.AnimalVo;
import plus.ruoyi.business.base.domain.vo.UserAnimalVo;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;

import java.util.List;

/** 后台用户动物档案管理，不提供重置或删除每日打卡记录的操作。 */
public interface IUserAnimalService {
    /** 按当前租户分页查询档案。 */
    PageResult<UserAnimalVo> page(UserAnimalBo bo, PageQuery pageQuery);

    /** 查询档案详情，不存在或已删除时抛出业务异常。 */
    UserAnimalVo get(Long id);

    /** 修改绑定、状态和备注，保留所属用户及既有打卡快照。 */
    int update(UserAnimalBo bo);

    /** 查询当前租户素材选项，包含停用素材以便识别已有绑定。 */
    List<AnimalVo> listAnimalOptions();
}
