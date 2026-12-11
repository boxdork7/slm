package plus.ruoyi.business.api.app;

/** 草原区域当日人气统计。 */
public record CheckInRegionStatVo(
    String regionId,
    String regionName,
    int todayCount,
    boolean checkedInHere
) {
}
