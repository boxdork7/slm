<!-- 草原动物精灵图渲染组件，优先走纯 CSS 合成层切帧 -->
<template>
  <view class="animal-sprite" :style="wrapperStyle">
    <view class="animal-sprite__window">
      <image
        v-if="displaySrc"
        :key="`${retryKey}-${displaySrc}`"
        class="animal-sprite__sheet"
        :class="sheetClass"
        :src="displaySrc"
        :style="sheetStyle"
        @error="handleError"
      />
    </view>
  </view>
</template>

<script lang="ts" setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { SystemConfig } from '@/systemConfig'
import { resolveAnimalSpriteUrl } from '@/utils/animalSprite'
import { buildSpriteAnimationSpec, getSpriteFrameTranslate } from '@/utils/ranchSpriteEngine'
import { invalidateMiniappSpriteCache, loadMiniappSpriteToLocal, shouldProxySpriteLocally } from '@/utils/ranchSpriteLoader'

const props = withDefaults(defineProps<{
  /** 精灵图资源地址 */
  src: string
  /** 显示窗口尺寸（rpx） */
  size?: number
  /** 精灵图列数 */
  frameColumns?: number
  /** 精灵图行数 */
  frameRows?: number
  /** 切帧间隔（毫秒） */
  frameInterval?: number
  /** 起始帧偏移 */
  frameOffset?: number
  /** 朝向：left 原方向，right 水平镜像 */
  direction?: 'left' | 'right'
  /** 重试建构键，自增可强制图片重新加载 */
  retryKey?: number
}>(), {
  size: 128,
  frameColumns: 3,
  frameRows: 2,
  frameInterval: 280,
  frameOffset: 0,
  direction: 'left',
  retryKey: 0,
})

const emit = defineEmits<{
  error: [url: string]
}>()

const resolvedSrc = computed(() => resolveAnimalSpriteUrl(props.src || '', SystemConfig.api.baseUrl))
const localProxySrc = ref('')
const triedLocalProxy = ref(false)
let proxyRequestSeq = 0

const displaySrc = computed(() => {
  const target = resolvedSrc.value
  if (!target) return ''
  if (localProxySrc.value) return localProxySrc.value
  if (shouldProxySpriteLocally(target)) return ''
  return target
})

async function resolveForRealDevice(target: string) {
  const currentSeq = ++proxyRequestSeq
  localProxySrc.value = ''
  triedLocalProxy.value = false
  if (!target || !shouldProxySpriteLocally(target)) {
    return
  }
  triedLocalProxy.value = true
  const localPath = await loadMiniappSpriteToLocal(target)
  if (currentSeq !== proxyRequestSeq) return
  if (localPath) {
    localProxySrc.value = localPath
  } else {
    emit('error', target)
  }
}

watch(
  [resolvedSrc, () => props.retryKey],
  ([target]) => {
    resolveForRealDevice(target)
  },
  { immediate: true },
)

const spec = computed(() => buildSpriteAnimationSpec({
  frameColumns: props.frameColumns,
  frameRows: props.frameRows,
  frameInterval: props.frameInterval,
  frameOffset: props.frameOffset,
}))

/** 仅当管理员上传了非预置行列网格时启用轻量兜底定时器。 */
const fallbackFrame = ref(0)
let fallbackTimer: ReturnType<typeof setInterval> | undefined

function syncFallbackTimer() {
  if (fallbackTimer) {
    clearInterval(fallbackTimer)
    fallbackTimer = undefined
  }
  if (spec.value.presetName || spec.value.frameCount <= 1) {
    return
  }
  fallbackFrame.value = spec.value.frameOffset
  fallbackTimer = setInterval(() => {
    fallbackFrame.value = (fallbackFrame.value + 1) % spec.value.frameCount
  }, spec.value.interval)
}

watch(spec, syncFallbackTimer, { immediate: true })

onBeforeUnmount(() => {
  if (fallbackTimer) {
    clearInterval(fallbackTimer)
  }
})

const wrapperStyle = computed(() => ({
  width: `${props.size}rpx`,
  height: `${props.size}rpx`,
  transform: props.direction === 'right' ? 'scaleX(-1)' : 'scaleX(1)',
}))

const sheetClass = computed(() => (spec.value.presetName ? `animal-sprite__sheet--${spec.value.presetName}` : ''))

const sheetStyle = computed(() => {
  const baseStyle: Record<string, string> = {
    width: `${props.size * spec.value.columns}rpx`,
    height: `${props.size * spec.value.rows}rpx`,
  }
  if (spec.value.presetName && spec.value.frameCount > 1) {
    baseStyle.animationDuration = `${spec.value.cycleDurationMs}ms`
    baseStyle.animationDelay = `${spec.value.initialDelayMs}ms`
  } else if (!spec.value.presetName && spec.value.frameCount > 1) {
    const pos = getSpriteFrameTranslate(spec.value, props.size, fallbackFrame.value)
    baseStyle.transform = `translate3d(${pos.x}rpx, ${pos.y}rpx, 0)`
  }
  return baseStyle
})

async function handleError() {
  const target = resolvedSrc.value
  if (localProxySrc.value && target) {
    invalidateMiniappSpriteCache(target)
    localProxySrc.value = ''
  }
  if (target && !triedLocalProxy.value && /^https?:\/\//i.test(target)) {
    triedLocalProxy.value = true
    const currentSeq = ++proxyRequestSeq
    const localPath = await loadMiniappSpriteToLocal(target)
    if (currentSeq === proxyRequestSeq && localPath) {
      localProxySrc.value = localPath
      return
    }
  }
  emit('error', target)
}
</script>

<style lang="scss" scoped>
.animal-sprite {
  position: relative;
  display: inline-block;
  flex-shrink: 0;
}

.animal-sprite__window {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.animal-sprite__sheet {
  position: absolute;
  top: 0;
  left: 0;
  max-width: none;
  image-rendering: pixelated;
  will-change: transform;
}

.animal-sprite__sheet--ranch-sprite-3x2 {
  animation-name: ranch-sprite-3x2;
  animation-timing-function: steps(1, end);
  animation-iteration-count: infinite;
}

.animal-sprite__sheet--ranch-sprite-2x2 {
  animation-name: ranch-sprite-2x2;
  animation-timing-function: steps(1, end);
  animation-iteration-count: infinite;
}

.animal-sprite__sheet--ranch-sprite-4x2 {
  animation-name: ranch-sprite-4x2;
  animation-timing-function: steps(1, end);
  animation-iteration-count: infinite;
}

.animal-sprite__sheet--ranch-sprite-4x1 {
  animation-name: ranch-sprite-4x1;
  animation-timing-function: steps(1, end);
  animation-iteration-count: infinite;
}

.animal-sprite__sheet--ranch-sprite-3x1 {
  animation-name: ranch-sprite-3x1;
  animation-timing-function: steps(1, end);
  animation-iteration-count: infinite;
}

.animal-sprite__sheet--ranch-sprite-6x1 {
  animation-name: ranch-sprite-6x1;
  animation-timing-function: steps(1, end);
  animation-iteration-count: infinite;
}

.animal-sprite__sheet--ranch-sprite-2x1 {
  animation-name: ranch-sprite-2x1;
  animation-timing-function: steps(1, end);
  animation-iteration-count: infinite;
}

/* 3列2行（标准草食动物精灵图 1536×1024，6帧） */
@keyframes ranch-sprite-3x2 {
  0% { transform: translate3d(0%, 0%, 0); }
  16.6667% { transform: translate3d(-33.3333%, 0%, 0); }
  33.3333% { transform: translate3d(-66.6667%, 0%, 0); }
  50% { transform: translate3d(0%, -50%, 0); }
  66.6667% { transform: translate3d(-33.3333%, -50%, 0); }
  83.3333% { transform: translate3d(-66.6667%, -50%, 0); }
  100% { transform: translate3d(0%, 0%, 0); }
}

@keyframes ranch-sprite-2x2 {
  0% { transform: translate3d(0%, 0%, 0); }
  25% { transform: translate3d(-50%, 0%, 0); }
  50% { transform: translate3d(0%, -50%, 0); }
  75% { transform: translate3d(-50%, -50%, 0); }
  100% { transform: translate3d(0%, 0%, 0); }
}

@keyframes ranch-sprite-4x2 {
  0% { transform: translate3d(0%, 0%, 0); }
  12.5% { transform: translate3d(-25%, 0%, 0); }
  25% { transform: translate3d(-50%, 0%, 0); }
  37.5% { transform: translate3d(-75%, 0%, 0); }
  50% { transform: translate3d(0%, -50%, 0); }
  62.5% { transform: translate3d(-25%, -50%, 0); }
  75% { transform: translate3d(-50%, -50%, 0); }
  87.5% { transform: translate3d(-75%, -50%, 0); }
  100% { transform: translate3d(0%, 0%, 0); }
}

@keyframes ranch-sprite-4x1 {
  0% { transform: translate3d(0%, 0%, 0); }
  25% { transform: translate3d(-25%, 0%, 0); }
  50% { transform: translate3d(-50%, 0%, 0); }
  75% { transform: translate3d(-75%, 0%, 0); }
  100% { transform: translate3d(0%, 0%, 0); }
}

@keyframes ranch-sprite-3x1 {
  0% { transform: translate3d(0%, 0%, 0); }
  33.3333% { transform: translate3d(-33.3333%, 0%, 0); }
  66.6667% { transform: translate3d(-66.6667%, 0%, 0); }
  100% { transform: translate3d(0%, 0%, 0); }
}

@keyframes ranch-sprite-6x1 {
  0% { transform: translate3d(0%, 0%, 0); }
  16.6667% { transform: translate3d(-16.6667%, 0%, 0); }
  33.3333% { transform: translate3d(-33.3333%, 0%, 0); }
  50% { transform: translate3d(-50%, 0%, 0); }
  66.6667% { transform: translate3d(-66.6667%, 0%, 0); }
  83.3333% { transform: translate3d(-83.3333%, 0%, 0); }
  100% { transform: translate3d(0%, 0%, 0); }
}

@keyframes ranch-sprite-2x1 {
  0% { transform: translate3d(0%, 0%, 0); }
  50% { transform: translate3d(-50%, 0%, 0); }
  100% { transform: translate3d(0%, 0%, 0); }
}
</style>
