// 管理端动物精灵图地址适配，兼容历史回环地址与反向代理前缀

/**
 * 将本地回环或相对资源路径解析为当前后台可访问地址。
 * @param spriteImg 原始精灵图地址
 * @param apiBaseUrl 当前前端代理/接口前缀，默认读取 VITE_APP_BASE_API
 */
export function resolveAnimalSpriteUrl(spriteImg?: string, apiBaseUrl: string = import.meta.env.VITE_APP_BASE_API || ''): string {
  const source = (spriteImg || '').trim()
  const baseUrl = apiBaseUrl.trim().replace(/\/+$/, '')
  if (!source || !baseUrl) return source

  const localResource = source.match(/^(?:https?:)?\/\/(?:localhost|127(?:\.\d{1,3}){3}|0\.0\.0\.0|\[::1\])(?::\d+)?(\/resources\/.*)$/i)
  if (localResource) return `${baseUrl}${localResource[1]}`
  if (/^\/?resources\//.test(source)) return `${baseUrl}/${source.replace(/^\//, '')}`
  return source
}

/** 去除私有 OSS 预签名临时查询参数，防止回写更新接口时覆盖原始路径。 */
export function stripPresignedQuery(url?: string): string {
  const source = (url || '').trim()
  if (!source) return source
  if (/[?&](X-Amz-Signature|Signature|OSSAccessKeyId|Expires)=/i.test(source)) {
    return source.split('?')[0]
  }
  return source
}
