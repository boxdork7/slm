<!-- 首页：像素草原三标签聚合页 + 像素草原自定义底部导航栏模块 -->
<template>
  <view class="index-page">
    <!-- 草原首页独立占满一屏，不放入 scroll-view，彻底避免切换标签时被滚动带偏。 -->
    <view
      v-if="tabs[0].loaded"
      v-show="currentTab === 0"
      class="index-page__fixed"
      :class="{ 'index-page__panel--entering': enteringTab === 0 }"
    >
      <Shome ref="shomeRef" />
    </view>

    <!-- 牧场志独立滚动容器，与其他标签互不干扰，再次点击当前标签可平滑回顶。 -->
    <scroll-view
      v-if="tabs[1].loaded"
      v-show="currentTab === 1"
      class="index-page__scroll"
      :class="{ 'index-page__panel--entering': enteringTab === 1 }"
      scroll-y
      scroll-with-animation
      :show-scrollbar="false"
      :scroll-top="logScrollTop"
    >
      <RanchLog />
    </scroll-view>

    <!-- 我的页面独立滚动容器，滚动位置不会串到首页。 -->
    <scroll-view
      v-if="tabs[2].loaded"
      v-show="currentTab === 2"
      class="index-page__scroll"
      :class="{ 'index-page__panel--entering': enteringTab === 2 }"
      scroll-y
      scroll-with-animation
      :show-scrollbar="false"
      :scroll-top="scrollTopValue"
      @scroll="handleScroll"
    >
      <My />
    </scroll-view>

    <!-- 像素草原风格自定义底部导航栏模块 -->
    <RanchTabbar
      v-model="currentTab"
      :items="tabs"
      layout="hero-center"
      :period="atmospherePeriod"
      :is-grassland-scene="currentTab === 0"
      :is-logged-in="userStore.isLoggedIn"
      :checked-in="Boolean(ranchStore.checkInStatus?.checkedIn)"
      :checked-out="Boolean(ranchStore.checkInStatus?.checkedOut)"
      :off-work-due="isOffWorkDue"
      :streak-days="currentStreakDays"
      @change="handleTabChange"
      @reselect="handleTabReselect"
    />

    <!-- 顶层新用户领养弹窗：挂载于 scroll-view 之外，避免真机裁切与滚动穿透 -->
    <AnimalAdoptModal
      v-model="ranchStore.adoptModalVisible"
      :pending-check-in="ranchStore.adoptPendingCheckIn"
      @adopted="handleAnimalAdopted"
      @skip="handleAdoptSkip"
    />

    <!-- 顶层上下班时间设置弹窗：进草原前定好班次，也支持随时在首页/我的修改 -->
    <WorkScheduleModal
      v-model="ranchStore.workScheduleModalVisible"
      :pending-check-in="ranchStore.workSchedulePendingCheckIn"
      :initial-start-time="ranchStore.checkInStatus?.workStartTime"
      :initial-end-time="ranchStore.checkInStatus?.workEndTime"
      :initial-reminder-enabled="ranchStore.checkInStatus?.reminderEnabled !== false"
      @saved="handleWorkScheduleSaved"
      @cancel="handleWorkScheduleCancel"
    />

    <!-- 顶层下班温柔询问弹窗：到达下班时间跨标签页亲切询问是否下班并一键打卡 -->
    <OffWorkReminderModal
      v-model="ranchStore.offWorkModalVisible"
      :status="ranchStore.checkInStatus"
      @checked-out="handleOffWorkCheckedOut"
      @snooze="handleOffWorkSnooze"
      @dismiss="handleOffWorkDismiss"
    />
  </view>
</template>

<script lang="ts" setup>
import type { CheckInStatusVo, UserAnimalVo, WorkScheduleVo } from '@/api/app/checkIn/checkInTypes'
import AnimalAdoptModal from '@/components/ranch/AnimalAdoptModal.vue'
import OffWorkReminderModal from '@/components/ranch/OffWorkReminderModal.vue'
import RanchTabbar from '@/components/ranch/RanchTabbar.vue'
import WorkScheduleModal from '@/components/ranch/WorkScheduleModal.vue'
import My from '@/components/tabbar/My.vue'
import RanchLog from '@/components/tabbar/RanchLog.vue'
import Shome from '@/components/tabbar/Shome.vue'
import { useRanchStore } from '@/stores/modules/ranch'
import { resolveRanchScene } from '@/utils/ranchMood'
import { evaluateWorkShift, shouldTriggerOffWorkPrompt } from '@/utils/ranchWorkSchedule'

/** 分享功能 */
const { handleShareAppMessage, handleShareTimeline } = useShare()
defineExpose({
  onShareAppMessage: handleShareAppMessage,
  onShareTimeline: handleShareTimeline,
})

/**
 * 组件属性定义
 * @param tab - 初始显示的标签页标识（从路由参数传入）
 */
const props = defineProps<{
  tab?: string
}>()

const tabbarStore = useTabbarStore()
const userStore = useUserStore()
const ranchStore = useRanchStore()
const { currentTab, tabs } = storeToRefs(tabbarStore)

const shomeRef = ref<{
  continueCheckInAfterAdopt: () => Promise<void>
  continueCheckInAfterSchedule: () => Promise<void>
  markAdoptSkipped: () => void
} | null>(null)

const atmosphereTick = ref(Date.now())
const atmospherePeriod = computed(() => {
  return resolveRanchScene(ranchStore.scenePreference, new Date(atmosphereTick.value)).period
})
const logScrollTop = ref<number | undefined>(undefined)
const enteringTab = ref<number | null>(null)

const currentStreakDays = computed(() => {
  return ranchStore.checkInStatus?.streakDays ?? ranchStore.summary?.currentStreak ?? 0
})

const isOffWorkDue = computed(() => {
  const status = ranchStore.checkInStatus
  if (!userStore.isLoggedIn || !status?.checkedIn || status.checkedOut) return false
  return evaluateWorkShift({
    checkedIn: status.checkedIn,
    checkedOut: status.checkedOut,
    checkInDate: status.checkInDate,
    checkInTime: status.checkInTime,
    checkOutTime: status.checkOutTime,
    workStartTime: status.workStartTime,
    workEndTime: status.workEndTime,
    workScheduleConfigured: status.workScheduleConfigured,
    now: new Date(atmosphereTick.value),
  }).phase === 'off_work_due'
})

let atmosphereTimer: ReturnType<typeof setInterval> | undefined
let enterTimer: ReturnType<typeof setTimeout> | undefined

function checkOffWorkReminder() {
  if (
    ranchStore.adoptModalVisible
    || ranchStore.workScheduleModalVisible
    || ranchStore.offWorkModalVisible
  ) {
    return
  }
  const status = ranchStore.checkInStatus
  if (
    shouldTriggerOffWorkPrompt({
      isLoggedIn: userStore.isLoggedIn,
      checkedIn: status?.checkedIn,
      checkedOut: status?.checkedOut,
      checkInDate: status?.checkInDate,
      checkInTime: status?.checkInTime,
      checkOutTime: status?.checkOutTime,
      workStartTime: status?.workStartTime,
      workEndTime: status?.workEndTime,
      workScheduleConfigured: status?.workScheduleConfigured,
      reminderEnabled: status?.reminderEnabled,
      snoozeUntilMs: ranchStore.offWorkSnoozeUntilMs,
      dismissedDate: ranchStore.offWorkDismissedDate,
      now: new Date(atmosphereTick.value),
    })
  ) {
    ranchStore.openOffWorkModal()
  }
}

function refreshAtmospherePeriod() {
  atmosphereTick.value = Date.now()
  checkOffWorkReminder()
}

function playTabEnterEffect(index: number) {
  enteringTab.value = index
  if (enterTimer) clearTimeout(enterTimer)
  enterTimer = setTimeout(() => {
    enteringTab.value = null
  }, 260)
}

const handleTabChange = (index: number) => {
  tabbarStore.toTab(index)
}

watch(currentTab, (nextIndex, prevIndex) => {
  if (nextIndex !== prevIndex) {
    playTabEnterEffect(nextIndex)
  }
})

const scrollManager = useScroll()
const { scrollTopValue, handleScroll } = scrollManager.createScrollViewHandler()

/** 再次点击当前激活的列表标签时平滑滚动回顶部 */
const handleTabReselect = (index: number) => {
  if (index === 1) {
    logScrollTop.value = 1
    nextTick(() => {
      logScrollTop.value = 0
      setTimeout(() => {
        logScrollTop.value = undefined
      }, 360)
    })
    return
  }
  if (index === 2) {
    scrollManager.scrollToTop(300)
  }
}

function startAtmosphereTimer() {
  stopAtmosphereTimer()
  atmosphereTimer = setInterval(refreshAtmospherePeriod, 30000)
}

function stopAtmosphereTimer() {
  if (atmosphereTimer) {
    clearInterval(atmosphereTimer)
    atmosphereTimer = undefined
  }
}

async function handleAnimalAdopted(animal: UserAnimalVo) {
  const shouldContinueCheckIn = ranchStore.adoptPendingCheckIn
  ranchStore.closeAdoptModal()
  if (ranchStore.checkInStatus) {
    ranchStore.setCheckInStatus({
      ...ranchStore.checkInStatus,
      animal,
      animalBound: true,
    })
  }
  ranchStore.bumpVersion()
  if (shouldContinueCheckIn) {
    await shomeRef.value?.continueCheckInAfterAdopt()
  }
}

function handleAdoptSkip() {
  ranchStore.closeAdoptModal()
  shomeRef.value?.markAdoptSkipped()
}

async function handleWorkScheduleSaved(schedule: WorkScheduleVo) {
  const shouldContinueCheckIn = ranchStore.workSchedulePendingCheckIn
  ranchStore.applyWorkSchedule(schedule)
  ranchStore.closeWorkScheduleModal()
  ranchStore.bumpVersion()
  if (shouldContinueCheckIn) {
    await shomeRef.value?.continueCheckInAfterSchedule()
  } else {
    atmosphereTick.value = Date.now()
    checkOffWorkReminder()
  }
}

function handleWorkScheduleCancel() {
  ranchStore.closeWorkScheduleModal()
}

function handleOffWorkCheckedOut(status: CheckInStatusVo) {
  ranchStore.setCheckInStatus(status)
  ranchStore.closeOffWorkModal()
  ranchStore.bumpVersion()
}

function handleOffWorkSnooze(minutes: number) {
  ranchStore.snoozeOffWorkReminder(minutes)
}

function handleOffWorkDismiss() {
  ranchStore.dismissOffWorkReminderForToday(ranchStore.checkInStatus?.checkInDate)
}

watch(
  () => ranchStore.checkInStatus,
  () => {
    atmosphereTick.value = Date.now()
    checkOffWorkReminder()
  },
)

onMounted(() => {
  tabbarStore.toTab(props.tab)
  refreshAtmospherePeriod()
  startAtmosphereTimer()
})

onShow(() => {
  refreshAtmospherePeriod()
  startAtmosphereTimer()
})

onHide(() => {
  stopAtmosphereTimer()
})

onBeforeUnmount(() => {
  stopAtmosphereTimer()
  if (enterTimer) {
    clearTimeout(enterTimer)
  }
})
</script>

<style lang="scss" scoped>
.index-page {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background: #faf5e8;
}

.index-page__fixed {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.index-page__scroll {
  width: 100%;
  height: 100vh;
}

.index-page__panel--entering {
  animation: index-tab-enter 0.24s cubic-bezier(0.22, 1, 0.36, 1);
}

@keyframes index-tab-enter {
  0% {
    opacity: 0.72;
    transform: translate3d(0, 14rpx, 0);
  }
  100% {
    opacity: 1;
    transform: translate3d(0, 0, 0);
  }
}
</style>
