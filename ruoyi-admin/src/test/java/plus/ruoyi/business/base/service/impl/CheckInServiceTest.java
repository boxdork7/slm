package plus.ruoyi.business.base.service.impl;

import cn.hutool.extra.spring.SpringUtil;
import io.github.linpeilie.Converter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import plus.ruoyi.business.api.app.AnimalAlmanacVo;
import plus.ruoyi.business.api.app.CheckInPatVo;
import plus.ruoyi.business.api.app.CheckInRegionStatVo;
import plus.ruoyi.business.api.app.CheckInStatusVo;
import plus.ruoyi.business.api.app.RanchSummaryVo;
import plus.ruoyi.business.api.app.UserAnimalVo;
import plus.ruoyi.business.api.app.WorkScheduleVo;
import plus.ruoyi.business.base.dao.IAnimalDao;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.dao.ICheckInPatDao;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.dao.IUserWorkScheduleDao;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.UserWorkSchedule;
import plus.ruoyi.business.base.domain.bo.AnimalAdoptBo;
import plus.ruoyi.business.base.domain.bo.CheckInBo;
import plus.ruoyi.business.base.domain.bo.CheckInMoodBo;
import plus.ruoyi.business.base.domain.bo.CheckInPatBo;
import plus.ruoyi.business.base.domain.bo.WorkScheduleBo;
import plus.ruoyi.common.core.domain.model.LoginUser;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.core.utils.MapstructUtils;
import plus.ruoyi.common.satoken.utils.LoginHelper;
import plus.ruoyi.common.tenant.helper.TenantHelper;
import plus.ruoyi.common.test.base.BaseUnitTest;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@Tag("dev")
@DisplayName("每日打卡幂等、固定动物、互动与牧场统计")
class CheckInServiceTest extends BaseUnitTest {
    private final ICheckInDao records = mock(ICheckInDao.class);
    private final ICheckInPatDao pats = mock(ICheckInPatDao.class);
    private final IUserAnimalDao profiles = mock(IUserAnimalDao.class);
    private final IUserWorkScheduleDao schedules = mock(IUserWorkScheduleDao.class);
    private final IAnimalDao animals = mock(IAnimalDao.class);
    private final PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
    private final CheckInServiceImpl service = new CheckInServiceImpl(records, pats, profiles, schedules, animals, transactions);
    private MockedStatic<LoginHelper> login;
    private MockedStatic<TenantHelper> tenant;
    private MockedStatic<MapstructUtils> mapping;
    private MockedStatic<SpringUtil> spring;
    private CheckInBo request;

    @BeforeEach
    void init() {
        LoginUser user = new LoginUser();
        user.setUserId(42L);
        user.setTenantId("tenant-a");
        user.setNickName("测试打工人");
        login = mockStatic(LoginHelper.class);
        login.when(LoginHelper::getLoginUser).thenReturn(user);
        tenant = mockStatic(TenantHelper.class);
        tenant.when(() -> TenantHelper.dynamic(anyString(), any(Supplier.class)))
            .thenAnswer(call -> ((Supplier<?>) call.getArgument(1)).get());
        spring = mockStatic(SpringUtil.class);
        spring.when(() -> SpringUtil.getBean(Converter.class)).thenReturn(mock(Converter.class));
        mapping = mockStatic(MapstructUtils.class);
        mapping.when(() -> MapstructUtils.convert(any(CheckInBo.class), eq(CheckIn.class)))
            .thenAnswer(call -> {
                CheckIn entity = new CheckIn();
                entity.setRegionId(((CheckInBo) call.getArgument(0)).getRegionId());
                return entity;
            });
        when(transactions.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        request = new CheckInBo();
        request.setRegionId("public");
    }

    @AfterEach
    void closeMocks() {
        if (mapping != null) mapping.close();
        if (spring != null) spring.close();
        if (tenant != null) tenant.close();
        if (login != null) login.close();
    }

    private CheckIn existing() {
        CheckIn record = new CheckIn();
        record.setId(9L);
        record.setUserId(42L);
        record.setTenantId("tenant-a");
        record.setCheckInDate(LocalDate.of(2026, 11, 27));
        record.setCheckInTime(Date.from(Instant.parse("2026-11-27T01:00:00Z")));
        record.setRegionId("public");
        record.setUserAnimalId(7L);
        record.setAnimalId(8L);
        record.setAnimalName("卡皮巴拉");
        record.setSceneId(CheckInServiceImpl.computeSceneId("tenant-a", 9L));
        record.setStatus("1");
        record.setIsDeleted("0");
        record.setPublicNickname("测***");
        record.setSpriteImg("/test.png");
        record.setMoodCode("coffee");
        record.setMoodNote("早八续命");
        record.setPatCount(2);
        return record;
    }

    @Test
    @DisplayName("重复打卡及换区域均返回原记录")
    void testRepeatedCheckIn() {
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(existing());
        request.setRegionId("cn-31");
        CheckInStatusVo result = service.addCheckIn(request);
        assertThat(result.checkedIn()).isTrue();
        assertThat(result.newlyCheckedIn()).isFalse();
        assertThat(result.regionId()).isEqualTo("public");
        assertThat(result.animal().animalName()).isEqualTo("卡皮巴拉");
        verify(records, never()).insert(any());
        verifyNoInteractions(profiles, animals);
    }

    @Test
    @DisplayName("素材库变化不改变已绑定动物，并保存真实动物名称与工位状态快照")
    void testFixedAnimal() {
        UserAnimal profile = new UserAnimal();
        profile.setId(7L);
        profile.setAnimalId(8L);
        profile.setStatus("1");
        profile.setIsDeleted("0");
        when(profiles.findByUser("tenant-a", 42L)).thenReturn(profile);
        Animal animal = new Animal();
        animal.setId(8L);
        animal.setAnimalName("卡皮巴拉");
        animal.setStatus("1");
        animal.setSpriteImg("/fixed.png");
        when(animals.getById(8L)).thenReturn(animal);
        request.setMoodCode("moyu");
        request.setMoodNote("  今天\n开心摸鱼  ");

        CheckInStatusVo result = service.addCheckIn(request);
        assertThat(result.newlyCheckedIn()).isTrue();
        assertThat(result.animal().spriteImg()).isEqualTo("/fixed.png");
        assertThat(result.animal().animalName()).isEqualTo("卡皮巴拉");
        assertThat(result.moodCode()).isEqualTo("moyu");
        assertThat(result.moodNote()).isEqualTo("今天 开心摸鱼");
        verify(animals, never()).listEnabledAnimals();
        verify(animals, never()).listEnabledAnimals(anyString());
        verify(records).insert(argThat(record -> record.getAnimalId().equals(8L)
            && "卡皮巴拉".equals(record.getAnimalName())
            && record.getSceneId() != null && record.getSceneId().length() == 24
            && "moyu".equals(record.getMoodCode())
            && "今天 开心摸鱼".equals(record.getMoodNote())
            && record.getCheckInTime().getTime() % 1000 == 0
            && record.getPositionX() >= 14 && record.getPositionX() <= 86
            && record.getPositionY() >= 48 && record.getPositionY() <= 88
            && record.getPublicNickname().equals("测***")));
    }

    @Test
    @DisplayName("唯一键冲突回滚后返回成功记录")
    void testConcurrentWinner() {
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(null, existing());
        when(profiles.findByUser(anyString(), anyLong())).thenThrow(new DuplicateKeyException("test"));
        CheckInStatusVo result = service.addCheckIn(request);
        assertThat(result.newlyCheckedIn()).isFalse();
        verify(transactions).rollback(any());
        verify(records, never()).insert(any());
    }

    @Test
    @DisplayName("停用档案不会重新分配动物")
    void testDisabledProfile() {
        UserAnimal profile = new UserAnimal();
        profile.setStatus("0");
        when(profiles.findByUser("tenant-a", 42L)).thenReturn(profile);
        assertThatThrownBy(() -> service.addCheckIn(request)).isInstanceOf(ServiceException.class);
        verifyNoInteractions(animals);
        verify(records, never()).insert(any());
    }

    @Test
    @DisplayName("非法区域和非法工位状态不访问数据库")
    void testInvalidRegionAndMood() {
        request.setRegionId("31.2304,121.4737");
        assertThatThrownBy(() -> service.addCheckIn(request)).isInstanceOf(ServiceException.class);
        request.setRegionId("public");
        request.setMoodCode("invalid_mood");
        assertThatThrownBy(() -> service.addCheckIn(request)).isInstanceOf(ServiceException.class);
        verifyNoInteractions(records, profiles, animals);
    }

    @Test
    @DisplayName("上海午夜切换日期且稳定散列不依赖查询顺序")
    void testMidnightAndStablePosition() {
        assertThat(CheckInServiceImpl.today(Date.from(Instant.parse("2026-11-26T15:59:59Z"))))
            .isEqualTo(LocalDate.of(2026, 11, 26));
        assertThat(CheckInServiceImpl.today(Date.from(Instant.parse("2026-11-26T16:00:00Z"))))
            .isEqualTo(LocalDate.of(2026, 11, 27));
        assertThat(CheckInServiceImpl.bucket("tenant-a:2026-11-27:public:42:x", 73))
            .isEqualTo(CheckInServiceImpl.bucket("tenant-a:2026-11-27:public:42:x", 73));
        assertThat(CheckInServiceImpl.maskNickname("13812345678")).isEqualTo("1***");
    }

    @Test
    @DisplayName("公开动物使用匿名标识、包含工位状态与摸摸头标记")
    void testPublicResponse() {
        when(records.listRegion(eq("tenant-a"), any(), eq("public"), eq(200))).thenReturn(List.of(existing()));
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(existing());
        when(pats.listPattedCheckInIds(eq("tenant-a"), eq(42L), anyList())).thenReturn(Set.of(9L));
        var result = service.listNearbyAnimals("public");
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).hasSize(24).isNotEqualTo("42");
        assertThat(result.getFirst().isSelf()).isTrue();
        assertThat(result.getFirst().animalName()).isEqualTo("卡皮巴拉");
        assertThat(result.getFirst().moodCode()).isEqualTo("coffee");
        assertThat(result.getFirst().patCount()).isEqualTo(2);
        assertThat(result.getFirst().pattedByMe()).isTrue();
        verify(records).listRegion(eq("tenant-a"), any(), eq("public"), eq(200));
    }

    @Test
    @DisplayName("已打卡用户可随时更新今日工位状态与小纸条")
    void testUpdateTodayMood() {
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(existing());
        CheckInMoodBo moodBo = new CheckInMoodBo();
        moodBo.setMoodCode("milk_tea");
        moodBo.setMoodNote("下午三点饮茶先");
        CheckInStatusVo updated = service.updateTodayMood(moodBo);
        assertThat(updated.moodCode()).isEqualTo("milk_tea");
        assertThat(updated.moodNote()).isEqualTo("下午三点饮茶先");
        verify(records).updateById(argThat(u -> u.getId().equals(9L) && "milk_tea".equals(u.getMoodCode())));
    }

    @Test
    @DisplayName("摸摸头支持防重、自我互动提示与正常计数递增")
    void testPatAnimalFlow() {
        CheckIn other = existing();
        other.setId(99L);
        other.setUserId(88L);
        other.setSceneId("scene-other-123456789012");
        other.setPatCount(3);
        when(records.findBySceneId(eq("tenant-a"), any(), eq("scene-other-123456789012"))).thenReturn(other);
        when(pats.existsPat("tenant-a", 99L, 42L)).thenReturn(false);

        CheckInPatBo patBo = new CheckInPatBo();
        patBo.setSceneId("scene-other-123456789012");
        CheckInPatVo firstPat = service.patAnimal(patBo);
        assertThat(firstPat.newlyPatted()).isTrue();
        assertThat(firstPat.selfPat()).isFalse();
        assertThat(firstPat.patCount()).isEqualTo(4);
        verify(pats).insert(argThat(p -> p.getCheckInId().equals(99L) && p.getFromUserId().equals(42L) && p.getTargetUserId().equals(88L)));
        verify(records).incrementPatCount("tenant-a", 99L);

        // 摸自己不增加计数，返回温柔提示
        CheckIn self = existing();
        when(records.findBySceneId(eq("tenant-a"), any(), eq(self.getSceneId()))).thenReturn(self);
        CheckInPatBo selfPatBo = new CheckInPatBo();
        selfPatBo.setSceneId(self.getSceneId());
        CheckInPatVo selfResult = service.patAnimal(selfPatBo);
        assertThat(selfResult.selfPat()).isTrue();
        assertThat(selfResult.newlyPatted()).isFalse();
    }

    @Test
    @DisplayName("连续打卡、最长连胜、称号与成就勋章计算正确")
    void testStreakAndSummaryBadges() {
        LocalDate today = LocalDate.of(2026, 12, 8);
        CheckIn d1 = recordOn(today, "public", "2026-12-08T00:30:00Z"); // 08:30 上海时间 -> 早八战神
        CheckIn d2 = recordOn(today.minusDays(1), "cn-31", "2026-12-07T14:00:00Z"); // 22:00 上海时间 -> 星夜守护
        CheckIn d3 = recordOn(today.minusDays(2), "cn-11", "2026-12-06T02:00:00Z");
        CheckIn old = recordOn(today.minusDays(10), "public", "2026-11-28T02:00:00Z");
        List<CheckIn> all = List.of(d1, d2, d3, old);

        assertThat(CheckInServiceImpl.calculateCurrentStreak(all, today)).isEqualTo(3);
        assertThat(CheckInServiceImpl.calculateLongestStreak(all)).isEqualTo(3);
        assertThat(CheckInServiceImpl.resolveWorkerTitle(4)).isEqualTo("见习小牧民");
        assertThat(CheckInServiceImpl.resolveWorkerTitle(14)).isEqualTo("草原资深牛马");

        when(records.listUserAllRecords("tenant-a", 42L)).thenReturn(all);
        when(pats.countReceivedByUser("tenant-a", 42L)).thenReturn(6L);
        when(pats.countGivenByUser("tenant-a", 42L)).thenReturn(5L);

        RanchSummaryVo summary = service.getMyRanchSummary();
        assertThat(summary.totalDays()).isEqualTo(4);
        assertThat(summary.longestStreak()).isEqualTo(3);
        assertThat(summary.visitedRegionCount()).isEqualTo(3);
        assertThat(summary.favoriteRegionId()).isEqualTo("public");
        assertThat(summary.badges().stream().filter(b -> b.code().equals("early_bird")).findFirst().orElseThrow().unlocked()).isTrue();
        assertThat(summary.badges().stream().filter(b -> b.code().equals("night_owl")).findFirst().orElseThrow().unlocked()).isTrue();
        assertThat(summary.badges().stream().filter(b -> b.code().equals("wanderer")).findFirst().orElseThrow().unlocked()).isTrue();
        assertThat(summary.badges().stream().filter(b -> b.code().equals("popular_pet")).findFirst().orElseThrow().unlocked()).isTrue();
    }

    @Test
    @DisplayName("区域人气排序与动物图鉴标注本人绑定物种")
    void testRegionStatsAndAlmanac() {
        CheckIn r1 = existing();
        r1.setRegionId("cn-31");
        CheckIn r2 = existing();
        r2.setId(10L);
        r2.setUserId(43L);
        r2.setRegionId("cn-31");
        r2.setAnimalId(8L);
        when(records.listTodayAll(eq("tenant-a"), any())).thenReturn(List.of(r1, r2));
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(r1);

        List<CheckInRegionStatVo> stats = service.listRegionStats();
        assertThat(stats.getFirst().regionId()).isEqualTo("cn-31");
        assertThat(stats.getFirst().todayCount()).isEqualTo(2);
        assertThat(stats.getFirst().checkedInHere()).isTrue();

        Animal capybara = new Animal();
        capybara.setId(8L);
        capybara.setAnimalName("卡皮巴拉");
        capybara.setSpriteImg("/capy.png");
        UserAnimal profile = new UserAnimal();
        profile.setAnimalId(8L);
        profile.setStatus("1");
        profile.setIsDeleted("0");
        when(animals.listEnabledAnimals("tenant-a")).thenReturn(List.of(capybara));
        when(profiles.findByUser("tenant-a", 42L)).thenReturn(profile);

        List<AnimalAlmanacVo> almanac = service.listAnimalAlmanac();
        assertThat(almanac).hasSize(1);
        assertThat(almanac.getFirst().isMine()).isTrue();
        assertThat(almanac.getFirst().todayCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("新用户首次可自选领养启用动物，绑定后拒绝再次更换")
    void testAdoptAnimalOnceAndRejectSecondChange() {
        Animal alpaca = new Animal();
        alpaca.setId(101L);
        alpaca.setTenantId("tenant-a");
        alpaca.setAnimalName("羊驼");
        alpaca.setStatus("1");
        alpaca.setIsDeleted("0");
        alpaca.setSpriteImg("/alpaca.png");
        alpaca.setFrameColumns(3);
        alpaca.setFrameRows(2);
        alpaca.setFrameInterval(280);
        when(animals.getById(101L)).thenReturn(alpaca);
        when(profiles.findByUser("tenant-a", 42L)).thenReturn(null);

        AnimalAdoptBo bo = new AnimalAdoptBo();
        bo.setAnimalId(101L);
        UserAnimalVo adopted = service.adoptAnimal(bo);
        assertThat(adopted.animalName()).isEqualTo("羊驼");
        assertThat(adopted.spriteImg()).isEqualTo("/alpaca.png");
        verify(profiles).insert(argThat(p ->
            "tenant-a".equals(p.getTenantId()) && Long.valueOf(42L).equals(p.getUserId()) && Long.valueOf(101L).equals(p.getAnimalId())));

        UserAnimal bound = new UserAnimal();
        bound.setId(99L);
        bound.setTenantId("tenant-a");
        bound.setUserId(42L);
        bound.setAnimalId(101L);
        bound.setStatus("1");
        bound.setIsDeleted("0");
        when(profiles.findByUser("tenant-a", 42L)).thenReturn(bound);

        assertThatThrownBy(() -> service.adoptAnimal(bo))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("不可自助更换");
    }

    @Test
    @DisplayName("领养停用或跨租户动物被拒绝")
    void testAdoptAnimalRejectsUnavailableOrCrossTenant() {
        when(profiles.findByUser("tenant-a", 42L)).thenReturn(null);

        Animal disabled = new Animal();
        disabled.setId(202L);
        disabled.setTenantId("tenant-a");
        disabled.setStatus("0");
        disabled.setSpriteImg("/disabled.png");
        when(animals.getById(202L)).thenReturn(disabled);

        AnimalAdoptBo disabledBo = new AnimalAdoptBo();
        disabledBo.setAnimalId(202L);
        assertThatThrownBy(() -> service.adoptAnimal(disabledBo))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("暂不可领养");

        Animal otherTenant = new Animal();
        otherTenant.setId(303L);
        otherTenant.setTenantId("tenant-b");
        otherTenant.setStatus("1");
        otherTenant.setSpriteImg("/other.png");
        when(animals.getById(303L)).thenReturn(otherTenant);

        AnimalAdoptBo otherBo = new AnimalAdoptBo();
        otherBo.setAnimalId(303L);
        assertThatThrownBy(() -> service.adoptAnimal(otherBo))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("暂不可领养");
    }

    @Test
    @DisplayName("停用动物档案与停用当日打卡不会被误判为可领养或已打卡")
    void testDisabledProfileAndDisabledCheckIn() {
        UserAnimal disabledProfile = new UserAnimal();
        disabledProfile.setId(77L);
        disabledProfile.setTenantId("tenant-a");
        disabledProfile.setUserId(42L);
        disabledProfile.setAnimalId(8L);
        disabledProfile.setStatus("0");
        disabledProfile.setIsDeleted("0");
        when(profiles.findByUser("tenant-a", 42L)).thenReturn(disabledProfile);

        CheckInStatusVo todayStatus = service.getTodayCheckIn();
        assertThat(todayStatus.checkedIn()).isFalse();
        assertThat(todayStatus.animal()).isNull();
        assertThat(todayStatus.animalBound()).isTrue();

        AnimalAdoptBo adoptBo = new AnimalAdoptBo();
        adoptBo.setAnimalId(8L);
        assertThatThrownBy(() -> service.adoptAnimal(adoptBo))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("已停用");

        CheckIn disabledRecord = existing();
        disabledRecord.setStatus("0");
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(disabledRecord);
        assertThat(service.getTodayCheckIn().checkedIn()).isFalse();
        assertThatThrownBy(() -> service.addCheckIn(request))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("已停用");
    }

    @Test
    @DisplayName("保存上下班时间支持首次创建、更新及同步今日打卡班次，并校验非法时间")
    void testSaveWorkScheduleAndValidation() {
        when(schedules.findByUser("tenant-a", 42L)).thenReturn(null);
        CheckIn todayRecord = existing();
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(todayRecord);

        WorkScheduleBo bo = new WorkScheduleBo();
        bo.setWorkStartTime("09:00");
        bo.setWorkEndTime("18:00");
        bo.setReminderEnabled(true);

        WorkScheduleVo saved = service.saveWorkSchedule(bo);
        assertThat(saved.configured()).isTrue();
        assertThat(saved.workStartTime()).isEqualTo("09:00");
        assertThat(saved.workEndTime()).isEqualTo("18:00");
        assertThat(saved.reminderEnabled()).isTrue();
        verify(schedules).insert(argThat(s ->
            "tenant-a".equals(s.getTenantId())
                && Long.valueOf(42L).equals(s.getUserId())
                && "09:00".equals(s.getWorkStartTime())
                && "18:00".equals(s.getWorkEndTime())
                && "1".equals(s.getReminderEnabled())));
        verify(records).updateById(argThat(u ->
            Long.valueOf(9L).equals(u.getId())
                && "09:00".equals(u.getWorkStartTime())
                && "18:00".equals(u.getWorkEndTime())));

        WorkScheduleBo sameTime = new WorkScheduleBo();
        sameTime.setWorkStartTime("09:00");
        sameTime.setWorkEndTime("09:00");
        assertThatThrownBy(() -> service.saveWorkSchedule(sameTime))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("不能相同");

        WorkScheduleBo invalidFormat = new WorkScheduleBo();
        invalidFormat.setWorkStartTime("25:00");
        invalidFormat.setWorkEndTime("18:00");
        assertThatThrownBy(() -> service.saveWorkSchedule(invalidFormat))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("格式不正确");
    }

    @Test
    @DisplayName("下班打卡记录下班时间且幂等，未上工时拒绝打下班卡")
    void testCheckOutFlowAndIdempotency() {
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(null);
        assertThatThrownBy(() -> service.checkOut())
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("请先完成今日上工打卡");

        UserWorkSchedule schedule = new UserWorkSchedule();
        schedule.setId(55L);
        schedule.setTenantId("tenant-a");
        schedule.setUserId(42L);
        schedule.setWorkStartTime("09:30");
        schedule.setWorkEndTime("18:30");
        schedule.setReminderEnabled("1");
        when(schedules.findByUser("tenant-a", 42L)).thenReturn(schedule);

        CheckIn todayRecord = existing();
        todayRecord.setWorkStartTime("09:30");
        todayRecord.setWorkEndTime("18:30");
        todayRecord.setCheckOutTime(null);
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(todayRecord);

        CheckInStatusVo checkedOut = service.checkOut();
        assertThat(checkedOut.checkedOut()).isTrue();
        assertThat(checkedOut.checkOutTime()).isNotNull();
        assertThat(checkedOut.workScheduleConfigured()).isTrue();
        assertThat(checkedOut.workStartTime()).isEqualTo("09:30");
        assertThat(checkedOut.workEndTime()).isEqualTo("18:30");
        verify(records).updateById(argThat(u -> Long.valueOf(9L).equals(u.getId()) && u.getCheckOutTime() != null));

        Date firstOutTime = checkedOut.checkOutTime();
        CheckInStatusVo repeated = service.checkOut();
        assertThat(repeated.checkedOut()).isTrue();
        assertThat(repeated.checkOutTime()).isEqualTo(firstOutTime);
    }

    private CheckIn recordOn(LocalDate date, String regionId, String instant) {
        CheckIn c = new CheckIn();
        c.setCheckInDate(date);
        c.setRegionId(regionId);
        c.setCheckInTime(Date.from(Instant.parse(instant)));
        return c;
    }
}
