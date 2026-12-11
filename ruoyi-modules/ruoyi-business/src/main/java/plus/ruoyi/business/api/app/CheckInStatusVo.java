package plus.ruoyi.business.api.app;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.util.Date;

/** 当日状态与提交结果；重复提交返回同一记录，newlyCheckedIn 为否。 */
public record CheckInStatusVo(
    boolean checkedIn,
    LocalDate checkInDate,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai") Date checkInTime,
    String regionId,
    UserAnimalVo animal,
    boolean newlyCheckedIn,
    String moodCode,
    String moodNote,
    int patCount,
    int streakDays,
    int totalDays,
    boolean animalBound,
    boolean workScheduleConfigured,
    String workStartTime,
    String workEndTime,
    boolean reminderEnabled,
    boolean checkedOut,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai") Date checkOutTime
) {
}
