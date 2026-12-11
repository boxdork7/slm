/** 草原动物朝向 */
export type NearbyAnimalDirection = 'left' | 'right'

/** 附近已打卡动物视图类型 */
export interface NearbyAnimalVo {
  /** 动物配置标识 */
  id: string | number

  /** 打工人昵称 */
  nickname: string

  /** 动物精灵图地址 */
  spriteImg: string

  /** 精灵图列数 */
  frameColumns: number

  /** 精灵图行数 */
  frameRows: number

  /** 切帧间隔，单位毫秒 */
  frameInterval: number

  /** 动物朝向 */
  direction: NearbyAnimalDirection

  /** 草原内横向位置，取值 0 到 100 */
  positionX: number

  /** 草原内纵向位置，取值 0 到 100 */
  positionY: number

  /** 动画的起始帧偏移量 */
  frameOffset: number

  /** 动画的启动延迟，单位毫秒 */
  animationDelay: number

  /** 当前登录用户的动物 */
  isSelf: boolean

  /** 当日动物名称快照 */
  animalName?: string

  /** 打卡时分（HH:mm） */
  checkInTime?: string

  /** 今日工位状态码 */
  moodCode?: string

  /** 今日工位小纸条 */
  moodNote?: string | null

  /** 今日收获摸摸头次数 */
  patCount?: number

  /** 当前用户今日是否已摸过该动物 */
  pattedByMe?: boolean
}

/** 广告配置查询类型 */
export interface AdQuery extends PageQuery {
  /** 主键id */
  id?: string | number

  /** appid */
  appid?: string | number

  /** 广告位id */
  adUnitId?: string | number

  /** 广告名称 */
  adName?: string

  /** 广告类型 */
  adType?: string

  /** 投放位置 */
  position?: string

  /** 广告图片 */
  img?: string

  /** 描述 */
  description?: string

  /** 跳转appid */
  jumpAppid?: string | number

  /** 跳转路径 */
  jumpPath?: string

  /** 样式配置 */
  styleConfig?: string

  /** 排序值 */
  sortOrder?: number

  /** 状态 */
  status?: string

  /** 创建时间 */
  createTime?: string

}

/** 广告配置表单类型 */
export interface AdBo {
  /** 主键id */
  id?: string | number

  /** appid */
  appid?: string | number

  /** 广告位id */
  adUnitId?: string | number

  /** 广告名称 */
  adName?: string

  /** 广告类型 */
  adType?: string

  /** 投放位置 */
  position?: string

  /** 广告图片 */
  img?: string

  /** 描述 */
  description?: string

  /** 跳转appid */
  jumpAppid?: string | number

  /** 跳转路径 */
  jumpPath?: string

  /** 样式配置 */
  styleConfig?: string

  /** 排序值 */
  sortOrder?: number

  /** 状态 */
  status?: string

  /** 备注 */
  remark?: string

}

/** 广告配置视图类型 */
export interface AdVo {
  /** 主键id */
  id: string | number

  /** appid */
  appid: string | number

  /** 广告位id */
  adUnitId: string | number

  /** 广告名称 */
  adName: string

  /** 广告类型 */
  adType: string

  /** 投放位置 */
  position: string

  /** 广告图片 */
  img: string

  /** 描述 */
  description: string

  /** 跳转appid */
  jumpAppid: string | number

  /** 跳转路径 */
  jumpPath: string

  /** 样式配置 */
  styleConfig: string

  /** 排序值 */
  sortOrder: number

  /** 状态 */
  status: string

  /** 创建时间 */
  createTime: string

  /** 更新时间 */
  updateTime: string

  /** 备注 */
  remark: string

}

/** 商品查询类型 */
export interface GoodsQuery extends PageQuery {
  /** 商品ID */
  id?: string | number

  /** 商品分类 */
  category?: string

  /** 商品编码 */
  code?: string

  /** 商品名称 */
  name?: string

  /** 商品图片 */
  img?: string

  /** 原价 */
  originalPrice?: string

  /** 折扣 */
  discount?: string

  /** 价格 */
  price?: string

  /** 商品描述 */
  description?: string

  /** 库存 */
  stock?: number

  /** 销量 */
  salesCount?: number

  /** 状态 */
  status?: string

  /** 排序 */
  sortOrder?: number

  /** 创建时间 */
  createTime?: string

}

/** 商品表单类型 */
export interface GoodsBo {
  /** 商品ID */
  id?: string | number

  /** 商品分类 */
  category?: string

  /** 商品编码 */
  code?: string

  /** 商品名称 */
  name?: string

  /** 商品图片 */
  img?: string

  /** 原价 */
  originalPrice?: string

  /** 折扣 */
  discount?: string

  /** 价格 */
  price?: string

  /** 商品描述 */
  description?: string

  /** 库存 */
  stock?: number

  /** 销量 */
  salesCount?: number

  /** 状态 */
  status?: string

  /** 排序 */
  sortOrder?: number

  /** 备注 */
  remark?: string

}

/** 商品视图类型 */
export interface GoodsVo {
  /** 商品ID */
  id: string | number

  /** 商品分类 */
  category: string

  /** 商品编码 */
  code: string

  /** 商品名称 */
  name: string

  /** 商品图片 */
  img: string

  /** 原价 */
  originalPrice: string

  /** 折扣 */
  discount: string

  /** 价格 */
  price: string

  /** 商品描述 */
  description: string

  /** 库存 */
  stock: number

  /** 销量 */
  salesCount: number

  /** 状态 */
  status: string

  /** 排序 */
  sortOrder: number

  /** 创建时间 */
  createTime: string

  /** 更新时间 */
  updateTime: string

  /** 备注 */
  remark: string

}
