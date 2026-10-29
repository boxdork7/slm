<!-- 新首页标签 -->
<template>
  <view class="shome">
    <image
      class="shome__background shome__sky"
      src="/static/images/pixel-ranch/sky-background.png"
      mode="aspectFill"
    />
    <!-- 参考图右上天空区域的太阳 -->
    <image
      class="shome__sun"
      src="/static/images/pixel-ranch/sun.png"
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
  </view>
</template>

<script lang="ts" setup>
import type { NearbyAnimalVo } from '@/api/app/home/homeTypes'
import { listNearbyAnimals } from '@/api/app/home/homeApi'

/** 精灵图每行列数与行数，图片尺寸为 1536 × 1024，单格为 512 × 512。 */
const DEFAULT_FRAME_COLUMNS = 3
const DEFAULT_FRAME_ROWS = 2
const ANIMATION_TICK_INTERVAL = 80
const NEAREST_DEPTH = 88
const FARTHEST_DEPTH = 48
const NEAREST_ANIMAL_SIZE = 188
const FARTHEST_ANIMAL_SIZE = 82

/** 接口数据加载完成前不渲染动物，避免本地演示数据闪现。 */
const nearbyAnimals = ref<NearbyAnimalVo[]>([])
const animationTick = ref(0)
let animationTimer: ReturnType<typeof setInterval> | undefined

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
  const [err, data] = await listNearbyAnimals()
  if (!err) {
    nearbyAnimals.value = normalizeNearbyAnimals(data || [])
  }
}

onMounted(() => {
  animationTimer = setInterval(() => {
    animationTick.value += 1
  }, ANIMATION_TICK_INTERVAL)
  loadNearbyAnimals()
})

onBeforeUnmount(() => {
  if (animationTimer) {
    clearInterval(animationTimer)
  }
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

.shome__sky {
  z-index: 0;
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
