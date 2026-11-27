package plus.ruoyi.business.base.service;

/** 开发环境打卡测试能力；正式环境不注册实现。 */
public interface ICheckInDevelopmentService {
    /** 当前登录账号是否在开发测试白名单内。 */
    boolean canResetToday();

    /** 重置当前账号的当天记录，保留固定动物档案；未授权账号拒绝执行。 */
    void resetToday();
}
