package plus.ruoyi.business.api.app;

import plus.ruoyi.common.serialmap.annotation.SerialMap;
import plus.ruoyi.common.serialmap.constant.SerialMapConstant;

/** 草原动物图鉴条目。 */
public record AnimalAlmanacVo(
    Long id,
    String animalName,
    @SerialMap(converter = SerialMapConstant.PRESIGNED_URL) String spriteImg,
    Integer frameColumns,
    Integer frameRows,
    Integer frameInterval,
    String remark,
    boolean isMine,
    int todayCount
) {
}
