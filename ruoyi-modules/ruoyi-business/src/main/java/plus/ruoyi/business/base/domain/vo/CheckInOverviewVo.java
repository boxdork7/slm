package plus.ruoyi.business.base.domain.vo;

import java.util.List;

/** 后台草原打卡概览看板数据。 */
public record CheckInOverviewVo(
    int todayCheckIns,
    long totalCheckIns,
    long activeProfiles,
    long todayPats,
    List<RegionCountItem> topRegions,
    List<MoodCountItem> moodStats,
    List<DailyTrendItem> dailyTrend
) {
    /** 区域打卡人数统计项。 */
    public record RegionCountItem(String regionId, String regionName, int count) {
    }

    /** 工位状态分布统计项。 */
    public record MoodCountItem(String moodCode, String moodLabel, int count) {
    }

    /** 近7日打卡趋势统计项。 */
    public record DailyTrendItem(String date, int count) {
    }
}
