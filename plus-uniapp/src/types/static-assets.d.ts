/**
 * 静态资源类型声明文件
 *
 * 🤖 此文件由 static-assets-types 插件自动生成
 * 📁 扫描目录: src/static
 * 📊 资源数量: 37 个文件
 *
 * ⚠️ 请勿手动修改此文件，所有修改将在下次构建时被覆盖
 */

// ==================== 全局类型扩展 ====================

declare global {
  /** 静态资源相关的全局类型 */
  interface StaticAssets {
    /** 图片资源路径类型 */
    images: StaticImagePath
  }

  /** 全局图片源类型，包含静态资源路径和其他可能的路径 */
  type ImageSrc = StaticImagePath | string

  /** 全局静态图片资源路径类型 */
  type StaticImagePath =
    | '/static/images/pixel-ranch/cloud-4.png'
    | '/static/images/pixel-ranch/cloud5.png'
    | '/static/images/pixel-ranch/exec-41768fd8-7f41-41f8-a441-151f908fd6a5.png'
    | '/static/images/pixel-ranch/exec-c552e95e-063d-49a9-9fb0-8b3b05996b2f.png'
    | '/static/images/pixel-ranch/icons/alarm-clock.png'
    | '/static/images/pixel-ranch/icons/calendar-check.png'
    | '/static/images/pixel-ranch/icons/coffee.png'
    | '/static/images/pixel-ranch/icons/focus.png'
    | '/static/images/pixel-ranch/icons/grassland.png'
    | '/static/images/pixel-ranch/icons/heart-pat.png'
    | '/static/images/pixel-ranch/icons/low-battery.png'
    | '/static/images/pixel-ranch/icons/milk-tea.png'
    | '/static/images/pixel-ranch/icons/moyu.png'
    | '/static/images/pixel-ranch/icons/overtime.png'
    | '/static/images/pixel-ranch/icons/rush.png'
    | '/static/images/pixel-ranch/icons/work-badge.png'
    | '/static/images/pixel-ranch/icons/work.png'
    | '/static/images/pixel-ranch/landmarks/landmark-public.png'
    | '/static/images/pixel-ranch/logo.png'
    | '/static/images/pixel-ranch/scenes/landscape-aurora.png'
    | '/static/images/pixel-ranch/scenes/landscape-dawn.png'
    | '/static/images/pixel-ranch/scenes/landscape-day.png'
    | '/static/images/pixel-ranch/scenes/landscape-dusk.png'
    | '/static/images/pixel-ranch/scenes/landscape-meteor.png'
    | '/static/images/pixel-ranch/scenes/landscape-rainy.png'
    | '/static/images/pixel-ranch/scenes/landscape-sakura.png'
    | '/static/images/pixel-ranch/scenes/landscape-starry.png'
    | '/static/images/pixel-ranch/scenes/sky-aurora.png'
    | '/static/images/pixel-ranch/scenes/sky-dawn.png'
    | '/static/images/pixel-ranch/scenes/sky-day.png'
    | '/static/images/pixel-ranch/scenes/sky-dusk.png'
    | '/static/images/pixel-ranch/scenes/sky-meteor.png'
    | '/static/images/pixel-ranch/scenes/sky-rainy.png'
    | '/static/images/pixel-ranch/scenes/sky-sakura.png'
    | '/static/images/pixel-ranch/scenes/sky-starry.png'
    | '/static/images/pixel-ranch/sun.png'
    | '/static/logo.png'
}

// ==================== 常量定义 ====================

/** 静态图片资源路径常量对象 */
export const STATIC_IMAGES = {
  CLOUD_4: '/static/images/pixel-ranch/cloud-4.png' as const,
  CLOUD5: '/static/images/pixel-ranch/cloud5.png' as const,
  EXEC_41768FD8_7F41_41F8_A441_151F908FD6A5: '/static/images/pixel-ranch/exec-41768fd8-7f41-41f8-a441-151f908fd6a5.png' as const,
  EXEC_C552E95E_063D_49A9_9FB0_8B3B05996B2F: '/static/images/pixel-ranch/exec-c552e95e-063d-49a9-9fb0-8b3b05996b2f.png' as const,
  ALARM_CLOCK: '/static/images/pixel-ranch/icons/alarm-clock.png' as const,
  CALENDAR_CHECK: '/static/images/pixel-ranch/icons/calendar-check.png' as const,
  COFFEE: '/static/images/pixel-ranch/icons/coffee.png' as const,
  FOCUS: '/static/images/pixel-ranch/icons/focus.png' as const,
  GRASSLAND: '/static/images/pixel-ranch/icons/grassland.png' as const,
  HEART_PAT: '/static/images/pixel-ranch/icons/heart-pat.png' as const,
  LOW_BATTERY: '/static/images/pixel-ranch/icons/low-battery.png' as const,
  MILK_TEA: '/static/images/pixel-ranch/icons/milk-tea.png' as const,
  MOYU: '/static/images/pixel-ranch/icons/moyu.png' as const,
  OVERTIME: '/static/images/pixel-ranch/icons/overtime.png' as const,
  RUSH: '/static/images/pixel-ranch/icons/rush.png' as const,
  WORK_BADGE: '/static/images/pixel-ranch/icons/work-badge.png' as const,
  WORK: '/static/images/pixel-ranch/icons/work.png' as const,
  LANDMARK_PUBLIC: '/static/images/pixel-ranch/landmarks/landmark-public.png' as const,
  LOGO: '/static/images/pixel-ranch/logo.png' as const,
  LANDSCAPE_AURORA: '/static/images/pixel-ranch/scenes/landscape-aurora.png' as const,
  LANDSCAPE_DAWN: '/static/images/pixel-ranch/scenes/landscape-dawn.png' as const,
  LANDSCAPE_DAY: '/static/images/pixel-ranch/scenes/landscape-day.png' as const,
  LANDSCAPE_DUSK: '/static/images/pixel-ranch/scenes/landscape-dusk.png' as const,
  LANDSCAPE_METEOR: '/static/images/pixel-ranch/scenes/landscape-meteor.png' as const,
  LANDSCAPE_RAINY: '/static/images/pixel-ranch/scenes/landscape-rainy.png' as const,
  LANDSCAPE_SAKURA: '/static/images/pixel-ranch/scenes/landscape-sakura.png' as const,
  LANDSCAPE_STARRY: '/static/images/pixel-ranch/scenes/landscape-starry.png' as const,
  SKY_AURORA: '/static/images/pixel-ranch/scenes/sky-aurora.png' as const,
  SKY_DAWN: '/static/images/pixel-ranch/scenes/sky-dawn.png' as const,
  SKY_DAY: '/static/images/pixel-ranch/scenes/sky-day.png' as const,
  SKY_DUSK: '/static/images/pixel-ranch/scenes/sky-dusk.png' as const,
  SKY_METEOR: '/static/images/pixel-ranch/scenes/sky-meteor.png' as const,
  SKY_RAINY: '/static/images/pixel-ranch/scenes/sky-rainy.png' as const,
  SKY_SAKURA: '/static/images/pixel-ranch/scenes/sky-sakura.png' as const,
  SKY_STARRY: '/static/images/pixel-ranch/scenes/sky-starry.png' as const,
  SUN: '/static/images/pixel-ranch/sun.png' as const,
  LOGO: '/static/logo.png' as const
} as const

/** 静态图片资源的键名类型 */
export type StaticImageKey = keyof typeof STATIC_IMAGES

// ==================== 工具函数 ====================

/**
 * 获取静态图片资源路径
 * @param key 图片资源键名
 * @returns 图片资源路径
 */
export const getStaticImage = (key: StaticImageKey): StaticImagePath => {
  return STATIC_IMAGES[key]
}

/**
 * 检查路径是否为有效的静态图片资源
 * @param path 要检查的路径
 * @returns 是否为有效的静态图片资源路径
 */
export const isValidStaticImage = (path: string): path is StaticImagePath => {
  return Object.values(STATIC_IMAGES).includes(path as StaticImagePath)
}

/**
 * 获取所有静态图片资源路径
 * @returns 所有静态图片资源路径数组
 */
export const getAllStaticImages = (): StaticImagePath[] => {
  return Object.values(STATIC_IMAGES)
}

/**
 * 根据文件名搜索静态图片资源
 * @param fileName 文件名（不含扩展名）
 * @returns 匹配的图片资源路径数组
 */
export const searchStaticImages = (fileName: string): StaticImagePath[] => {
  const searchTerm = fileName.toLowerCase()
  return getAllStaticImages().filter(path =>
    basename(path, extname(path)).toLowerCase().includes(searchTerm)
  )
}

// 导出空对象以确保这是一个模块
export {}
