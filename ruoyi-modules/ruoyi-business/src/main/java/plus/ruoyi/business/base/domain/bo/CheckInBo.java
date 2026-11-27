package plus.ruoyi.business.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import plus.ruoyi.business.base.domain.CheckIn;

/** 打卡只接收区域选择；日期、用户和动物全部由服务端确定。 */
@Data
@AutoMappers(@AutoMapper(target = CheckIn.class, reverseConvertGenerate = false))
public class CheckInBo {
    @NotBlank(message = "请选择草原区域")
    @Size(max = 16, message = "区域标识过长")
    private String regionId;
}
