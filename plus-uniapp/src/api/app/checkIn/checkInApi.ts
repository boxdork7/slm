// 每日打卡与牧场互动接口
import type {
  AnimalAdoptBo,
  AnimalAlmanacVo,
  CheckInBo,
  CheckInHistoryVo,
  CheckInMoodBo,
  CheckInPatBo,
  CheckInPatVo,
  CheckInRegionStatVo,
  CheckInRegionVo,
  CheckInStatusVo,
  RanchSummaryVo,
  UserAnimalVo,
  WorkScheduleBo,
  WorkScheduleVo,
} from './checkInTypes'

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

/** 查询本人上下班时间配置。 */
export const getWorkSchedule = (): Result<WorkScheduleVo> => {
  return http.get<WorkScheduleVo>('/app/checkIn/getWorkSchedule', {}, options)
}

/** 保存或调整本人上下班时间与下班提醒开关。 */
export const saveWorkSchedule = (body: WorkScheduleBo): Result<WorkScheduleVo> => {
  return http.put<WorkScheduleVo>('/app/checkIn/saveWorkSchedule', body, options)
}

/** 新用户首次自选领养专属动物，确认后永久绑定。 */
export const adoptAnimal = (body: AnimalAdoptBo): Result<UserAnimalVo> => {
  return http.post<UserAnimalVo>('/app/checkIn/adoptAnimal', body, options)
}

/** 提交打卡，身份、日期及动物由后端确定；支持携带今日工位状态与小纸条。 */
export const addCheckIn = (payload: string | CheckInBo): Result<CheckInStatusVo> => {
  const body: CheckInBo = typeof payload === 'string' ? { regionId: payload } : payload
  return http.post<CheckInStatusVo>('/app/checkIn/addCheckIn', body, options)
}

/** 提交今日下班打卡；重复提交幂等返回原下班记录。 */
export const checkOutToday = (): Result<CheckInStatusVo> => {
  return http.post<CheckInStatusVo>('/app/checkIn/checkOut', {}, options)
}

/** 修改本人今日工位状态与小纸条。 */
export const updateTodayMood = (body: CheckInMoodBo): Result<CheckInStatusVo> => {
  return http.put<CheckInStatusVo>('/app/checkIn/updateTodayMood', body, options)
}

/** 对草原上的动物发起「摸摸头」暖心互动。 */
export const patAnimal = (body: CheckInPatBo): Result<CheckInPatVo> => {
  return http.post<CheckInPatVo>('/app/checkIn/patAnimal', body, options)
}

/** 查询可选的模糊区域，不请求定位权限。 */
export const listCheckInRegions = (): Result<CheckInRegionVo[]> => {
  return http.get<CheckInRegionVo[]>('/app/checkIn/listCheckInRegions', {}, options)
}

/** 查询今日各草原区域人气分布。 */
export const listRegionStats = (): Result<CheckInRegionStatVo[]> => {
  return http.get<CheckInRegionStatVo[]>('/app/checkIn/listRegionStats', {}, options)
}

/** 查询本人牧场档案总览、连续打卡统计与成就勋章。 */
export const getMyRanchSummary = (): Result<RanchSummaryVo> => {
  return http.get<RanchSummaryVo>('/app/checkIn/getMyRanchSummary', {}, options)
}

/** 查询本人指定月份（yyyy-MM）的打卡日历记录。 */
export const listMyCheckInHistory = (month?: string): Result<CheckInHistoryVo[]> => {
  return http.get<CheckInHistoryVo[]>('/app/checkIn/listMyCheckInHistory', month ? { month } : {}, options)
}

/** 查询当前租户启用的草原动物图鉴与今日上工人数。 */
export const listAnimalAlmanac = (): Result<AnimalAlmanacVo[]> => {
  return http.get<AnimalAlmanacVo[]>('/app/checkIn/listAnimalAlmanac', {}, options)
}
