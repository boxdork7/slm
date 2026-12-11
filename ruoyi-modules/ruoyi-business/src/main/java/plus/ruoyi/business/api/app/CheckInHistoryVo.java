package plus.ruoyi.business.api.app;

import com.fasterxml.jackson.annotation.JsonFormat;
import plus.ruoyi.common.serialmap.annotation.SerialMap;
import plus.ruoyi.common.serialmap.constant.SerialMapConstant;

import java.time.LocalDate;
import java.util.Date;

/** 个人月度打卡日历记录。 */
public record CheckInHistoryVo(
    LocalDate checkInDate,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai") Date checkInTime,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai") Date checkOutTime,
    String workStartTime,
    String workEndTime,
    String regionId,
    String regionName,
    String animalName,
    @SerialMap(converter = SerialMapConstant.PRESIGNED_URL) String spriteImg,
    Integer frameColumns,
    Integer frameRows,
    Integer frameInterval,
    String moodCode,
    String moodNote,
    int patCount
) {
}
