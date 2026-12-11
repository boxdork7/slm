<!-- 像素草原风格自定义底部导航栏模块：悬浮像素木牌底座 + 顶部草皮野花边 + 中置凸起草原徽章 + 真机像素切换动效 -->
<template>
  <view
    class="ranch-tabbar"
    :class="`ranch-tabbar--${theme.modeClass}`"
    :style="{ zIndex: String(zIndex) }"
  >
    <!-- 底部氛围渐隐衬底：在羊皮纸列表页柔化滚动裁切，在草原场景下保持通透 -->
    <view
      class="ranch-tabbar__backdrop"
      :style="{ background: theme.backdropGradient }"
    />

    <!-- 悬浮木牌导航主体 -->
    <view class="ranch-tabbar__dock">
      <!-- 顶部像素草皮与野花装饰带 -->
      <view class="ranch-tabbar__grass-trim" aria-hidden="true">
        <view class="ranch-tabbar__grass-top" />
        <view class="ranch-tabbar__grass-mid" />
        <view class="ranch-tabbar__grass-notches">
          <view v-for="n in 14" :key="n" class="ranch-tabbar__grass-notch" />
        </view>
        <!-- 左侧像素小雏菊与野花 -->
        <view class="ranch-tabbar__flower ranch-tabbar__flower--daisy-left">
          <view class="ranch-tabbar__flower-core" />
        </view>
        <view class="ranch-tabbar__flower ranch-tabbar__flower--pink-left">
          <view class="ranch-tabbar__flower-core" />
        </view>
        <!-- 右侧像素毛茛花与小雏菊 -->
        <view class="ranch-tabbar__flower ranch-tabbar__flower--gold-right">
          <view class="ranch-tabbar__flower-core ranch-tabbar__flower-core--warm" />
        </view>
        <view class="ranch-tabbar__flower ranch-tabbar__flower--daisy-right">
          <view class="ranch-tabbar__flower-core" />
        </view>
      </view>

      <!-- 木板面板与四角像素铆钉 -->
      <view class="ranch-tabbar__plank">
        <view class="ranch-tabbar__rivet ranch-tabbar__rivet--tl" />
        <view class="ranch-tabbar__rivet ranch-tabbar__rivet--tr" />
        <view class="ranch-tabbar__rivet ranch-tabbar__rivet--bl" />
        <view class="ranch-tabbar__rivet ranch-tabbar__rivet--br" />

        <!-- 底部跟随滑块：使用纯 GPU translate3d，确保在真机切换标签时清晰可见 -->
        <view class="ranch-tabbar__track" aria-hidden="true">
          <view
            class="ranch-tabbar__slider"
            :style="sliderStyle"
          >
            <view class="ranch-tabbar__slider-pill" />
          </view>
        </view>

        <view class="ranch-tabbar__slots">
          <view
            v-for="slot in renderedSlots"
            :key="slot.slotKey"
            class="ranch-tabbar__slot"
            :class="{
              'ranch-tabbar__slot--hero': slot.isHero,
              'ranch-tabbar__slot--active': isSlotActive(slot),
            }"
            hover-class="ranch-tabbar__slot--pressed"
            :hover-start-time="0"
            :hover-stay-time="110"
            role="tab"
            :aria-selected="isSlotActive(slot)"
            @click="handleSlotTap(slot)"
          >
            <!-- 切换/点击像素草叶星光迸发特效：每次切换刷新 key 保证真机必定重播 -->
            <view
              v-if="burstTabIndex === slot.tabIndex && burstVisible"
              :key="burstSeq"
              class="ranch-tabbar__burst"
              :class="{ 'ranch-tabbar__burst--hero': slot.isHero }"
              aria-hidden="true"
            >
              <view class="ranch-tabbar__burst-ring" />
              <view class="ranch-tabbar__particle ranch-tabbar__particle--p1" />
              <view class="ranch-tabbar__particle ranch-tabbar__particle--p2" />
              <view class="ranch-tabbar__particle ranch-tabbar__particle--p3" />
              <view class="ranch-tabbar__particle ranch-tabbar__particle--p4" />
              <view class="ranch-tabbar__particle ranch-tabbar__particle--p5" />
              <view class="ranch-tabbar__particle ranch-tabbar__particle--p6" />
            </view>

            <!-- 中心凸起「草原」牧场徽章入口 -->
            <template v-if="slot.isHero">
              <view class="ranch-tabbar__hero-anchor">
                <view
                  class="ranch-tabbar__hero-orb"
                  :class="getBounceClass(slot.tabIndex, true)"
                  :style="isSlotActive(slot) ? { boxShadow: `0 6rpx 0 #3D210B, 0 0 26rpx ${theme.heroGlowColor}` } : undefined"
                >
                  <view class="ranch-tabbar__hero-meadow">
                    <image
                      v-if="resolvePixelIcon(slot)"
                      class="ranch-tabbar__hero-icon"
                      :src="resolvePixelIcon(slot)"
                      mode="aspectFit"
                    />
                    <wd-icon
                      v-else-if="slot.item.icon"
                      :name="slot.item.icon"
                      size="46rpx"
                      :color="isSlotActive(slot) ? '#2C632E' : '#6B4B2A'"
                    />
                  </view>

                  <!-- 实时上工状态像素微标 -->
                  <view
                    v-if="grasslandStatus.visible"
                    class="ranch-tabbar__status-pill"
                    :class="`ranch-tabbar__status-pill--${grasslandStatus.tone}`"
                  >
                    <view class="ranch-tabbar__status-dot" />
                    <text class="ranch-tabbar__status-text">{{ grasslandStatus.label }}</text>
                  </view>
                </view>
              </view>

              <view class="ranch-tabbar__label-row ranch-tabbar__label-row--hero">
                <view v-if="isSlotActive(slot)" class="ranch-tabbar__sparkle" />
                <text class="ranch-tabbar__label ranch-tabbar__label--hero">
                  {{ slot.item.title }}
                </text>
                <view v-if="isSlotActive(slot)" class="ranch-tabbar__sparkle" />
              </view>
            </template>

            <!-- 两侧常规木牌导航槽（牧场志 / 我的） -->
            <template v-else>
              <view class="ranch-tabbar__plaque">
                <view
                  class="ranch-tabbar__icon-box"
                  :class="getBounceClass(slot.tabIndex, false)"
                >
                  <image
                    v-if="resolvePixelIcon(slot)"
                    class="ranch-tabbar__icon"
                    :src="resolvePixelIcon(slot)"
                    mode="aspectFit"
                  />
                  <wd-icon
                    v-else-if="slot.item.icon"
                    :name="slot.item.icon"
                    size="42rpx"
                    :color="isSlotActive(slot) ? '#2C632E' : '#7B5836'"
                  />

                  <!-- 像素风数字徽标 / 小红点 -->
                  <view v-if="slot.item.isDot" class="ranch-tabbar__dot" />
                  <view v-else-if="getBadgeText(slot)" class="ranch-tabbar__badge">
                    <text class="ranch-tabbar__badge-text">{{ getBadgeText(slot) }}</text>
                  </view>
                </view>

                <view class="ranch-tabbar__label-row">
                  <view v-if="isSlotActive(slot)" class="ranch-tabbar__sparkle" />
                  <text class="ranch-tabbar__label">{{ slot.item.title }}</text>
                  <view v-if="isSlotActive(slot)" class="ranch-tabbar__sparkle" />
                </view>
              </view>
            </template>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script lang="ts" setup>
import type { RanchPeriod } from '@/utils/ranchMood'
import type {
  RanchTabbarLayout,
  RanchTabItemConfig,
  RanchTabSlot,
} from '@/utils/ranchTabbar'
import {
  buildRanchTabSlots,
  formatTabBadge,
  getActiveVisualSlotIndex,
  getGrasslandStatusPill,
  getRanchTabbarTheme,
} from '@/utils/ranchTabbar'

defineOptions({
  name: 'RanchTabbar',
})

const props = withDefaults(defineProps<{
  /** 当前激活的标签索引（对应 tabbarStore.currentTab） */
  modelValue: number
  /** 导航标签列表 */
  items: RanchTabItemConfig[]
  /** 排版模式：默认将草原主入口居中凸起展示 */
  layout?: RanchTabbarLayout
  /** 草原当前时辰氛围 */
  period?: RanchPeriod
  /** 当前是否处于草原首页场景 */
  isGrasslandScene?: boolean
  /** 用户登录态（用于中心草原状态微标） */
  isLoggedIn?: boolean
  /** 今日是否已完成上工打卡 */
  checkedIn?: boolean
  /** 今日是否已完成下班打卡 */
  checkedOut?: boolean
  /** 当前是否已到下班时间且尚未下班打卡 */
  offWorkDue?: boolean
  /** 连续上工天数 */
  streakDays?: number
  /** 切换时是否触发轻触觉反馈 */
  haptic?: boolean
  /** 固定定位层级 */
  zIndex?: number
}>(), {
  layout: 'hero-center',
  period: 'day',
  isGrasslandScene: true,
  isLoggedIn: false,
  checkedIn: false,
  checkedOut: false,
  offWorkDue: false,
  streakDays: 0,
  haptic: true,
  zIndex: 99,
})

const emit = defineEmits<{
  'update:modelValue': [index: number]
  change: [index: number]
  reselect: [index: number]
}>()

/** 使用交替动画相（a/b）+ 自增 seq，避免真机小程序重复点击同一标签时 CSS 关键帧不重播 */
const bounceTabIndex = ref<number | null>(null)
const bouncePhase = ref<'a' | 'b'>('a')
const burstTabIndex = ref<number | null>(null)
const burstVisible = ref(false)
const burstSeq = ref(0)

let burstTimer: ReturnType<typeof setTimeout> | undefined
let lastTriggeredByTapAt = 0

const renderedSlots = computed(() => buildRanchTabSlots(props.items, props.layout))

const activeVisualIndex = computed(() =>
  getActiveVisualSlotIndex(renderedSlots.value, props.modelValue),
)

const sliderStyle = computed(() => {
  const count = Math.max(1, renderedSlots.value.length)
  return {
    width: `${100 / count}%`,
    transform: `translate3d(${activeVisualIndex.value * 100}%, 0, 0)`,
  }
})

const theme = computed(() => getRanchTabbarTheme(props.period, props.isGrasslandScene))

const grasslandStatus = computed(() =>
  getGrasslandStatusPill({
    isLoggedIn: props.isLoggedIn,
    checkedIn: props.checkedIn,
    checkedOut: props.checkedOut,
    offWorkDue: props.offWorkDue,
    streakDays: props.streakDays,
  }),
)

function isSlotActive(slot: RanchTabSlot): boolean {
  return props.modelValue === slot.tabIndex
}

function getBounceClass(tabIndex: number, isHero: boolean): string {
  if (bounceTabIndex.value !== tabIndex) return ''
  if (isHero) {
    return bouncePhase.value === 'a'
      ? 'ranch-tabbar__hero-orb--pop-a'
      : 'ranch-tabbar__hero-orb--pop-b'
  }
  return bouncePhase.value === 'a'
    ? 'ranch-tabbar__icon-box--hop-a'
    : 'ranch-tabbar__icon-box--hop-b'
}

function resolvePixelIcon(slot: RanchTabSlot): string {
  if (isSlotActive(slot) && slot.item.activePixelIcon) {
    return slot.item.activePixelIcon
  }
  return slot.item.pixelIcon || ''
}

function getBadgeText(slot: RanchTabSlot): string {
  return formatTabBadge(slot.item.value, slot.item.max)
}

function triggerHaptic() {
  if (!props.haptic) return
  try {
    if (typeof uni.vibrateShort === 'function') {
      uni.vibrateShort({
        type: 'light',
        fail: () => {
          // 部分安卓机型不支持 type: 'light'，回退默认短震
          try {
            uni.vibrateShort({})
          } catch {
            // 忽略不支持震动的环境
          }
        },
      } as UniApp.VibrateShortOptions)
    }
  } catch {
    // 忽略平台不支持触觉反馈时的异常
  }
}

function playSwitchEffects(tabIndex: number) {
  bounceTabIndex.value = tabIndex
  bouncePhase.value = bouncePhase.value === 'a' ? 'b' : 'a'

  const isSameActiveBurst = burstVisible.value && burstTabIndex.value === tabIndex
  burstTabIndex.value = tabIndex
  burstSeq.value += 1

  if (burstTimer) clearTimeout(burstTimer)
  if (isSameActiveBurst) {
    // 微信小程序 wx:if 不响应单节点 key 变化，连点同一标签时先卸后挂确保粒子重播
    burstVisible.value = false
    nextTick(() => {
      burstVisible.value = true
    })
  } else {
    burstVisible.value = true
  }

  burstTimer = setTimeout(() => {
    burstVisible.value = false
  }, 580)
}

function handleSlotTap(slot: RanchTabSlot) {
  lastTriggeredByTapAt = Date.now()
  playSwitchEffects(slot.tabIndex)
  triggerHaptic()

  if (slot.tabIndex === props.modelValue) {
    emit('reselect', slot.tabIndex)
    return
  }

  emit('update:modelValue', slot.tabIndex)
  emit('change', slot.tabIndex)
}

/** 外部代码调用 tabbarStore.toTab(...) 切换标签时也同步播放像素切换特效 */
watch(
  () => props.modelValue,
  (nextIndex, prevIndex) => {
    if (nextIndex === prevIndex) return
    if (Date.now() - lastTriggeredByTapAt < 120) return
    playSwitchEffects(nextIndex)
  },
)

onBeforeUnmount(() => {
  if (burstTimer) clearTimeout(burstTimer)
})
</script>

<style lang="scss" scoped>
.ranch-tabbar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  padding-bottom: calc(18rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(18rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.ranch-tabbar__backdrop {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: calc(156rpx + constant(safe-area-inset-bottom));
  height: calc(156rpx + env(safe-area-inset-bottom));
  pointer-events: none;
  transition: background 0.35s ease;
}

.ranch-tabbar__dock {
  position: relative;
  margin: 0 26rpx;
  pointer-events: auto;
}

/* 顶部像素草皮与野花边 */
.ranch-tabbar__grass-trim {
  position: absolute;
  top: -8rpx;
  left: 20rpx;
  right: 20rpx;
  height: 20rpx;
  z-index: 3;
  pointer-events: none;
}

.ranch-tabbar__grass-top {
  height: 6rpx;
  margin: 0 8rpx;
  background: #92da5e;
  border-top: 2rpx solid #3d210b;
  border-left: 2rpx solid #3d210b;
  border-right: 2rpx solid #3d210b;
  box-sizing: border-box;
}

.ranch-tabbar__grass-mid {
  height: 8rpx;
  background: #58a83b;
  border-left: 2rpx solid #3d210b;
  border-right: 2rpx solid #3d210b;
  border-bottom: 2rpx solid #356f27;
  box-sizing: border-box;
}

.ranch-tabbar__grass-notches {
  display: flex;
  justify-content: space-between;
  padding: 0 10rpx;
}

.ranch-tabbar__grass-notch {
  width: 14rpx;
  height: 6rpx;
  background: #468e32;
  border-bottom: 2rpx solid #2b5920;
}

.ranch-tabbar__grass-notch:nth-child(even) {
  width: 10rpx;
  height: 4rpx;
  background: #58a83b;
}

/* 像素野花小点缀 */
.ranch-tabbar__flower {
  position: absolute;
  top: -6rpx;
  width: 12rpx;
  height: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow:
    -4rpx 0 0 #fffdf5,
    4rpx 0 0 #fffdf5,
    0 -4rpx 0 #fffdf5,
    0 4rpx 0 #fffdf5;
  background: transparent;
}

.ranch-tabbar__flower-core {
  width: 6rpx;
  height: 6rpx;
  background: #ffd64d;
}

.ranch-tabbar__flower-core--warm {
  background: #e67e22;
}

.ranch-tabbar__flower--daisy-left {
  left: 34rpx;
  transform: scale(0.75);
}

.ranch-tabbar__flower--pink-left {
  left: 112rpx;
  top: -2rpx;
  transform: scale(0.65);
  box-shadow:
    -4rpx 0 0 #f7a1b8,
    4rpx 0 0 #f7a1b8,
    0 -4rpx 0 #f7a1b8,
    0 4rpx 0 #f7a1b8;
}

.ranch-tabbar__flower--gold-right {
  right: 114rpx;
  top: -3rpx;
  transform: scale(0.68);
  box-shadow:
    -4rpx 0 0 #ffe066,
    4rpx 0 0 #ffe066,
    0 -4rpx 0 #ffe066,
    0 4rpx 0 #ffe066;
}

.ranch-tabbar__flower--daisy-right {
  right: 38rpx;
  transform: scale(0.75);
}

/* 像素木牌底座主体 */
.ranch-tabbar__plank {
  position: relative;
  height: 120rpx;
  padding: 6rpx 14rpx;
  background: linear-gradient(180deg, #fffaf0 0%, #f8ebd0 58%, #ebd5a8 100%);
  border: 4rpx solid #3d210b;
  border-radius: 28rpx;
  box-shadow:
    inset 0 6rpx 0 rgba(255, 255, 255, 0.72),
    inset 0 -6rpx 0 rgba(196, 149, 86, 0.34),
    0 8rpx 0 #8a5627,
    0 12rpx 0 #3d210b,
    0 18rpx 32rpx rgba(36, 22, 8, 0.28);
  box-sizing: border-box;
  transition: background 0.35s ease, border-color 0.35s ease, box-shadow 0.35s ease;
}

/* 四角木牌铆钉 */
.ranch-tabbar__rivet {
  position: absolute;
  width: 8rpx;
  height: 8rpx;
  background: #b57b42;
  border: 2rpx solid #5e3818;
  border-radius: 2rpx;
  box-shadow: inset 2rpx 2rpx 0 #e6bd82;
  z-index: 2;
  pointer-events: none;
}

.ranch-tabbar__rivet--tl {
  top: 12rpx;
  left: 12rpx;
}

.ranch-tabbar__rivet--tr {
  top: 12rpx;
  right: 12rpx;
}

.ranch-tabbar__rivet--bl {
  bottom: 10rpx;
  left: 12rpx;
}

.ranch-tabbar__rivet--br {
  bottom: 10rpx;
  right: 12rpx;
}

/* 底部草叶滑动指示轨道（GPU 合成层平滑滑行，真机清晰可见） */
.ranch-tabbar__track {
  position: absolute;
  left: 14rpx;
  right: 14rpx;
  bottom: 4rpx;
  height: 10rpx;
  z-index: 5;
  pointer-events: none;
}

.ranch-tabbar__slider {
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  will-change: transform;
  transition: transform 0.34s cubic-bezier(0.34, 1.48, 0.64, 1);
}

.ranch-tabbar__slider-pill {
  width: 56rpx;
  height: 8rpx;
  background: #77c64d;
  border: 2rpx solid #346828;
  border-radius: 4rpx;
  box-shadow: 0 2rpx 6rpx rgba(52, 104, 40, 0.35);
  box-sizing: border-box;
}

.ranch-tabbar__slots {
  position: relative;
  z-index: 4;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
}

.ranch-tabbar__slot {
  position: relative;
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: transform 0.12s ease;
}

/* 微信小程序通过 hover-class 触发真实按压反馈 */
.ranch-tabbar__slot--pressed {
  transform: translate3d(0, 4rpx, 0) scale(0.94);
}

/* 像素草叶与金星迸发特效层 */
.ranch-tabbar__burst {
  position: absolute;
  top: 28rpx;
  left: 50%;
  width: 0;
  height: 0;
  z-index: 9;
  pointer-events: none;
}

.ranch-tabbar__burst--hero {
  top: 6rpx;
}

.ranch-tabbar__burst-ring {
  position: absolute;
  left: -46rpx;
  top: -46rpx;
  width: 92rpx;
  height: 92rpx;
  border-radius: 28rpx;
  border: 4rpx solid #82d152;
  box-sizing: border-box;
  animation: ranch-ring-expand 0.52s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

.ranch-tabbar__burst--hero .ranch-tabbar__burst-ring {
  left: -58rpx;
  top: -58rpx;
  width: 116rpx;
  height: 116rpx;
  border-radius: 36rpx;
  border-color: #ffd84d;
}

.ranch-tabbar__particle {
  position: absolute;
  left: -5rpx;
  top: -5rpx;
  width: 10rpx;
  height: 10rpx;
  border: 2rpx solid #3d210b;
  box-sizing: border-box;
}

.ranch-tabbar__particle--p1 {
  background: #8be055;
  animation: ranch-particle-1 0.54s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

.ranch-tabbar__particle--p2 {
  background: #ffd84d;
  animation: ranch-particle-2 0.54s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

.ranch-tabbar__particle--p3 {
  background: #f7a1b8;
  animation: ranch-particle-3 0.54s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

.ranch-tabbar__particle--p4 {
  background: #8be055;
  animation: ranch-particle-4 0.54s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

.ranch-tabbar__particle--p5 {
  background: #fffdf5;
  animation: ranch-particle-5 0.54s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

.ranch-tabbar__particle--p6 {
  background: #ffd84d;
  animation: ranch-particle-6 0.54s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

/* 两侧木牌按钮 */
.ranch-tabbar__plaque {
  position: relative;
  width: 176rpx;
  height: 92rpx;
  border-radius: 20rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
  border: 3rpx solid transparent;
  box-sizing: border-box;
  transition: background 0.22s ease, border-color 0.22s ease, box-shadow 0.22s ease;
}

.ranch-tabbar__slot--active .ranch-tabbar__plaque {
  background: linear-gradient(180deg, #effae6 0%, #ddf1cf 100%);
  border-color: #549c40;
  box-shadow:
    inset 0 3rpx 0 rgba(255, 255, 255, 0.8),
    0 4rpx 0 #38702b;
}

.ranch-tabbar__icon-box {
  position: relative;
  width: 46rpx;
  height: 46rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  will-change: transform;
  transition: transform 0.22s ease;
}

.ranch-tabbar__slot--active .ranch-tabbar__icon-box {
  transform: translate3d(0, -4rpx, 0) scale(1.08);
}

.ranch-tabbar__icon-box--hop-a {
  animation: ranch-icon-hop-a 0.48s cubic-bezier(0.22, 1, 0.36, 1);
}

.ranch-tabbar__icon-box--hop-b {
  animation: ranch-icon-hop-b 0.48s cubic-bezier(0.22, 1, 0.36, 1);
}

.ranch-tabbar__icon {
  width: 44rpx;
  height: 44rpx;
  image-rendering: pixelated;
  opacity: 0.82;
  transition: opacity 0.2s ease;
}

.ranch-tabbar__slot--active .ranch-tabbar__icon {
  opacity: 1;
}

/* 像素红点与数字徽标 */
.ranch-tabbar__dot {
  position: absolute;
  top: -2rpx;
  right: -6rpx;
  width: 14rpx;
  height: 14rpx;
  background: #e5533d;
  border: 2rpx solid #3d210b;
  border-radius: 4rpx;
  box-shadow: inset 3rpx 3rpx 0 #ff9b8a;
}

.ranch-tabbar__badge {
  position: absolute;
  top: -8rpx;
  right: -20rpx;
  min-width: 30rpx;
  height: 28rpx;
  padding: 0 8rpx;
  background: #e5533d;
  border: 2rpx solid #3d210b;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.ranch-tabbar__badge-text {
  font-size: 18rpx;
  font-weight: 800;
  color: #fffdf7;
  line-height: 1;
}

/* 标签文字与像素星点 */
.ranch-tabbar__label-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
}

.ranch-tabbar__label {
  font-size: 21rpx;
  font-weight: 700;
  color: #7a5836;
  line-height: 1.1;
  letter-spacing: 1rpx;
}

.ranch-tabbar__slot--active .ranch-tabbar__label {
  color: #295f2c;
  font-weight: 800;
}

.ranch-tabbar__sparkle {
  width: 6rpx;
  height: 6rpx;
  background: #63b145;
  box-shadow: 0 0 0 1rpx #2d6229;
}

/* 中心凸起「草原」牧场徽章 */
.ranch-tabbar__slot--hero {
  flex: 1;
  z-index: 6;
  justify-content: flex-end;
  padding-bottom: 10rpx;
  box-sizing: border-box;
}

/* 外层锚点负责水平居中，内层 hero-orb 专职弹性跃起，避免 translateX(-50%) 与关键帧冲突 */
.ranch-tabbar__hero-anchor {
  position: absolute;
  top: -48rpx;
  left: 50%;
  margin-left: -54rpx;
  width: 108rpx;
  height: 108rpx;
}

.ranch-tabbar__hero-orb {
  position: relative;
  width: 108rpx;
  height: 108rpx;
  padding: 6rpx;
  border-radius: 32rpx;
  background: linear-gradient(180deg, #f3cd85 0%, #d49647 100%);
  border: 4rpx solid #3d210b;
  box-shadow:
    0 6rpx 0 #3d210b,
    0 10rpx 20rpx rgba(48, 28, 10, 0.26);
  box-sizing: border-box;
  will-change: transform;
  transition: transform 0.22s ease, background 0.25s ease, box-shadow 0.25s ease;
}

.ranch-tabbar__slot--hero.ranch-tabbar__slot--active .ranch-tabbar__hero-orb {
  transform: translate3d(0, -6rpx, 0) scale(1.04);
  background: linear-gradient(180deg, #ffe37a 0%, #f1ae32 100%);
}

.ranch-tabbar__hero-orb--pop-a {
  animation: ranch-hero-pop-a 0.5s cubic-bezier(0.22, 1, 0.36, 1);
}

.ranch-tabbar__hero-orb--pop-b {
  animation: ranch-hero-pop-b 0.5s cubic-bezier(0.22, 1, 0.36, 1);
}

.ranch-tabbar__hero-meadow {
  width: 100%;
  height: 100%;
  border-radius: 26rpx;
  background: radial-gradient(circle at 50% 34%, #eef9df 0%, #c8eab0 62%, #97d176 100%);
  border: 3rpx solid #5b9c43;
  box-shadow: inset 0 4rpx 0 rgba(255, 255, 255, 0.72);
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.ranch-tabbar__slot--hero.ranch-tabbar__slot--active .ranch-tabbar__hero-meadow {
  background: radial-gradient(circle at 50% 30%, #e4f9c6 0%, #a5df72 56%, #61ad42 100%);
  border-color: #36722a;
}

.ranch-tabbar__hero-icon {
  width: 68rpx;
  height: 68rpx;
  image-rendering: pixelated;
  filter: drop-shadow(0 3rpx 0 rgba(46, 21, 8, 0.24));
}

/* 中心徽章实时上工状态微标 */
.ranch-tabbar__status-pill {
  position: absolute;
  top: -14rpx;
  right: -24rpx;
  height: 30rpx;
  padding: 0 10rpx;
  border-radius: 999rpx;
  border: 2rpx solid #3d210b;
  display: inline-flex;
  align-items: center;
  gap: 5rpx;
  white-space: nowrap;
  box-shadow: 0 3rpx 0 rgba(61, 33, 11, 0.32);
}

.ranch-tabbar__status-pill--checked {
  background: #4ea043;
}

.ranch-tabbar__status-pill--pending {
  background: #f5b335;
}

.ranch-tabbar__status-pill--guest {
  background: #f3e4c3;
}

.ranch-tabbar__status-dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 2rpx;
  background: #fff9df;
}

.ranch-tabbar__status-pill--pending .ranch-tabbar__status-dot {
  background: #fffdf5;
  animation: ranch-status-blink 1.6s ease-in-out infinite;
}

.ranch-tabbar__status-pill--guest .ranch-tabbar__status-dot {
  background: #9c6a34;
}

.ranch-tabbar__status-text {
  font-size: 17rpx;
  font-weight: 800;
  color: #fffdf5;
  line-height: 1;
}

.ranch-tabbar__status-pill--pending .ranch-tabbar__status-text {
  color: #46270c;
}

.ranch-tabbar__status-pill--guest .ranch-tabbar__status-text {
  color: #5c3a1e;
}

.ranch-tabbar__label-row--hero {
  position: relative;
  z-index: 2;
}

.ranch-tabbar__label--hero {
  font-size: 22rpx;
  font-weight: 800;
  color: #5a3818;
}

/* 星夜加班氛围：暖灯木牌模式，柔和呼应深夜星空草原 */
.ranch-tabbar--night {
  .ranch-tabbar__grass-top {
    background: #5ca252;
    border-color: #201712;
  }

  .ranch-tabbar__grass-mid {
    background: #3a7337;
    border-color: #201712;
    border-bottom-color: #234925;
  }

  .ranch-tabbar__grass-notch {
    background: #2f602f;
    border-bottom-color: #1e3d21;
  }

  .ranch-tabbar__plank {
    background: linear-gradient(180deg, #4b392b 0%, #392a20 62%, #2c2018 100%);
    border-color: #1e130c;
    box-shadow:
      inset 0 4rpx 0 rgba(255, 224, 150, 0.24),
      inset 0 -6rpx 0 rgba(18, 10, 6, 0.45),
      0 8rpx 0 #1f140d,
      0 12rpx 0 #120b07,
      0 18rpx 32rpx rgba(8, 14, 30, 0.52);
  }

  .ranch-tabbar__rivet {
    background: #d8a552;
    border-color: #1e130c;
  }

  .ranch-tabbar__slider-pill {
    background: #ffd966;
    border-color: #5a3812;
    box-shadow: 0 0 10rpx rgba(255, 217, 102, 0.65);
  }

  .ranch-tabbar__label {
    color: #cfb997;
  }

  .ranch-tabbar__label--hero {
    color: #f4d898;
  }

  .ranch-tabbar__slot--active .ranch-tabbar__plaque {
    background: linear-gradient(180deg, rgba(120, 189, 86, 0.28) 0%, rgba(74, 134, 58, 0.34) 100%);
    border-color: #93cf6e;
    box-shadow: 0 4rpx 0 #1e130c;
  }

  .ranch-tabbar__slot--active .ranch-tabbar__label {
    color: #fff2be;
  }

  .ranch-tabbar__sparkle {
    background: #ffd966;
    box-shadow: 0 0 8rpx rgba(255, 217, 102, 0.75);
  }
}

/* 晚霞余晖微暖调 */
.ranch-tabbar--dusk {
  .ranch-tabbar__plank {
    background: linear-gradient(180deg, #fff5e3 0%, #f5dfb8 58%, #e5c38c 100%);
  }
}

/* 两侧像素图标弹跳（交替双关键帧，保证连续点击也可重播） */
@keyframes ranch-icon-hop-a {
  0% { transform: translate3d(0, 4rpx, 0) scale(0.86); }
  36% { transform: translate3d(0, -18rpx, 0) scale(1.22) rotate(-7deg); }
  66% { transform: translate3d(0, 2rpx, 0) scale(0.98) rotate(4deg); }
  100% { transform: translate3d(0, -4rpx, 0) scale(1.08) rotate(0deg); }
}

@keyframes ranch-icon-hop-b {
  0% { transform: translate3d(0, 4rpx, 0) scale(0.86); }
  36% { transform: translate3d(0, -18rpx, 0) scale(1.22) rotate(7deg); }
  66% { transform: translate3d(0, 2rpx, 0) scale(0.98) rotate(-4deg); }
  100% { transform: translate3d(0, -4rpx, 0) scale(1.08) rotate(0deg); }
}

/* 中心「草原」徽章弹性跃起 */
@keyframes ranch-hero-pop-a {
  0% { transform: translate3d(0, 6rpx, 0) scale(0.88); }
  38% { transform: translate3d(0, -22rpx, 0) scale(1.15) rotate(-3deg); }
  70% { transform: translate3d(0, 0, 0) scale(0.98) rotate(2deg); }
  100% { transform: translate3d(0, -6rpx, 0) scale(1.04) rotate(0deg); }
}

@keyframes ranch-hero-pop-b {
  0% { transform: translate3d(0, 6rpx, 0) scale(0.88); }
  38% { transform: translate3d(0, -22rpx, 0) scale(1.15) rotate(3deg); }
  70% { transform: translate3d(0, 0, 0) scale(0.98) rotate(-2deg); }
  100% { transform: translate3d(0, -6rpx, 0) scale(1.04) rotate(0deg); }
}

/* 像素光环扩散 */
@keyframes ranch-ring-expand {
  0% {
    opacity: 0.95;
    transform: scale(0.55);
  }
  100% {
    opacity: 0;
    transform: scale(1.42);
  }
}

/* 6 方向像素草叶/野花粒子迸发 */
@keyframes ranch-particle-1 {
  0% { opacity: 1; transform: translate3d(0, 0, 0) scale(0.7); }
  100% { opacity: 0; transform: translate3d(-58rpx, -44rpx, 0) scale(1.1) rotate(-35deg); }
}

@keyframes ranch-particle-2 {
  0% { opacity: 1; transform: translate3d(0, 0, 0) scale(0.7); }
  100% { opacity: 0; transform: translate3d(0, -64rpx, 0) scale(1.15) rotate(45deg); }
}

@keyframes ranch-particle-3 {
  0% { opacity: 1; transform: translate3d(0, 0, 0) scale(0.7); }
  100% { opacity: 0; transform: translate3d(58rpx, -44rpx, 0) scale(1.1) rotate(35deg); }
}

@keyframes ranch-particle-4 {
  0% { opacity: 1; transform: translate3d(0, 0, 0) scale(0.7); }
  100% { opacity: 0; transform: translate3d(-66rpx, 6rpx, 0) scale(0.95) rotate(-25deg); }
}

@keyframes ranch-particle-5 {
  0% { opacity: 1; transform: translate3d(0, 0, 0) scale(0.7); }
  100% { opacity: 0; transform: translate3d(66rpx, 6rpx, 0) scale(0.95) rotate(25deg); }
}

@keyframes ranch-particle-6 {
  0% { opacity: 1; transform: translate3d(0, 0, 0) scale(0.7); }
  100% { opacity: 0; transform: translate3d(30rpx, -58rpx, 0) scale(1) rotate(20deg); }
}

@keyframes ranch-status-blink {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.45;
    transform: scale(0.75);
  }
}
</style>
