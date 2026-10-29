/**
 * 静态资源类型声明文件
 *
 * 🤖 此文件由 static-assets-types 插件自动生成
 * 📁 扫描目录: src/static
 * 📊 资源数量: 58 个文件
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
    | '/static/images/pixel-ranch/Animals/cyv8_dowm.png'
    | '/static/images/pixel-ranch/Animals/cyv8_go.png'
    | '/static/images/pixel-ranch/Animals/mhl_dowm.png'
    | '/static/images/pixel-ranch/backbround.png'
    | '/static/images/pixel-ranch/cloud (1).png'
    | '/static/images/pixel-ranch/cloud (2).png'
    | '/static/images/pixel-ranch/cloud (3).png'
    | '/static/images/pixel-ranch/cloud (4).png'
    | '/static/images/pixel-ranch/cloud5.png'
    | '/static/images/pixel-ranch/clouds/cloud-clusters-fluffy-bottom-v3.png'
    | '/static/images/pixel-ranch/clouds/cloud-clusters-prompt-v2.png'
    | '/static/images/pixel-ranch/clouds/cloud-large-clusters-fluffy-v2.png'
    | '/static/images/pixel-ranch/clouds/cloud-large-clusters-fluffy.png'
    | '/static/images/pixel-ranch/clouds/cloud-large-clusters-natural.png'
    | '/static/images/pixel-ranch/clouds/cloud-large-clusters-sprite-atlas-v2.png'
    | '/static/images/pixel-ranch/clouds/cloud-large-clusters-sprite-atlas-v3.png'
    | '/static/images/pixel-ranch/clouds/cloud-large-clusters-sprite-atlas.png'
    | '/static/images/pixel-ranch/clouds/cloud-large-sprite-atlas-reference.png'
    | '/static/images/pixel-ranch/clouds/cloud-large-sprite-atlas.png'
    | '/static/images/pixel-ranch/clouds/cloud-small.png'
    | '/static/images/pixel-ranch/clouds/cloud-sprite-atlas-spaced-v2.png'
    | '/static/images/pixel-ranch/clouds/cloud-sprite-atlas-spaced.png'
    | '/static/images/pixel-ranch/clouds/cloud-sprite-atlas-v2.png'
    | '/static/images/pixel-ranch/clouds/cloud-tall.png'
    | '/static/images/pixel-ranch/clouds/cloud-wide.png'
    | '/static/images/pixel-ranch/clouds/reference-extracted/cloud-edge-left.png'
    | '/static/images/pixel-ranch/clouds/reference-extracted/cloud-large-left.png'
    | '/static/images/pixel-ranch/clouds/reference-extracted/cloud-large-right.png'
    | '/static/images/pixel-ranch/clouds/reference-extracted/cloud-medium-center.png'
    | '/static/images/pixel-ranch/clouds/reference-extracted/cloud-small-distant.png'
    | '/static/images/pixel-ranch/clouds/reference-extracted/cloud-sparse-left.png'
    | '/static/images/pixel-ranch/clouds/single/cloud-large.png'
    | '/static/images/pixel-ranch/clouds/single/cloud-medium-wide.png'
    | '/static/images/pixel-ranch/clouds/single/cloud-small.png'
    | '/static/images/pixel-ranch/distant-snowy-mountains-v2.png'
    | '/static/images/pixel-ranch/distant-snowy-mountains.png'
    | '/static/images/pixel-ranch/fence-panel-blank.png'
    | '/static/images/pixel-ranch/fence.png'
    | '/static/images/pixel-ranch/landscape-snowy-mountains-v2.png'
    | '/static/images/pixel-ranch/landscape-snowy-mountains.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-clean-v2.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-clean-v3.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-clean-v4.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-clean.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-clipped.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-positioned-v2.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-positioned.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-small.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-v2.png'
    | '/static/images/pixel-ranch/landscape-snowy-range-v3.png'
    | '/static/images/pixel-ranch/landscape-snowy-range.png'
    | '/static/images/pixel-ranch/landscape-transparent-v2.png'
    | '/static/images/pixel-ranch/landscape-transparent.png'
    | '/static/images/pixel-ranch/logo.png'
    | '/static/images/pixel-ranch/sky-background-v2.png'
    | '/static/images/pixel-ranch/sky-background.png'
    | '/static/images/pixel-ranch/sun.png'
    | '/static/logo.png'
}

// ==================== 常量定义 ====================

/** 静态图片资源路径常量对象 */
export const STATIC_IMAGES = {
  CYV8_DOWM: '/static/images/pixel-ranch/Animals/cyv8_dowm.png' as const,
  CYV8_GO: '/static/images/pixel-ranch/Animals/cyv8_go.png' as const,
  MHL_DOWM: '/static/images/pixel-ranch/Animals/mhl_dowm.png' as const,
  BACKBROUND: '/static/images/pixel-ranch/backbround.png' as const,
  CLOUD__1_: '/static/images/pixel-ranch/cloud (1).png' as const,
  CLOUD__2_: '/static/images/pixel-ranch/cloud (2).png' as const,
  CLOUD__3_: '/static/images/pixel-ranch/cloud (3).png' as const,
  CLOUD__4_: '/static/images/pixel-ranch/cloud (4).png' as const,
  CLOUD5: '/static/images/pixel-ranch/cloud5.png' as const,
  CLOUD_CLUSTERS_FLUFFY_BOTTOM_V3: '/static/images/pixel-ranch/clouds/cloud-clusters-fluffy-bottom-v3.png' as const,
  CLOUD_CLUSTERS_PROMPT_V2: '/static/images/pixel-ranch/clouds/cloud-clusters-prompt-v2.png' as const,
  CLOUD_LARGE_CLUSTERS_FLUFFY_V2: '/static/images/pixel-ranch/clouds/cloud-large-clusters-fluffy-v2.png' as const,
  CLOUD_LARGE_CLUSTERS_FLUFFY: '/static/images/pixel-ranch/clouds/cloud-large-clusters-fluffy.png' as const,
  CLOUD_LARGE_CLUSTERS_NATURAL: '/static/images/pixel-ranch/clouds/cloud-large-clusters-natural.png' as const,
  CLOUD_LARGE_CLUSTERS_SPRITE_ATLAS_V2: '/static/images/pixel-ranch/clouds/cloud-large-clusters-sprite-atlas-v2.png' as const,
  CLOUD_LARGE_CLUSTERS_SPRITE_ATLAS_V3: '/static/images/pixel-ranch/clouds/cloud-large-clusters-sprite-atlas-v3.png' as const,
  CLOUD_LARGE_CLUSTERS_SPRITE_ATLAS: '/static/images/pixel-ranch/clouds/cloud-large-clusters-sprite-atlas.png' as const,
  CLOUD_LARGE_SPRITE_ATLAS_REFERENCE: '/static/images/pixel-ranch/clouds/cloud-large-sprite-atlas-reference.png' as const,
  CLOUD_LARGE_SPRITE_ATLAS: '/static/images/pixel-ranch/clouds/cloud-large-sprite-atlas.png' as const,
  CLOUD_SMALL: '/static/images/pixel-ranch/clouds/cloud-small.png' as const,
  CLOUD_SPRITE_ATLAS_SPACED_V2: '/static/images/pixel-ranch/clouds/cloud-sprite-atlas-spaced-v2.png' as const,
  CLOUD_SPRITE_ATLAS_SPACED: '/static/images/pixel-ranch/clouds/cloud-sprite-atlas-spaced.png' as const,
  CLOUD_SPRITE_ATLAS_V2: '/static/images/pixel-ranch/clouds/cloud-sprite-atlas-v2.png' as const,
  CLOUD_TALL: '/static/images/pixel-ranch/clouds/cloud-tall.png' as const,
  CLOUD_WIDE: '/static/images/pixel-ranch/clouds/cloud-wide.png' as const,
  CLOUD_EDGE_LEFT: '/static/images/pixel-ranch/clouds/reference-extracted/cloud-edge-left.png' as const,
  CLOUD_LARGE_LEFT: '/static/images/pixel-ranch/clouds/reference-extracted/cloud-large-left.png' as const,
  CLOUD_LARGE_RIGHT: '/static/images/pixel-ranch/clouds/reference-extracted/cloud-large-right.png' as const,
  CLOUD_MEDIUM_CENTER: '/static/images/pixel-ranch/clouds/reference-extracted/cloud-medium-center.png' as const,
  CLOUD_SMALL_DISTANT: '/static/images/pixel-ranch/clouds/reference-extracted/cloud-small-distant.png' as const,
  CLOUD_SPARSE_LEFT: '/static/images/pixel-ranch/clouds/reference-extracted/cloud-sparse-left.png' as const,
  CLOUD_LARGE: '/static/images/pixel-ranch/clouds/single/cloud-large.png' as const,
  CLOUD_MEDIUM_WIDE: '/static/images/pixel-ranch/clouds/single/cloud-medium-wide.png' as const,
  CLOUD_SMALL: '/static/images/pixel-ranch/clouds/single/cloud-small.png' as const,
  DISTANT_SNOWY_MOUNTAINS_V2: '/static/images/pixel-ranch/distant-snowy-mountains-v2.png' as const,
  DISTANT_SNOWY_MOUNTAINS: '/static/images/pixel-ranch/distant-snowy-mountains.png' as const,
  FENCE_PANEL_BLANK: '/static/images/pixel-ranch/fence-panel-blank.png' as const,
  FENCE: '/static/images/pixel-ranch/fence.png' as const,
  LANDSCAPE_SNOWY_MOUNTAINS_V2: '/static/images/pixel-ranch/landscape-snowy-mountains-v2.png' as const,
  LANDSCAPE_SNOWY_MOUNTAINS: '/static/images/pixel-ranch/landscape-snowy-mountains.png' as const,
  LANDSCAPE_SNOWY_RANGE_CLEAN_V2: '/static/images/pixel-ranch/landscape-snowy-range-clean-v2.png' as const,
  LANDSCAPE_SNOWY_RANGE_CLEAN_V3: '/static/images/pixel-ranch/landscape-snowy-range-clean-v3.png' as const,
  LANDSCAPE_SNOWY_RANGE_CLEAN_V4: '/static/images/pixel-ranch/landscape-snowy-range-clean-v4.png' as const,
  LANDSCAPE_SNOWY_RANGE_CLEAN: '/static/images/pixel-ranch/landscape-snowy-range-clean.png' as const,
  LANDSCAPE_SNOWY_RANGE_CLIPPED: '/static/images/pixel-ranch/landscape-snowy-range-clipped.png' as const,
  LANDSCAPE_SNOWY_RANGE_POSITIONED_V2: '/static/images/pixel-ranch/landscape-snowy-range-positioned-v2.png' as const,
  LANDSCAPE_SNOWY_RANGE_POSITIONED: '/static/images/pixel-ranch/landscape-snowy-range-positioned.png' as const,
  LANDSCAPE_SNOWY_RANGE_SMALL: '/static/images/pixel-ranch/landscape-snowy-range-small.png' as const,
  LANDSCAPE_SNOWY_RANGE_V2: '/static/images/pixel-ranch/landscape-snowy-range-v2.png' as const,
  LANDSCAPE_SNOWY_RANGE_V3: '/static/images/pixel-ranch/landscape-snowy-range-v3.png' as const,
  LANDSCAPE_SNOWY_RANGE: '/static/images/pixel-ranch/landscape-snowy-range.png' as const,
  LANDSCAPE_TRANSPARENT_V2: '/static/images/pixel-ranch/landscape-transparent-v2.png' as const,
  LANDSCAPE_TRANSPARENT: '/static/images/pixel-ranch/landscape-transparent.png' as const,
  LOGO: '/static/images/pixel-ranch/logo.png' as const,
  SKY_BACKGROUND_V2: '/static/images/pixel-ranch/sky-background-v2.png' as const,
  SKY_BACKGROUND: '/static/images/pixel-ranch/sky-background.png' as const,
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
