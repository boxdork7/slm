package plus.ruoyi.business.base.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 修改今日工位状态与小纸条参数。 */
@Data
public class CheckInMoodBo {
    @NotBlank(message = "请选择工位状态")
    @Size(max = 32, message = "工位状态标识过长")
    private String moodCode;

    /** 今日工位小纸条（可选，最多 30 字）。 */
    @Size(max = 30, message = "工位小纸条最多30个字")
    private String moodNote;
}
