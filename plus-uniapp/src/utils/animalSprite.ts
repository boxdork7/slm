// 草原动物素材地址适配，兼容历史打卡快照中的本地上传地址。

/**
 * 将本地上传素材解析到当前后端，避免真机访问自身的回环地址。
 * @param spriteImg 素材地址，可为历史回环地址、资源相对路径或外部地址
 * @param apiBaseUrl 当前后端地址，支持反向代理路径前缀
 * @returns 可加载的素材地址；外部素材及打包资源保持原地址
 */
export function resolveAnimalSpriteUrl(spriteImg: string, apiBaseUrl: string): string {
  const source = spriteImg.trim()
  const baseUrl = apiBaseUrl.trim().replace(/\/+$/, '')
  if (!source || !baseUrl) return source

  // 仅迁移本系统的本地上传路径，外部 CDN 和签名地址不能替换域名。
  const localResource = source.match(/^(?:https?:)?\/\/(?:localhost|127(?:\.\d{1,3}){3}|0\.0\.0\.0|\[::1\])(?::\d+)?(\/resources\/.*)$/i)
  if (localResource) return `${baseUrl}${localResource[1]}`
  if (/^\/?resources\//.test(source)) return `${baseUrl}/${source.replace(/^\//, '')}`
  return source
}
