// 后台草原打卡记录与统计看板接口
import type { CheckInAdminQuery, CheckInAdminVo, CheckInOverviewVo } from './checkInTypes'

export const pageCheckIns = (query?: CheckInAdminQuery): Result<PageResult<CheckInAdminVo>> => {
  return http.get<PageResult<CheckInAdminVo>>('/base/checkIn/pageCheckIns', query)
}

export const getCheckInOverview = (): Result<CheckInOverviewVo> => {
  return http.get<CheckInOverviewVo>('/base/checkIn/getCheckInOverview')
}
