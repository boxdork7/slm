package plus.ruoyi.business.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.vo.AnimalVo;
import plus.ruoyi.common.core.validate.AddGroup;
import plus.ruoyi.common.core.validate.EditGroup;
import plus.ruoyi.common.mybatis.core.domain.BaseEntity;

/**
 * 动物精灵图业务对象 b_animal
 *
 * @author 抓蛙师
 * @date 2026-10-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMappers({
    @AutoMapper(target = Animal.class, reverseConvertGenerate = false),
    @AutoMapper(target = AnimalVo.class)
})
public class AnimalBo extends BaseEntity {

    /** 主键ID */
    @NotNull(message = "主键ID不能为空", groups = EditGroup.class)
    private Long id;

    /** 动物名称 */
    @NotBlank(message = "动物名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String animalName;

    /** 动物精灵图 */
    @NotBlank(message = "动物精灵图不能为空", groups = {AddGroup.class, EditGroup.class})
    private String spriteImg;

    /** 精灵图列数 */
    @NotNull(message = "精灵图列数不能为空", groups = {AddGroup.class, EditGroup.class})
    @Min(value = 1, message = "精灵图列数不能小于1", groups = {AddGroup.class, EditGroup.class})
    @Max(value = 20, message = "精灵图列数不能大于20", groups = {AddGroup.class, EditGroup.class})
    private Integer frameColumns;

    /** 精灵图行数 */
    @NotNull(message = "精灵图行数不能为空", groups = {AddGroup.class, EditGroup.class})
    @Min(value = 1, message = "精灵图行数不能小于1", groups = {AddGroup.class, EditGroup.class})
    @Max(value = 20, message = "精灵图行数不能大于20", groups = {AddGroup.class, EditGroup.class})
    private Integer frameRows;

    /** 切帧间隔（毫秒） */
    @NotNull(message = "切帧间隔不能为空", groups = {AddGroup.class, EditGroup.class})
    @Min(value = 80, message = "切帧间隔不能小于80毫秒", groups = {AddGroup.class, EditGroup.class})
    @Max(value = 5000, message = "切帧间隔不能大于5000毫秒", groups = {AddGroup.class, EditGroup.class})
    private Integer frameInterval;

    /** 排序值 */
    private Integer sortOrder;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remark;
}
