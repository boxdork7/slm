<!-- 下班温柔询问弹窗：到达下班时间后亲切询问用户是否下班并支持一键下班打卡 -->
<template>
  <wd-popup
    v-model="visible"
    position="center"
    :radius="32"
    :z-index="230"
    :close-on-click-modal="true"
    custom-style="width:636rpx;background:transparent;overflow:visible;"
    @click-modal="handleSnooze"
  >
    <view class="offwork-card">
      <view class="offwork-card__ribbon">
        <image class="offwork-card__ribbon-icon" :src="RANCH_ICONS.alarmClock" mode="aspectFit" />
        <text class="offwork-card__ribbon-text">{{ promptCopy.subtitle }}</text>
      </view>

      <!-- 专属搭档在门口迎接下班 -->
      <view class="offwork-card__stage">
        <AnimalSprite
          v-if="animalSpriteUrl"
          :src="animalSpriteUrl"
          :size="164"
          :frame-columns="status?.animal?.frameColumns || 3"
          :frame-rows="status?.animal?.frameRows || 2"
          :frame-interval="status?.animal?.frameInterval || 280"
          direction="left"
        />
        <image
          v-else
          class="offwork-card__fallback-icon"
          :src="RANCH_ICONS.overtime"
          mode="aspectFit"
        />
      </view>

      <text class="offwork-card__title">{{ promptCopy.title }}</text>
      <text class="offwork-card__message">{{ promptCopy.message }}</text>

      <!-- 今日班次信息条 -->
      <view class="offwork-card__meta-strip">
        <view class="offwork-card__meta-item">
          <text class="offwork-card__meta-lbl">今日上工</text>
          <text class="offwork-card__meta-val">{{ checkInHm || '--:--' }}</text>
        </view>
        <view class="offwork-card__meta-divider" />
        <view class="offwork-card__meta-item">
          <text class="offwork-card__meta-lbl">计划下班</text>
          <text class="offwork-card__meta-val offwork-card__meta-val--warm">{{ status?.workEndTime || '18:00' }}</text>
        </view>
      </view>

      <!-- 亲切回复按钮组 -->
      <view class="offwork-card__actions">
        <wd-button
          block
          type="primary"
          :loading="submitting"
          custom-style="height:84rpx;border-radius:42rpx;background:linear-gradient(180deg,#5BA255 0%,#3E7D3C 100%);border:3rpx solid #F6DFA0;color:#FFF8DF;font-size:28rpx;font-weight:700;box-shadow:0 6rpx 0 #244D2A;"
          @click="handleCheckOut"
        >
          {{ promptCopy.confirmLabel }}
        </wd-button>

        <wd-button
          block
          plain
          :disabled="submitting"
          custom-style="margin-top:16rpx;height:76rpx;border-radius:38rpx;border:2rpx solid #C89F65;color:#6E4E2E;background:#FFFDF7;font-size:25rpx;font-weight:700;"
          @click="handleSnooze"
        >
          {{ promptCopy.snoozeLabel }}
        </wd-button>
      </view>

      <view class="offwork-card__dismiss" @click="handleDismissToday">
        <text class="offwork-card__dismiss-text">今晚先不用提醒啦，忙完我再自己点下班</text>
      </view>
    </view>
  </wd-popup>
</template>

<script lang="ts" setup>
import type { CheckInStatusVo } from '@/api/app/checkIn/checkInTypes'
import { checkOutToday } from '@/api/app/checkIn/checkInApi'
import AnimalSprite from '@/components/ranch/AnimalSprite.vue'
import { SystemConfig } from '@/systemConfig'
import { resolveAnimalSpriteUrl } from '@/utils/animalSprite'
import { RANCH_ICONS } from '@/utils/ranchMood'
import {
  DEFAULT_OFF_WORK_SNOOZE_MINUTES,
  evaluateWorkShift,
  extractTimeHm,
  getOffWorkPromptCopy,
} from '@/utils/ranchWorkSchedule'
import { useToast } from '@/wd'

const props = defineProps<{
  modelValue: boolean
  status: CheckInStatusVo | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  checkedOut: [status: CheckInStatusVo]
  snooze: [minutes: number]
  dismiss: []
}>()

const toast = useToast()
const submitting = ref(false)

const visible = computed({
  get: () => props.modelValue,
  set: (val: boolean) => emit('update:modelValue', val),
})

const animalSpriteUrl = computed(() => {
  const raw = props.status?.animal?.spriteImg
  return raw ? resolveAnimalSpriteUrl(raw, SystemConfig.api.baseUrl) : ''
})

const checkInHm = computed(() => extractTimeHm(props.status?.checkInTime))

const shiftEval = computed(() => {
  return evaluateWorkShift({
    checkedIn: props.status?.checkedIn,
    checkedOut: props.status?.checkedOut,
    checkInDate: props.status?.checkInDate,
    checkInTime: props.status?.checkInTime,
    checkOutTime: props.status?.checkOutTime,
    workStartTime: props.status?.workStartTime,
    workEndTime: props.status?.workEndTime,
    workScheduleConfigured: props.status?.workScheduleConfigured,
  })
})

const promptCopy = computed(() => {
  return getOffWorkPromptCopy({
    animalName: props.status?.animal?.animalName,
    workEndTime: props.status?.workEndTime,
    overtimeMinutes: shiftEval.value.overtimeMinutes,
  })
})

async function handleCheckOut() {
  if (submitting.value) return
  submitting.value = true
  const [err, data] = await checkOutToday()
  submitting.value = false
  if (err || !data) {
    toast.error(err?.message || '下班打卡失败，请稍后重试')
    return
  }
  const finishedEval = evaluateWorkShift({
    checkedIn: data.checkedIn,
    checkedOut: data.checkedOut,
    checkInDate: data.checkInDate,
    checkInTime: data.checkInTime,
    checkOutTime: data.checkOutTime,
    workStartTime: data.workStartTime,
    workEndTime: data.workEndTime,
    workScheduleConfigured: data.workScheduleConfigured,
  })
  const durationSuffix = finishedEval.workedDurationText ? `，今日搬砖 ${finishedEval.workedDurationText}` : ''
  toast.success(`下班打卡成功${durationSuffix}，好好休息呀！`)
  visible.value = false
  emit('checkedOut', data)
}

function handleSnooze() {
  visible.value = false
  emit('snooze', DEFAULT_OFF_WORK_SNOOZE_MINUTES)
  toast.info('好的，30分钟后我再轻轻来问你哦')
}

function handleDismissToday() {
  visible.value = false
  emit('dismiss')
  toast.info('今晚不再自动弹窗，忙完随时可在顶部点下班打卡')
}
</script>

<style lang="scss" scoped>
.offwork-card {
  padding: 32rpx 30rpx 26rpx;
  border-radius: 32rpx;
  background: linear-gradient(180deg, #fffdf6 0%, #f8ebd0 100%);
  border: 6rpx solid #c89552;
  box-shadow: 0 14rpx 0 rgba(107, 68, 35, 0.28), 0 22rpx 46rpx rgba(36, 22, 10, 0.34);
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.offwork-card__ribbon {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
  background: linear-gradient(180deg, #fce2ae 0%, #f4c878 100%);
  border: 2rpx solid #b97d34;
  margin-bottom: 18rpx;
}

.offwork-card__ribbon-icon {
  width: 28rpx;
  height: 28rpx;
  image-rendering: pixelated;
}

.offwork-card__ribbon-text {
  font-size: 21rpx;
  font-weight: 800;
  color: #5c3210;
}

.offwork-card__stage {
  width: 196rpx;
  height: 196rpx;
  border-radius: 999rpx;
  background: radial-gradient(circle at 50% 60%, #ffe8b8 0%, #f3cf90 66%, #e1ae65 100%);
  border: 4rpx solid #c88d42;
  box-shadow: inset 0 8rpx 16rpx rgba(255, 252, 236, 0.65);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}

.offwork-card__fallback-icon {
  width: 96rpx;
  height: 96rpx;
  image-rendering: pixelated;
}

.offwork-card__title {
  font-size: 31rpx;
  font-weight: 800;
  color: #3f2711;
  line-height: 1.38;
  margin-bottom: 10rpx;
}

.offwork-card__message {
  font-size: 23rpx;
  line-height: 1.58;
  color: #6e5032;
  margin-bottom: 22rpx;
}

.offwork-card__meta-strip {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 14rpx 18rpx;
  border-radius: 20rpx;
  background: rgba(255, 253, 247, 0.9);
  border: 2rpx solid #dec89c;
  margin-bottom: 24rpx;
  box-sizing: border-box;
}

.offwork-card__meta-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.offwork-card__meta-lbl {
  font-size: 20rpx;
  color: #8b6c4a;
}

.offwork-card__meta-val {
  font-size: 28rpx;
  font-weight: 800;
  color: #3f2711;
}

.offwork-card__meta-val--warm {
  color: #c86424;
}

.offwork-card__meta-divider {
  width: 2rpx;
  height: 44rpx;
  background: #dec89c;
}

.offwork-card__actions {
  width: 100%;
}

.offwork-card__dismiss {
  margin-top: 16rpx;
  padding: 8rpx 0;
}

.offwork-card__dismiss-text {
  font-size: 21rpx;
  color: #8f7455;
  text-decoration: underline;
}
</style>
