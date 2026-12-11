// 计算顶部安全留白，精准避让微信小程序右上角胶囊按钮。

/**
 * 获取页面顶部安全留白（px）。
 * 微信小程序优先使用胶囊按钮底边位置 + 12px，确保所有机型与模拟器均不遮挡。
 */
export function getRanchTopSafePx(extraPx = 12): number {
  try {
    // #ifdef MP-WEIXIN
    if (typeof uni.getMenuButtonBoundingClientRect === 'function') {
      const rect = uni.getMenuButtonBoundingClientRect()
      if (rect && rect.bottom > 0) {
        return Math.ceil(rect.bottom + extraPx)
      }
    }
    // #endif
    // #ifdef H5
    return Math.ceil(extraPx)
    // #endif
    const winInfo = typeof uni.getWindowInfo === 'function' ? uni.getWindowInfo() : null
    const statusBarHeight = typeof winInfo?.statusBarHeight === 'number' ? winInfo.statusBarHeight : 44
    return Math.ceil(statusBarHeight + (statusBarHeight > 0 ? 44 : 0) + extraPx)
  } catch {
    return 88 + extraPx
  }
}
