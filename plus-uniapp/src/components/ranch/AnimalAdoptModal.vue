<!-- 新用户首次领养专属动物弹窗：选定后永久绑定 -->
<template>
  <wd-popup
    v-model="visible"
    position="bottom"
    :radius="32"
    :z-index="220"
    safe-area-inset-bottom
    :close-on-click-modal="true"
    custom-style="background:#FAF4E4;border-top:6rpx solid #C89F65;"
    @click-modal="handleSkip"
  >
    <view class="adopt-sheet">
      <view class="adopt-sheet__head">
        <view class="adopt-sheet__title-wrap">
          <image class="adopt-sheet__head-icon" :src="RANCH_ICONS.workBadge" mode="aspectFit" />
          <view>
            <text class="adopt-sheet__title">领养你的专属牛马搭档</text>
            <text class="adopt-sheet__sub">
              {{ pendingCheckIn ? '选定后永久绑定，并自动为你开闸上工' : '选定后永久绑定，每天陪你在草原上工' }}
            </text>
          </view>
        </view>
        <view class="adopt-sheet__close" @click="handleSkip">
          <wd-icon name="close" size="30rpx" color="#6E4E2E" />
        </view>
      </view>

      <!-- 精选预览舞台 -->
      <view v-if="selectedAnimal" class="adopt-stage">
        <view class="adopt-stage__sprite">
          <AnimalSprite
            :key="String(selectedAnimal.id)"
            :src="selectedAnimal.spriteImg"
            :size="148"
            :frame-columns="selectedAnimal.frameColumns"
            :frame-rows="selectedAnimal.frameRows"
            :frame-interval="selectedAnimal.frameInterval"
            direction="left"
          />
        </view>
        <view class="adopt-stage__info">
          <view class="adopt-stage__name-row">
            <text class="adopt-stage__name">{{ selectedAnimal.animalName }}</text>
            <text class="adopt-stage__lock-tag">永久搭档</text>
          </view>
          <text class="adopt-stage__desc">
            {{ selectedAnimal.remark || '性格温顺又能扛事，陪你认真搬砖、偶尔摸鱼。' }}
          </text>
          <text class="adopt-stage__count">
            {{ selectedAnimal.todayCount > 0 ? `今日草原已有 ${selectedAnimal.todayCount} 位同行选择它` : '今日草原等你带它率先登场' }}
          </text>
        </view>
      </view>

      <!-- 动物列表网格 -->
      <view v-if="loading" class="adopt-state">
        <text class="adopt-state__text">正在召唤牧场小伙伴...</text>
      </view>
      <view v-else-if="loadError" class="adopt-state">
        <text class="adopt-state__text">{{ loadError }}</text>
        <wd-button size="small" plain custom-style="border-color:#8B5E34;color:#5C3A1E;" @click="loadAnimals">
          重新加载
        </wd-button>
      </view>
      <scroll-view v-else class="adopt-grid-scroll" scroll-y :show-scrollbar="false">
        <view class="adopt-grid">
          <view
            v-for="item in animals"
            :key="String(item.id)"
            class="adopt-card"
            :class="{ 'adopt-card--active': String(item.id) === selectedId }"
            @click="selectedId = String(item.id)"
          >
            <view class="adopt-card__sprite">
              <AnimalSprite
                :src="item.spriteImg"
                :size="92"
                :frame-columns="item.frameColumns"
                :frame-rows="item.frameRows"
                :frame-interval="item.frameInterval"
                direction="left"
              />
            </view>
            <text class="adopt-card__name">{{ item.animalName }}</text>
            <view v-if="String(item.id) === selectedId" class="adopt-card__check">
              <wd-icon name="check" size="20rpx" color="#FFFDF5" />
            </view>
          </view>
        </view>
      </scroll-view>

      <!-- 底部操作栏 -->
      <view class="adopt-actions">
        <wd-button
          plain
          :disabled="submitting || animals.length < 2"
          custom-style="width:210rpx;height:82rpx;border-radius:42rpx;border:2rpx solid #C89F65;color:#6E4E2E;background:#FFFDF7;font-weight:700;"
          @click="pickRandom"
        >
          手气随机
        </wd-button>
        <wd-button
          type="primary"
          :loading="submitting"
          :disabled="!selectedAnimal || loading"
          custom-style="flex:1;height:82rpx;border-radius:42rpx;background:linear-gradient(180deg,#5BA255 0%,#3E7D3C 100%);border:none;color:#FFF8DF;font-weight:700;"
          @click="confirmAdopt"
        >
          {{ selectedAnimal ? `确认领养「${selectedAnimal.animalName}」` : '确认领养' }}
        </wd-button>
      </view>

      <view class="adopt-skip" @click="handleSkip">
        <text class="adopt-skip__text">{{ pendingCheckIn ? '暂不上工，先逛逛草原' : '先逛逛草原，上工前再挑' }}</text>
      </view>
    </view>
  </wd-popup>
</template>

<script lang="ts" setup>
import type { AnimalAlmanacVo, UserAnimalVo } from '@/api/app/checkIn/checkInTypes'
import { adoptAnimal, listAnimalAlmanac } from '@/api/app/checkIn/checkInApi'
import AnimalSprite from '@/components/ranch/AnimalSprite.vue'
import { SystemConfig } from '@/systemConfig'
import { resolveAnimalSpriteUrl } from '@/utils/animalSprite'
import { RANCH_ICONS } from '@/utils/ranchMood'
import { useToast } from '@/wd'

const props = withDefaults(defineProps<{
  modelValue: boolean
  pendingCheckIn?: boolean
}>(), {
  pendingCheckIn: false,
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  adopted: [animal: UserAnimalVo]
  skip: []
}>()

const toast = useToast()

const visible = computed({
  get: () => props.modelValue,
  set: (val: boolean) => emit('update:modelValue', val),
})

const loading = ref(false)
const loadError = ref('')
const submitting = ref(false)
const animals = ref<AnimalAlmanacVo[]>([])
const selectedId = ref('')

const selectedAnimal = computed(() => {
  return animals.value.find((item) => String(item.id) === selectedId.value) || animals.value[0] || null
})

async function loadAnimals() {
  loading.value = true
  loadError.value = ''
  const [err, data] = await listAnimalAlmanac()
  loading.value = false
  if (err || !data?.length) {
    loadError.value = err?.message || '草原暂时还没有可领养的动物素材'
    return
  }
  animals.value = data.map((item) => ({
    ...item,
    spriteImg: resolveAnimalSpriteUrl(item.spriteImg, SystemConfig.api.baseUrl),
  }))
  if (!selectedId.value || !animals.value.some((item) => String(item.id) === selectedId.value)) {
    selectedId.value = String(animals.value[0].id)
  }
}

function pickRandom() {
  if (animals.value.length < 2) return
  const candidates = animals.value.filter((item) => String(item.id) !== selectedId.value)
  const next = candidates[Math.floor(Math.random() * candidates.length)]
  if (next) {
    selectedId.value = String(next.id)
  }
}

async function confirmAdopt() {
  if (submitting.value || !selectedAnimal.value) return
  submitting.value = true
  const [err, data] = await adoptAnimal({
    animalId: String(selectedAnimal.value.id),
  })
  submitting.value = false
  if (err || !data) {
    toast.error(err?.message || '领养失败，请稍后重试')
    return
  }
  const normalized: UserAnimalVo = {
    ...data,
    spriteImg: resolveAnimalSpriteUrl(data.spriteImg, SystemConfig.api.baseUrl),
  }
  toast.success(`领养成功！「${normalized.animalName}」已成为你的专属搭档`)
  visible.value = false
  emit('adopted', normalized)
}

function handleSkip() {
  visible.value = false
  emit('skip')
}

watch(
  () => props.modelValue,
  (open) => {
    if (open) {
      loadAnimals()
    }
  },
  { immediate: true },
)
</script>

<style lang="scss" scoped>
.adopt-sheet {
  padding: 28rpx 28rpx 22rpx;
}

.adopt-sheet__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.adopt-sheet__title-wrap {
  display: flex;
  align-items: center;
  gap: 14rpx;
  flex: 1;
}

.adopt-sheet__head-icon {
  width: 48rpx;
  height: 48rpx;
  flex-shrink: 0;
  image-rendering: pixelated;
}

.adopt-sheet__title {
  display: block;
  font-size: 32rpx;
  font-weight: 800;
  color: #3f2711;
}

.adopt-sheet__sub {
  display: block;
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #84694d;
}

.adopt-sheet__close {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #efe3c8;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.adopt-stage {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 20rpx 22rpx;
  margin-bottom: 20rpx;
  background: linear-gradient(135deg, #fffdf6 0%, #f5ebd1 100%);
  border: 3rpx solid #d4b47c;
  border-radius: 24rpx;
}

.adopt-stage__sprite {
  width: 164rpx;
  height: 164rpx;
  border-radius: 22rpx;
  background: radial-gradient(circle at 50% 66%, #d9f3c3 0%, #addc96 72%, #8fc579 100%);
  border: 3rpx solid #79b366;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.adopt-stage__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.adopt-stage__name-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.adopt-stage__name {
  font-size: 34rpx;
  font-weight: 800;
  color: #3f2711;
}

.adopt-stage__lock-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 7rpx 12rpx;
  border-radius: 999rpx;
  background: #e6f5e2;
  border: 2rpx solid #7eb874;
  font-size: 20rpx;
  font-weight: 700;
  color: #2f6c32;
  line-height: 1;
}

.adopt-stage__desc {
  font-size: 22rpx;
  line-height: 1.45;
  color: #6f5234;
}

.adopt-stage__count {
  font-size: 20rpx;
  color: #8f7250;
  font-weight: 600;
}

.adopt-state {
  padding: 64rpx 24rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 18rpx;
}

.adopt-state__text {
  font-size: 24rpx;
  color: #7d6245;
}

.adopt-grid-scroll {
  height: 410rpx;
  flex: none;
  margin-bottom: 22rpx;
}

.adopt-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14rpx;
  padding: 4rpx;
}

.adopt-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 14rpx 10rpx 12rpx;
  border-radius: 20rpx;
  background: #fffdf7;
  border: 3rpx solid #e3d2b0;
  box-sizing: border-box;
}

.adopt-card--active {
  background: #eef8e8;
  border-color: #4b8a46;
  box-shadow: 0 4rpx 12rpx rgba(75, 138, 70, 0.22);
}

.adopt-card__sprite {
  width: 104rpx;
  height: 104rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.adopt-card__name {
  margin-top: 6rpx;
  font-size: 24rpx;
  font-weight: 700;
  color: #3f2711;
}

.adopt-card__check {
  position: absolute;
  top: 10rpx;
  right: 10rpx;
  width: 34rpx;
  height: 34rpx;
  border-radius: 50%;
  background: #4b8a46;
  display: flex;
  align-items: center;
  justify-content: center;
}

.adopt-actions {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.adopt-skip {
  margin-top: 16rpx;
  text-align: center;
  padding: 8rpx 0;
}

.adopt-skip__text {
  font-size: 22rpx;
  color: #8f7455;
  text-decoration: underline;
}
</style>
