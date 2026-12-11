package plus.ruoyi.business.api.app;

/** 草原「摸摸头」互动响应。 */
public record CheckInPatVo(
    String sceneId,
    int patCount,
    boolean newlyPatted,
    boolean selfPat,
    String message
) {
}
