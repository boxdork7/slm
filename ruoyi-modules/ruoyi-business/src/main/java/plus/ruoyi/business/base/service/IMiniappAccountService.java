package plus.ruoyi.business.base.service;

import plus.ruoyi.business.base.domain.vo.PlatformUserInfoVo;
import plus.ruoyi.system.core.domain.vo.SysUserVo;

/** 小程序身份与本地账号关联服务。 */
public interface IMiniappAccountService {

    /**
     * 原子创建或读取平台账号。
     *
     * @param identity 已通过平台验证的身份
     * @return 对应的本地用户；停用账号抛出业务异常
     */
    SysUserVo resolveUser(PlatformUserInfoVo identity);
}
