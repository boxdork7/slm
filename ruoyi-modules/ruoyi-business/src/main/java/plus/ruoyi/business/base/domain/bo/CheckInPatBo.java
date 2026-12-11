package plus.ruoyi.business.base.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 草原「摸摸头」互动参数；仅接收匿名场景标识，不接受用户ID。 */
@Data
public class CheckInPatBo {
    @NotBlank(message = "请选择要互动的动物")
    @Size(max = 32, message = "动物场景标识过长")
    private String sceneId;

    /** 可选区域标识，用于兼容历史未落库 scene_id 的当日记录定位。 */
    @Size(max = 16, message = "区域标识过长")
    private String regionId;
}
