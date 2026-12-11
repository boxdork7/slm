// 草原打卡跨标签页共享状态
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { CheckInRegionStatVo, CheckInStatusVo, RanchSummaryVo, WorkScheduleVo } from '@/api/app/checkIn/checkInTypes'
import { isRanchSceneId, type RanchScenePreference } from '@/utils/ranchMood'
import { DEFAULT_OFF_WORK_SNOOZE_MINUTES, formatShanghaiDate } from '@/utils/ranchWorkSchedule'

const RANCH_MODULE = 'ranch'
const SCENE_STORAGE_KEY = 'ranch_scene_preference'
const OFF_WORK_REMINDER_STORAGE_KEY = 'ranch_off_work_reminder_state'

interface OffWorkReminderLocalState {
  dismissedDate: string
  snoozeUntilMs: number
}

function loadOffWorkReminderState(): OffWorkReminderLocalState {
  try {
    const raw = uni.getStorageSync(OFF_WORK_REMINDER_STORAGE_KEY)
    if (raw && typeof raw === 'object') {
      return {
        dismissedDate: typeof raw.dismissedDate === 'string' ? raw.dismissedDate : '',
        snoozeUntilMs: typeof raw.snoozeUntilMs === 'number' ? raw.snoozeUntilMs : 0,
      }
    }
  } catch {
    // 忽略本地存储读取异常
  }
  return { dismissedDate: '', snoozeUntilMs: 0 }
}

function saveOffWorkReminderState(state: OffWorkReminderLocalState) {
  try {
    uni.setStorageSync(OFF_WORK_REMINDER_STORAGE_KEY, state)
  } catch {
    // 忽略本地存储写入异常
  }
}

function loadSavedScenePreference(): RanchScenePreference {
  try {
    const saved = uni.getStorageSync(SCENE_STORAGE_KEY)
    if (saved === 'auto' || isRanchSceneId(saved)) {
      return saved
    }
  } catch {
    // 忽略本地存储读取异常，默认跟随上海时辰
  }
  return 'auto'
}

export const useRanchStore = defineStore(RANCH_MODULE, () => {
  /** 本人今日打卡状态 */
  const checkInStatus = ref<CheckInStatusVo | null>(null)
  /** 当前草原首页正在浏览的区域（允许打卡后去其他省份串门） */
  const viewingRegionId = ref('public')
  /** 今日区域人气统计缓存 */
  const regionStats = ref<CheckInRegionStatVo[]>([])
  /** 个人牧场档案总览缓存 */
  const summary = ref<RanchSummaryVo | null>(null)
  /** 跨页跳转指定的目标区域，Shome 激活后自动消费 */
  const pendingVisitRegionId = ref<string | null>(null)
  /** 数据变更版本号，用于通知其他标签页按需刷新 */
  const version = ref(0)
  /** 跨标签共享的新用户动物领养弹窗开关（由 index.vue 顶层托管，避开 scroll-view 裁切） */
  const adoptModalVisible = ref(false)
  /** 领养完成后是否自动继续执行开闸打卡 */
  const adoptPendingCheckIn = ref(false)
  /** 跨标签共享的上下班时间设置弹窗开关 */
  const workScheduleModalVisible = ref(false)
  /** 上下班时间保存完成后是否自动继续开闸打卡 */
  const workSchedulePendingCheckIn = ref(false)
  /** 跨标签共享的「到达下班时间亲切询问」弹窗开关 */
  const offWorkModalVisible = ref(false)
  /** 本地下班提醒暂缓与今日静音状态 */
  const initialReminderState = loadOffWorkReminderState()
  const offWorkDismissedDate = ref(initialReminderState.dismissedDate)
  const offWorkSnoozeUntilMs = ref(initialReminderState.snoozeUntilMs)
  /** 草原背景天色偏好：auto 随上海时辰自动切换，或手动锁定 8 套像素主题之一 */
  const scenePreference = ref<RanchScenePreference>(loadSavedScenePreference())

  const setScenePreference = (pref: RanchScenePreference) => {
    scenePreference.value = pref
    try {
      uni.setStorageSync(SCENE_STORAGE_KEY, pref)
    } catch {
      // 忽略本地存储写入异常
    }
  }

  const setCheckInStatus = (status: CheckInStatusVo | null) => {
    checkInStatus.value = status
  }

  const setViewingRegion = (regionId: string) => {
    viewingRegionId.value = regionId || 'public'
  }

  const setRegionStats = (stats: CheckInRegionStatVo[]) => {
    regionStats.value = stats
  }

  const setSummary = (data: RanchSummaryVo | null) => {
    summary.value = data
  }

  /** 请求草原首页切换到指定区域进行串门浏览。 */
  const requestVisitRegion = (regionId: string) => {
    pendingVisitRegionId.value = regionId || 'public'
    viewingRegionId.value = regionId || 'public'
  }

  const consumePendingVisitRegion = (): string | null => {
    const target = pendingVisitRegionId.value
    pendingVisitRegionId.value = null
    return target
  }

  const bumpVersion = () => {
    version.value += 1
  }

  const openAdoptModal = (pendingCheckIn = false) => {
    adoptPendingCheckIn.value = pendingCheckIn
    adoptModalVisible.value = true
  }

  const closeAdoptModal = () => {
    adoptModalVisible.value = false
    adoptPendingCheckIn.value = false
  }

  const openWorkScheduleModal = (pendingCheckIn = false) => {
    workSchedulePendingCheckIn.value = pendingCheckIn
    workScheduleModalVisible.value = true
  }

  const closeWorkScheduleModal = () => {
    workScheduleModalVisible.value = false
    workSchedulePendingCheckIn.value = false
  }

  const applyWorkSchedule = (schedule: WorkScheduleVo) => {
    if (checkInStatus.value) {
      checkInStatus.value = {
        ...checkInStatus.value,
        workScheduleConfigured: schedule.configured,
        workStartTime: schedule.workStartTime,
        workEndTime: schedule.workEndTime,
        reminderEnabled: schedule.reminderEnabled,
      }
    }
    // 用户重新调整下班时间或开启提醒时，清除当日静音与暂缓状态，按新时间重新生效
    if (schedule.reminderEnabled) {
      clearOffWorkReminderState()
    }
  }

  const openOffWorkModal = () => {
    offWorkModalVisible.value = true
  }

  const closeOffWorkModal = () => {
    offWorkModalVisible.value = false
  }

  const snoozeOffWorkReminder = (minutes = DEFAULT_OFF_WORK_SNOOZE_MINUTES) => {
    const until = Date.now() + Math.max(1, minutes) * 60000
    offWorkSnoozeUntilMs.value = until
    offWorkModalVisible.value = false
    saveOffWorkReminderState({
      dismissedDate: offWorkDismissedDate.value,
      snoozeUntilMs: until,
    })
  }

  const dismissOffWorkReminderForToday = (dateStr?: string | null) => {
    const targetDate = dateStr || checkInStatus.value?.checkInDate || formatShanghaiDate()
    offWorkDismissedDate.value = targetDate
    offWorkSnoozeUntilMs.value = 0
    offWorkModalVisible.value = false
    saveOffWorkReminderState({
      dismissedDate: targetDate,
      snoozeUntilMs: 0,
    })
  }

  const clearOffWorkReminderState = () => {
    offWorkDismissedDate.value = ''
    offWorkSnoozeUntilMs.value = 0
    saveOffWorkReminderState({ dismissedDate: '', snoozeUntilMs: 0 })
  }

  /** 退出登录或会话失效时清空跨标签缓存，防止旧账号徽标残留。 */
  const reset = () => {
    checkInStatus.value = null
    viewingRegionId.value = 'public'
    regionStats.value = []
    summary.value = null
    pendingVisitRegionId.value = null
    adoptModalVisible.value = false
    adoptPendingCheckIn.value = false
    workScheduleModalVisible.value = false
    workSchedulePendingCheckIn.value = false
    offWorkModalVisible.value = false
    clearOffWorkReminderState()
    version.value += 1
  }

  return {
    checkInStatus,
    viewingRegionId,
    regionStats,
    summary,
    pendingVisitRegionId,
    version,
    adoptModalVisible,
    adoptPendingCheckIn,
    workScheduleModalVisible,
    workSchedulePendingCheckIn,
    offWorkModalVisible,
    offWorkDismissedDate,
    offWorkSnoozeUntilMs,
    scenePreference,
    setCheckInStatus,
    setViewingRegion,
    setRegionStats,
    setSummary,
    setScenePreference,
    requestVisitRegion,
    consumePendingVisitRegion,
    bumpVersion,
    openAdoptModal,
    closeAdoptModal,
    openWorkScheduleModal,
    closeWorkScheduleModal,
    applyWorkSchedule,
    openOffWorkModal,
    closeOffWorkModal,
    snoozeOffWorkReminder,
    dismissOffWorkReminderForToday,
    clearOffWorkReminderState,
    reset,
  }
})
