// 动物精灵图管理类型
export interface AnimalQuery extends PageQuery {
  id?: string | number
  animalName?: string
  status?: string
  createTime?: string
}

export interface AnimalBo {
  id?: string | number
  animalName?: string
  spriteImg?: string
  frameColumns?: number
  frameRows?: number
  frameInterval?: number
  sortOrder?: number
  status?: string
  remark?: string
}

export interface AnimalVo {
  id: string | number
  animalName: string
  spriteImg: string
  frameColumns: number
  frameRows: number
  frameInterval: number
  sortOrder: number
  status: string
  createTime: string
  updateTime: string
  remark: string
}
