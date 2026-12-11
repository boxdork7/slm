// 牛马打卡上下班时间校验、班次倒计时与下班温柔提醒计算（统一按上海时区 UTC+8）

export const DEFAULT_WORK_START_TIME = '09:00'
export const DEFAULT_WORK_END_TIME = '18:00'
export const DEFAULT_OFF_WORK_SNOOZE_MINUTES = 30

const TIME_HHMM_REGEX = /^([01]\d|2[0-3]):([0-5]\d)$/
const SHANGHAI_OFFSET_MS = 8 * 3600 * 1000
const MINUTES_PER_DAY = 24 * 60

export interface WorkSchedulePreset {
  id: string
  label: string
  startTime: string
  endTime: string
}

/** 常见打工人班次快捷预设。 */
export const WORK_SCHEDULE_PRESETS: WorkSchedulePreset[] = [
  { id: '9-18', label: '早九晚六', startTime: '09:00', endTime: '18:00' },
  { id: '930-1830', label: '9:30-18:30', startTime: '09:30', endTime: '18:30' },
  { id: '830-1730', label: '8:30-17:30', startTime: '08:30', endTime: '17:30' },
  { id: '10-19', label: '早十晚七', startTime: '10:00', endTime: '19:00' },
  { id: '8-17', label: '早八晚五', startTime: '08:00', endTime: '17:00' },
]

export type WorkShiftPhase = 'unconfigured' | 'not_checked_in' | 'working' | 'off_work_due' | 'checked_out'

export interface WorkShiftEvaluation {
  phase: WorkShiftPhase
  /** 是否为跨日班次（如下班时间早于上班时间，例如 22:00 - 06:00）。 */
  isCrossDay: boolean
  /** 距离下班的剩余分钟数（仅 working 阶段 > 0）。 */
  remainingMinutes: number
  /** 已超过下班时间的分钟数（仅 off_work_due 阶段 >= 0）。 */
  overtimeMinutes: number
  /** HUD / 卡片紧凑状态文案。 */
  statusText: string
  /** 已下班时的当日上工时长文案（如 9小时03分）。 */
  workedDurationText: string
  /** 目标下班时间戳（UTC 毫秒）。 */
  offWorkAtMs: number | null
}

export interface OffWorkPromptCopy {
  title: string
  subtitle: string
  message: string
  confirmLabel: string
  snoozeLabel: string
}

/** 解析 HH:mm 为当天分钟数（0~1439），格式非法返回 null。 */
export function parseTimeToMinutes(value?: string | null): number | null {
  if (!value) return null
  const match = TIME_HHMM_REGEX.exec(value.trim())
  if (!match) return null
  return Number(match[1]) * 60 + Number(match[2])
}

/** 校验上下班时间是否均为合法 HH:mm 且两者不相同。 */
export function isValidWorkSchedule(startTime?: string | null, endTime?: string | null): boolean {
  const start = parseTimeToMinutes(startTime)
  const end = parseTimeToMinutes(endTime)
  return start !== null && end !== null && start !== end
}

/** 计算单日班次时长（分钟），支持跨日夜班。 */
export function getShiftDurationMinutes(startTime?: string | null, endTime?: string | null): number | null {
  const start = parseTimeToMinutes(startTime)
  const end = parseTimeToMinutes(endTime)
  if (start === null || end === null || start === end) return null
  return end > start ? end - start : MINUTES_PER_DAY - start + end
}

/** 将分钟数格式化为中文时长（如 9小时 / 8小时30分 / 15分钟）。 */
export function formatMinutesChinese(totalMinutes: number): string {
  const safe = Math.max(0, Math.floor(totalMinutes))
  const hours = Math.floor(safe / 60)
  const mins = safe % 60
  if (hours > 0 && mins > 0) {
    return `${hours}小时${mins}分`
  }
  if (hours > 0) {
    return `${hours}小时`
  }
  return `${Math.max(1, mins)}分钟`
}

/** 格式化班次时长摘要，兼容跨日夜班标记。 */
export function formatWorkScheduleSummary(startTime?: string | null, endTime?: string | null): string {
  const start = parseTimeToMinutes(startTime)
  const end = parseTimeToMinutes(endTime)
  if (start === null || end === null || start === end) {
    return '请选择上下班时间'
  }
  const duration = end > start ? end - start : MINUTES_PER_DAY - start + end
  const crossDayPrefix = end < start ? '次日下班 · ' : ''
  return `${crossDayPrefix}班次 ${formatMinutesChinese(duration)}`
}

/** 解析上海时区日期时间字符串（yyyy-MM-dd HH:mm:ss）为 UTC 毫秒时间戳。 */
export function parseShanghaiDateTime(dateTimeStr?: string | null): number | null {
  if (!dateTimeStr) return null
  const trimmed = dateTimeStr.trim()
  const match = /^(\d{4})-(\d{2})-(\d{2})(?:[ T](\d{2}):(\d{2})(?::(\d{2}))?)?$/.exec(trimmed)
  if (!match) {
    const parsed = Date.parse(trimmed)
    return Number.isNaN(parsed) ? null : parsed
  }
  const year = Number(match[1])
  const month = Number(match[2])
  const day = Number(match[3])
  const hour = Number(match[4] || 0)
  const minute = Number(match[5] || 0)
  const second = Number(match[6] || 0)
  return Date.UTC(year, month - 1, day, hour, minute, second) - SHANGHAI_OFFSET_MS
}

/** 解析上海时区日期字符串（yyyy-MM-dd）与 HH:mm 组合为 UTC 毫秒时间戳。 */
export function buildShanghaiDateTimeMs(dateStr: string, hhmm: string, dayOffset = 0): number | null {
  const dateMatch = /^(\d{4})-(\d{2})-(\d{2})$/.exec(dateStr.trim())
  const mins = parseTimeToMinutes(hhmm)
  if (!dateMatch || mins === null) return null
  const year = Number(dateMatch[1])
  const month = Number(dateMatch[2])
  const day = Number(dateMatch[3]) + dayOffset
  const hour = Math.floor(mins / 60)
  const minute = mins % 60
  return Date.UTC(year, month - 1, day, hour, minute, 0) - SHANGHAI_OFFSET_MS
}

/** 获取指定时刻对应的上海日期字符串（yyyy-MM-dd）。 */
export function formatShanghaiDate(now: Date = new Date()): string {
  const shanghai = new Date(now.getTime() + SHANGHAI_OFFSET_MS)
  const y = shanghai.getUTCFullYear()
  const m = String(shanghai.getUTCMonth() + 1).padStart(2, '0')
  const d = String(shanghai.getUTCDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

/** 提取 yyyy-MM-dd HH:mm:ss 中的 HH:mm。 */
export function extractTimeHm(dateTimeStr?: string | null): string {
  if (!dateTimeStr) return ''
  const match = /\b(\d{2}:\d{2})/.exec(dateTimeStr)
  return match ? match[1] : ''
}

/** 评估当前班次进度与下班状态。 */
export function evaluateWorkShift(options: {
  checkedIn?: boolean
  checkedOut?: boolean
  checkInDate?: string | null
  checkInTime?: string | null
  checkOutTime?: string | null
  workStartTime?: string | null
  workEndTime?: string | null
  workScheduleConfigured?: boolean
  now?: Date
}): WorkShiftEvaluation {
  const now = options.now ?? new Date()
  const startMin = parseTimeToMinutes(options.workStartTime)
  const endMin = parseTimeToMinutes(options.workEndTime)
  const configured = Boolean(options.workScheduleConfigured && startMin !== null && endMin !== null && startMin !== endMin)
  const isCrossDay = configured && endMin! < startMin!

  if (options.checkedIn && options.checkedOut) {
    const startMs = parseShanghaiDateTime(options.checkInTime)
    const outMs = parseShanghaiDateTime(options.checkOutTime)
    let workedDurationText = ''
    if (startMs !== null && outMs !== null && outMs >= startMs) {
      const workedMinutes = Math.max(1, Math.round((outMs - startMs) / 60000))
      workedDurationText = formatMinutesChinese(workedMinutes)
    }
    const outHm = extractTimeHm(options.checkOutTime)
    return {
      phase: 'checked_out',
      isCrossDay,
      remainingMinutes: 0,
      overtimeMinutes: 0,
      statusText: outHm ? `今日 ${outHm} 已下班` : '今日已下班',
      workedDurationText,
      offWorkAtMs: null,
    }
  }

  if (!configured) {
    return {
      phase: 'unconfigured',
      isCrossDay: false,
      remainingMinutes: 0,
      overtimeMinutes: 0,
      statusText: '未设置上下班时间',
      workedDurationText: '',
      offWorkAtMs: null,
    }
  }

  if (!options.checkedIn) {
    return {
      phase: 'not_checked_in',
      isCrossDay,
      remainingMinutes: 0,
      overtimeMinutes: 0,
      statusText: `${options.workStartTime} - ${options.workEndTime}`,
      workedDurationText: '',
      offWorkAtMs: null,
    }
  }

  const baseDate = options.checkInDate || formatShanghaiDate(now)
  const offWorkAtMs = buildShanghaiDateTimeMs(baseDate, options.workEndTime!, isCrossDay ? 1 : 0)
  if (offWorkAtMs === null) {
    return {
      phase: 'unconfigured',
      isCrossDay,
      remainingMinutes: 0,
      overtimeMinutes: 0,
      statusText: '未设置上下班时间',
      workedDurationText: '',
      offWorkAtMs: null,
    }
  }

  const diffMs = offWorkAtMs - now.getTime()
  if (diffMs > 0) {
    const remainingMinutes = Math.ceil(diffMs / 60000)
    return {
      phase: 'working',
      isCrossDay,
      remainingMinutes,
      overtimeMinutes: 0,
      statusText: `距下班 ${formatMinutesChinese(remainingMinutes)}`,
      workedDurationText: '',
      offWorkAtMs,
    }
  }

  const overtimeMinutes = Math.floor(Math.abs(diffMs) / 60000)
  return {
    phase: 'off_work_due',
    isCrossDay,
    remainingMinutes: 0,
    overtimeMinutes,
    statusText: overtimeMinutes >= 1 ? `已到点 · 加班 ${formatMinutesChinese(overtimeMinutes)}` : '已到下班时间啦',
    workedDurationText: '',
    offWorkAtMs,
  }
}

/** 判断当前时刻是否应当弹出「亲切询问是否下班」提醒。 */
export function shouldTriggerOffWorkPrompt(options: {
  isLoggedIn: boolean
  checkedIn?: boolean
  checkedOut?: boolean
  checkInDate?: string | null
  checkInTime?: string | null
  checkOutTime?: string | null
  workStartTime?: string | null
  workEndTime?: string | null
  workScheduleConfigured?: boolean
  reminderEnabled?: boolean
  snoozeUntilMs?: number
  dismissedDate?: string | null
  now?: Date
}): boolean {
  if (!options.isLoggedIn || !options.checkedIn || options.checkedOut) {
    return false
  }
  if (options.reminderEnabled === false) {
    return false
  }
  const now = options.now ?? new Date()
  const todayKey = options.checkInDate || formatShanghaiDate(now)
  if (options.dismissedDate && options.dismissedDate === todayKey) {
    return false
  }
  if (options.snoozeUntilMs && now.getTime() < options.snoozeUntilMs) {
    return false
  }
  const evalResult = evaluateWorkShift(options)
  return evalResult.phase === 'off_work_due'
}

/** 生成下班提醒弹窗的亲切关怀文案。 */
export function getOffWorkPromptCopy(options: {
  animalName?: string | null
  workEndTime?: string | null
  overtimeMinutes?: number
}): OffWorkPromptCopy {
  const companion = options.animalName?.trim() || '草原小伙伴'
  const endTime = options.workEndTime || DEFAULT_WORK_END_TIME
  const overtime = Math.max(0, Math.floor(options.overtimeMinutes || 0))

  if (overtime >= 60) {
    return {
      title: `已经加班 ${formatMinutesChinese(overtime)} 啦，准备下班了吗？`,
      subtitle: `原定下班时间 ${endTime} · 草原的星星都亮了`,
      message: `你的「${companion}」端来一杯热腾腾的温水，工作做不完明天再继续，现在要打下班卡早点回去休息吗？`,
      confirmLabel: '下班啦，立即打卡',
      snoozeLabel: '再忙30分钟再问我',
    }
  }

  if (overtime >= 15) {
    return {
      title: `已过 ${endTime} 下班点 ${formatMinutesChinese(overtime)}，收工了吗？`,
      subtitle: '辛苦搬砖一整天 · 记得给自己放个假',
      message: `你的「${companion}」已经收拾好小包在牧场门口张望啦，手头的事情忙完的话，现在打个下班卡回家吧？`,
      confirmLabel: '下班啦，立即打卡',
      snoozeLabel: '还在收尾，30分钟后再问',
    }
  }

  return {
    title: `到 ${endTime} 下班时间啦，今天下班了吗？`,
    subtitle: '牛马草原 · 温柔下班打卡提醒',
    message: `你的「${companion}」正在草原门口挥手等你呢，认真搬砖一整天辛苦啦，现在要打个下班卡开启快乐下班时光吗？`,
    confirmLabel: '下班啦，立即打卡',
    snoozeLabel: '还在忙，30分钟后再问我',
  }
}
