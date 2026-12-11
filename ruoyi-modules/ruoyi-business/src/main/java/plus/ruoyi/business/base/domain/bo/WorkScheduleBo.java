package plus.ruoyi.business.base.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/** 用户上下班时间配置请求体。 */
@Data
public class WorkScheduleBo {
    /** 上班时间（HH:mm，24小时制）。 */
    @NotBlank(message = "请选择上班时间")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "上班时间格式不正确，请使用 HH:mm")
    private String workStartTime;

    /** 下班时间（HH:mm，24小时制）。 */
    @NotBlank(message = "请选择下班时间")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "下班时间格式不正确，请使用 HH:mm")
    private String workEndTime;

    /** 是否开启到点温柔提醒（默认开启）。 */
    private Boolean reminderEnabled;
}
