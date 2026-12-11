package plus.ruoyi.business.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import plus.ruoyi.business.base.domain.CheckIn;

/** 打卡只接收区域选择与可选工位状态；日期、用户和动物全部由服务端确定。 */
@Data
@AutoMappers(@AutoMapper(target = CheckIn.class, reverseConvertGenerate = false))
public class CheckInBo {
    @NotBlank(message = "请选择草原区域")
    @Size(max = 16, message = "区域标识过长")
    private String regionId;

    /** 今日工位状态码（可选，默认认真搬砖）。 */
    @Size(max = 32, message = "工位状态标识过长")
    private String moodCode;

    /** 今日工位小纸条（可选，最多 30 字）。 */
    @Size(max = 30, message = "工位小纸条最多30个字")
    private String moodNote;

    /** 新用户首次打卡时可选的领养动物素材 ID；已绑定动物档案的用户将忽略此字段。 */
    private Long animalId;

    /** 可选携带的上班时间（HH:mm），未单独保存过班次时自动持久化并快照。 */
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "上班时间格式不正确，请使用 HH:mm")
    private String workStartTime;

    /** 可选携带的下班时间（HH:mm），未单独保存过班次时自动持久化并快照。 */
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "下班时间格式不正确，请使用 HH:mm")
    private String workEndTime;
}
