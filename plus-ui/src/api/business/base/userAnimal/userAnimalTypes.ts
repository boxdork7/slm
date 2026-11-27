// 用户动物档案管理类型
export interface UserAnimalQuery extends PageQuery {
  userId?: string
  animalId?: string
  status?: string
}

export interface UserAnimalBo {
  id: string | number
  animalId: string | number
  status: string
  remark?: string
}

export interface UserAnimalVo {
  id: string | number
  userId: string | number
  userNickname?: string
  animalId: string | number
  animalName?: string
  spriteImg?: string
  animalAvailable: boolean
  frameColumns?: number
  frameRows?: number
  frameInterval?: number
  status: string
  createTime: string
  updateTime: string
  remark?: string
}
