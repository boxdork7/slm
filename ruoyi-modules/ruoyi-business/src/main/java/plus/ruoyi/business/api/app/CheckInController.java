package plus.ruoyi.business.api.app;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import plus.ruoyi.business.base.domain.bo.CheckInBo;
import plus.ruoyi.business.base.service.ICheckInService;
import plus.ruoyi.business.base.service.ICheckInDevelopmentService;
import plus.ruoyi.common.core.domain.R;

import java.util.List;

/** 草原打卡接口，所有读写都要求真实登录态。 */
@SaCheckLogin
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/app/checkIn")
public class CheckInController {
    private final ICheckInService checkInService;
    private final ObjectProvider<ICheckInDevelopmentService> developmentService;

    /** 查询当前账号是否具有开发重置能力；正式环境固定返回否。 */
    @GetMapping("/getDevelopmentResetAvailable")
    public R<Boolean> getDevelopmentResetAvailable() {
        ICheckInDevelopmentService service = developmentService.getIfAvailable();
        return R.ok(service != null && service.canResetToday());
    }

    /** 查询本人今日状态，不存在记录时返回未打卡。 */
    @GetMapping("/getTodayCheckIn")
    public R<CheckInStatusVo> getTodayCheckIn() {
        return R.ok(checkInService.getTodayCheckIn());
    }

    /** 提交区域选择；重复请求返回已存在的当日结果。 */
    @PostMapping("/addCheckIn")
    public R<CheckInStatusVo> addCheckIn(@Validated @RequestBody CheckInBo bo) {
        return R.ok(checkInService.addCheckIn(bo));
    }

    /** 查询选定区域的公开动物列表，不包含用户身份或地理坐标。 */
    @GetMapping("/listNearbyAnimals")
    public R<List<NearbyAnimalVo>> listNearbyAnimals(@RequestParam(defaultValue = "public") String regionId) {
        return R.ok(checkInService.listNearbyAnimals(regionId));
    }

    /** 获取区域选项；选项仅表示用户主动选择的草原。 */
    @GetMapping("/listCheckInRegions")
    public R<List<CheckInRegionVo>> listCheckInRegions() {
        return R.ok(checkInService.listCheckInRegions());
    }
}
