package plus.ruoyi.business.base.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import plus.ruoyi.business.api.app.CheckInDevelopmentController;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.common.core.domain.model.LoginUser;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.core.utils.DateUtils;
import plus.ruoyi.common.satoken.utils.LoginHelper;
import plus.ruoyi.common.tenant.helper.TenantHelper;
import plus.ruoyi.common.test.base.BaseUnitTest;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@Tag("dev")
@DisplayName("开发打卡重置隔离")
class CheckInDevelopmentServiceTest extends BaseUnitTest {
    private final ICheckInDao records = mock(ICheckInDao.class);
    private final CheckInDevelopmentServiceImpl service = new CheckInDevelopmentServiceImpl(records, "000000:42");

    @Test
    @DisplayName("未登录和非白名单账号均不能重置")
    void denyUnauthorizedUsers() {
        try (MockedStatic<LoginHelper> login = mockStatic(LoginHelper.class)) {
            assertThat(service.canResetToday()).isFalse();
            assertThatThrownBy(service::resetToday).isInstanceOf(ServiceException.class);
            LoginUser user = new LoginUser();
            user.setUserId(42L);
            user.setTenantId("999999");
            login.when(LoginHelper::getLoginUser).thenReturn(user);
            assertThat(service.canResetToday()).isFalse();
            assertThatThrownBy(service::resetToday).isInstanceOf(ServiceException.class);
            verifyNoInteractions(records);
        }
    }

    @Test
    @DisplayName("白名单只能重置当前租户本人上海日期的记录")
    void resetOnlyOwnToday() {
        try (MockedStatic<LoginHelper> login = mockStatic(LoginHelper.class);
             MockedStatic<TenantHelper> tenant = mockStatic(TenantHelper.class);
             MockedStatic<DateUtils> dates = mockStatic(DateUtils.class)) {
            LoginUser user = new LoginUser();
            user.setUserId(42L);
            user.setTenantId("000000");
            login.when(LoginHelper::getLoginUser).thenReturn(user);
            dates.when(DateUtils::getNowDate).thenReturn(Date.from(Instant.parse("2026-11-26T16:05:00Z")));
            tenant.when(() -> TenantHelper.dynamic(anyString(), any(Supplier.class)))
                .thenAnswer(call -> ((Supplier<?>) call.getArgument(1)).get());
            assertThat(service.canResetToday()).isTrue();
            service.resetToday();
            verify(records).deleteTodayForDevelopment("000000", 42L, LocalDate.of(2026, 11, 27));
            verifyNoMoreInteractions(records);
        }
    }

    @Test
    @DisplayName("正式环境及默认关闭状态不注册重置路由")
    void productionAndDisabledHaveNoResetRoute() {
        ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(ICheckInDao.class, () -> records)
            .withUserConfiguration(CheckInDevelopmentServiceImpl.class, CheckInDevelopmentController.class);
        runner.withPropertyValues("spring.profiles.active=prod", "grassland.development.reset-enabled=true")
            .run(context -> assertThat(context).doesNotHaveBean(CheckInDevelopmentController.class));
        runner.withPropertyValues("spring.profiles.active=dev,prod", "grassland.development.reset-enabled=true")
            .run(context -> assertThat(context).doesNotHaveBean(CheckInDevelopmentController.class));
        runner.withPropertyValues("spring.profiles.active=dev")
            .run(context -> assertThat(context).doesNotHaveBean(CheckInDevelopmentController.class));
        runner.withPropertyValues("spring.profiles.active=dev", "grassland.development.reset-enabled=true")
            .run(context -> {
                assertThat(context).hasSingleBean(CheckInDevelopmentController.class);
                assertThat(context.getBean(CheckInDevelopmentServiceImpl.class).canResetToday()).isFalse();
            });
    }
}
