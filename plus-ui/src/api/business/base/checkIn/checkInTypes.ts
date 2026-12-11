// 后台草原打卡记录接口类型
export interface CheckInAdminQuery extends PageQuery {
  userId?: string | number
  animalId?: string | number
  regionId?: string
  moodCode?: string
  status?: string
  searchValue?: string
}

export interface CheckInAdminVo {
  id: string | number
  userId: string | number
  userNickname?: string
  publicNickname: string
  checkInDate: string
  checkInTime: string
  regionId: string
  regionName: string
  animalId: string | number
  animalName: string
  spriteImg: string
  frameColumns: number
  frameRows: number
  frameInterval: number
  moodCode: string
  moodLabel: string
  moodNote?: string
  patCount: number
  status: string
  createTime: string
}

export interface RegionCountItem {
  regionId: string
  regionName: string
  count: number
}

export interface MoodCountItem {
  moodCode: string
  moodLabel: string
  count: number
}

export interface DailyTrendItem {
  date: string
  count: number
}

export interface CheckInOverviewVo {
  todayCheckIns: number
  totalCheckIns: number
  activeProfiles: number
  todayPats: number
  topRegions: RegionCountItem[]
  moodStats: MoodCountItem[]
  dailyTrend: DailyTrendItem[]
}
