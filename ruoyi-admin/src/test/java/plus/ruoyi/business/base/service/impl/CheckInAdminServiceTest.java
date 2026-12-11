package plus.ruoyi.business.base.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.dao.ICheckInPatDao;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.domain.vo.CheckInOverviewVo;
import plus.ruoyi.business.base.service.ICheckInService;
import plus.ruoyi.common.core.service.UserService;
import plus.ruoyi.common.satoken.utils.LoginHelper;
import plus.ruoyi.common.tenant.helper.TenantHelper;
import plus.ruoyi.common.test.base.BaseUnitTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@Tag("dev")
@DisplayName("后台草原打卡统计看板聚合")
class CheckInAdminServiceTest extends BaseUnitTest {
    private final ICheckInDao checkInDao = mock(ICheckInDao.class);
    private final ICheckInPatDao checkInPatDao = mock(ICheckInPatDao.class);
    private final IUserAnimalDao userAnimalDao = mock(IUserAnimalDao.class);
    private final ICheckInService checkInService = mock(ICheckInService.class);
    private final UserService userService = mock(UserService.class);
    private final CheckInAdminServiceImpl service = new CheckInAdminServiceImpl(checkInDao, checkInPatDao, userAnimalDao, checkInService, userService);
    private MockedStatic<TenantHelper> tenant;
    private MockedStatic<LoginHelper> login;

    @BeforeEach
    void init() {
        tenant = mockStatic(TenantHelper.class);
        tenant.when(TenantHelper::getTenantId).thenReturn("000000");
        login = mockStatic(LoginHelper.class);
        login.when(LoginHelper::getTenantId).thenReturn("000000");
        when(checkInService.resolveRegionName("public")).thenReturn("公共草原");
        when(checkInService.resolveRegionName("cn-31")).thenReturn("上海");
    }

    @AfterEach
    void closeMocks() {
        if (login != null) login.close();
        if (tenant != null) tenant.close();
    }

    @Test
    @DisplayName("正确汇总今日打卡、区域排行、状态分布与7日趋势")
    void testGetOverview() {
        CheckIn c1 = new CheckIn();
        c1.setCheckInDate(LocalDate.now());
        c1.setRegionId("public");
        c1.setMoodCode("coffee");
        CheckIn c2 = new CheckIn();
        c2.setCheckInDate(LocalDate.now());
        c2.setRegionId("cn-31");
        c2.setMoodCode("moyu");
        CheckIn c3 = new CheckIn();
        c3.setCheckInDate(LocalDate.now());
        c3.setRegionId("public");
        c3.setMoodCode("coffee");

        when(checkInDao.listTodayAll(eq("000000"), any())).thenReturn(List.of(c1, c2, c3));
        when(checkInDao.countTotal("000000")).thenReturn(128L);
        when(userAnimalDao.countActiveProfiles("000000")).thenReturn(45L);
        when(checkInPatDao.countByDate(eq("000000"), any())).thenReturn(19L);
        when(checkInDao.listRecentDays(eq("000000"), any(), any())).thenReturn(List.of(c1, c2, c3));

        CheckInOverviewVo overview = service.getOverview();
        assertThat(overview.todayCheckIns()).isEqualTo(3);
        assertThat(overview.totalCheckIns()).isEqualTo(128L);
        assertThat(overview.activeProfiles()).isEqualTo(45L);
        assertThat(overview.todayPats()).isEqualTo(19L);
        assertThat(overview.topRegions().getFirst().regionName()).isEqualTo("公共草原");
        assertThat(overview.topRegions().getFirst().count()).isEqualTo(2);
        assertThat(overview.moodStats().getFirst().moodLabel()).isEqualTo("咖啡续命");
        assertThat(overview.dailyTrend()).hasSize(7);
    }
}
