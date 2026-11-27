// 每日打卡接口类型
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

export interface CheckInStatusVo {
  checkedIn: boolean
  checkInDate: string
  checkInTime: string | null
  regionId: string | null
  animal: UserAnimalVo | null
  newlyCheckedIn: boolean
}
