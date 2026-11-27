// 每日打卡接口
import type { CheckInRegionVo, CheckInStatusVo } from './checkInTypes'

const options = { noMsgError: true, skipAuthRedirect: true }

/** 查询服务端授予的开发测试能力，正式环境返回否。 */
export const getDevelopmentResetAvailable = (): Result<boolean> => {
  return http.get<boolean>('/app/checkIn/getDevelopmentResetAvailable', {}, options)
}

/** 仅重置本人当天测试记录，服务端校验环境和账号。 */
export const resetTodayCheckIn = (): Result<void> => {
  return http.post<void>('/app/checkIn/development/resetTodayCheckIn', {}, options)
}

/** 查询本人当天状态，不创建打卡记录。 */
export const getTodayCheckIn = (): Result<CheckInStatusVo> => {
  return http.get<CheckInStatusVo>('/app/checkIn/getTodayCheckIn', {}, options)
}

/** 提交打卡，身份、日期及动物由后端确定。 */
export const addCheckIn = (regionId: string): Result<CheckInStatusVo> => {
  return http.post<CheckInStatusVo>('/app/checkIn/addCheckIn', { regionId }, options)
}

/** 查询可选的模糊区域，不请求定位权限。 */
export const listCheckInRegions = (): Result<CheckInRegionVo[]> => {
  return http.get<CheckInRegionVo[]>('/app/checkIn/listCheckInRegions', {}, options)
}
