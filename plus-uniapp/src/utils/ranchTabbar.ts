// 像素草原自定义底部导航栏模块配置、排版与昼夜氛围主题计算
import type { RanchPeriod } from './ranchMood'

/** 底部导航栏排版模式：hero-center 将草原主入口居中凸起展示，standard 保持原索引顺序 */
export type RanchTabbarLayout = 'hero-center' | 'standard'

/** 草原自定义导航项配置（兼容 wd-tabbar-item 基础字段，并扩展像素草原专属元数据） */
export interface RanchTabItemConfig {
  /** 业务唯一键 */
  key?: 'grassland' | 'log' | 'mine' | string
  /** 显示标题 */
  title?: string
  /** 像素图标路径（静态 PNG，配合 pixelated 渲染） */
  pixelIcon?: string
  /** 选中态像素图标路径（未提供时复用 pixelIcon） */
  activePixelIcon?: string
  /** 兼容旧版图标名 */
  icon?: string
  /** 是否为主视觉中心凸起项（仅 hero-center 模式生效） */
  featured?: boolean
  /** 副标题或无障碍提示 */
  subtitle?: string
  /** 是否展示小红点 */
  isDot?: boolean
  /** 数字徽标值 */
  value?: number | string
  /** 数字徽标上限 */
  max?: number
  /** 标签页是否已懒加载 */
  loaded?: boolean
}

/** 渲染槽位数据，将视觉顺序与 tabbarStore 原始索引解耦 */
export interface RanchTabSlot {
  /** 对应 tabbarStore 中的真实标签索引，确保 toTab(0/1/2) 始终兼容 */
  tabIndex: number
  /** 视觉槽位键 */
  slotKey: string
  /** 是否作为中心凸起草原徽章渲染 */
  isHero: boolean
  /** 原始标签配置 */
  item: RanchTabItemConfig
}

/** 草原中心徽章实时上工状态提示 */
export interface GrasslandStatusPill {
  /** 是否展示状态微标 */
  visible: boolean
  /** 微标文案（如：已上工 / 去上工 / 连3天） */
  label: string
  /** 状态色系 */
  tone: 'checked' | 'pending' | 'guest'
}

/** 导航栏昼夜/页面视觉主题 */
export interface RanchTabbarTheme {
  /** 主题类名修饰符 */
  modeClass: 'day' | 'dawn' | 'dusk' | 'night' | 'parchment'
  /** 底部安全区渐隐衬底背景 */
  backdropGradient: string
  /** 中心草皮氛围光晕色 */
  heroGlowColor: string
}

/**
 * 按指定布局模式生成底部导航渲染槽位。
 * hero-center 模式会在 3 项且存在 featured 项时，将其自动排布到中间位置，
 * 同时保留原 tabIndex，避免破坏外部按索引调用 tabbarStore.toTab(0/1/2)。
 */
export function buildRanchTabSlots(
  items: RanchTabItemConfig[],
  layout: RanchTabbarLayout = 'hero-center',
): RanchTabSlot[] {
  const indexed: RanchTabSlot[] = items.map((item, tabIndex) => ({
    tabIndex,
    slotKey: item.key || `tab-${tabIndex}`,
    isHero: false,
    item,
  }))

  if (layout !== 'hero-center' || indexed.length < 3 || indexed.length % 2 === 0) {
    return indexed
  }

  const featuredPos = indexed.findIndex((slot) => Boolean(slot.item.featured))
  if (featuredPos < 0) {
    return indexed
  }

  const [heroSlot] = indexed.splice(featuredPos, 1)
  heroSlot.isHero = true
  const middleIndex = Math.floor(indexed.length / 2)
  indexed.splice(middleIndex, 0, heroSlot)
  return indexed
}

/**
 * 根据当前激活的 store 标签索引，计算其在渲染槽位中的视觉下标（用于顶部/底部滑块跟随动画）。
 */
export function getActiveVisualSlotIndex(
  slots: RanchTabSlot[],
  activeTabIndex: number,
): number {
  const pos = slots.findIndex((slot) => slot.tabIndex === activeTabIndex)
  return pos >= 0 ? pos : 0
}

/**
 * 格式化数字徽标文案：小于等于 0 或非有效值返回空字符串，超过 max 显示 `${max}+`。
 */
export function formatTabBadge(value?: number | string, max = 99): string {
  if (value === undefined || value === null || value === '') return ''
  const num = Number(value)
  if (Number.isNaN(num)) return String(value)
  if (num <= 0) return ''
  const safeMax = Math.max(1, max)
  return num > safeMax ? `${safeMax}+` : String(Math.floor(num))
}

/**
 * 根据登录与今日打卡状态，生成中心「草原」徽章的小状态标签。
 */
export function getGrasslandStatusPill(options: {
  isLoggedIn: boolean
  checkedIn: boolean
  streakDays?: number
  checkedOut?: boolean
  offWorkDue?: boolean
}): GrasslandStatusPill {
  if (!options.isLoggedIn) {
    return {
      visible: true,
      label: '去登录',
      tone: 'guest',
    }
  }
  if (options.checkedIn) {
    if (options.checkedOut) {
      return {
        visible: true,
        label: '已下班',
        tone: 'checked',
      }
    }
    if (options.offWorkDue) {
      return {
        visible: true,
        label: '该下班',
        tone: 'pending',
      }
    }
    const streak = Math.max(0, Math.floor(options.streakDays || 0))
    return {
      visible: true,
      label: streak >= 2 ? `连${streak}天` : '已上工',
      tone: 'checked',
    }
  }
  return {
    visible: true,
    label: '待上工',
    tone: 'pending',
  }
}

/**
 * 按当前所在标签页与上海时辰计算底部导航栏的氛围样式。
 * 在草原首页跟随晨光/晴空/晚霞/星夜变化；在牧场志和我的页切换为暖羊皮纸融底。
 */
export function getRanchTabbarTheme(
  period: RanchPeriod,
  isGrasslandScene: boolean,
): RanchTabbarTheme {
  if (!isGrasslandScene) {
    return {
      modeClass: 'parchment',
      backdropGradient: 'linear-gradient(180deg, rgba(250, 245, 232, 0) 0%, rgba(250, 245, 232, 0.92) 48%, rgba(250, 245, 232, 0.98) 100%)',
      heroGlowColor: 'rgba(116, 193, 78, 0.34)',
    }
  }

  switch (period) {
    case 'dawn':
      return {
        modeClass: 'dawn',
        backdropGradient: 'linear-gradient(180deg, rgba(248, 224, 174, 0) 0%, rgba(74, 96, 46, 0.24) 100%)',
        heroGlowColor: 'rgba(255, 214, 102, 0.48)',
      }
    case 'dusk':
      return {
        modeClass: 'dusk',
        backdropGradient: 'linear-gradient(180deg, rgba(212, 128, 76, 0) 0%, rgba(76, 46, 38, 0.3) 100%)',
        heroGlowColor: 'rgba(255, 176, 86, 0.45)',
      }
    case 'night':
      return {
        modeClass: 'night',
        backdropGradient: 'linear-gradient(180deg, rgba(18, 30, 58, 0) 0%, rgba(16, 26, 48, 0.52) 100%)',
        heroGlowColor: 'rgba(255, 225, 122, 0.42)',
      }
    case 'day':
    default:
      return {
        modeClass: 'day',
        backdropGradient: 'linear-gradient(180deg, rgba(58, 118, 42, 0) 0%, rgba(36, 78, 29, 0.22) 100%)',
        heroGlowColor: 'rgba(130, 212, 86, 0.46)',
      }
  }
}
