package plus.ruoyi.business.base.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import cn.hutool.extra.spring.SpringUtil;
import io.github.linpeilie.Converter;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import plus.ruoyi.business.api.app.CheckInStatusVo;
import plus.ruoyi.business.base.dao.IAnimalDao;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.bo.CheckInBo;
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
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@Tag("dev")
@DisplayName("每日打卡幂等、固定动物与隐私")
class CheckInServiceTest extends BaseUnitTest {
    private final ICheckInDao records = mock(ICheckInDao.class);
    private final IUserAnimalDao profiles = mock(IUserAnimalDao.class);
    private final IAnimalDao animals = mock(IAnimalDao.class);
    private final PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
    private final CheckInServiceImpl service = new CheckInServiceImpl(records, profiles, animals, transactions);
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
        record.setStatus("1");
        record.setIsDeleted("0");
        record.setPublicNickname("测***");
        record.setSpriteImg("/test.png");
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
        verify(records, never()).insert(any());
        verifyNoInteractions(profiles, animals);
    }

    @Test
    @DisplayName("素材库变化不改变已绑定动物")
    void testFixedAnimal() {
        UserAnimal profile = new UserAnimal();
        profile.setId(7L);
        profile.setAnimalId(8L);
        profile.setStatus("1");
        profile.setIsDeleted("0");
        when(profiles.findByUser("tenant-a", 42L)).thenReturn(profile);
        Animal animal = new Animal();
        animal.setId(8L);
        animal.setStatus("1");
        animal.setSpriteImg("/fixed.png");
        when(animals.getById(8L)).thenReturn(animal);
        CheckInStatusVo result = service.addCheckIn(request);
        assertThat(result.newlyCheckedIn()).isTrue();
        assertThat(result.animal().spriteImg()).isEqualTo("/fixed.png");
        verify(animals, never()).listEnabledAnimals();
        verify(records).insert(argThat(record -> record.getAnimalId().equals(8L)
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
    @DisplayName("非法区域不访问数据库")
    void testInvalidRegion() {
        request.setRegionId("31.2304,121.4737");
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
    @DisplayName("公开动物使用匿名标识并在当前租户中查询")
    void testPublicResponse() {
        when(records.listRegion(eq("tenant-a"), any(), eq("public"), eq(200))).thenReturn(List.of(existing()));
        when(records.findToday(eq("tenant-a"), eq(42L), any())).thenReturn(existing());
        var result = service.listNearbyAnimals("public");
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).hasSize(24).isNotEqualTo("42");
        assertThat(result.getFirst().isSelf()).isTrue();
        verify(records).listRegion(eq("tenant-a"), any(), eq("public"), eq(200));
    }
}
