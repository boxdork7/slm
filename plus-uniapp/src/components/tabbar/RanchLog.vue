<!-- 牧场志：上工日历、成就勋章、草原人气与动物图鉴 -->
<template>
  <view class="ranch-log" :style="{ paddingTop: `${topSafePx}px` }">
    <view class="ranch-log__header">
      <view class="ranch-log__title-row">
        <image class="ranch-log__title-icon" :src="RANCH_ICONS.calendarCheck" mode="aspectFit" />
        <view>
          <text class="ranch-log__title">牧场志</text>
          <text class="ranch-log__subtitle">记录每一次踏入草原的认真上工</text>
        </view>
      </view>

      <!-- 暖色分段切换 -->
      <view class="ranch-log__tabs">
        <view
          v-for="tab in SUB_TABS"
          :key="tab.key"
          class="ranch-log__tab"
          :class="{ 'ranch-log__tab--active': activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          <text class="ranch-log__tab-text">{{ tab.label }}</text>
        </view>
      </view>
    </view>

    <!-- 未登录或错误提示（提示条而非整页阻塞，保证日历视图始终可见） -->
    <view v-if="!userStore.isLoggedIn" class="ranch-log__card ranch-log__error">
      <text class="ranch-log__error-text">当前已退出登录，登录后即可查看上工日历、成就勋章与牧场图鉴</text>
      <wd-button
        size="small"
        type="primary"
        custom-style="background:linear-gradient(180deg,#5BA255 0%,#3E7D3C 100%);border:none;color:#FFF8DF;"
        @click="handleLogin"
      >
        立即登录
      </wd-button>
    </view>
    <view v-else-if="errorMessage" class="ranch-log__card ranch-log__error">
      <text class="ranch-log__error-text">{{ errorMessage }}</text>
      <wd-button size="small" plain custom-style="border-color:#8B5E34;color:#5C3A1E;" @click="loadAll">
        重新加载
      </wd-button>
    </view>

    <!-- 子页 1：上工日历与成就勋章 -->
    <view v-if="activeTab === 'calendar'">
      <!-- 顶部统计条 -->
      <view class="ranch-log__stats">
        <view class="ranch-log__stat">
          <text class="ranch-log__stat-val">{{ summary?.totalDays ?? 0 }}</text>
          <text class="ranch-log__stat-lbl">累计上工</text>
        </view>
        <view class="ranch-log__stat">
          <text class="ranch-log__stat-val ranch-log__stat-val--accent">{{ summary?.currentStreak ?? 0 }}</text>
          <text class="ranch-log__stat-lbl">当前连打</text>
        </view>
        <view class="ranch-log__stat">
          <text class="ranch-log__stat-val">{{ summary?.longestStreak ?? 0 }}</text>
          <text class="ranch-log__stat-lbl">最长连胜</text>
        </view>
        <view class="ranch-log__stat">
          <text class="ranch-log__stat-val ranch-log__stat-val--warm">{{ summary?.totalPatsReceived ?? 0 }}</text>
          <text class="ranch-log__stat-lbl">收获摸头</text>
        </view>
      </view>

      <!-- 月度打卡日历卡片 -->
      <view class="ranch-log__card">
        <view class="ranch-cal__header">
          <view class="ranch-cal__nav" @click="shiftMonth(-1)">
            <wd-icon name="chevron-left" size="28rpx" color="#5C3A1E" />
          </view>
          <view class="ranch-cal__month-box">
            <text class="ranch-cal__month-text">{{ currentYear }} 年 {{ currentMonth }} 月</text>
            <text class="ranch-cal__month-count">本月已打卡 {{ monthHistory.length }} 天</text>
          </view>
          <view
            class="ranch-cal__nav"
            :class="{ 'ranch-cal__nav--disabled': isCurrentMonth }"
            @click="shiftMonth(1)"
          >
            <wd-icon name="chevron-right" size="28rpx" :color="isCurrentMonth ? '#C8B89C' : '#5C3A1E'" />
          </view>
        </view>

        <view class="ranch-cal__weekdays">
          <text v-for="w in WEEKDAYS" :key="w" class="ranch-cal__weekday">{{ w }}</text>
        </view>

        <view class="ranch-cal__grid">
          <view
            v-for="cell in calendarCells"
            :key="cell.key"
            class="ranch-cal__cell"
            :class="{
              'ranch-cal__cell--empty': !cell.day,
              'ranch-cal__cell--checked': Boolean(cell.record),
              'ranch-cal__cell--today': cell.isToday,
              'ranch-cal__cell--selected': cell.dateStr && cell.dateStr === selectedDateStr,
            }"
            @click="selectCalendarCell(cell)"
          >
            <template v-if="cell.day">
              <text class="ranch-cal__day-num">{{ cell.day }}</text>
              <image
                v-if="cell.record"
                class="ranch-cal__stamp"
                :src="getMoodMeta(cell.record.moodCode).icon"
                mode="aspectFit"
              />
              <view v-else-if="cell.isToday" class="ranch-cal__today-dot" />
            </template>
          </view>
        </view>

        <!-- 选中日期的打卡详情 -->
        <view v-if="selectedRecord" class="ranch-cal__detail">
          <view class="ranch-cal__detail-left">
            <AnimalSprite
              :src="selectedRecord.spriteImg"
              :size="96"
              :frame-columns="selectedRecord.frameColumns"
              :frame-rows="selectedRecord.frameRows"
              :frame-interval="selectedRecord.frameInterval"
              direction="left"
            />
          </view>
          <view class="ranch-cal__detail-body">
            <view class="ranch-cal__detail-top">
              <text class="ranch-cal__detail-date">{{ selectedRecord.checkInDate }}</text>
              <text class="ranch-cal__detail-region">{{ selectedRecord.regionName }}</text>
            </view>
            <text class="ranch-cal__detail-meta">
              {{ selectedRecord.checkInTime?.slice(11, 16) || '--:--' }} 上工{{ selectedRecord.checkOutTime ? ` · ${selectedRecord.checkOutTime.slice(11, 16)} 下班` : '' }} · {{ getMoodMeta(selectedRecord.moodCode).label }} · 收获 {{ selectedRecord.patCount }} 次摸头
            </text>
            <text v-if="selectedRecord.moodNote" class="ranch-cal__detail-note">
              “{{ selectedRecord.moodNote }}”
            </text>
          </view>
        </view>
        <view v-else class="ranch-cal__empty-hint">
          <text class="ranch-cal__empty-hint-text">点击带像素印章的日期，回看当日上工记录</text>
        </view>
      </view>

      <!-- 牛马勋章墙 -->
      <view class="ranch-log__section-head">
        <text class="ranch-log__section-title">牛马勋章墙</text>
        <text class="ranch-log__section-sub">已解锁 {{ unlockedBadgeCount }} / {{ summary?.badges?.length ?? 0 }}</text>
      </view>
      <view class="ranch-badge-grid">
        <view
          v-for="badge in summary?.badges || []"
          :key="badge.code"
          class="ranch-badge-card"
          :class="{ 'ranch-badge-card--unlocked': badge.unlocked }"
        >
          <view class="ranch-badge-card__top">
            <image class="ranch-badge-card__icon" :src="getBadgeIconPath(badge.icon)" mode="aspectFit" />
            <text class="ranch-badge-card__status">{{ badge.unlocked ? '已点亮' : `${badge.current}/${badge.target}` }}</text>
          </view>
          <text class="ranch-badge-card__name">{{ badge.name }}</text>
          <text class="ranch-badge-card__desc">{{ badge.description }}</text>
        </view>
      </view>
    </view>

    <!-- 子页 2：今日草原人气榜（点击直达串门） -->
    <view v-if="activeTab === 'regions'">
      <view class="ranch-log__card">
        <view class="ranch-log__card-head">
          <text class="ranch-log__section-title">今日全国草原人气</text>
          <text class="ranch-log__section-sub">共 {{ totalOnlineWorkers }} 只牛马正在吃草</text>
        </view>
        <view class="ranch-region-list">
          <view
            v-for="(item, idx) in regionStats"
            :key="item.regionId"
            class="ranch-region-row"
            @click="visitGrassland(item.regionId)"
          >
            <view class="ranch-region-row__rank" :class="idx < 3 && item.todayCount > 0 ? 'ranch-region-row__rank--top' : ''">
              <text class="ranch-region-row__rank-text">{{ idx + 1 }}</text>
            </view>
            <view class="ranch-region-row__main">
              <view class="ranch-region-row__title-line">
                <text class="ranch-region-row__name">{{ item.regionName }}</text>
                <text v-if="item.checkedInHere" class="ranch-region-row__mine">我在这里</text>
              </view>
              <view class="ranch-region-row__bar-bg">
                <view
                  class="ranch-region-row__bar-fill"
                  :style="{ width: `${getRegionBarPercent(item.todayCount)}%` }"
                />
              </view>
            </view>
            <view class="ranch-region-row__right">
              <text class="ranch-region-row__count">{{ item.todayCount }} 只</text>
              <text class="ranch-region-row__go">去串门 →</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 子页 3：草原动物图鉴 -->
    <view v-if="activeTab === 'almanac'">
      <view class="ranch-log__section-head">
        <text class="ranch-log__section-title">草原食草牛马图鉴</text>
        <text class="ranch-log__section-sub">共 {{ almanac.length }} 种已开放物种</text>
      </view>
      <view class="ranch-almanac-grid">
        <view
          v-for="item in almanac"
          :key="item.id"
          class="ranch-almanac-card"
          :class="{ 'ranch-almanac-card--mine': item.isMine }"
        >
          <view v-if="item.isMine" class="ranch-almanac-card__ribbon">
            <text class="ranch-almanac-card__ribbon-text">我的专属</text>
          </view>
          <view class="ranch-almanac-card__stage">
            <AnimalSprite
              :src="item.spriteImg"
              :size="120"
              :frame-columns="item.frameColumns"
              :frame-rows="item.frameRows"
              :frame-interval="item.frameInterval"
              direction="left"
            />
          </view>
          <text class="ranch-almanac-card__name">{{ item.animalName }}</text>
          <text class="ranch-almanac-card__today">今日 {{ item.todayCount }} 只在岗</text>
          <text v-if="item.remark" class="ranch-almanac-card__remark">{{ item.remark }}</text>
        </view>
      </view>
    </view>

    <view class="ranch-log__bottom-spacer" />
  </view>
</template>

<script lang="ts" setup>
import type {
  AnimalAlmanacVo,
  CheckInHistoryVo,
  CheckInRegionStatVo,
  RanchSummaryVo,
} from '@/api/app/checkIn/checkInTypes'
import {
  getMyRanchSummary,
  listAnimalAlmanac,
  listMyCheckInHistory,
  listRegionStats,
} from '@/api/app/checkIn/checkInApi'
import AnimalSprite from '@/components/ranch/AnimalSprite.vue'
import { useRanchStore } from '@/stores/modules/ranch'
import PLATFORM from '@/utils/platform'
import { RANCH_ICONS, getBadgeIconPath, getMoodMeta } from '@/utils/ranchMood'
import { getRanchTopSafePx } from '@/utils/ranchSafeArea'
import { useToast } from '@/wd'

const topSafePx = getRanchTopSafePx(14)

type SubTabKey = 'calendar' | 'regions' | 'almanac'

interface CalendarCell {
  key: string
  day: number | null
  dateStr: string
  isToday: boolean
  record: CheckInHistoryVo | null
}

const SUB_TABS: Array<{ key: SubTabKey, label: string }> = [
  { key: 'calendar', label: '上工日历' },
  { key: 'regions', label: '草原人气' },
  { key: 'almanac', label: '动物图鉴' },
]

const WEEKDAYS = ['一', '二', '三', '四', '五', '六', '日']

const ranchStore = useRanchStore()
const tabbarStore = useTabbarStore()
const userStore = useUserStore()
const toast = useToast()

const activeTab = ref<SubTabKey>('calendar')
const loading = ref(false)
const errorMessage = ref('')
const summary = ref<RanchSummaryVo | null>(null)
const monthHistory = ref<CheckInHistoryVo[]>([])
const regionStats = ref<CheckInRegionStatVo[]>([])
const almanac = ref<AnimalAlmanacVo[]>([])
let lastLoadedVersion = -1

/** 获取上海时区（UTC+8）当前年月日，避免跨时区设备日历“今日”高亮错位。 */
function getShanghaiDateParts(now = new Date()) {
  const shanghaiMs = now.getTime() + (now.getTimezoneOffset() + 480) * 60000
  const d = new Date(shanghaiMs)
  return {
    year: d.getFullYear(),
    month: d.getMonth() + 1,
    day: d.getDate(),
  }
}

const initialShanghai = getShanghaiDateParts()
const todayTick = ref(0)
const currentYear = ref(initialShanghai.year)
const currentMonth = ref(initialShanghai.month)
const selectedDateStr = ref('')

const shanghaiToday = computed(() => {
  void todayTick.value
  return getShanghaiDateParts()
})

const todayStr = computed(() => {
  const { year, month, day } = shanghaiToday.value
  return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
})

const isCurrentMonth = computed(() => {
  const { year, month } = shanghaiToday.value
  return currentYear.value > year || (currentYear.value === year && currentMonth.value >= month)
})

const yearMonthParam = computed(() => `${currentYear.value}-${String(currentMonth.value).padStart(2, '0')}`)

const recordByDate = computed(() => {
  const map = new Map<string, CheckInHistoryVo>()
  for (const item of monthHistory.value) {
    map.set(item.checkInDate, item)
  }
  return map
})

const calendarCells = computed<CalendarCell[]>(() => {
  const firstDay = new Date(currentYear.value, currentMonth.value - 1, 1)
  const daysInMonth = new Date(currentYear.value, currentMonth.value, 0).getDate()
  // 周一作为每周第一列（0=周一 ... 6=周日）
  const leadingBlanks = (firstDay.getDay() + 6) % 7
  const cells: CalendarCell[] = []
  for (let i = 0; i < leadingBlanks; i++) {
    cells.push({ key: `blank-${i}`, day: null, dateStr: '', isToday: false, record: null })
  }
  for (let day = 1; day <= daysInMonth; day++) {
    const dateStr = `${yearMonthParam.value}-${String(day).padStart(2, '0')}`
    cells.push({
      key: dateStr,
      day,
      dateStr,
      isToday: dateStr === todayStr.value,
      record: recordByDate.value.get(dateStr) || null,
    })
  }
  return cells
})

const selectedRecord = computed(() => {
  if (!selectedDateStr.value) return null
  return recordByDate.value.get(selectedDateStr.value) || null
})

const unlockedBadgeCount = computed(() => (summary.value?.badges || []).filter((item) => item.unlocked).length)

const totalOnlineWorkers = computed(() => regionStats.value.reduce((sum, item) => sum + (item.todayCount || 0), 0))

const maxRegionCount = computed(() => Math.max(1, ...regionStats.value.map((item) => item.todayCount || 0)))

function getRegionBarPercent(count: number) {
  if (count <= 0) return 4
  return Math.max(12, Math.round((count / maxRegionCount.value) * 100))
}

function selectCalendarCell(cell: CalendarCell) {
  if (!cell.dateStr) return
  selectedDateStr.value = cell.dateStr
}

async function shiftMonth(offset: number) {
  if (offset > 0 && isCurrentMonth.value) return
  const d = new Date(currentYear.value, currentMonth.value - 1 + offset, 1)
  currentYear.value = d.getFullYear()
  currentMonth.value = d.getMonth() + 1
  selectedDateStr.value = ''
  monthHistory.value = []
  await loadMonthHistory()
}

async function loadMonthHistory() {
  if (!userStore.isLoggedIn) {
    monthHistory.value = []
    selectedDateStr.value = ''
    return
  }
  const [err, data] = await listMyCheckInHistory(yearMonthParam.value)
  if (err) {
    monthHistory.value = []
    toast.error(err.message || '月度记录加载失败，请重试')
    return
  }
  monthHistory.value = data || []
  if (monthHistory.value.length && !monthHistory.value.some((item) => item.checkInDate === selectedDateStr.value)) {
    selectedDateStr.value = monthHistory.value[monthHistory.value.length - 1].checkInDate
  }
}

async function handleLogin() {
  if (!PLATFORM.isMpWeixin) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  const [err] = await userStore.loginWithMiniapp()
  if (err) {
    toast.error(err.message || '登录失败，请重试')
    return
  }
  await userStore.fetchUserInfo(true)
  toast.success('欢迎回到草原')
}

async function loadAll(force = false) {
  errorMessage.value = ''
  todayTick.value += 1
  if (!userStore.isLoggedIn) {
    summary.value = null
    monthHistory.value = []
    regionStats.value = []
    almanac.value = []
    selectedDateStr.value = ''
    lastLoadedVersion = -1
    return
  }
  if (loading.value) return
  if (!force && lastLoadedVersion === ranchStore.version && summary.value) return
  loading.value = true
  try {
    const [sumErr, sumData] = await getMyRanchSummary()
    if (sumErr) {
      errorMessage.value = sumErr.message || '请先登录后查看牧场志'
      return
    }
    summary.value = sumData
    ranchStore.setSummary(sumData)

    const results = await Promise.all([
      listMyCheckInHistory(yearMonthParam.value),
      listRegionStats(),
      listAnimalAlmanac(),
    ])
    const histData = results[0][1]
    const statsData = results[1][1]
    const almanacData = results[2][1]
    if (histData) {
      monthHistory.value = histData
      if (histData.length && !histData.some((item) => item.checkInDate === selectedDateStr.value)) {
        selectedDateStr.value = histData[histData.length - 1].checkInDate
      }
    }
    if (statsData) {
      regionStats.value = statsData
      ranchStore.setRegionStats(statsData)
    }
    if (almanacData) {
      almanac.value = almanacData
    }
    lastLoadedVersion = ranchStore.version
  } finally {
    loading.value = false
  }
}

/** 从草原人气榜一键跳转至草原首页串门。 */
function visitGrassland(targetRegionId: string) {
  ranchStore.requestVisitRegion(targetRegionId)
  tabbarStore.toTab(0)
}

watch(
  [() => ranchStore.version, () => tabbarStore.currentTab],
  ([, tab]) => {
    if (tab === 1 && userStore.isLoggedIn) {
      loadAll()
    }
  },
)

watch(
  () => userStore.isLoggedIn,
  (loggedIn) => {
    if (!loggedIn) {
      loadAll(true)
      return
    }
    if (tabbarStore.currentTab === 1) {
      loadAll(true)
    }
  },
)

onShow(() => {
  todayTick.value += 1
  if (tabbarStore.currentTab === 1 && userStore.isLoggedIn) {
    loadAll()
  }
})

onMounted(() => {
  loadAll(true)
})
</script>

<style lang="scss" scoped>
.ranch-log {
  min-height: 100vh;
  background: #faf5e8;
  padding: 180rpx 28rpx 0;
  box-sizing: border-box;
}

.ranch-log__header {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-bottom: 24rpx;
}

.ranch-log__title-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.ranch-log__title-icon {
  width: 64rpx;
  height: 64rpx;
  image-rendering: pixelated;
}

.ranch-log__title {
  display: block;
  font-size: 40rpx;
  font-weight: 800;
  color: #3f2711;
}

.ranch-log__subtitle {
  display: block;
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #84694d;
}

.ranch-log__tabs {
  display: flex;
  padding: 8rpx;
  background: #efe4cc;
  border: 2rpx solid #dbc79f;
  border-radius: 999rpx;
}

.ranch-log__tab {
  flex: 1;
  height: 64rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ranch-log__tab--active {
  background: #4b8a46;
  box-shadow: 0 4rpx 10rpx rgba(48, 102, 46, 0.25);
}

.ranch-log__tab-text {
  font-size: 26rpx;
  font-weight: 700;
  color: #6b4b2a;
}

.ranch-log__tab--active .ranch-log__tab-text {
  color: #fff9e5;
}

.ranch-log__stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14rpx;
  margin-bottom: 24rpx;
}

.ranch-log__stat {
  padding: 20rpx 8rpx;
  background: #fffdf7;
  border: 2rpx solid #e3d2b0;
  border-radius: 20rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
}

.ranch-log__stat-val {
  font-size: 36rpx;
  font-weight: 800;
  color: #3f2711;
}

.ranch-log__stat-val--accent {
  color: #3e7b42;
}

.ranch-log__stat-val--warm {
  color: #d65a44;
}

.ranch-log__stat-lbl {
  font-size: 20rpx;
  color: #84694d;
}

.ranch-log__card {
  padding: 24rpx;
  background: #fffdf7;
  border: 3rpx solid #dfc89c;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 0 rgba(160, 125, 76, 0.14);
  margin-bottom: 28rpx;
}

.ranch-log__card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.ranch-log__error {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  padding: 40rpx 24rpx;
}

.ranch-log__error-text {
  font-size: 26rpx;
  color: #8c4a27;
}

.ranch-cal__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.ranch-cal__nav {
  width: 60rpx;
  height: 60rpx;
  border-radius: 16rpx;
  background: #f4ebd5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ranch-cal__nav--disabled {
  opacity: 0.42;
}

.ranch-cal__month-box {
  text-align: center;
}

.ranch-cal__month-text {
  display: block;
  font-size: 30rpx;
  font-weight: 800;
  color: #3f2711;
}

.ranch-cal__month-count {
  display: block;
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #4b8a46;
  font-weight: 600;
}

.ranch-cal__weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  margin-bottom: 10rpx;
}

.ranch-cal__weekday {
  text-align: center;
  font-size: 22rpx;
  color: #8e765a;
  font-weight: 600;
}

.ranch-cal__grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8rpx;
}

.ranch-cal__cell {
  height: 82rpx;
  border-radius: 14rpx;
  background: #faf5e8;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
  border: 2rpx solid transparent;
}

.ranch-cal__cell--empty {
  background: transparent;
}

.ranch-cal__cell--checked {
  background: #eaf5e6;
  border-color: #a6d09c;
}

.ranch-cal__cell--today {
  border-color: #df9e38;
}

.ranch-cal__cell--selected {
  border-color: #3e7b42;
  box-shadow: 0 0 0 3rpx rgba(62, 123, 66, 0.2);
}

.ranch-cal__day-num {
  font-size: 22rpx;
  font-weight: 600;
  color: #4c3318;
  line-height: 1;
}

.ranch-cal__stamp {
  width: 32rpx;
  height: 32rpx;
  image-rendering: pixelated;
}

.ranch-cal__today-dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: #df9e38;
}

.ranch-cal__detail {
  margin-top: 20rpx;
  padding: 16rpx;
  background: #f8f1df;
  border: 2rpx solid #e1cda3;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.ranch-cal__detail-left {
  width: 108rpx;
  height: 108rpx;
  border-radius: 16rpx;
  background: #d7efc1;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ranch-cal__detail-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.ranch-cal__detail-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.ranch-cal__detail-date {
  font-size: 26rpx;
  font-weight: 700;
  color: #3f2711;
}

.ranch-cal__detail-region {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 700;
  color: #3e7b42;
  background: #e5f4e1;
  padding: 7rpx 12rpx;
  border-radius: 999rpx;
  line-height: 1;
}

.ranch-cal__detail-meta {
  font-size: 22rpx;
  color: #7b5d3e;
}

.ranch-cal__detail-note {
  font-size: 22rpx;
  color: #4f2f12;
  font-style: italic;
}

.ranch-cal__empty-hint {
  margin-top: 18rpx;
  text-align: center;
}

.ranch-cal__empty-hint-text {
  font-size: 22rpx;
  color: #9b8368;
}

.ranch-log__section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.ranch-log__section-title {
  font-size: 30rpx;
  font-weight: 800;
  color: #3f2711;
}

.ranch-log__section-sub {
  font-size: 22rpx;
  color: #84694d;
}

.ranch-badge-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.ranch-badge-card {
  padding: 20rpx;
  background: #f5efe0;
  border: 2rpx solid #dfd2b6;
  border-radius: 20rpx;
  opacity: 0.72;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.ranch-badge-card--unlocked {
  opacity: 1;
  background: #fffdf7;
  border-color: #d7a64f;
  box-shadow: 0 4rpx 0 rgba(191, 138, 52, 0.2);
}

.ranch-badge-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.ranch-badge-card__icon {
  width: 48rpx;
  height: 48rpx;
  image-rendering: pixelated;
}

.ranch-badge-card__status {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 700;
  color: #8b6a44;
  background: #efe4cc;
  padding: 7rpx 12rpx;
  border-radius: 999rpx;
  line-height: 1;
}

.ranch-badge-card--unlocked .ranch-badge-card__status {
  color: #fff;
  background: #4b8a46;
}

.ranch-badge-card__name {
  font-size: 26rpx;
  font-weight: 700;
  color: #3f2711;
}

.ranch-badge-card__desc {
  font-size: 21rpx;
  color: #84694d;
  line-height: 1.4;
}

/* 草原人气榜 */
.ranch-region-list {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.ranch-region-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 14rpx 16rpx;
  background: #faf5e8;
  border-radius: 16rpx;
}

.ranch-region-row__rank {
  width: 44rpx;
  height: 44rpx;
  border-radius: 12rpx;
  background: #e6dac0;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ranch-region-row__rank--top {
  background: #e5a336;
}

.ranch-region-row__rank-text {
  font-size: 22rpx;
  font-weight: 800;
  color: #5c3a1e;
}

.ranch-region-row__rank--top .ranch-region-row__rank-text {
  color: #fff;
}

.ranch-region-row__main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.ranch-region-row__title-line {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.ranch-region-row__name {
  font-size: 26rpx;
  font-weight: 700;
  color: #3f2711;
}

.ranch-region-row__mine {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 18rpx;
  font-weight: 700;
  color: #fff;
  background: #4b8a46;
  padding: 5rpx 10rpx;
  border-radius: 999rpx;
  line-height: 1;
}

.ranch-region-row__bar-bg {
  height: 12rpx;
  background: #e8dec5;
  border-radius: 999rpx;
  overflow: hidden;
}

.ranch-region-row__bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #6ab261 0%, #3e7b42 100%);
  border-radius: 999rpx;
}

.ranch-region-row__right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4rpx;
  flex-shrink: 0;
}

.ranch-region-row__count {
  font-size: 24rpx;
  font-weight: 700;
  color: #3f2711;
}

.ranch-region-row__go {
  font-size: 20rpx;
  font-weight: 600;
  color: #4b8a46;
}

/* 动物图鉴 */
.ranch-almanac-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
}

.ranch-almanac-card {
  position: relative;
  padding: 22rpx 18rpx;
  background: #fffdf7;
  border: 2rpx solid #e0cfa9;
  border-radius: 22rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
}

.ranch-almanac-card--mine {
  border: 3rpx solid #d99b38;
  box-shadow: 0 6rpx 0 rgba(217, 155, 56, 0.22);
}

.ranch-almanac-card__ribbon {
  position: absolute;
  top: 12rpx;
  right: 12rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6rpx 12rpx;
  background: #d99b38;
  border-radius: 999rpx;
  line-height: 1;
}

.ranch-almanac-card__ribbon-text {
  display: block;
  font-size: 18rpx;
  font-weight: 700;
  color: #fff;
  line-height: 1;
}

.ranch-almanac-card__stage {
  width: 148rpx;
  height: 148rpx;
  border-radius: 22rpx;
  background: radial-gradient(circle at 50% 65%, #d6f0bf 0%, #aedc98 75%, #93ca7e 100%);
  border: 2rpx solid #81b86d;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ranch-almanac-card__name {
  font-size: 28rpx;
  font-weight: 800;
  color: #3f2711;
}

.ranch-almanac-card__today {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 21rpx;
  font-weight: 600;
  color: #3e7b42;
  background: #e8f5e4;
  padding: 7rpx 14rpx;
  border-radius: 999rpx;
  line-height: 1;
}

.ranch-almanac-card__remark {
  font-size: 20rpx;
  color: #8b7358;
  text-align: center;
}

.ranch-log__bottom-spacer {
  height: calc(200rpx + constant(safe-area-inset-bottom));
  height: calc(200rpx + env(safe-area-inset-bottom));
}
</style>
