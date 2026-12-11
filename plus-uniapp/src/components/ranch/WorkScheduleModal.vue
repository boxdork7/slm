<!-- 上下班时间设置弹窗：进草原前定好班次，到点温柔提醒下班打卡 -->
<template>
  <wd-popup
    v-model="visible"
    position="bottom"
    :radius="32"
    :z-index="225"
    safe-area-inset-bottom
    :close-on-click-modal="true"
    custom-style="background:#FAF4E4;border-top:6rpx solid #C89F65;"
    @click-modal="handleClose"
  >
    <view class="schedule-sheet">
      <view class="schedule-sheet__head">
        <view class="schedule-sheet__title-wrap">
          <image class="schedule-sheet__head-icon" :src="RANCH_ICONS.alarmClock" mode="aspectFit" />
          <view>
            <text class="schedule-sheet__title">
              {{ pendingCheckIn ? '进草原前，先定个上下班时间' : '设置我的上下班时间' }}
            </text>
            <text class="schedule-sheet__sub">
              {{ pendingCheckIn ? '定好班次即可开闸上工，到下班点我会亲切问你下班了没' : '调整后今日下班提醒与倒计时会立即按新班次生效' }}
            </text>
          </view>
        </view>
        <view class="schedule-sheet__close" @click="handleClose">
          <wd-icon name="close" size="30rpx" color="#6E4E2E" />
        </view>
      </view>

      <!-- 常见班次一键预设 -->
      <scroll-view class="schedule-presets" scroll-x :show-scrollbar="false">
        <view class="schedule-presets__inner">
          <view
            v-for="preset in WORK_SCHEDULE_PRESETS"
            :key="preset.id"
            class="schedule-preset-chip"
            :class="{
              'schedule-preset-chip--active':
                startTime === preset.startTime && endTime === preset.endTime,
            }"
            @click="applyPreset(preset.startTime, preset.endTime)"
          >
            <text class="schedule-preset-chip__label">{{ preset.label }}</text>
          </view>
        </view>
      </scroll-view>

      <!-- 上班 / 下班时间卡片切换 -->
      <view class="schedule-cards">
        <view
          class="schedule-card"
          :class="{ 'schedule-card--active': activeField === 'start' }"
          @click="activeField = 'start'"
        >
          <text class="schedule-card__label">上班时间</text>
          <text class="schedule-card__time">{{ startTime }}</text>
          <text class="schedule-card__hint">{{ activeField === 'start' ? '下方滚轮调节中' : '点击调节' }}</text>
        </view>

        <view class="schedule-cards__mid">
          <text class="schedule-cards__arrow">→</text>
          <text class="schedule-cards__duration">{{ durationLabel }}</text>
        </view>

        <view
          class="schedule-card"
          :class="{ 'schedule-card--active': activeField === 'end' }"
          @click="activeField = 'end'"
        >
          <text class="schedule-card__label">下班时间</text>
          <text class="schedule-card__time">{{ endTime }}</text>
          <text class="schedule-card__hint">{{ activeField === 'end' ? '下方滚轮调节中' : '点击调节' }}</text>
        </view>
      </view>

      <!-- 滚轮时间选择器（支持 H5 与微信小程序） -->
      <view class="schedule-wheel">
        <view class="schedule-wheel__caption">
          <text class="schedule-wheel__caption-text">
            当前调节：{{ activeField === 'start' ? '上班时间' : '下班时间' }}（24小时制）
          </text>
        </view>
        <wd-datetime-picker-view
          v-if="visible"
          :key="activeField"
          v-model="activeTimeValue"
          type="time"
          :columns-height="176"
          :immediate-change="true"
        />
      </view>

      <!-- 温柔下班提醒开关 -->
      <view class="schedule-reminder-row">
        <view class="schedule-reminder-row__info">
          <text class="schedule-reminder-row__title">到点温柔询问是否下班</text>
          <text class="schedule-reminder-row__desc">到达 {{ endTime }} 后自动提醒你下班打卡，不错过准点收工</text>
        </view>
        <wd-switch
          v-model="reminderEnabled"
          active-color="#4B8A46"
          inactive-color="#D9C8A9"
          size="44rpx"
        />
      </view>

      <text v-if="validationError" class="schedule-error">{{ validationError }}</text>

      <!-- 操作按钮 -->
      <view class="schedule-actions">
        <wd-button
          block
          type="primary"
          :loading="submitting"
          :disabled="!isFormValid"
          custom-style="height:84rpx;border-radius:42rpx;background:linear-gradient(180deg,#5BA255 0%,#3E7D3C 100%);border:3rpx solid #F6DFA0;color:#FFF8DF;font-size:28rpx;font-weight:700;box-shadow:0 6rpx 0 #244D2A;"
          @click="handleSave"
        >
          {{ pendingCheckIn ? '保存并开闸上工' : '保存上下班时间' }}
        </wd-button>
      </view>
    </view>
  </wd-popup>
</template>

<script lang="ts" setup>
import type { WorkScheduleVo } from '@/api/app/checkIn/checkInTypes'
import { saveWorkSchedule } from '@/api/app/checkIn/checkInApi'
import { RANCH_ICONS } from '@/utils/ranchMood'
import {
  DEFAULT_WORK_END_TIME,
  DEFAULT_WORK_START_TIME,
  WORK_SCHEDULE_PRESETS,
  formatWorkScheduleSummary,
  isValidWorkSchedule,
} from '@/utils/ranchWorkSchedule'
import { useToast } from '@/wd'

const props = withDefaults(defineProps<{
  modelValue: boolean
  pendingCheckIn?: boolean
  initialStartTime?: string | null
  initialEndTime?: string | null
  initialReminderEnabled?: boolean
}>(), {
  pendingCheckIn: false,
  initialStartTime: null,
  initialEndTime: null,
  initialReminderEnabled: true,
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  saved: [schedule: WorkScheduleVo]
  cancel: []
}>()

const toast = useToast()

const visible = computed({
  get: () => props.modelValue,
  set: (val: boolean) => emit('update:modelValue', val),
})

const activeField = ref<'start' | 'end'>('start')
const startTime = ref(DEFAULT_WORK_START_TIME)
const endTime = ref(DEFAULT_WORK_END_TIME)
const reminderEnabled = ref(true)
const submitting = ref(false)

const activeTimeValue = computed({
  get: () => (activeField.value === 'start' ? startTime.value : endTime.value),
  set: (val: string | number) => {
    const str = String(val || '')
    if (!str) return
    if (activeField.value === 'start') {
      startTime.value = str
    } else {
      endTime.value = str
    }
  },
})

const isFormValid = computed(() => isValidWorkSchedule(startTime.value, endTime.value))

const validationError = computed(() => {
  if (startTime.value === endTime.value) {
    return '上班时间与下班时间不能相同哦，请调整其中一个时间'
  }
  return ''
})

const durationLabel = computed(() => formatWorkScheduleSummary(startTime.value, endTime.value))

function applyPreset(start: string, end: string) {
  startTime.value = start
  endTime.value = end
}

function syncInitialValues() {
  startTime.value = props.initialStartTime || DEFAULT_WORK_START_TIME
  endTime.value = props.initialEndTime || DEFAULT_WORK_END_TIME
  reminderEnabled.value = props.initialReminderEnabled !== false
  activeField.value = 'start'
}

async function handleSave() {
  if (submitting.value) return
  if (!isFormValid.value) {
    toast.warning(validationError.value || '请先选择有效的上下班时间')
    return
  }
  submitting.value = true
  const [err, data] = await saveWorkSchedule({
    workStartTime: startTime.value,
    workEndTime: endTime.value,
    reminderEnabled: reminderEnabled.value,
  })
  submitting.value = false
  if (err || !data) {
    toast.error(err?.message || '保存上下班时间失败，请重试')
    return
  }
  toast.success(
    props.pendingCheckIn
      ? `班次 ${data.workStartTime} - ${data.workEndTime} 已设定，马上为你开闸！`
      : `已更新班次为 ${data.workStartTime} - ${data.workEndTime}`,
  )
  visible.value = false
  emit('saved', data)
}

function handleClose() {
  visible.value = false
  emit('cancel')
}

watch(
  () => props.modelValue,
  (open) => {
    if (open) {
      syncInitialValues()
    }
  },
  { immediate: true },
)
</script>

<style lang="scss" scoped>
.schedule-sheet {
  padding: 28rpx 28rpx 26rpx;
}

.schedule-sheet__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.schedule-sheet__title-wrap {
  display: flex;
  align-items: center;
  gap: 14rpx;
  flex: 1;
}

.schedule-sheet__head-icon {
  width: 48rpx;
  height: 48rpx;
  flex-shrink: 0;
  image-rendering: pixelated;
}

.schedule-sheet__title {
  display: block;
  font-size: 31rpx;
  font-weight: 800;
  color: #3f2711;
}

.schedule-sheet__sub {
  display: block;
  margin-top: 4rpx;
  font-size: 21rpx;
  color: #84694d;
  line-height: 1.4;
}

.schedule-sheet__close {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #efe3c8;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.schedule-presets {
  width: 100%;
  white-space: nowrap;
  margin-bottom: 18rpx;
}

.schedule-presets__inner {
  display: inline-flex;
  gap: 12rpx;
  padding: 4rpx 2rpx;
}

.schedule-preset-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12rpx 20rpx;
  border-radius: 999rpx;
  background: #fffdf7;
  border: 2rpx solid #dec89c;
  line-height: 1;
}

.schedule-preset-chip--active {
  background: #e6f5e2;
  border-color: #4b8a46;
  box-shadow: 0 3rpx 8rpx rgba(75, 138, 70, 0.18);
}

.schedule-preset-chip__label {
  display: block;
  font-size: 22rpx;
  font-weight: 700;
  color: #5c3a1e;
  line-height: 1;
}

.schedule-preset-chip--active .schedule-preset-chip__label {
  color: #2c652f;
}

.schedule-cards {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 18rpx;
}

.schedule-card {
  flex: 1;
  padding: 18rpx 16rpx;
  border-radius: 22rpx;
  background: #fffdf7;
  border: 3rpx solid #dec89c;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
  transition: border-color 0.15s ease, background-color 0.15s ease;
}

.schedule-card--active {
  background: #eef8e8;
  border-color: #4b8a46;
  box-shadow: 0 4rpx 14rpx rgba(75, 138, 70, 0.18);
}

.schedule-card__label {
  font-size: 22rpx;
  font-weight: 700;
  color: #7d5b3b;
}

.schedule-card__time {
  font-size: 42rpx;
  font-weight: 800;
  color: #3f2711;
  letter-spacing: 2rpx;
}

.schedule-card--active .schedule-card__time {
  color: #2b632d;
}

.schedule-card__hint {
  font-size: 19rpx;
  color: #9a7d5d;
}

.schedule-card--active .schedule-card__hint {
  color: #457c42;
  font-weight: 600;
}

.schedule-cards__mid {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
  min-width: 112rpx;
}

.schedule-cards__arrow {
  font-size: 28rpx;
  font-weight: 800;
  color: #9c7240;
}

.schedule-cards__duration {
  font-size: 19rpx;
  font-weight: 700;
  color: #6f5234;
  text-align: center;
}

.schedule-wheel {
  background: #fffdf7;
  border: 2rpx solid #e3d2b0;
  border-radius: 22rpx;
  overflow: hidden;
  margin-bottom: 18rpx;
}

.schedule-wheel__caption {
  padding: 12rpx 20rpx;
  background: #f5ebd1;
  border-bottom: 2rpx solid #e7d8b8;
  text-align: center;
}

.schedule-wheel__caption-text {
  font-size: 21rpx;
  font-weight: 700;
  color: #6b4824;
}

.schedule-reminder-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 18rpx 20rpx;
  background: #fffdf7;
  border: 2rpx solid #e3d2b0;
  border-radius: 20rpx;
  margin-bottom: 18rpx;
}

.schedule-reminder-row__info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.schedule-reminder-row__title {
  font-size: 25rpx;
  font-weight: 700;
  color: #3f2711;
}

.schedule-reminder-row__desc {
  font-size: 20rpx;
  color: #84694d;
  line-height: 1.4;
}

.schedule-error {
  display: block;
  margin-bottom: 14rpx;
  font-size: 22rpx;
  font-weight: 600;
  color: #c84532;
  text-align: center;
}

.schedule-actions {
  margin-top: 6rpx;
}
</style>
