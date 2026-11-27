<!-- 新首页标签 -->
<template>
  <view class="shome">
    <image
      class="shome__background shome__sky"
      src="/static/images/pixel-ranch/sky-background.jpg"
      mode="aspectFill"
    />
    <!-- 未开门时用轻玻璃感蒙版弱化牧场场景，突出入口与品牌标识。 -->
    <view
      v-if="showSceneGlass"
      class="shome__scene-glass"
      :class="{ 'shome__scene-glass--leaving': isOpeningGate }"
    />
    <!-- 参考图右上天空区域的太阳 -->
    <image
      class="shome__sun"
      src="/static/images/pixel-ranch/sun.png"
      mode="aspectFit"
    />
    <!-- 品牌标识固定在天空区域，开门后与栅栏同步上飘离场。 -->
    <image
      class="shome__logo"
      :class="{ 'shome__logo--leaving': isOpeningGate }"
      src="/static/images/pixel-ranch/logo.png"
      mode="aspectFit"
    />
    <!-- 远景云层位于山景后方 -->
    <view class="shome__cloud-layer shome__cloud-layer--back">
      <view class="shome__cloud shome__cloud--back-one">
        <image
          class="shome__cloud-sprite shome__cloud-sprite--large"
          src="/static/images/pixel-ranch/cloud (4).png"
        />
      </view>
      <view class="shome__cloud shome__cloud--back-two">
        <image
          class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-wide"
          src="/static/images/pixel-ranch/cloud5.png"
        />
      </view>
      <view class="shome__cloud shome__cloud--back-three">
        <image
          class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-flat"
          src="/static/images/pixel-ranch/cloud5.png"
        />
      </view>
      <view class="shome__cloud shome__cloud--back-four">
        <image
          class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-middle"
          src="/static/images/pixel-ranch/cloud5.png"
        />
      </view>
    </view>
    <image
      class="shome__background shome__landscape"
      src="/static/images/pixel-ranch/landscape-snowy-range-v3.png"
      mode="aspectFill"
    />
    <!-- 已打卡打工人的动物形象，位于草原与近景云层之间 -->
    <view class="shome__animal-layer">
      <view
        v-for="animal in nearbyAnimals"
        :key="animal.id"
        class="shome__animal"
        :class="{ 'shome__animal--self': animal.isSelf }"
        :style="getAnimalStyle(animal)"
      >
        <view class="shome__animal-sprite-window">
          <image
            class="shome__animal-sprite"
            :src="animal.spriteImg"
            :style="getSpriteStyle(animal)"
          />
        </view>
      </view>
    </view>
    <!-- 近景云层位于山景前方，形成空间层次 -->
    <view class="shome__cloud-layer shome__cloud-layer--front">
      <view class="shome__cloud shome__cloud--front-one">
        <image
          class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-middle"
          src="/static/images/pixel-ranch/cloud5.png"
        />
      </view>
      <view class="shome__cloud shome__cloud--front-two">
        <image
          class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-tiny"
          src="/static/images/pixel-ranch/cloud5.png"
        />
      </view>
    </view>
    <!-- 首页入口栅栏：切换为开门素材后渐隐，露出完整的牧场场景。 -->
    <view
      v-if="showRanchGate"
      class="shome__ranch-gate"
      :class="{ 'shome__ranch-gate--opening': isOpeningGate }"
    >
      <image
        class="shome__ranch-gate-image"
        :src="isOpeningGate ? OPEN_GATE_IMAGE : CLOSED_GATE_IMAGE"
        mode="widthFix"
      />
      <view v-if="!isOpeningGate" class="shome__ranch-gate-action">
        <wd-button
          type="primary"
          size="large"
          :loading="busy"
          custom-style="width:248rpx;height:72rpx;padding:0;color:#fff8df;font-size:28rpx;font-weight:700;letter-spacing:2rpx;background:#4b8a46;border:4rpx solid #f4dda0;border-radius:36rpx;box-shadow:0 8rpx 0 #27512d,0 12rpx 24rpx rgba(23,62,24,0.3);"
          @click="handleCheckIn"
        >
          {{ errorMessage ? '重试' : '立即打卡' }}
        </wd-button>
      </view>
    </view>
    <view class="shome__status" :class="{ 'shome__status--entered': !showRanchGate }" aria-live="polite">
      <view class="shome__status-header">
        <view class="shome__status-heading">
          <text class="shome__status-title">{{ statusTitle }}</text>
          <text v-if="checkInStatus?.checkedIn" class="shome__status-detail">
            {{ checkInStatus.checkInTime?.slice(11) }}
          </text>
        </view>
        <view class="shome__region">
          <wd-picker
            v-model="regionId"
            :columns="regions"
            :disabled="busy || Boolean(checkInStatus?.checkedIn)"
            @confirm="handleRegionChange"
          />
        </view>
      </view>
      <text v-if="errorMessage" class="shome__status-detail">{{ errorMessage }}</text>
      <text v-else-if="!busy && !nearbyAnimals.length" class="shome__status-detail">
        这片草原今天还没有人，等你来上工
      </text>
      <text class="shome__privacy">仅使用主动选择的区域，不采集精确位置</text>
      <wd-button
        v-if="canResetToday && checkInStatus?.checkedIn"
        size="small"
        plain
        icon="refresh"
        :disabled="busy"
        @click="handleDevelopmentReset"
      >
        重置今日打卡（开发）
      </wd-button>
      <wd-button v-if="!busy && errorMessage && !showRanchGate" size="small" @click="refreshHome">
        重试
      </wd-button>
    </view>
    <wd-toast />
    <wd-message-box />
  </view>
</template>

<script lang="ts" setup>
import type { NearbyAnimalVo } from '@/api/app/home/homeTypes'
import type { CheckInStatusVo } from '@/api/app/checkIn/checkInTypes'
import { listNearbyAnimals } from '@/api/app/home/homeApi'
import { addCheckIn, getDevelopmentResetAvailable, getTodayCheckIn, listCheckInRegions, resetTodayCheckIn } from '@/api/app/checkIn/checkInApi'
import { isMpWeixin } from '@/utils/platform'
import { useMessage, useToast } from '@/wd'

/** 精灵图每行列数与行数，图片尺寸为 1536 × 1024，单格为 512 × 512。 */
const DEFAULT_FRAME_COLUMNS = 3
const DEFAULT_FRAME_ROWS = 2
const ANIMATION_TICK_INTERVAL = 80
const NEAREST_DEPTH = 88
const FARTHEST_DEPTH = 48
const NEAREST_ANIMAL_SIZE = 188
const FARTHEST_ANIMAL_SIZE = 82
const CLOSED_GATE_IMAGE = '/static/images/pixel-ranch/exec-41768fd8-7f41-41f8-a441-151f908fd6a5.png'
const OPEN_GATE_IMAGE = '/static/images/pixel-ranch/exec-c552e95e-063d-49a9-9fb0-8b3b05996b2f.png'
const GATE_EXIT_DURATION = 1600

/** 接口数据加载完成前不渲染动物，避免本地演示数据闪现。 */
const nearbyAnimals = ref<NearbyAnimalVo[]>([])
const animationTick = ref(0)
const isOpeningGate = ref(false)
const showRanchGate = ref(true)
const showSceneGlass = ref(true)
const userStore = useUserStore()
const toast = useToast()
const message = useMessage()
const canResetToday = ref(false)
const busy = ref(false)
const errorMessage = ref('')
const regionId = ref('public')
const regions = ref([{ value: 'public', label: '公共草原' }])
const checkInStatus = ref<CheckInStatusVo | null>(null)
const statusTitle = computed(() => {
  if (busy.value) return '正在连接草原'
  if (checkInStatus.value?.checkedIn) return '今日已打卡'
  if (errorMessage.value) return '草原暂未连接'
  return '今天也来草原上工吧'
})
let animationTimer: ReturnType<typeof setInterval> | undefined
let gateExitTimer: ReturnType<typeof setTimeout> | undefined
let refreshTimer: ReturnType<typeof setInterval> | undefined
let disposed = false

/** 将接口数据约束在精灵图支持的渲染范围内，避免单条异常数据破坏草原布局。 */
function normalizeNearbyAnimals(animals: NearbyAnimalVo[]) {
  return animals
    .filter((animal) => Boolean(animal.spriteImg))
    .map((animal) => ({
      ...animal,
      direction: animal.direction === 'left' ? 'left' : 'right',
      frameColumns: Math.min(20, Math.max(1, animal.frameColumns || DEFAULT_FRAME_COLUMNS)),
      frameRows: Math.min(20, Math.max(1, animal.frameRows || DEFAULT_FRAME_ROWS)),
      frameInterval: Math.min(5000, Math.max(80, animal.frameInterval || 280)),
      positionX: Math.min(86, Math.max(14, animal.positionX)),
      positionY: Math.min(88, Math.max(48, animal.positionY)),
      frameOffset: Math.abs(animal.frameOffset) % Math.max(1, animal.frameColumns * animal.frameRows),
      animationDelay: Math.max(0, animal.animationDelay),
    }))
}

/** 根据纵向位置换算景深尺寸，让远处动物更小、近处动物更大。 */
function getAnimalSize(animal: NearbyAnimalVo) {
  const depthRatio = (animal.positionY - FARTHEST_DEPTH) / (NEAREST_DEPTH - FARTHEST_DEPTH)
  return Math.round(FARTHEST_ANIMAL_SIZE + (NEAREST_ANIMAL_SIZE - FARTHEST_ANIMAL_SIZE) * depthRatio)
}

/** 根据动物位置和景深尺寸生成容器样式。 */
function getAnimalStyle(animal: NearbyAnimalVo) {
  const size = getAnimalSize(animal)

  return {
    left: `${animal.positionX}%`,
    top: `${animal.positionY}%`,
    width: `${size}rpx`,
    height: `${size}rpx`,
    zIndex: String(Math.round(animal.positionY)),
    '--animal-direction': animal.direction === 'left' ? '1' : '-1',
    '--sway-delay': `${animal.animationDelay}ms`,
  }
}

/** 根据动物的精灵图配置裁切当前帧。 */
function getSpriteStyle(animal: NearbyAnimalVo) {
  const frameCount = animal.frameColumns * animal.frameRows
  const frame = (Math.floor(animationTick.value * ANIMATION_TICK_INTERVAL / animal.frameInterval) + animal.frameOffset) % frameCount
  const column = frame % animal.frameColumns
  const row = Math.floor(frame / animal.frameColumns)
  const size = getAnimalSize(animal)

  return {
    width: `${size * animal.frameColumns}rpx`,
    height: `${size * animal.frameRows}rpx`,
    transform: `translate3d(-${column * size}rpx, -${row * size}rpx, 0)`,
  }
}

/** 加载接口数据；接口失败时保留空状态，避免展示与真实打卡不一致的演示动物。 */
async function loadNearbyAnimals() {
  const [err, data] = await listNearbyAnimals(regionId.value)
  if (!err) {
    nearbyAnimals.value = normalizeNearbyAnimals(data || [])
  } else {
    throw err
  }
}

/** 先等应用租户初始化，再按需重试静默登录。 */
async function ensureLogin() {
  await initializeApp()
  if (!userStore.isLoggedIn) {
    if (!isMpWeixin) throw new Error('请在微信小程序中登录后打卡')
    const [err] = await userStore.loginWithMiniapp()
    if (err) throw err
  }
}

/** 今日状态决定是否开门，不能因点击按钮提前展示打卡成功。 */
async function loadStatus() {
  const [err, data] = await getTodayCheckIn()
  if (err) {
    if ((err as Error & { code?: number }).code === 401) {
      userStore.clearLocalSession()
      checkInStatus.value = null
      nearbyAnimals.value = []
    }
    throw err
  }
  checkInStatus.value = data
  if (data.checkedIn) {
    regionId.value = data.regionId || 'public'
    if (showRanchGate.value && !isOpeningGate.value) openRanchGate()
  } else if (!showRanchGate.value || isOpeningGate.value) {
    if (gateExitTimer) clearTimeout(gateExitTimer)
    isOpeningGate.value = false
    showRanchGate.value = true
    showSceneGlass.value = true
  }
}

async function refreshHome() {
  if (busy.value || disposed) return
  busy.value = true
  errorMessage.value = ''
  try {
    await ensureLogin()
    if (import.meta.env.VITE_APP_ENV === 'development') {
      const [developmentError, available] = await getDevelopmentResetAvailable()
      canResetToday.value = !developmentError && available === true
    }
    const [regionsError, data] = await listCheckInRegions()
    if (regionsError) throw regionsError
    regions.value = data
    await loadStatus()
    await loadNearbyAnimals()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载失败，请重试'
  } finally {
    busy.value = false
  }
}

async function handleRegionChange() {
  if (busy.value) return
  nearbyAnimals.value = []
  await refreshHome()
}

/** 仅重置本人测试记录，回到关门状态后可以再次体验打卡入场。 */
async function handleDevelopmentReset() {
  if (busy.value || !canResetToday.value) return
  const { action } = await message.confirm({
    title: '重置今日测试打卡',
    msg: '将清除你今天的打卡记录，固定动物档案保留，之后可重新选择区域打卡。',
  })
  if (action !== 'confirm' || busy.value) return
  busy.value = true
  const [err] = await resetTodayCheckIn()
  busy.value = false
  if (err) {
    toast.error(err.message || '重置失败，请重试')
    return
  }
  await refreshHome()
  toast.success('已重置，可以重新打卡')
}

async function handleCheckIn() {
  if (busy.value) return
  if (errorMessage.value) {
    await refreshHome()
    return
  }
  busy.value = true
  errorMessage.value = ''
  try {
    await ensureLogin()
    // 先刷新服务端日期，覆盖跨午夜和另一台设备已打卡的情况。
    await loadStatus()
    if (!checkInStatus.value?.checkedIn) {
      const [err, data] = await addCheckIn(regionId.value)
      if (err) throw err
      checkInStatus.value = data
      regionId.value = data.regionId || 'public'
      toast.success(data.newlyCheckedIn ? '打卡成功，你的动物已进入草原' : '今日已打卡')
    } else {
      toast.success('今日已打卡')
    }
    openRanchGate()
    await loadNearbyAnimals()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '打卡失败，请重试'
  } finally {
    busy.value = false
  }
}

/** 切换至开门素材，并在出场动画结束后移除栅栏，避免它继续遮挡牧场。 */
function openRanchGate() {
  if (isOpeningGate.value) {
    return
  }

  isOpeningGate.value = true
  gateExitTimer = setTimeout(() => {
    showRanchGate.value = false
    showSceneGlass.value = false
  }, GATE_EXIT_DURATION)
}

onMounted(() => {
  animationTimer = setInterval(() => {
    animationTick.value += 1
  }, ANIMATION_TICK_INTERVAL)
  refreshHome()
  // 前台定期更新日期和草原，避免停留至次日仍显示昨日状态。
  refreshTimer = setInterval(() => refreshHome(), 60000)
})

onShow(() => refreshHome())

onBeforeUnmount(() => {
  disposed = true
  if (animationTimer) {
    clearInterval(animationTimer)
  }
  if (gateExitTimer) {
    clearTimeout(gateExitTimer)
  }
  if (refreshTimer) clearInterval(refreshTimer)
})
</script>

<style lang="scss" scoped>
.shome {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
}

.shome__background {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.shome__status {
  position: absolute;
  top: 450rpx;
  left: 24rpx;
  z-index: 7;
  width: calc(100% - 48rpx);
  max-width: calc(100% - 48rpx);
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  padding: 16rpx;
  box-sizing: border-box;
  color: #173d27;
  background: rgba(255, 255, 255, 0.86);
  border-radius: 8rpx;
}

.shome__status--entered {
  top: calc(200rpx + env(safe-area-inset-top));
}

.shome__status-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
}

.shome__status-heading {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.shome__region {
  width: 280rpx;
  flex-shrink: 0;
}

.shome__status-title {
  font-size: 28rpx;
  font-weight: 700;
}

.shome__status-detail,
.shome__privacy {
  font-size: 22rpx;
  line-height: 1.5;
  overflow-wrap: anywhere;
}

.shome__privacy {
  color: #53625a;
}

.shome__animal--self {
  filter: drop-shadow(0 0 6rpx rgba(255, 255, 255, 0.85));
}

.shome__sky {
  z-index: 0;
}

.shome__scene-glass {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 5;
  background: linear-gradient(180deg, rgba(242, 251, 255, 0.18), rgba(230, 247, 255, 0.12));
  border: 2rpx solid rgba(255, 255, 255, 0.12);
  box-sizing: border-box;
  box-shadow: inset 0 0 48rpx rgba(255, 255, 255, 0.1);
  pointer-events: none;
}

.shome__scene-glass--leaving {
  animation: ranch-glass-fade-away 1.6s ease-in forwards;
}

.shome__sun {
  position: absolute;
  top: 48rpx;
  right: 40rpx;
  z-index: 1;
  width: 224rpx;
  height: 224rpx;
  pointer-events: none;
}

.shome__logo {
  position: absolute;
  top: 112rpx;
  left: 50%;
  z-index: 5;
  width: 440rpx;
  height: 330rpx;
  margin-left: -220rpx;
  pointer-events: none;
  transform-origin: center bottom;
}

.shome__logo--leaving {
  animation: ranch-logo-float-away 1.6s cubic-bezier(0.22, 0.61, 0.36, 1) forwards;
}

.shome__cloud-layer {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  pointer-events: none;
}

.shome__cloud-layer--back {
  z-index: 1;
}

.shome__landscape {
  z-index: 2;
}

.shome__animal-layer {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 3;
  pointer-events: none;
}

.shome__animal {
  position: absolute;
  overflow: hidden;
  transform: translate3d(-50%, -50%, 0) scaleX(var(--animal-direction));
  transform-origin: center bottom;
  animation: animal-sway 2.8s ease-in-out var(--sway-delay) infinite alternate;
}

.shome__animal-sprite-window {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.shome__animal-sprite {
  position: absolute;
  top: 0;
  left: 0;
  max-width: none;
}

.shome__cloud-layer--front {
  z-index: 4;
}

.shome__ranch-gate {
  position: absolute;
  bottom: calc(100rpx + constant(safe-area-inset-bottom));
  bottom: calc(100rpx + env(safe-area-inset-bottom));
  left: -20%;
  z-index: 6;
  width: 140%;
  height: 704rpx;
  overflow: visible;
  transform-origin: center bottom;
}

.shome__ranch-gate--opening {
  animation: ranch-gate-fade-away 1.6s ease-in forwards;
}

.shome__ranch-gate-image {
  position: absolute;
  bottom: -147rpx;
  left: -22px;
  width: 108%;
  z-index: 0;
}

.shome__ranch-gate-action {
  position: absolute;
  bottom: 220rpx;
  left: 50%;
  z-index: 2;
  transform: translateX(-50%);
}

.shome__cloud {
  position: absolute;
  overflow: hidden;
}

.shome__cloud-sprite {
  position: absolute;
  top: 0;
  left: 0;
  max-width: none;
}

.shome__cloud-sprite--large {
  width: 512rpx;
  height: 768rpx;
}

/* cloud (4) 为 1024×1536 精灵图，按 1:2 缩放后裁切一组大云簇 */
.shome__cloud-sprite--large {
  transform: translate(-24rpx, -70rpx);
}

.shome__cloud-sprite--small {
  width: 512rpx;
  height: 341rpx;
}

/* cloud5 为 1536×1024 精灵图，按 1:3 缩放后裁切独立小云 */
.shome__cloud-sprite--small-wide {
  transform: translate(-16rpx, -70rpx);
}

.shome__cloud-sprite--small-middle {
  transform: translate(-208rpx, -70rpx);
}

.shome__cloud-sprite--small-flat {
  transform: translate(-20rpx, -230rpx);
}

.shome__cloud-sprite--small-tiny {
  transform: translate(-406rpx, -238rpx);
}

.shome__cloud--back-one {
  top: 96rpx;
  width: 456rpx;
  height: 204rpx;
  opacity: 0.82;
  animation: cloud-drift-back-one 32s linear -8s infinite;
}

.shome__cloud--back-two {
  top: 72rpx;
  width: 170rpx;
  height: 70rpx;
  opacity: 0.7;
  animation: cloud-drift-back-two 38s linear -19s infinite;
}

.shome__cloud--back-three {
  top: 292rpx;
  width: 150rpx;
  height: 48rpx;
  opacity: 0.72;
  animation: cloud-drift-back-three 52s linear -28s infinite;
}

.shome__cloud--back-four {
  top: 340rpx;
  width: 110rpx;
  height: 70rpx;
  opacity: 0.76;
  animation: cloud-drift-back-four 48s linear -9s infinite;
}

.shome__cloud--front-one {
  top: 198rpx;
  width: 110rpx;
  height: 70rpx;
  opacity: 0.9;
  animation: cloud-drift-front-one 46s linear -15s infinite;
}

.shome__cloud--front-two {
  top: 408rpx;
  width: 46rpx;
  height: 32rpx;
  opacity: 0.95;
  animation: cloud-drift-front-two 55s linear -31s infinite;
}

/* 精灵切帧负责动作，轻微摇摆让同屏多只动物更自然。 */
@keyframes animal-sway {
  0% { transform: translate3d(-50%, -50%, 0) scaleX(var(--animal-direction)) rotate(-1deg); }
  100% { transform: translate3d(-50%, -52%, 0) scaleX(var(--animal-direction)) rotate(1deg); }
}

@keyframes ranch-gate-fade-away {
  0% {
    opacity: 1;
    transform: translate3d(0, 0, 0);
  }
  35% {
    opacity: 0.92;
  }
  100% {
    opacity: 0;
    transform: translate3d(0, 72rpx, 0);
  }
}

@keyframes ranch-logo-float-away {
  0% {
    opacity: 1;
    transform: translate3d(0, 0, 0) scale(1);
  }
  100% {
    opacity: 0;
    transform: translate3d(0, -260rpx, 0) scale(0.9);
  }
}

@keyframes ranch-glass-fade-away {
  from { opacity: 1; }
  to { opacity: 0; }
}

/* 水平移动时穿插上下浮动，避免两个 transform 动画互相覆盖 */
@keyframes cloud-drift-back-one {
  0% { transform: translate3d(-280rpx, 0, 0); }
  50% { transform: translate3d(330rpx, -12rpx, 0); }
  100% { transform: translate3d(900rpx, 0, 0); }
}

@keyframes cloud-drift-back-two {
  0% { transform: translate3d(-260rpx, 0, 0); }
  50% { transform: translate3d(360rpx, 10rpx, 0); }
  100% { transform: translate3d(920rpx, 0, 0); }
}

@keyframes cloud-drift-back-three {
  0% { transform: translate3d(-180rpx, 0, 0); }
  50% { transform: translate3d(360rpx, -8rpx, 0); }
  100% { transform: translate3d(860rpx, 0, 0); }
}

@keyframes cloud-drift-back-four {
  0% { transform: translate3d(-150rpx, 0, 0); }
  50% { transform: translate3d(350rpx, 9rpx, 0); }
  100% { transform: translate3d(860rpx, 0, 0); }
}

@keyframes cloud-drift-front-one {
  0% { transform: translate3d(-390rpx, 0, 0); }
  50% { transform: translate3d(260rpx, -14rpx, 0); }
  100% { transform: translate3d(900rpx, 0, 0); }
}

@keyframes cloud-drift-front-two {
  0% { transform: translate3d(-300rpx, 0, 0); }
  50% { transform: translate3d(350rpx, 12rpx, 0); }
  100% { transform: translate3d(880rpx, 0, 0); }
}
</style>
