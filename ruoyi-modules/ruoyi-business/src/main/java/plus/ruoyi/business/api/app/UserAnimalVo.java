package plus.ruoyi.business.api.app;

import plus.ruoyi.common.serialmap.annotation.SerialMap;
import plus.ruoyi.common.serialmap.constant.SerialMapConstant;

/** 仅供本人查看的动物档案。 */
public record UserAnimalVo(
    Long id,
    String animalName,
    @SerialMap(converter = SerialMapConstant.PRESIGNED_URL) String spriteImg,
    Integer frameColumns,
    Integer frameRows,
    Integer frameInterval
) {
}
