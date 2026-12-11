<!-- 后台动物精灵图动态预览组件 -->
<template>
  <el-popover v-if="resolvedSrc" placement="right" :width="280" trigger="hover">
    <template #reference>
      <div class="sprite-preview" :style="boxStyle">
        <img class="sprite-preview__sheet" :class="sheetClass" :src="resolvedSrc" :style="sheetStyle" alt="animal sprite" />
      </div>
    </template>
    <div class="sprite-popover">
      <div class="sprite-popover__meta">帧布局 {{ columns }} × {{ rows }} · 间隔 {{ interval }} ms</div>
      <img class="sprite-popover__full" :src="resolvedSrc" alt="full sprite sheet" />
    </div>
  </el-popover>
  <span v-else>-</span>
</template>

<script setup lang="ts">
import { resolveAnimalSpriteUrl } from '@/utils/animalSprite'

const props = withDefaults(
  defineProps<{
    src?: string
    size?: number
    frameColumns?: number
    frameRows?: number
    frameInterval?: number
  }>(),
  {
    src: '',
    size: 52,
    frameColumns: 3,
    frameRows: 2,
    frameInterval: 280
  }
)

const PRESETS = new Set(['3x2', '2x2', '4x2', '4x1', '3x1', '6x1', '2x1'])

const resolvedSrc = computed(() => resolveAnimalSpriteUrl(props.src))
const columns = computed(() => Math.min(20, Math.max(1, props.frameColumns || 3)))
const rows = computed(() => Math.min(20, Math.max(1, props.frameRows || 2)))
const interval = computed(() => Math.min(5000, Math.max(80, props.frameInterval || 280)))
const frameCount = computed(() => columns.value * rows.value)
const presetKey = computed(() => {
  const key = `${columns.value}x${rows.value}`
  return PRESETS.has(key) ? key : ''
})

/** 非预置行列网格时启用轻量帧索引兜底，保证任意 1..20 行列均可动态预览。 */
const fallbackFrame = ref(0)
let fallbackTimer: ReturnType<typeof setInterval> | undefined

const syncFallbackTimer = () => {
  if (fallbackTimer) {
    clearInterval(fallbackTimer)
    fallbackTimer = undefined
  }
  fallbackFrame.value = 0
  if (presetKey.value || frameCount.value <= 1) {
    return
  }
  fallbackTimer = setInterval(() => {
    fallbackFrame.value = (fallbackFrame.value + 1) % frameCount.value
  }, interval.value)
}

watch([presetKey, frameCount, interval], syncFallbackTimer, { immediate: true })

onBeforeUnmount(() => {
  if (fallbackTimer) {
    clearInterval(fallbackTimer)
  }
})

const boxStyle = computed(() => ({
  width: `${props.size}px`,
  height: `${props.size}px`
}))

const sheetClass = computed(() => (presetKey.value ? `sprite-preview__sheet--${presetKey.value}` : ''))

const sheetStyle = computed(() => {
  const style: Record<string, string> = {
    width: `${props.size * columns.value}px`,
    height: `${props.size * rows.value}px`
  }
  if (presetKey.value && frameCount.value > 1) {
    style.animationDuration = `${frameCount.value * interval.value}ms`
  } else if (!presetKey.value && frameCount.value > 1) {
    const col = fallbackFrame.value % columns.value
    const row = Math.floor(fallbackFrame.value / columns.value)
    style.transform = `translate3d(${-col * props.size}px, ${-row * props.size}px, 0)`
  }
  return style
})
</script>

<style scoped>
.sprite-preview {
  position: relative;
  display: inline-block;
  overflow: hidden;
  border-radius: 10px;
  background: radial-gradient(circle at 50% 68%, #daf2c4 0%, #b4df9e 78%, #98cb83 100%);
  border: 1px solid #86ba72;
  vertical-align: middle;
  cursor: pointer;
}

.sprite-preview__sheet {
  position: absolute;
  top: 0;
  left: 0;
  max-width: none;
  image-rendering: pixelated;
}

.sprite-preview__sheet--3x2 {
  animation: pc-sprite-3x2 1.68s steps(1, end) infinite;
}

.sprite-preview__sheet--2x2 {
  animation: pc-sprite-2x2 1.12s steps(1, end) infinite;
}

.sprite-preview__sheet--4x2 {
  animation: pc-sprite-4x2 2.24s steps(1, end) infinite;
}

.sprite-preview__sheet--4x1 {
  animation: pc-sprite-4x1 1.12s steps(1, end) infinite;
}

.sprite-preview__sheet--3x1 {
  animation: pc-sprite-3x1 0.84s steps(1, end) infinite;
}

.sprite-preview__sheet--6x1 {
  animation: pc-sprite-6x1 1.68s steps(1, end) infinite;
}

.sprite-preview__sheet--2x1 {
  animation: pc-sprite-2x1 0.56s steps(1, end) infinite;
}

.sprite-popover__meta {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}

.sprite-popover__full {
  width: 100%;
  border-radius: 6px;
  border: 1px solid var(--el-border-color-lighter);
  image-rendering: pixelated;
}

@keyframes pc-sprite-3x2 {
  0% {
    transform: translate3d(0%, 0%, 0);
  }
  16.6667% {
    transform: translate3d(-33.3333%, 0%, 0);
  }
  33.3333% {
    transform: translate3d(-66.6667%, 0%, 0);
  }
  50% {
    transform: translate3d(0%, -50%, 0);
  }
  66.6667% {
    transform: translate3d(-33.3333%, -50%, 0);
  }
  83.3333% {
    transform: translate3d(-66.6667%, -50%, 0);
  }
  100% {
    transform: translate3d(0%, 0%, 0);
  }
}

@keyframes pc-sprite-2x2 {
  0% {
    transform: translate3d(0%, 0%, 0);
  }
  25% {
    transform: translate3d(-50%, 0%, 0);
  }
  50% {
    transform: translate3d(0%, -50%, 0);
  }
  75% {
    transform: translate3d(-50%, -50%, 0);
  }
  100% {
    transform: translate3d(0%, 0%, 0);
  }
}

@keyframes pc-sprite-4x2 {
  0% {
    transform: translate3d(0%, 0%, 0);
  }
  12.5% {
    transform: translate3d(-25%, 0%, 0);
  }
  25% {
    transform: translate3d(-50%, 0%, 0);
  }
  37.5% {
    transform: translate3d(-75%, 0%, 0);
  }
  50% {
    transform: translate3d(0%, -50%, 0);
  }
  62.5% {
    transform: translate3d(-25%, -50%, 0);
  }
  75% {
    transform: translate3d(-50%, -50%, 0);
  }
  87.5% {
    transform: translate3d(-75%, -50%, 0);
  }
  100% {
    transform: translate3d(0%, 0%, 0);
  }
}

@keyframes pc-sprite-4x1 {
  0% {
    transform: translate3d(0%, 0%, 0);
  }
  25% {
    transform: translate3d(-25%, 0%, 0);
  }
  50% {
    transform: translate3d(-50%, 0%, 0);
  }
  75% {
    transform: translate3d(-75%, 0%, 0);
  }
  100% {
    transform: translate3d(0%, 0%, 0);
  }
}

@keyframes pc-sprite-3x1 {
  0% {
    transform: translate3d(0%, 0%, 0);
  }
  33.3333% {
    transform: translate3d(-33.3333%, 0%, 0);
  }
  66.6667% {
    transform: translate3d(-66.6667%, 0%, 0);
  }
  100% {
    transform: translate3d(0%, 0%, 0);
  }
}

@keyframes pc-sprite-6x1 {
  0% {
    transform: translate3d(0%, 0%, 0);
  }
  16.6667% {
    transform: translate3d(-16.6667%, 0%, 0);
  }
  33.3333% {
    transform: translate3d(-33.3333%, 0%, 0);
  }
  50% {
    transform: translate3d(-50%, 0%, 0);
  }
  66.6667% {
    transform: translate3d(-66.6667%, 0%, 0);
  }
  83.3333% {
    transform: translate3d(-83.3333%, 0%, 0);
  }
  100% {
    transform: translate3d(0%, 0%, 0);
  }
}

@keyframes pc-sprite-2x1 {
  0% {
    transform: translate3d(0%, 0%, 0);
  }
  50% {
    transform: translate3d(-50%, 0%, 0);
  }
  100% {
    transform: translate3d(0%, 0%, 0);
  }
}
</style>
