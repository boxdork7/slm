package plus.ruoyi.business.api.app;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import plus.ruoyi.business.base.service.ICheckInDevelopmentService;
import plus.ruoyi.common.core.domain.R;

/** 测试重置路由不会在正式环境注册，且仍要求登录及测试账号授权。 */
@SaCheckLogin
@RestController
@RequiredArgsConstructor
@Profile("dev & !prod")
@ConditionalOnProperty(prefix = "grassland.development", name = "reset-enabled", havingValue = "true")
@RequestMapping("/app/checkIn/development")
public class CheckInDevelopmentController {
    private final ICheckInDevelopmentService developmentService;

    /**
     * 清除本人今日测试记录，随后可重新打卡。
     * @return 成功结果；不接收用户或日期参数，未授权时返回业务异常
     */
    @PostMapping("/resetTodayCheckIn")
    public R<Void> resetTodayCheckIn() {
        developmentService.resetToday();
        return R.ok();
    }
}
