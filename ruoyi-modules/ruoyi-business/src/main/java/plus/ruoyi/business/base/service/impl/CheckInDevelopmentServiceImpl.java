package plus.ruoyi.business.base.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import plus.ruoyi.business.base.dao.ICheckInDao;
import plus.ruoyi.business.base.service.ICheckInDevelopmentService;
import plus.ruoyi.common.core.domain.model.LoginUser;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.core.utils.DateUtils;
import plus.ruoyi.common.satoken.utils.LoginHelper;
import plus.ruoyi.common.tenant.helper.TenantHelper;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** 仅开发环境且显式开启时提供重置，测试账号采用租户和用户组合白名单。 */
@Service
@Profile("dev & !prod")
@ConditionalOnProperty(prefix = "grassland.development", name = "reset-enabled", havingValue = "true")
public class CheckInDevelopmentServiceImpl implements ICheckInDevelopmentService {
    private final ICheckInDao checkInDao;
    private final Set<String> allowedUsers;

    public CheckInDevelopmentServiceImpl(ICheckInDao checkInDao,
        @Value("${grassland.development.allowed-users:}") String allowedUsers) {
        this.checkInDao = checkInDao;
        this.allowedUsers = Arrays.stream(allowedUsers.split(",")).map(String::trim)
            .filter(value -> !value.isEmpty()).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public boolean canResetToday() {
        if (allowedUsers.isEmpty()) {
            return false;
        }
        LoginUser user = LoginHelper.getLoginUser();
        return user != null && user.getUserId() != null && user.getTenantId() != null
            && allowedUsers.contains(user.getTenantId() + ":" + user.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetToday() {
        if (!canResetToday()) {
            throw ServiceException.of("当前账号未开启开发打卡测试");
        }
        LoginUser user = LoginHelper.getLoginUser();
        // 物理移除测试记录才能释放每日唯一键，不能软删除，也不能影响其他日期和用户。
        TenantHelper.dynamic(user.getTenantId(), () -> checkInDao.deleteTodayForDevelopment(
            user.getTenantId(), user.getUserId(), CheckInServiceImpl.today(DateUtils.getNowDate())));
    }
}
