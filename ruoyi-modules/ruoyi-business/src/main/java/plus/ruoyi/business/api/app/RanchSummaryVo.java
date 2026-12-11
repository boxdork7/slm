package plus.ruoyi.business.api.app;

import java.util.List;

/** 个人牛马牧场总览数据，供「牧场志」和「牛马档案」展示。 */
public record RanchSummaryVo(
    UserAnimalVo animal,
    int totalDays,
    int currentStreak,
    int longestStreak,
    long totalPatsReceived,
    long totalPatsGiven,
    int visitedRegionCount,
    String favoriteRegionId,
    String favoriteRegionName,
    String workerTitle,
    List<RanchBadgeVo> badges
) {
}
