package plus.ruoyi.business.base.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.lock.annotation.Lock4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import plus.ruoyi.business.base.domain.bo.BindBo;
import plus.ruoyi.business.base.domain.vo.BindVo;
import plus.ruoyi.business.base.domain.vo.PlatformUserInfoVo;
import plus.ruoyi.business.base.service.IBindService;
import plus.ruoyi.business.base.service.IMiniappAccountService;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.core.utils.MapstructUtils;
import plus.ruoyi.common.core.utils.StringUtils;
import plus.ruoyi.system.auth.service.SysRegisterService;
import plus.ruoyi.system.core.domain.vo.SysUserVo;
import plus.ruoyi.system.core.service.ISysUserService;

/** 同一平台身份的首次注册和绑定必须在同一锁及事务内完成。 */
@Service
@RequiredArgsConstructor
public class MiniappAccountServiceImpl implements IMiniappAccountService {

    private final IBindService bindService;
    private final ISysUserService userService;
    private final SysRegisterService registerService;

    @Override
    @Lock4j(keys = {"T(plus.ruoyi.common.tenant.helper.TenantHelper).getTenantId()", "#identity.platform", "#identity.appid", "#identity.openid"}, expire = 60000, acquireTimeout = 10000)
    @Transactional(rollbackFor = Exception.class)
    public SysUserVo resolveUser(PlatformUserInfoVo identity) {
        if (StringUtils.isBlank(identity.getOpenid())) {
            throw ServiceException.of("微信未返回有效身份，请重新登录");
        }
        BindVo bind = bindService.getOrCreateBind(identity);
        SysUserVo user;
        if (bind.getUserId() == null) {
            user = registerService.registerAppUser("wx_" + IdUtil.getSnowflakeNextIdStr(), null, null, "打工人", null);
            bindService.updateBindUserId(MapstructUtils.convert(bind, BindBo.class), user.getUserId());
        } else {
            user = userService.getUserById(bind.getUserId());
            // 绑定用户被删除或停用时拒绝登录，不能创建新账号绕过封禁。
            if (user == null || !"1".equals(user.getStatus())) {
                throw ServiceException.of("用户已停用或不存在");
            }
        }
        return user;
    }
}
