package plus.ruoyi.business.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import plus.ruoyi.business.base.domain.bo.UserAnimalBo;
import plus.ruoyi.business.base.domain.vo.AnimalVo;
import plus.ruoyi.business.base.domain.vo.UserAnimalVo;
import plus.ruoyi.business.base.service.IUserAnimalService;
import plus.ruoyi.common.core.dict.DictOperType;
import plus.ruoyi.common.core.domain.R;
import plus.ruoyi.common.core.validate.EditGroup;
import plus.ruoyi.common.idempotent.annotation.RepeatSubmit;
import plus.ruoyi.common.log.annotation.Log;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;

import java.util.List;

/** 用户动物档案后台管理接口。 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/base/userAnimal")
public class UserAnimalController {
    private final IUserAnimalService userAnimalService;

    /**
     * 查询当前租户用户动物档案列表。
     * @param bo 用户、素材、状态和时间条件
     * @param pageQuery 分页参数
     * @return 分页档案；无匹配时返回空列表
     */
    @SaCheckPermission("base:userAnimal:query")
    @GetMapping("/pageUserAnimals")
    public R<PageResult<UserAnimalVo>> pageUserAnimals(UserAnimalBo bo, PageQuery pageQuery) {
        return R.ok(userAnimalService.page(bo, pageQuery));
    }

    /**
     * 查询用户动物档案详情。
     * @param id 档案ID
     * @return 档案详情；不存在或不属于当前租户时返回业务异常
     */
    @SaCheckPermission("base:userAnimal:query")
    @GetMapping("/getUserAnimal/{id}")
    public R<UserAnimalVo> getUserAnimal(@NotNull @PathVariable Long id) {
        return R.ok(userAnimalService.get(id));
    }

    /**
     * 获取当前租户的动物素材选项。
     * @return 素材列表；停用素材仅供辨识已有绑定，不能重新绑定
     */
    @SaCheckPermission("base:userAnimal:query")
    @GetMapping("/listUserAnimalOptions")
    public R<List<AnimalVo>> listUserAnimalOptions() {
        return R.ok(userAnimalService.listAnimalOptions());
    }

    /**
     * 修改用户动物档案的绑定、状态和备注。
     * @param bo 编辑参数，所属用户不可修改
     * @return 更新结果；素材失效或跨租户时拒绝，既有打卡快照不变
     */
    @SaCheckPermission("base:userAnimal:update")
    @Log(title = "用户动物档案", operType = DictOperType.UPDATE)
    @RepeatSubmit
    @PutMapping("/updateUserAnimal")
    public R<Void> updateUserAnimal(@Validated(EditGroup.class) @RequestBody UserAnimalBo bo) {
        return R.status(userAnimalService.update(bo));
    }
}
