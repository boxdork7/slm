package plus.ruoyi.business.base.service;

import plus.ruoyi.business.api.app.CheckInRegionVo;
import plus.ruoyi.business.api.app.CheckInStatusVo;
import plus.ruoyi.business.api.app.NearbyAnimalVo;
import plus.ruoyi.business.base.domain.bo.CheckInBo;

import java.util.List;

/** 每日打卡业务接口；身份仅从登录态获取。 */
public interface ICheckInService {
    /** 查询今日状态，不会创建档案或打卡记录。 */
    CheckInStatusVo getTodayCheckIn();
    /** 执行今日打卡；重复请求返回原结果，无素材时抛出业务异常。 */
    CheckInStatusVo addCheckIn(CheckInBo bo);
    /** 查询选定区域当天动物，仅返回公开渲染字段。 */
    List<NearbyAnimalVo> listNearbyAnimals(String regionId);
    /** 返回允许选择的模糊区域，非法区域不可提交。 */
    List<CheckInRegionVo> listCheckInRegions();
}
