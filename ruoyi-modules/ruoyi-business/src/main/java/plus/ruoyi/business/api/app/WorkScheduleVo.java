package plus.ruoyi.business.api.app;

/** 用户上下班时间配置视图。 */
public record WorkScheduleVo(
    boolean configured,
    String workStartTime,
    String workEndTime,
    boolean reminderEnabled
) {
}
