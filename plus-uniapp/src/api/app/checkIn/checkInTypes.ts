// 每日打卡与牧场互动接口类型

export interface CheckInRegionVo {
  value: string
  label: string
}

export interface UserAnimalVo {
  id: string | number
  animalName: string
  spriteImg: string
  frameColumns: number
  frameRows: number
  frameInterval: number
}

export interface WorkScheduleBo {
  workStartTime: string
  workEndTime: string
  reminderEnabled?: boolean
}

export interface WorkScheduleVo {
  configured: boolean
  workStartTime: string | null
  workEndTime: string | null
  reminderEnabled: boolean
}

export interface CheckInStatusVo {
  checkedIn: boolean
  checkInDate: string
  checkInTime: string | null
  regionId: string | null
  animal: UserAnimalVo | null
  newlyCheckedIn: boolean
  moodCode?: string
  moodNote?: string | null
  patCount?: number
  streakDays?: number
  totalDays?: number
  animalBound?: boolean
  workScheduleConfigured?: boolean
  workStartTime?: string | null
  workEndTime?: string | null
  reminderEnabled?: boolean
  checkedOut?: boolean
  checkOutTime?: string | null
}

export interface CheckInBo {
  regionId: string
  moodCode?: string
  moodNote?: string
  animalId?: string
  workStartTime?: string
  workEndTime?: string
}

export interface AnimalAdoptBo {
  animalId: string
}

export interface CheckInMoodBo {
  moodCode: string
  moodNote?: string
}

export interface CheckInPatBo {
  sceneId: string
  regionId?: string
}

export interface CheckInPatVo {
  sceneId: string
  patCount: number
  newlyPatted: boolean
  selfPat: boolean
  message: string
}

export interface RanchBadgeVo {
  code: string
  name: string
  description: string
  icon: string
  unlocked: boolean
  current: number
  target: number
}

export interface RanchSummaryVo {
  animal: UserAnimalVo | null
  totalDays: number
  currentStreak: number
  longestStreak: number
  totalPatsReceived: number
  totalPatsGiven: number
  visitedRegionCount: number
  favoriteRegionId: string
  favoriteRegionName: string
  workerTitle: string
  badges: RanchBadgeVo[]
}

export interface CheckInHistoryVo {
  checkInDate: string
  checkInTime: string
  checkOutTime?: string | null
  workStartTime?: string | null
  workEndTime?: string | null
  regionId: string
  regionName: string
  animalName: string
  spriteImg: string
  frameColumns: number
  frameRows: number
  frameInterval: number
  moodCode: string
  moodNote: string | null
  patCount: number
}

export interface CheckInRegionStatVo {
  regionId: string
  regionName: string
  todayCount: number
  checkedInHere: boolean
}

export interface AnimalAlmanacVo {
  id: string | number
  animalName: string
  spriteImg: string
  frameColumns: number
  frameRows: number
  frameInterval: number
  remark: string | null
  isMine: boolean
  todayCount: number
}
