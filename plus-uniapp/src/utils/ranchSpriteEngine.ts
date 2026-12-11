// 草原动物精灵图纯 CSS 切帧引擎，避免 200 只动物高频 JS 定时刷新。

export interface SpriteSheetParams {
  frameColumns?: number
  frameRows?: number
  frameInterval?: number
  frameOffset?: number
}

export interface SpriteAnimationSpec {
  columns: number
  rows: number
  interval: number
  frameCount: number
  frameOffset: number
  presetName: string | null
  cycleDurationMs: number
  initialDelayMs: number
}

/** 预置纯 CSS steps(1, end) 关键帧表，覆盖牧场主流网格规格。 */
const CSS_PRESET_GRIDS = new Set(['3x2', '2x2', '4x2', '4x1', '3x1', '6x1', '2x1', '1x1'])

/**
 * 计算精灵图渲染和动画规格；常见网格直接走 GPU 合成层 CSS 动画，零 JS 定时器开销。
 *
 * @param params 精灵行列、切帧间隔和起始帧偏移
 * @returns 归一化后的动画规格
 */
export function buildSpriteAnimationSpec(params: SpriteSheetParams): SpriteAnimationSpec {
  const columns = Math.min(20, Math.max(1, Math.round(params.frameColumns || 3)))
  const rows = Math.min(20, Math.max(1, Math.round(params.frameRows || 2)))
  const interval = Math.min(5000, Math.max(80, Math.round(params.frameInterval || 280)))
  const frameCount = columns * rows
  const frameOffset = Math.abs(Math.round(params.frameOffset || 0)) % frameCount
  const gridKey = `${columns}x${rows}`
  const presetName = CSS_PRESET_GRIDS.has(gridKey) ? `ranch-sprite-${gridKey}` : null
  const cycleDurationMs = frameCount * interval
  // 使用负延迟让每个动物立即从确定的 frameOffset 帧起步，保持不同步的自然群像。
  const initialDelayMs = frameOffset === 0 ? 0 : -(frameOffset * interval)

  return {
    columns,
    rows,
    interval,
    frameCount,
    frameOffset,
    presetName,
    cycleDurationMs,
    initialDelayMs,
  }
}

/**
 * 计算单帧在自定义网格中的位移坐标（供非预置网格兜底使用）。
 */
export function getSpriteFrameTranslate(
  spec: SpriteAnimationSpec,
  size: number,
  frameIndex: number,
): { x: number, y: number } {
  const normalizedFrame = ((frameIndex % spec.frameCount) + spec.frameCount) % spec.frameCount
  const column = normalizedFrame % spec.columns
  const row = Math.floor(normalizedFrame / spec.columns)
  return {
    x: -(column * size),
    y: -(row * size),
  }
}
