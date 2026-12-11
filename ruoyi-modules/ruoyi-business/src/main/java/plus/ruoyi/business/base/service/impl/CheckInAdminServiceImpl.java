package plus.ruoyi.business.base.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.dao.ICheckInPatDao;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.domain.CheckInMood;
import plus.ruoyi.business.base.domain.bo.CheckInAdminQueryBo;
import plus.ruoyi.business.base.domain.vo.CheckInAdminVo;
import plus.ruoyi.business.base.domain.vo.CheckInOverviewVo;
import plus.ruoyi.business.base.service.ICheckInAdminService;
import plus.ruoyi.business.base.service.ICheckInService;
import plus.ruoyi.common.core.domain.dto.UserDTO;
import plus.ruoyi.common.core.service.UserService;
import plus.ruoyi.common.core.utils.DateUtils;
import plus.ruoyi.common.core.utils.StringUtils;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;
import plus.ruoyi.common.satoken.utils.LoginHelper;
import plus.ruoyi.common.tenant.helper.TenantHelper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 后台草原打卡记录与统计服务实现。 */
@Service
@RequiredArgsConstructor
public class CheckInAdminServiceImpl implements ICheckInAdminService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ICheckInDao checkInDao;
    private final ICheckInPatDao checkInPatDao;
    private final IUserAnimalDao userAnimalDao;
    private final ICheckInService checkInService;
    private final UserService userService;

    @Override
    public PageResult<CheckInAdminVo> page(CheckInAdminQueryBo bo, PageQuery pageQuery) {
        String tenantId = StringUtils.blankToDefault(TenantHelper.getTenantId(), LoginHelper.getTenantId());
        PageResult<CheckInAdminVo> result = checkInDao.page(checkInDao.buildAdminQueryWrapper(bo, tenantId), pageQuery)
            .convert(CheckInAdminVo.class);
        List<CheckInAdminVo> records = safeList(result.getRecords());
        Map<Long, String> nickNameMap = resolveNickNameMap(records);
        for (CheckInAdminVo item : records) {
            item.setRegionName(checkInService.resolveRegionName(item.getRegionId()));
            item.setMoodLabel(CheckInMood.labelOf(item.getMoodCode()));
            if (StringUtils.isBlank(item.getUserNickname())) {
                String resolved = nickNameMap.get(item.getUserId());
                item.setUserNickname(StringUtils.isNotBlank(resolved) ? resolved : item.getPublicNickname());
            }
            if (item.getCheckInTime() != null) {
                item.setCheckInTimeText(DATE_TIME_FORMATTER.format(item.getCheckInTime().toInstant().atZone(BUSINESS_ZONE)));
            }
            if (StringUtils.isBlank(item.getAnimalName())) {
                item.setAnimalName("草原小伙伴");
            }
            if (item.getPatCount() == null) {
                item.setPatCount(0);
            }
        }
        return result;
    }

    private Map<Long, String> resolveNickNameMap(List<CheckInAdminVo> records) {
        if (records.isEmpty()) {
            return Map.of();
        }
        List<Long> userIds = records.stream()
            .map(CheckInAdminVo::getUserId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (userIds.isEmpty()) {
            return Map.of();
        }
        List<UserDTO> users = safeList(userService.listUsersByIds(userIds));
        Map<Long, String> map = new HashMap<>();
        for (UserDTO user : users) {
            if (user != null && user.getUserId() != null) {
                String name = StringUtils.isNotBlank(user.getNickName()) ? user.getNickName() : user.getUserName();
                if (StringUtils.isNotBlank(name)) {
                    map.put(user.getUserId(), name);
                }
            }
        }
        return map;
    }

    @Override
    public CheckInOverviewVo getOverview() {
        String tenantId = StringUtils.blankToDefault(TenantHelper.getTenantId(), LoginHelper.getTenantId());
        LocalDate today = DateUtils.getNowDate().toInstant().atZone(BUSINESS_ZONE).toLocalDate();
        LocalDate start = today.minusDays(6);

        List<CheckIn> todayRecords = safeList(checkInDao.listTodayAll(tenantId, today));
        long totalCheckIns = checkInDao.countTotal(tenantId);
        long activeProfiles = userAnimalDao.countActiveProfiles(tenantId);
        long todayPats = checkInPatDao.countByDate(tenantId, today);

        Map<String, Integer> regionCounts = new HashMap<>();
        Map<String, Integer> moodCounts = new HashMap<>();
        for (CheckIn record : todayRecords) {
            regionCounts.merge(StringUtils.blankToDefault(record.getRegionId(), "public"), 1, Integer::sum);
            moodCounts.merge(StringUtils.blankToDefault(record.getMoodCode(), CheckInMood.WORK.getCode()), 1, Integer::sum);
        }

        List<CheckInOverviewVo.RegionCountItem> topRegions = regionCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(6)
            .map(entry -> new CheckInOverviewVo.RegionCountItem(
                entry.getKey(),
                checkInService.resolveRegionName(entry.getKey()),
                entry.getValue()
            ))
            .toList();

        List<CheckInOverviewVo.MoodCountItem> moodStats = moodCounts.entrySet().stream()
            .sorted(Comparator.comparingInt(Map.Entry<String, Integer>::getValue).reversed())
            .map(entry -> new CheckInOverviewVo.MoodCountItem(
                entry.getKey(),
                CheckInMood.labelOf(entry.getKey()),
                entry.getValue()
            ))
            .toList();

        List<CheckIn> recentRecords = safeList(checkInDao.listRecentDays(tenantId, start, today));
        Map<LocalDate, Integer> dayCounts = new HashMap<>();
        for (CheckIn record : recentRecords) {
            if (record.getCheckInDate() != null) {
                dayCounts.merge(record.getCheckInDate(), 1, Integer::sum);
            }
        }
        List<CheckInOverviewVo.DailyTrendItem> dailyTrend = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            dailyTrend.add(new CheckInOverviewVo.DailyTrendItem(SHORT_DATE.format(day), dayCounts.getOrDefault(day, 0)));
        }

        return new CheckInOverviewVo(
            todayRecords.size(),
            totalCheckIns,
            activeProfiles,
            todayPats,
            topRegions,
            moodStats,
            dailyTrend
        );
    }

    private <T> List<T> safeList(List<T> input) {
        return Objects.requireNonNullElse(input, List.of());
    }
}
