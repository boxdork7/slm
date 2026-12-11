// 牛马打卡工位状态、像素图标与时辰氛围配置

export interface RanchMoodMeta {
  code: string
  label: string
  shortLabel: string
  icon: string
  placeholder: string
  bgColor: string
  borderColor: string
  textColor: string
}

export const RANCH_ICONS = {
  coffee: '/static/images/pixel-ranch/icons/coffee.png',
  work: '/static/images/pixel-ranch/icons/work.png',
  moyu: '/static/images/pixel-ranch/icons/moyu.png',
  lowBattery: '/static/images/pixel-ranch/icons/low-battery.png',
  focus: '/static/images/pixel-ranch/icons/focus.png',
  milkTea: '/static/images/pixel-ranch/icons/milk-tea.png',
  rush: '/static/images/pixel-ranch/icons/rush.png',
  heartPat: '/static/images/pixel-ranch/icons/heart-pat.png',
  overtime: '/static/images/pixel-ranch/icons/overtime.png',
  workBadge: '/static/images/pixel-ranch/icons/work-badge.png',
  alarmClock: '/static/images/pixel-ranch/icons/alarm-clock.png',
  calendarCheck: '/static/images/pixel-ranch/icons/calendar-check.png',
  grassland: '/static/images/pixel-ranch/icons/grassland.png',
} as const

/** 8 种打工人今日工位状态，与后端 CheckInMood 枚举一一对应。 */
export const RANCH_MOODS: RanchMoodMeta[] = [
  {
    code: 'work',
    label: '认真搬砖',
    shortLabel: '搬砖',
    icon: RANCH_ICONS.work,
    placeholder: '键盘敲冒烟，今天稳稳推进',
    bgColor: '#EEF5EC',
    borderColor: '#7CB373',
    textColor: '#2B5B30',
  },
  {
    code: 'coffee',
    label: '咖啡续命',
    shortLabel: '咖啡',
    icon: RANCH_ICONS.coffee,
    placeholder: '冰美式已就位，大脑开机中',
    bgColor: '#FBF2E6',
    borderColor: '#C8925A',
    textColor: '#6E421B',
  },
  {
    code: 'moyu',
    label: '快乐摸鱼',
    shortLabel: '摸鱼',
    icon: RANCH_ICONS.moyu,
    placeholder: '适当放空，保护草原生态',
    bgColor: '#EAF6FA',
    borderColor: '#69B0CA',
    textColor: '#1E5B73',
  },
  {
    code: 'milk_tea',
    label: '奶茶续命',
    shortLabel: '奶茶',
    icon: RANCH_ICONS.milkTea,
    placeholder: '三点几啦，饮茶先啦',
    bgColor: '#FDF1F4',
    borderColor: '#DA8A9E',
    textColor: '#7D3048',
  },
  {
    code: 'focus',
    label: '沉浸专注',
    shortLabel: '专注',
    icon: RANCH_ICONS.focus,
    placeholder: '耳机一戴，世界与我无关',
    bgColor: '#F1EFFB',
    borderColor: '#9186D4',
    textColor: '#3E347A',
  },
  {
    code: 'low_battery',
    label: '电量告急',
    shortLabel: '低电',
    icon: RANCH_ICONS.lowBattery,
    placeholder: '电量仅剩 10%，求摸摸头充电',
    bgColor: '#FFF3E8',
    borderColor: '#E59656',
    textColor: '#8B4513',
  },
  {
    code: 'rush',
    label: '火力全开',
    shortLabel: '爆肝',
    icon: RANCH_ICONS.rush,
    placeholder: 'DDL 就在眼前，冲鸭！',
    bgColor: '#FDEEEB',
    borderColor: '#E07563',
    textColor: '#8B2618',
  },
  {
    code: 'overtime',
    label: '深夜加班',
    shortLabel: '夜班',
    icon: RANCH_ICONS.overtime,
    placeholder: '草原星星亮了，辛苦啦自己',
    bgColor: '#ECEFFA',
    borderColor: '#6D7BC4',
    textColor: '#293573',
  },
]

const MOOD_MAP = new Map(RANCH_MOODS.map((item) => [item.code, item]))

/** 根据状态码获取完整展示元数据，未知值回退到「认真搬砖」。 */
export function getMoodMeta(code?: string | null): RanchMoodMeta {
  if (!code) return RANCH_MOODS[0]
  return MOOD_MAP.get(code) || RANCH_MOODS[0]
}

/** 成就勋章图标键映射到本地像素图标资源。 */
export function getBadgeIconPath(iconKey?: string): string {
  switch (iconKey) {
    case 'work_badge':
      return RANCH_ICONS.workBadge
    case 'calendar':
      return RANCH_ICONS.calendarCheck
    case 'flame':
      return RANCH_ICONS.rush
    case 'alarm':
      return RANCH_ICONS.alarmClock
    case 'moon':
      return RANCH_ICONS.overtime
    case 'heart':
      return RANCH_ICONS.heartPat
    case 'coffee':
      return RANCH_ICONS.coffee
    case 'fish':
      return RANCH_ICONS.moyu
    default:
      return RANCH_ICONS.workBadge
  }
}

export type RanchPeriod = 'dawn' | 'day' | 'dusk' | 'night'

export type RanchSceneId = 'day' | 'dawn' | 'dusk' | 'starry' | 'meteor' | 'rainy' | 'aurora' | 'sakura'
export type RanchScenePreference = 'auto' | RanchSceneId

export interface RanchSceneTheme {
  id: RanchSceneId
  label: string
  shortLabel: string
  description: string
  period: RanchPeriod
  skyImg: string
  landscapeImg: string
  bgColor: string
  sunOpacity: number
  cloudOpacity: number
  cloudFilter: string
  showStars: boolean
  showMeteors: boolean
  showRain: boolean
  showAuroraGlow: boolean
  showPetals: boolean
  dimLandmark: boolean
}

export const RANCH_SCENES: RanchSceneTheme[] = [
  {
    id: 'day',
    label: '晴朗白天',
    shortLabel: '晴日',
    description: '湛蓝晴空与翠绿雪山草原',
    period: 'day',
    skyImg: '/static/images/pixel-ranch/scenes/sky-day.png',
    landscapeImg: '/static/images/pixel-ranch/scenes/landscape-day.png',
    bgColor: '#20a2fc',
    sunOpacity: 1,
    cloudOpacity: 1,
    cloudFilter: 'none',
    showStars: false,
    showMeteors: false,
    showRain: false,
    showAuroraGlow: false,
    showPetals: false,
    dimLandmark: false,
  },
  {
    id: 'dawn',
    label: '清晨朝霞',
    shortLabel: '朝霞',
    description: '暖金微粉晨光与薄雾山谷',
    period: 'dawn',
    skyImg: '/static/images/pixel-ranch/scenes/sky-dawn.png',
    landscapeImg: '/static/images/pixel-ranch/scenes/landscape-dawn.png',
    bgColor: '#989ed4',
    sunOpacity: 0.86,
    cloudOpacity: 0.86,
    cloudFilter: 'sepia(0.24) hue-rotate(-14deg) saturate(1.22) brightness(1.02)',
    showStars: false,
    showMeteors: false,
    showRain: false,
    showAuroraGlow: false,
    showPetals: false,
    dimLandmark: false,
  },
  {
    id: 'dusk',
    label: '落日黄昏',
    shortLabel: '黄昏',
    description: '橘红晚霞与金光草原剪影',
    period: 'dusk',
    skyImg: '/static/images/pixel-ranch/scenes/sky-dusk.png',
    landscapeImg: '/static/images/pixel-ranch/scenes/landscape-dusk.png',
    bgColor: '#7c3e78',
    sunOpacity: 0.68,
    cloudOpacity: 0.82,
    cloudFilter: 'sepia(0.45) hue-rotate(-26deg) saturate(1.45) brightness(0.95)',
    showStars: false,
    showMeteors: false,
    showRain: false,
    showAuroraGlow: false,
    showPetals: false,
    dimLandmark: false,
  },
  {
    id: 'starry',
    label: '静谧星空',
    shortLabel: '星空',
    description: '深蓝银河弯月与微光萤火',
    period: 'night',
    skyImg: '/static/images/pixel-ranch/scenes/sky-starry.png',
    landscapeImg: '/static/images/pixel-ranch/scenes/landscape-starry.png',
    bgColor: '#101c48',
    sunOpacity: 0,
    cloudOpacity: 0.24,
    cloudFilter: 'brightness(0.42) saturate(0.75) hue-rotate(190deg)',
    showStars: true,
    showMeteors: false,
    showRain: false,
    showAuroraGlow: false,
    showPetals: false,
    dimLandmark: true,
  },
  {
    id: 'meteor',
    label: '流星雨夜',
    shortLabel: '流星',
    description: '深邃星幕与划空像素流星',
    period: 'night',
    skyImg: '/static/images/pixel-ranch/scenes/sky-meteor.png',
    landscapeImg: '/static/images/pixel-ranch/scenes/landscape-meteor.png',
    bgColor: '#1c1852',
    sunOpacity: 0,
    cloudOpacity: 0.2,
    cloudFilter: 'brightness(0.44) saturate(0.85) hue-rotate(215deg)',
    showStars: true,
    showMeteors: true,
    showRain: false,
    showAuroraGlow: false,
    showPetals: false,
    dimLandmark: true,
  },
  {
    id: 'rainy',
    label: '阴雨绵绵',
    shortLabel: '阴雨',
    description: '灰蓝阴云与湿润细雨草原',
    period: 'day',
    skyImg: '/static/images/pixel-ranch/scenes/sky-rainy.png',
    landscapeImg: '/static/images/pixel-ranch/scenes/landscape-rainy.png',
    bgColor: '#627284',
    sunOpacity: 0,
    cloudOpacity: 0.78,
    cloudFilter: 'brightness(0.72) saturate(0.35) contrast(1.05)',
    showStars: false,
    showMeteors: false,
    showRain: true,
    showAuroraGlow: false,
    showPetals: false,
    dimLandmark: true,
  },
  {
    id: 'aurora',
    label: '极光梦幻',
    shortLabel: '极光',
    description: '北境星夜与翠绿极光幕布',
    period: 'night',
    skyImg: '/static/images/pixel-ranch/scenes/sky-aurora.png',
    landscapeImg: '/static/images/pixel-ranch/scenes/landscape-aurora.png',
    bgColor: '#0c203e',
    sunOpacity: 0,
    cloudOpacity: 0.18,
    cloudFilter: 'brightness(0.46) hue-rotate(120deg) saturate(0.9)',
    showStars: true,
    showMeteors: false,
    showRain: false,
    showAuroraGlow: true,
    showPetals: false,
    dimLandmark: true,
  },
  {
    id: 'sakura',
    label: '樱花粉霞',
    shortLabel: '樱花',
    description: '柔和粉紫暮色与飘落花瓣',
    period: 'dusk',
    skyImg: '/static/images/pixel-ranch/scenes/sky-sakura.png',
    landscapeImg: '/static/images/pixel-ranch/scenes/landscape-sakura.png',
    bgColor: '#c692c8',
    sunOpacity: 0,
    cloudOpacity: 0.84,
    cloudFilter: 'sepia(0.28) hue-rotate(-52deg) saturate(1.25) brightness(1.04)',
    showStars: false,
    showMeteors: false,
    showRain: false,
    showAuroraGlow: false,
    showPetals: true,
    dimLandmark: false,
  },
]

const SCENE_MAP = new Map<RanchSceneId, RanchSceneTheme>(RANCH_SCENES.map((item) => [item.id, item]))

export function isRanchSceneId(value: unknown): value is RanchSceneId {
  return typeof value === 'string' && SCENE_MAP.has(value as RanchSceneId)
}

export function getRanchSceneById(sceneId: RanchSceneId): RanchSceneTheme {
  return SCENE_MAP.get(sceneId) || RANCH_SCENES[0]
}

export function getAutoSceneId(now: Date = new Date()): RanchSceneId {
  const period = getRanchAtmosphere(now).period
  if (period === 'dawn') return 'dawn'
  if (period === 'dusk') return 'dusk'
  if (period === 'night') return 'starry'
  return 'day'
}

export function resolveRanchScene(preference: RanchScenePreference = 'auto', now: Date = new Date()): RanchSceneTheme {
  if (preference !== 'auto' && isRanchSceneId(preference)) {
    return getRanchSceneById(preference)
  }
  return getRanchSceneById(getAutoSceneId(now))
}

export interface RanchAtmosphere {
  period: RanchPeriod
  greeting: string
  periodLabel: string
  overlayGradient: string
  showStars: boolean
  sunOpacity: number
}

/** 按上海时区（UTC+8）计算当前草原天色氛围与问候语。 */
export function getRanchAtmosphere(now: Date = new Date()): RanchAtmosphere {
  const utcMs = now.getTime() + now.getTimezoneOffset() * 60000
  const shanghaiHour = new Date(utcMs + 8 * 3600000).getHours()

  if (shanghaiHour >= 5 && shanghaiHour < 9) {
    return {
      period: 'dawn',
      greeting: '早安打工人，清晨草原已开闸',
      periodLabel: '晨光微暖',
      overlayGradient: 'linear-gradient(180deg, rgba(255, 206, 134, 0.24) 0%, rgba(255, 232, 180, 0.08) 46%, rgba(0, 0, 0, 0) 100%)',
      showStars: false,
      sunOpacity: 0.92,
    }
  }
  if (shanghaiHour >= 9 && shanghaiHour < 17) {
    return {
      period: 'day',
      greeting: '阳光正好，来草原放放风吧',
      periodLabel: '晴空万里',
      overlayGradient: 'none',
      showStars: false,
      sunOpacity: 1,
    }
  }
  if (shanghaiHour >= 17 && shanghaiHour < 20) {
    return {
      period: 'dusk',
      greeting: '黄昏微风起，快到下工时刻啦',
      periodLabel: '落日余晖',
      overlayGradient: 'linear-gradient(180deg, rgba(255, 136, 77, 0.28) 0%, rgba(255, 186, 114, 0.14) 50%, rgba(90, 56, 72, 0.12) 100%)',
      showStars: false,
      sunOpacity: 0.78,
    }
  }
  return {
    period: 'night',
    greeting: '夜色温柔，加班牛马也要照顾好自己',
    periodLabel: '星夜牧场',
    overlayGradient: 'linear-gradient(180deg, rgba(16, 28, 66, 0.46) 0%, rgba(28, 46, 86, 0.28) 54%, rgba(16, 32, 40, 0.24) 100%)',
    showStars: true,
    sunOpacity: 0.22,
  }
}
