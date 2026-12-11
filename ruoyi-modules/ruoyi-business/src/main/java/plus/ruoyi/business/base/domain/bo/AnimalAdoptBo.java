package plus.ruoyi.business.base.domain.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 新用户首次领养专属动物请求参数。 */
@Data
public class AnimalAdoptBo {
    /** 选中的动物素材 ID（前端以字符串传入，防止雪花 ID 精度丢失）。 */
    @NotNull(message = "请选择要领养的动物")
    private Long animalId;
}
