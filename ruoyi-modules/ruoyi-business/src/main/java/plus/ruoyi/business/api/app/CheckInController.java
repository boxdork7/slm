package plus.ruoyi.business.api.app;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import plus.ruoyi.business.base.domain.bo.AnimalAdoptBo;
import plus.ruoyi.business.base.domain.bo.CheckInBo;
import plus.ruoyi.business.base.domain.bo.CheckInMoodBo;
import plus.ruoyi.business.base.domain.bo.CheckInPatBo;
import plus.ruoyi.business.base.domain.bo.WorkScheduleBo;
import plus.ruoyi.business.base.service.ICheckInDevelopmentService;
import plus.ruoyi.business.base.service.ICheckInService;
import plus.ruoyi.common.core.domain.R;

import java.util.List;

/** 草原打卡与牧场互动接口，所有读写都要求真实登录态。 */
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

    /** 查询本人上下班时间配置。 */
    @GetMapping("/getWorkSchedule")
    public R<WorkScheduleVo> getWorkSchedule() {
        return R.ok(checkInService.getWorkSchedule());
    }

    /** 保存或修改本人上下班时间与下班提醒开关。 */
    @PutMapping("/saveWorkSchedule")
    public R<WorkScheduleVo> saveWorkSchedule(@Validated @RequestBody WorkScheduleBo bo) {
        return R.ok(checkInService.saveWorkSchedule(bo));
    }

    /** 新用户首次自选领养专属动物形象，确认后永久绑定。 */
    @PostMapping("/adoptAnimal")
    public R<UserAnimalVo> adoptAnimal(@Validated @RequestBody AnimalAdoptBo bo) {
        return R.ok(checkInService.adoptAnimal(bo));
    }

    /** 提交区域选择与可选工位状态；重复请求返回已存在的当日结果。 */
    @PostMapping("/addCheckIn")
    public R<CheckInStatusVo> addCheckIn(@Validated @RequestBody CheckInBo bo) {
        return R.ok(checkInService.addCheckIn(bo));
    }

    /** 提交今日下班打卡；重复提交幂等返回原下班记录。 */
    @PostMapping("/checkOut")
    public R<CheckInStatusVo> checkOut() {
        return R.ok(checkInService.checkOut());
    }

    /** 修改本人今日工位状态与小纸条。 */
    @PutMapping("/updateTodayMood")
    public R<CheckInStatusVo> updateTodayMood(@Validated @RequestBody CheckInMoodBo bo) {
        return R.ok(checkInService.updateTodayMood(bo));
    }

    /** 对草原上的动物发起「摸摸头」暖心互动，每人每天对同一动物计数一次。 */
    @PostMapping("/patAnimal")
    public R<CheckInPatVo> patAnimal(@Validated @RequestBody CheckInPatBo bo) {
        return R.ok(checkInService.patAnimal(bo));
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

    /** 查询今日各草原区域人气分布。 */
    @GetMapping("/listRegionStats")
    public R<List<CheckInRegionStatVo>> listRegionStats() {
        return R.ok(checkInService.listRegionStats());
    }

    /** 查询本人牧场档案总览、连续打卡统计与成就勋章。 */
    @GetMapping("/getMyRanchSummary")
    public R<RanchSummaryVo> getMyRanchSummary() {
        return R.ok(checkInService.getMyRanchSummary());
    }

    /** 查询本人指定月份（yyyy-MM）的打卡日历记录。 */
    @GetMapping("/listMyCheckInHistory")
    public R<List<CheckInHistoryVo>> listMyCheckInHistory(@RequestParam(required = false) String month) {
        return R.ok(checkInService.listMyCheckInHistory(month));
    }

    /** 查询当前租户启用的草原动物图鉴与今日上工人数。 */
    @GetMapping("/listAnimalAlmanac")
    public R<List<AnimalAlmanacVo>> listAnimalAlmanac() {
        return R.ok(checkInService.listAnimalAlmanac());
    }
}
