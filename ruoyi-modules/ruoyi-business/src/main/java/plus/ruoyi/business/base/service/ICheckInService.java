package plus.ruoyi.business.base.service;

import plus.ruoyi.business.api.app.AnimalAlmanacVo;
import plus.ruoyi.business.api.app.CheckInHistoryVo;
import plus.ruoyi.business.api.app.CheckInPatVo;
import plus.ruoyi.business.api.app.CheckInRegionStatVo;
import plus.ruoyi.business.api.app.CheckInRegionVo;
import plus.ruoyi.business.api.app.CheckInStatusVo;
import plus.ruoyi.business.api.app.NearbyAnimalVo;
import plus.ruoyi.business.api.app.RanchSummaryVo;
import plus.ruoyi.business.api.app.UserAnimalVo;
import plus.ruoyi.business.api.app.WorkScheduleVo;
import plus.ruoyi.business.base.domain.bo.AnimalAdoptBo;
import plus.ruoyi.business.base.domain.bo.CheckInBo;
import plus.ruoyi.business.base.domain.bo.CheckInMoodBo;
import plus.ruoyi.business.base.domain.bo.CheckInPatBo;
import plus.ruoyi.business.base.domain.bo.WorkScheduleBo;

import java.util.List;

/** 每日打卡与牧场互动业务接口；身份仅从登录态获取。 */
public interface ICheckInService {
    /** 查询今日状态，不会创建档案或打卡记录。 */
    CheckInStatusVo getTodayCheckIn();

    /** 查询本人上下班时间配置，未设置时返回 configured=false。 */
    WorkScheduleVo getWorkSchedule();

    /** 保存或更新本人上下班时间与下班提醒开关；当日已打卡时同步更新今日班次快照。 */
    WorkScheduleVo saveWorkSchedule(WorkScheduleBo bo);

    /** 新用户首次主动领养专属动物，绑定后永久固定，已绑定时拒绝再次更改。 */
    UserAnimalVo adoptAnimal(AnimalAdoptBo bo);

    /** 执行今日打卡；重复请求返回原结果，无素材时抛出业务异常。 */
    CheckInStatusVo addCheckIn(CheckInBo bo);

    /** 执行今日下班打卡；重复提交幂等返回已记录的下班时间。 */
    CheckInStatusVo checkOut();

    /** 修改本人今日工位状态与小纸条；仅当天已打卡用户可用。 */
    CheckInStatusVo updateTodayMood(CheckInMoodBo bo);

    /** 对今日草原上的匿名动物执行「摸摸头」互动；每人每天对同一动物仅计数一次。 */
    CheckInPatVo patAnimal(CheckInPatBo bo);

    /** 查询选定区域当天动物，仅返回公开渲染字段。 */
    List<NearbyAnimalVo> listNearbyAnimals(String regionId);

    /** 返回允许选择的模糊区域，非法区域不可提交。 */
    List<CheckInRegionVo> listCheckInRegions();

    /** 查询今日各区域草原打卡人数，按热度排序。 */
    List<CheckInRegionStatVo> listRegionStats();

    /** 查询本人牧场档案总览、连续打卡与成就勋章。 */
    RanchSummaryVo getMyRanchSummary();

    /** 查询本人指定月份（yyyy-MM）的打卡日历记录。 */
    List<CheckInHistoryVo> listMyCheckInHistory(String yearMonth);

    /** 查询当前租户启用的草原动物图鉴与今日上工人数。 */
    List<AnimalAlmanacVo> listAnimalAlmanac();

    /** 根据区域编码解析草原中文名称，供管理端复用。 */
    String resolveRegionName(String regionId);
}
