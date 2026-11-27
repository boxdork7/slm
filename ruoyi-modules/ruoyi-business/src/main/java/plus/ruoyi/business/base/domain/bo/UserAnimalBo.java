package plus.ruoyi.business.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.vo.UserAnimalVo;
import plus.ruoyi.common.core.validate.EditGroup;
import plus.ruoyi.common.mybatis.core.domain.BaseEntity;

/** 用户动物档案查询和编辑参数；档案所属用户仅用于查询，不能通过编辑修改。 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMappers({
    @AutoMapper(target = UserAnimal.class, reverseConvertGenerate = false),
    @AutoMapper(target = UserAnimalVo.class)
})
public class UserAnimalBo extends BaseEntity {
    /** 档案ID。 */
    @NotNull(message = "档案ID不能为空", groups = EditGroup.class)
    private Long id;

    /** 查询所属用户ID。 */
    private Long userId;

    /** 绑定素材ID。 */
    @NotNull(message = "请选择绑定动物", groups = EditGroup.class)
    private Long animalId;

    /** 状态：1启用，0停用。 */
    @NotBlank(message = "请选择档案状态", groups = EditGroup.class)
    @Pattern(regexp = "[01]", message = "档案状态无效", groups = EditGroup.class)
    private String status;

    /** 管理备注。 */
    @Size(max = 255, message = "备注不能超过255字", groups = EditGroup.class)
    private String remark;
}
