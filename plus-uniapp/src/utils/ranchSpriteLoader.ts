// 微信小程序真机精灵图本地化加载器：解决真机 <image> 拦截局域网明文 HTTP 素材的问题。
import { isMpWeixin } from '@/utils/platform'

const resolvedCache = new Map<string, string>()
const inflightCache = new Map<string, Promise<string>>()

let cachedIsRealMiniappDevice: boolean | null = null

/** 判断当前是否为微信小程序真机环境（开发者工具模拟器直接加载即可）。 */
export function isWeixinRealDevice(): boolean {
  if (!isMpWeixin) return false
  if (cachedIsRealMiniappDevice !== null) return cachedIsRealMiniappDevice
  try {
    const info = typeof uni.getDeviceInfo === 'function'
      ? uni.getDeviceInfo()
      : uni.getSystemInfoSync()
    const platform = String((info as { platform?: string })?.platform || '').toLowerCase()
    cachedIsRealMiniappDevice = Boolean(platform) && platform !== 'devtools'
  } catch {
    cachedIsRealMiniappDevice = false
  }
  return cachedIsRealMiniappDevice
}

/** 仅在微信真机访问明文 HTTP 素材（如局域网联调）时提前走本地缓存通道。 */
export function shouldProxySpriteLocally(url: string): boolean {
  return isWeixinRealDevice() && /^http:\/\//i.test(url.trim())
}

function buildCacheFileName(url: string): string {
  const cleanUrl = url.split('?')[0].split('#')[0]
  const extMatch = cleanUrl.match(/\.(png|jpg|jpeg|webp|gif)$/i)
  const ext = extMatch ? extMatch[1].toLowerCase() : 'png'
  let hash = 2166136261
  for (let i = 0; i < url.length; i++) {
    hash ^= url.charCodeAt(i)
    hash = Math.imul(hash, 16777619)
  }
  return `sprite_${(hash >>> 0).toString(16)}.${ext}`
}

function getUserDataPath(): string {
  const uniEnv = (uni as unknown as { env?: { USER_DATA_PATH?: string } }).env
  if (uniEnv?.USER_DATA_PATH) return uniEnv.USER_DATA_PATH
  const globalWx = (globalThis as unknown as { wx?: { env?: { USER_DATA_PATH?: string } } }).wx
  return globalWx?.env?.USER_DATA_PATH || ''
}

function ensureCacheDir(fs: UniApp.FileSystemManager, dir: string): void {
  try {
    fs.accessSync(dir)
  } catch {
    try {
      fs.mkdirSync(dir, true)
    } catch {
      // 目录并发创建时忽略已存在异常
    }
  }
}

function readExistingLocalFile(fs: UniApp.FileSystemManager, filePath: string): string {
  try {
    const stat = fs.statSync(filePath) as { size?: number } | undefined
    if (stat && typeof stat.size === 'number' && stat.size > 0) {
      return filePath
    }
  } catch {
    // 尚无本地缓存
  }
  return ''
}

function hasImageContentType(header: Record<string, any> | undefined): boolean {
  if (!header) return true
  const entry = Object.entries(header).find(([key]) => key.toLowerCase() === 'content-type')
  if (!entry) return true
  const val = String(entry[1] || '').toLowerCase()
  return val.startsWith('image/') || val.includes('octet-stream')
}

function downloadViaDownloadFile(url: string): Promise<string> {
  return new Promise((resolve) => {
    uni.downloadFile({
      url,
      success: (res) => {
        const header = (res as unknown as { header?: Record<string, any> }).header
        if (res.statusCode === 200 && res.tempFilePath && hasImageContentType(header)) {
          resolve(res.tempFilePath)
        } else {
          resolve('')
        }
      },
      fail: () => resolve(''),
    })
  })
}

function downloadViaArrayBuffer(
  url: string,
  fs: UniApp.FileSystemManager,
  targetPath: string,
): Promise<string> {
  return new Promise((resolve) => {
    uni.request({
      url,
      method: 'GET',
      responseType: 'arraybuffer',
      timeout: 15000,
      success: (res) => {
        const buffer = res.data as ArrayBuffer | undefined
        const header = res.header as Record<string, any> | undefined
        if (
          res.statusCode === 200
          && hasImageContentType(header)
          && buffer
          && typeof buffer.byteLength === 'number'
          && buffer.byteLength > 0
        ) {
          fs.writeFile({
            filePath: targetPath,
            data: buffer,
            success: () => resolve(targetPath),
            fail: () => resolve(''),
          })
        } else {
          resolve('')
        }
      },
      fail: () => resolve(''),
    })
  })
}

/** 清理指定 URL 的真机本地缓存，避免坏文件被永久复用。 */
export function invalidateMiniappSpriteCache(url: string): void {
  const normalized = url.trim()
  if (!normalized) return
  const cached = resolvedCache.get(normalized)
  resolvedCache.delete(normalized)
  if (!isMpWeixin) return
  try {
    const fs = typeof uni.getFileSystemManager === 'function' ? uni.getFileSystemManager() : null
    if (!fs) return
    const userDataPath = getUserDataPath()
    const targetPath = cached || (userDataPath ? `${userDataPath}/ranch_sprites/${buildCacheFileName(normalized)}` : '')
    if (targetPath && targetPath.startsWith(userDataPath || 'wxfile://')) {
      fs.unlinkSync(targetPath)
    }
  } catch {
    // 忽略不存在或无法删除的临时文件
  }
}

/**
 * 将远程 HTTP/HTTPS 精灵图缓存为微信小程序本地 wxfile 路径并复用。
 * 优先走 downloadFile；若被域名/协议策略拦截，自动降级为 request(arraybuffer) + 本地落盘。
 */
export function loadMiniappSpriteToLocal(url: string): Promise<string> {
  const normalized = url.trim()
  if (!isMpWeixin || !/^https?:\/\//i.test(normalized)) {
    return Promise.resolve('')
  }
  const hit = resolvedCache.get(normalized)
  if (hit) {
    return Promise.resolve(hit)
  }
  const pending = inflightCache.get(normalized)
  if (pending) {
    return pending
  }

  const task = (async () => {
    const fs = typeof uni.getFileSystemManager === 'function' ? uni.getFileSystemManager() : null
    const userDataPath = getUserDataPath()
    const cacheDir = userDataPath ? `${userDataPath}/ranch_sprites` : ''
    const targetPath = cacheDir ? `${cacheDir}/${buildCacheFileName(normalized)}` : ''

    if (fs && cacheDir && targetPath) {
      ensureCacheDir(fs, cacheDir)
      const cachedPath = readExistingLocalFile(fs, targetPath)
      if (cachedPath) {
        resolvedCache.set(normalized, cachedPath)
        return cachedPath
      }
    }

    const tempPath = await downloadViaDownloadFile(normalized)
    if (tempPath) {
      if (fs && targetPath) {
        try {
          fs.copyFileSync(tempPath, targetPath)
          resolvedCache.set(normalized, targetPath)
          return targetPath
        } catch {
          // 拷贝失败时直接使用临时文件路径
        }
      }
      resolvedCache.set(normalized, tempPath)
      return tempPath
    }

    if (fs && targetPath) {
      const localPath = await downloadViaArrayBuffer(normalized, fs, targetPath)
      if (localPath) {
        resolvedCache.set(normalized, localPath)
        return localPath
      }
    }

    return ''
  })().finally(() => {
    inflightCache.delete(normalized)
  })

  inflightCache.set(normalized, task)
  return task
}
