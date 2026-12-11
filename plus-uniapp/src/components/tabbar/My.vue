<!-- 我的标签：像素牧场工牌、勋章陈列架、专属动物档案与牧场设置 -->
<template>
  <view class="ranch-my" :class="`ranch-my--${currentScene.period}`">
    <!-- 顶部像素天幕氛围头图：顶部锚定原画天幕 + 远山像素地平线 + 精确裁切单朵飘云 -->
    <view
      class="ranch-my__sky-banner"
      :style="{ paddingTop: `${topSafePx}px`, backgroundColor: currentScene.bgColor }"
    >
      <image class="ranch-my__sky-img" :src="currentScene.skyImg" />
      <view class="ranch-my__sky-scrim" />

      <!-- 星空/极光/流星主题的像素闪烁星点 -->
      <view v-if="currentScene.showStars" class="ranch-my__sky-stars" aria-hidden="true">
        <view class="ranch-my__sky-star ranch-my__sky-star--1" />
        <view class="ranch-my__sky-star ranch-my__sky-star--2" />
        <view class="ranch-my__sky-star ranch-my__sky-star--3" />
        <view class="ranch-my__sky-star ranch-my__sky-star--4" />
        <view class="ranch-my__sky-star ranch-my__sky-star--5" />
      </view>

      <!-- 日间/晨昏/樱花/阴雨主题：从 cloud5.png 精灵表中按视窗精准裁切单朵像素云，置于远山后方 -->
      <view
        v-if="currentScene.cloudOpacity >= 0.4"
        class="ranch-my__cloud-layer"
        :style="{ opacity: currentScene.cloudOpacity, filter: currentScene.cloudFilter }"
        aria-hidden="true"
      >
        <view class="ranch-my__cloud-box ranch-my__cloud-box--left">
          <image
            class="ranch-my__cloud-sheet ranch-my__cloud-sheet--wide"
            src="/static/images/pixel-ranch/cloud5.png"
          />
        </view>
        <view class="ranch-my__cloud-box ranch-my__cloud-box--right">
          <image
            class="ranch-my__cloud-sheet ranch-my__cloud-sheet--middle"
            src="/static/images/pixel-ranch/cloud5.png"
          />
        </view>
      </view>

      <!-- 像素远山与草原地平线剪影：随 8 套主题自动匹配雪山光影 -->
      <image class="ranch-my__mountain-img" :src="currentScene.landscapeImg" />

      <!-- 顶部像素木牌小标（安全避开右上胶囊） -->
      <view class="ranch-my__banner-bar">
        <view class="ranch-my__banner-sign">
          <view class="ranch-my__banner-dot" />
          <text class="ranch-my__banner-title">牧场工牌室</text>
          <text class="ranch-my__banner-sep">·</text>
          <text class="ranch-my__banner-scene">{{ currentScene.shortLabel }}</text>
        </view>
        <view v-if="badgeSerialNo" class="ranch-my__serial-tag">
          <text class="ranch-my__serial-text">{{ badgeSerialNo }}</text>
        </view>
      </view>

      <!-- 天幕底缘像素草皮与野花装饰带，自然衔接羊皮纸主体 -->
      <view class="ranch-my__grass-edge" aria-hidden="true">
        <view class="ranch-my__grass-top" />
        <view class="ranch-my__grass-mid" />
        <view class="ranch-my__grass-teeth">
          <view v-for="n in 18" :key="n" class="ranch-my__grass-tooth" />
        </view>
        <view class="ranch-my__flower ranch-my__flower--left">
          <view class="ranch-my__flower-core" />
        </view>
        <view class="ranch-my__flower ranch-my__flower--pink">
          <view class="ranch-my__flower-core" />
        </view>
        <view class="ranch-my__flower ranch-my__flower--right">
          <view class="ranch-my__flower-core ranch-my__flower-core--warm" />
        </view>
      </view>
    </view>

    <!-- 页面主容器 -->
    <view class="ranch-my__content">
      <!-- 1. 悬挂式像素牧场工牌卡 -->
      <view class="ranch-my__hero">
        <!-- 顶部像素挂绳与金属卡扣 -->
        <view class="ranch-my__lanyard-hook" aria-hidden="true">
          <view class="ranch-my__lanyard-strap" />
          <view class="ranch-my__lanyard-clip">
            <view class="ranch-my__lanyard-hole" />
          </view>
        </view>

        <view class="ranch-my__badge-card">
          <!-- 四角像素木牌铆钉（与底部导航栏完全呼应） -->
          <view class="ranch-my__rivet ranch-my__rivet--tl" />
          <view class="ranch-my__rivet ranch-my__rivet--tr" />
          <view class="ranch-my__rivet ranch-my__rivet--bl" />
          <view class="ranch-my__rivet ranch-my__rivet--br" />

          <!-- 工牌顶栏：标识 + 称号丝带 -->
          <view class="ranch-my__card-head">
            <view class="ranch-my__card-brand">
              <image class="ranch-my__lanyard-icon" :src="RANCH_ICONS.workBadge" mode="aspectFit" />
              <text class="ranch-my__lanyard-text">牛马打卡 · 专属工牌</text>
            </view>
            <view v-if="summary?.workerTitle" class="ranch-my__title-ribbon">
              <view class="ranch-my__title-star" />
              <text class="ranch-my__title-pill">{{ summary.workerTitle }}</text>
            </view>
            <view v-else-if="!auth.isLoggedIn.value" class="ranch-my__title-ribbon ranch-my__title-ribbon--guest">
              <text class="ranch-my__title-pill">访客模式</text>
            </view>
          </view>

          <!-- 像素虚线撕口分隔 -->
          <view class="ranch-my__perforation" />

          <!-- 牧主头像框 + 身份信息 -->
          <view class="ranch-my__profile-row">
            <!-- 左侧：迷你像素草原生态窗 -->
            <view
              class="ranch-my__animal-box"
              hover-class="ranch-my__animal-box--pressed"
              :hover-start-time="0"
              :hover-stay-time="100"
              @click="handleAnimalBoxClick"
            >
              <!-- 迷你天空与草地像素双层背景 -->
              <view class="ranch-my__diorama-sky" />
              <view class="ranch-my__diorama-hill" />
              <view class="ranch-my__diorama-ground" />
              <view v-if="displayAnimal?.spriteImg" class="ranch-my__diorama-shadow" />

              <AnimalSprite
                v-if="displayAnimal?.spriteImg"
                class="ranch-my__animal-sprite"
                :src="displayAnimal.spriteImg"
                :size="136"
                :frame-columns="displayAnimal.frameColumns"
                :frame-rows="displayAnimal.frameRows"
                :frame-interval="displayAnimal.frameInterval"
                direction="left"
              />
              <view v-else class="ranch-my__adopt-slot">
                <image class="ranch-my__placeholder-icon" :src="RANCH_ICONS.workBadge" mode="aspectFit" />
                <text
                  v-if="auth.isLoggedIn.value && !ranchStore.checkInStatus?.animalBound"
                  class="ranch-my__adopt-slot-text"
                >
                  点此挑搭档
                </text>
              </view>

              <!-- 今日打卡工位心情小印章 -->
              <view v-if="todayMoodMeta" class="ranch-my__mood-stamp">
                <image class="ranch-my__mood-stamp-icon" :src="todayMoodMeta.icon" mode="aspectFit" />
              </view>
            </view>

            <!-- 右侧：昵称、搭档与实时在岗状态 -->
            <view
              class="ranch-my__user-meta"
              hover-class="ranch-my__meta--pressed"
              :hover-start-time="0"
              :hover-stay-time="100"
              @click="handleUserInfo"
            >
              <view class="ranch-my__name-line">
                <text class="ranch-my__nickname">
                  {{ auth.isLoggedIn.value ? (userStore.userInfo?.nickName || '草原打工人') : '未登录' }}
                </text>
                <view v-if="auth.isLoggedIn.value" class="ranch-my__edit-chip">
                  <view class="px-icon px-icon--pencil" />
                  <text class="ranch-my__edit-text">编辑</text>
                </view>
                <view v-else class="ranch-my__edit-chip ranch-my__edit-chip--login">
                  <text class="ranch-my__edit-text">点此登录</text>
                </view>
              </view>

              <view class="ranch-my__partner-tag">
                <view class="ranch-my__partner-dot" />
                <text class="ranch-my__species-line">
                  {{
                    !auth.isLoggedIn.value
                      ? '登录后领取专属牧场搭档'
                      : displayAnimal?.animalName
                        ? `搭档 · ${displayAnimal.animalName}`
                        : ranchStore.checkInStatus?.animalBound
                          ? '搭档暂不可用，请联系管理员'
                          : '点击左侧挑一只永久搭档'
                  }}
                </text>
              </view>

              <view class="ranch-my__status-row">
                <view class="ranch-my__status-chip" :class="statusChipClass">
                  <view class="ranch-my__status-led" />
                  <text class="ranch-my__status-chip-text">{{ statusChipText }}</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 四维牧场数据像素槽位 -->
          <view
            class="ranch-my__metrics"
            hover-class="ranch-my__metrics--pressed"
            :hover-start-time="0"
            :hover-stay-time="100"
            @click="goRanchLog"
          >
            <view class="ranch-my__metric ranch-my__metric--wood">
              <view class="ranch-my__metric-bar" />
              <text class="ranch-my__metric-val">{{ summary?.totalDays ?? 0 }}</text>
              <text class="ranch-my__metric-lbl">累计上工</text>
            </view>
            <view class="ranch-my__metric ranch-my__metric--green">
              <view class="ranch-my__metric-bar" />
              <text class="ranch-my__metric-val ranch-my__metric-val--green">{{ summary?.currentStreak ?? 0 }}</text>
              <text class="ranch-my__metric-lbl">连续打卡</text>
            </view>
            <view class="ranch-my__metric ranch-my__metric--warm">
              <view class="ranch-my__metric-bar" />
              <text class="ranch-my__metric-val ranch-my__metric-val--warm">{{ summary?.totalPatsReceived ?? 0 }}</text>
              <text class="ranch-my__metric-lbl">收获摸头</text>
            </view>
            <view class="ranch-my__metric ranch-my__metric--gold">
              <view class="ranch-my__metric-bar" />
              <text class="ranch-my__metric-val ranch-my__metric-val--gold">{{ summary?.visitedRegionCount ?? 0 }}</text>
              <text class="ranch-my__metric-lbl">足迹草原</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 2. 像素勋章陈列架（登录后展示真实成就勋章） -->
      <view
        v-if="auth.isLoggedIn.value && badgeShowcaseList.length > 0"
        class="ranch-my__board ranch-my__medal-board"
        hover-class="ranch-my__board--pressed"
        :hover-start-time="0"
        :hover-stay-time="100"
        @click="goRanchLog"
      >
        <view class="ranch-my__board-head">
          <view class="ranch-my__board-title-wrap">
            <view class="ranch-my__head-gem ranch-my__head-gem--gold" />
            <text class="ranch-my__board-title">牧场勋章架</text>
            <view class="ranch-my__count-pill">
              <text class="ranch-my__count-pill-text">{{ unlockedBadgeCount }}/{{ badgeShowcaseList.length }}</text>
            </view>
          </view>
          <view class="ranch-my__board-more">
            <text class="ranch-my__board-more-text">勋章墙</text>
            <view class="px-arrow" />
          </view>
        </view>

        <scroll-view class="ranch-my__medal-scroll" scroll-x :show-scrollbar="false">
          <view class="ranch-my__medal-row">
            <view
              v-for="badge in badgeShowcaseList"
              :key="badge.code"
              class="ranch-my__medal-slot"
              :class="badge.unlocked ? 'ranch-my__medal-slot--lit' : 'ranch-my__medal-slot--locked'"
            >
              <image
                class="ranch-my__medal-icon"
                :src="getBadgeIconPath(badge.icon)"
                mode="aspectFit"
              />
              <view v-if="badge.unlocked" class="ranch-my__medal-lit-dot" />
            </view>
          </view>
        </scroll-view>
      </view>

      <!-- 3. 我的草原：像素木牌功能公告板 -->
      <view class="ranch-my__board">
        <view class="ranch-my__board-head">
          <view class="ranch-my__board-title-wrap">
            <view class="ranch-my__head-gem ranch-my__head-gem--green" />
            <text class="ranch-my__board-title">我的草原</text>
          </view>
          <text class="ranch-my__board-sub">牧场快捷通道</text>
        </view>

        <view class="ranch-my__menu-list">
          <!-- 回到草原首页 -->
          <view
            class="ranch-my__menu-row"
            hover-class="ranch-my__menu-row--pressed"
            :hover-start-time="0"
            :hover-stay-time="100"
            @click="tabbarStore.toTab(0)"
          >
            <view class="ranch-my__tile ranch-my__tile--green">
              <image class="ranch-my__tile-img" :src="RANCH_ICONS.grassland" mode="aspectFit" />
            </view>
            <view class="ranch-my__menu-main">
              <text class="ranch-my__menu-title">回到草原首页</text>
              <text class="ranch-my__menu-desc">串门打卡 · 给同行牛马摸摸头</text>
            </view>
            <view class="ranch-my__menu-right">
              <view
                class="ranch-my__value-tag"
                :class="ranchStore.checkInStatus?.checkedIn ? 'ranch-my__value-tag--green' : ''"
              >
                <text class="ranch-my__value-tag-text">
                  {{ ranchStore.checkInStatus?.checkedIn ? '同行牛马' : '开闸上工' }}
                </text>
              </view>
              <view class="px-arrow" />
            </view>
          </view>

          <!-- 上工日历与勋章墙 -->
          <view
            class="ranch-my__menu-row"
            hover-class="ranch-my__menu-row--pressed"
            :hover-start-time="0"
            :hover-stay-time="100"
            @click="goRanchLog"
          >
            <view class="ranch-my__tile ranch-my__tile--sun">
              <image class="ranch-my__tile-img" :src="RANCH_ICONS.calendarCheck" mode="aspectFit" />
            </view>
            <view class="ranch-my__menu-main">
              <text class="ranch-my__menu-title">上工日历与勋章墙</text>
              <text class="ranch-my__menu-desc">回看每日工位心情与解锁成就</text>
            </view>
            <view class="ranch-my__menu-right">
              <view class="ranch-my__value-tag">
                <text class="ranch-my__value-tag-text">
                  {{ summary?.favoriteRegionName ? summary.favoriteRegionName : '查看足迹' }}
                </text>
              </view>
              <view class="px-arrow" />
            </view>
          </view>

          <!-- 上下班与下班提醒（单行不折行） -->
          <view
            v-if="auth.isLoggedIn.value"
            class="ranch-my__menu-row"
            hover-class="ranch-my__menu-row--pressed"
            :hover-start-time="0"
            :hover-stay-time="100"
            @click="openWorkScheduleSetting"
          >
            <view class="ranch-my__tile ranch-my__tile--amber">
              <image class="ranch-my__tile-img" :src="RANCH_ICONS.alarmClock" mode="aspectFit" />
            </view>
            <view class="ranch-my__menu-main">
              <text class="ranch-my__menu-title">上下班与提醒</text>
              <text class="ranch-my__menu-desc">{{ workScheduleSubtext }}</text>
            </view>
            <view class="ranch-my__menu-right">
              <view
                class="ranch-my__value-tag"
                :class="ranchStore.checkInStatus?.workScheduleConfigured ? 'ranch-my__value-tag--green' : 'ranch-my__value-tag--warm'"
              >
                <text class="ranch-my__value-tag-text">{{ workScheduleSummary }}</text>
              </view>
              <view class="px-arrow" />
            </view>
          </view>

          <!-- 绑定手机号（微信小程序整行直接使用原生 button open-type="getPhoneNumber"，彻底避免自定义组件遮罩失效） -->
          <button
            v-if="PLATFORM.isMpWeixin && auth.isLoggedIn.value"
            class="ranch-my__menu-row ranch-my__menu-row--phone"
            hover-class="ranch-my__menu-row--pressed"
            :hover-start-time="0"
            :hover-stay-time="100"
            open-type="getPhoneNumber"
            @getphonenumber="getPhoneNumber"
          >
            <view class="ranch-my__tile ranch-my__tile--sky">
              <view class="px-icon px-icon--phone" />
            </view>
            <view class="ranch-my__menu-main">
              <text class="ranch-my__menu-title">绑定手机号</text>
              <text class="ranch-my__menu-desc">
                {{ userStore.userInfo?.phone ? `已绑定：${userStore.userInfo.phone}` : '同步专属牧场账号与数据保障' }}
              </text>
            </view>
            <view class="ranch-my__menu-right">
              <view
                class="ranch-my__value-tag"
                :class="userStore.userInfo?.phone ? 'ranch-my__value-tag--green' : 'ranch-my__value-tag--warm'"
              >
                <text class="ranch-my__value-tag-text">
                  {{ bindingPhone ? '绑定中...' : (userStore.userInfo?.phone ? '更换绑定' : '去绑定') }}
                </text>
              </view>
              <view class="px-arrow" />
            </view>
          </button>
        </view>
      </view>

      <!-- 4. 仅管理员可见的牧场管理木牌 -->
      <view v-if="isAdminUser" class="ranch-my__board">
        <view class="ranch-my__board-head">
          <view class="ranch-my__board-title-wrap">
            <view class="ranch-my__head-gem ranch-my__head-gem--warm" />
            <text class="ranch-my__board-title">牧场管理</text>
          </view>
          <text class="ranch-my__board-sub">管理员专区</text>
        </view>

        <view class="ranch-my__menu-list">
          <view
            class="ranch-my__menu-row"
            hover-class="ranch-my__menu-row--pressed"
            :hover-start-time="0"
            :hover-stay-time="100"
            @click="navigateToAdminUser"
          >
            <view class="ranch-my__tile ranch-my__tile--royal">
              <image class="ranch-my__tile-img" :src="RANCH_ICONS.workBadge" mode="aspectFit" />
            </view>
            <view class="ranch-my__menu-main">
              <text class="ranch-my__menu-title">用户中心</text>
              <text class="ranch-my__menu-desc">管理牧场成员与档案数据</text>
            </view>
            <view class="ranch-my__menu-right">
              <view class="ranch-my__value-tag">
                <text class="ranch-my__value-tag-text">进入管理</text>
              </view>
              <view class="px-arrow" />
            </view>
          </view>
        </view>
      </view>

      <!-- 5. 系统设置木牌 -->
      <view class="ranch-my__board">
        <view class="ranch-my__board-head">
          <view class="ranch-my__board-title-wrap">
            <view class="ranch-my__head-gem ranch-my__head-gem--wood" />
            <text class="ranch-my__board-title">系统设置</text>
          </view>
          <text class="ranch-my__board-sub">偏好与账号</text>
        </view>

        <view class="ranch-my__menu-list">
          <view
            class="ranch-my__menu-row"
            hover-class="ranch-my__menu-row--pressed"
            :hover-start-time="0"
            :hover-stay-time="100"
            @click="navigateToSettings"
          >
            <view class="ranch-my__tile ranch-my__tile--bronze">
              <view class="px-icon px-icon--gear" />
            </view>
            <view class="ranch-my__menu-main">
              <text class="ranch-my__menu-title">{{ t('app.settings.title') }}</text>
              <text class="ranch-my__menu-desc">账号绑定、邮箱与语言偏好</text>
            </view>
            <view class="ranch-my__menu-right">
              <view class="ranch-my__value-tag">
                <text class="ranch-my__value-tag-text">前往设置</text>
              </view>
              <view class="px-arrow" />
            </view>
          </view>
        </view>
      </view>

      <!-- 6. 牧场隐私守护承诺（羊皮纸像素火漆契约卡） -->
      <view class="ranch-my__promise">
        <view class="ranch-my__promise-inner">
          <view class="ranch-my__promise-seal">
            <image class="ranch-my__promise-icon" :src="RANCH_ICONS.heartPat" mode="aspectFit" />
          </view>
          <view class="ranch-my__promise-body">
            <view class="ranch-my__promise-head">
              <text class="ranch-my__promise-title">牧场隐私守护承诺</text>
              <view class="ranch-my__safe-pill">
                <text class="ranch-my__safe-pill-text">匿名安心</text>
              </view>
            </view>
            <text class="ranch-my__promise-desc">
              仅按你主动选择的省份草原展示，绝不请求精确定位权限、不保存经纬度，公开草原仅展示匿名标识与脱敏昵称。
            </text>
          </view>
        </view>
      </view>

      <!-- 7. 3D 像素主操作按钮（退出登录 / 一键登录） -->
      <view class="ranch-my__logout-wrap">
        <view
          v-if="auth.isLoggedIn.value"
          class="ranch-my__px-btn ranch-my__px-btn--wood"
          hover-class="ranch-my__px-btn--pressed"
          :hover-start-time="0"
          :hover-stay-time="100"
          @click="handleLogout"
        >
          <text class="ranch-my__px-btn-text">{{ t('app.my.logout') }}</text>
        </view>

        <view
          v-else
          class="ranch-my__px-btn ranch-my__px-btn--green"
          :class="{ 'ranch-my__px-btn--disabled': loggingIn }"
          hover-class="ranch-my__px-btn--pressed"
          :hover-start-time="0"
          :hover-stay-time="100"
          @click="handleQuickLogin"
        >
          <text class="ranch-my__px-btn-text">
            {{ loggingIn ? '正在进入草原...' : (PLATFORM.isMpWeixin ? '微信一键登录' : '立即登录') }}
          </text>
        </view>
      </view>

      <view class="ranch-my__bottom-spacer" />
    </view>
  </view>
</template>

<script lang="ts" setup>
import { getMyRanchSummary } from '@/api/app/checkIn/checkInApi'
import { bindPhone } from '@/api/app/phone/phoneApi'
import AnimalSprite from '@/components/ranch/AnimalSprite.vue'
import { useI18n } from '@/composables/useI18n'
import { useRanchStore } from '@/stores/modules/ranch'
import PLATFORM from '@/utils/platform'
import { getBadgeIconPath, getMoodMeta, RANCH_ICONS, resolveRanchScene } from '@/utils/ranchMood'
import { getRanchTopSafePx } from '@/utils/ranchSafeArea'
import { useMessage, useToast } from '@/wd'

const topSafePx = getRanchTopSafePx(10)

const { confirm } = useMessage()
const toast = useToast()
const { t } = useI18n()

const userStore = useUserStore()
const tabbarStore = useTabbarStore()
const ranchStore = useRanchStore()
const auth = useAuth()

const summary = computed(() => ranchStore.summary)
const loggingIn = ref(false)
const bindingPhone = ref(false)
let lastLoadedVersion = -1
let loadingSummary = false

const currentScene = computed(() => resolveRanchScene(ranchStore.scenePreference))
const displayAnimal = computed(() => summary.value?.animal || ranchStore.checkInStatus?.animal || null)

const badgeSerialNo = computed(() => {
  if (!auth.isLoggedIn.value) return ''
  const rawId = userStore.userInfo?.userId
  if (rawId === undefined || rawId === null || rawId === '') return 'NO.0001'
  const digits = String(rawId).replace(/\D/g, '')
  const tail = (digits || '1').slice(-4).padStart(4, '0')
  return `NO.${tail}`
})

const todayMoodMeta = computed(() => {
  if (!auth.isLoggedIn.value || !ranchStore.checkInStatus?.checkedIn) return null
  if (!ranchStore.checkInStatus?.moodCode) return null
  return getMoodMeta(ranchStore.checkInStatus.moodCode)
})

const statusChipClass = computed(() => {
  if (!auth.isLoggedIn.value) return 'ranch-my__status-chip--guest'
  if (ranchStore.checkInStatus?.checkedOut) return 'ranch-my__status-chip--off'
  if (ranchStore.checkInStatus?.checkedIn) return 'ranch-my__status-chip--done'
  return ''
})

const statusChipText = computed(() => {
  if (!auth.isLoggedIn.value) return '当前未登录'
  if (ranchStore.checkInStatus?.checkedOut) {
    return `今日 ${ranchStore.checkInStatus.checkOutTime?.slice(11, 16) || '--:--'} 已下班`
  }
  if (ranchStore.checkInStatus?.checkedIn) {
    const timeStr = ranchStore.checkInStatus.checkInTime?.slice(11, 16) || '--:--'
    const moodSuffix = todayMoodMeta.value ? ` · ${todayMoodMeta.value.shortLabel}` : ''
    return `今日 ${timeStr} 已上工${moodSuffix}`
  }
  return '今日尚未上工'
})

const badgeShowcaseList = computed(() => {
  const list = summary.value?.badges || []
  // 已点亮的勋章排在前面，增强成就展示感
  return [...list].sort((a, b) => Number(b.unlocked) - Number(a.unlocked))
})

const unlockedBadgeCount = computed(() => {
  return badgeShowcaseList.value.filter((item) => item.unlocked).length
})

const workScheduleSummary = computed(() => {
  const status = ranchStore.checkInStatus
  if (!status?.workScheduleConfigured || !status.workStartTime || !status.workEndTime) {
    return '去设置'
  }
  return `${status.workStartTime}-${status.workEndTime}`
})

const workScheduleSubtext = computed(() => {
  const status = ranchStore.checkInStatus
  if (!status?.workScheduleConfigured || !status.workStartTime || !status.workEndTime) {
    return '定好班次，到点温柔提醒下班'
  }
  return status.reminderEnabled === false ? '下班温柔提醒已关闭' : '已开启准点下班温柔提醒'
})

function openWorkScheduleSetting() {
  ranchStore.openWorkScheduleModal(false)
}

const isAdminUser = computed(() => {
  const roles = userStore.roles || []
  return roles.some((role) => role === 'admin' || role === 'superadmin' || role.includes('admin'))
})

async function loadSummary(force = false) {
  if (!userStore.isLoggedIn || loadingSummary) return
  if (!force && lastLoadedVersion === ranchStore.version && ranchStore.summary) return
  loadingSummary = true
  const [err, data] = await getMyRanchSummary()
  loadingSummary = false
  if (!err && data) {
    ranchStore.setSummary(data)
    lastLoadedVersion = ranchStore.version
  }
}

function goRanchLog() {
  tabbarStore.toTab(1)
}

function navigateToAdminUser() {
  uni.navigateTo({
    url: '/pages-sub/admin/user/user',
  })
}

function navigateToSettings() {
  uni.navigateTo({
    url: '/pages/my/settings',
  })
}

async function getPhoneNumber(event: any) {
  if (!PLATFORM.isMpWeixin || bindingPhone.value) return
  const detail = event?.detail ?? event
  const errMsg = String(detail?.errMsg || '')
  if (errMsg && errMsg !== 'getPhoneNumber:ok') {
    const lowerMsg = errMsg.toLowerCase()
    if (lowerMsg.includes('deny') || lowerMsg.includes('cancel')) {
      return
    }
    if (lowerMsg.includes('no permission') || detail?.errno === 102 || detail?.errno === 1400001) {
      toast.error('当前小程序暂未开通手机号快捷获取权限')
      return
    }
    toast.error(`手机号授权失败：${errMsg}`)
    return
  }
  if (!detail?.code) {
    toast.error('未获取到手机号授权凭证，请稍后重试')
    return
  }
  bindingPhone.value = true
  toast.loading('正在绑定手机号...')
  const [err] = await bindPhone({ code: detail.code })
  bindingPhone.value = false
  toast.close()
  if (err) {
    toast.error(err.message || '手机号绑定失败，请重试')
    return
  }
  await userStore.fetchUserInfo(true)
  toast.success('手机号绑定成功')
}

async function handleQuickLogin() {
  if (loggingIn.value) return
  if (!PLATFORM.isMpWeixin) {
    uni.navigateTo({
      url: '/pages/auth/login',
    })
    return
  }
  loggingIn.value = true
  const [err] = await userStore.loginWithMiniapp()
  loggingIn.value = false
  if (err) {
    toast.error(err.message || '登录失败，请重试')
    return
  }
  toast.success('欢迎回到草原')
}

function handleAnimalBoxClick() {
  if (!auth.isLoggedIn.value) {
    handleQuickLogin()
    return
  }
  if (!displayAnimal.value && !ranchStore.checkInStatus?.animalBound) {
    ranchStore.openAdoptModal(false)
  }
}

function handleUserInfo() {
  if (auth.isLoggedIn.value) {
    userStore.authModalVisible = true
  } else {
    handleQuickLogin()
  }
}

async function handleLogout() {
  const result = await confirm({
    title: '确认退出',
    msg: '退出后下次打开仍可随时登录回到你的专属草原，确定退出吗？',
    confirmButtonText: '确定退出',
    cancelButtonText: '再逛逛',
  })
  if (result.action === 'confirm') {
    toast.loading('退出中...')
    await userStore.logoutUser()
    lastLoadedVersion = -1
    ranchStore.reset()
    toast.close()
    toast.success('已退出登录')
  }
}

watch(
  () => userStore.isLoggedIn,
  async (loggedIn) => {
    if (!loggedIn) {
      lastLoadedVersion = -1
      return
    }
    if (tabbarStore.currentTab === 2) {
      await Promise.all([userStore.fetchUserInfo(true), loadSummary(true)])
    }
  },
)

watch(
  [() => ranchStore.version, () => tabbarStore.currentTab],
  ([, tab]) => {
    if (tab === 2 && userStore.isLoggedIn) {
      loadSummary()
    }
  },
)

onMounted(async () => {
  if (userStore.isLoggedIn) {
    await Promise.all([userStore.fetchUserInfo(true), loadSummary(true)])
  }
})
</script>

<style lang="scss" scoped>
/* ==================== 页面整体羊皮纸像素底纹 ==================== */
.ranch-my {
  min-height: 100vh;
  background-color: #f6edd7;
  background-image:
    radial-gradient(rgba(164, 118, 62, 0.14) 2rpx, transparent 2rpx),
    radial-gradient(rgba(255, 252, 240, 0.55) 2rpx, transparent 2rpx);
  background-size: 24rpx 24rpx;
  background-position: 0 0, 12rpx 12rpx;
  box-sizing: border-box;
}

/* ==================== 顶部像素天幕与草皮边缘 ==================== */
.ranch-my__sky-banner {
  position: relative;
  width: 100%;
  padding-left: 28rpx;
  padding-right: 28rpx;
  padding-bottom: 104rpx;
  overflow: hidden;
  box-sizing: border-box;
}

/* 顶部锚定 9:16 像素天幕原画（750×1334rpx），确保星空银河/弯月/极光/晚霞完整呈现在头图区 */
.ranch-my__sky-img {
  position: absolute;
  top: 0;
  left: 0;
  width: 750rpx;
  height: 1334rpx;
  image-rendering: pixelated;
  z-index: 0;
  pointer-events: none;
}

.ranch-my__sky-scrim {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(18, 26, 44, 0.34) 0%,
    rgba(18, 26, 44, 0.08) 42%,
    rgba(18, 26, 44, 0) 100%
  );
  z-index: 1;
  pointer-events: none;
}

.ranch-my__sky-stars {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
}

.ranch-my__sky-star {
  position: absolute;
  width: 6rpx;
  height: 6rpx;
  background: #fff9d6;
  box-shadow: 0 0 8rpx rgba(255, 249, 214, 0.9);
  animation: ranch-my-twinkle 2.4s steps(2, end) infinite;
}

.ranch-my__sky-star--1 { top: 22%; left: 14%; animation-delay: 0s; }
.ranch-my__sky-star--2 { top: 34%; left: 38%; animation-delay: 0.7s; }
.ranch-my__sky-star--3 { top: 18%; left: 62%; animation-delay: 1.3s; }
.ranch-my__sky-star--4 { top: 44%; left: 82%; animation-delay: 0.4s; }
.ranch-my__sky-star--5 { top: 52%; left: 26%; animation-delay: 1.8s; }

/* 精确裁切单朵像素云（与 Shome.vue 同款 512×341rpx 精灵图视窗裁切） */
.ranch-my__cloud-layer {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
}

.ranch-my__cloud-box {
  position: absolute;
  overflow: hidden;
  pointer-events: none;
}

.ranch-my__cloud-box--left {
  left: 34rpx;
  bottom: 78rpx;
  width: 170rpx;
  height: 70rpx;
  opacity: 0.9;
  transform-origin: left bottom;
  animation: ranch-my-cloud-drift 10s ease-in-out infinite;
}

.ranch-my__cloud-box--right {
  right: 44rpx;
  bottom: 84rpx;
  width: 110rpx;
  height: 70rpx;
  opacity: 0.86;
  transform-origin: right bottom;
  animation: ranch-my-cloud-drift 13s ease-in-out infinite reverse;
}

.ranch-my__cloud-sheet {
  position: absolute;
  top: 0;
  left: 0;
  width: 512rpx;
  height: 341rpx;
  max-width: none;
  image-rendering: pixelated;
}

.ranch-my__cloud-sheet--wide {
  transform: translate(-16rpx, -70rpx);
}

.ranch-my__cloud-sheet--middle {
  transform: translate(-208rpx, -70rpx);
}

/* 远山与草原地平线前景：将 9:16 分层远山精准落位在头图草皮之上 */
.ranch-my__mountain-img {
  position: absolute;
  left: 0;
  bottom: -904rpx;
  width: 750rpx;
  height: 1334rpx;
  image-rendering: pixelated;
  z-index: 2;
  pointer-events: none;
}

.ranch-my__banner-bar {
  position: relative;
  z-index: 3;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.ranch-my__banner-sign {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 10rpx 18rpx;
  background: linear-gradient(180deg, #fffaf0 0%, #f1ddb3 100%);
  border: 3rpx solid #3d210b;
  border-radius: 12rpx;
  box-shadow:
    inset 0 3rpx 0 rgba(255, 255, 255, 0.78),
    0 4rpx 0 #3d210b;
  line-height: 1;
}

.ranch-my__banner-dot {
  width: 10rpx;
  height: 10rpx;
  background: #58a83b;
  border: 2rpx solid #3d210b;
  border-radius: 2rpx;
}

.ranch-my__banner-title {
  font-size: 24rpx;
  font-weight: 800;
  color: #3d210b;
  letter-spacing: 1rpx;
  line-height: 1;
}

.ranch-my__banner-sep {
  font-size: 22rpx;
  font-weight: 800;
  color: #a67846;
  line-height: 1;
}

.ranch-my__banner-scene {
  font-size: 21rpx;
  font-weight: 700;
  color: #468e32;
  line-height: 1;
}

.ranch-my__serial-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8rpx 14rpx;
  background: rgba(61, 33, 11, 0.76);
  border: 3rpx solid #f6dfa0;
  border-radius: 10rpx;
  box-shadow: 0 3rpx 0 rgba(36, 20, 6, 0.45);
  line-height: 1;
}

.ranch-my__serial-text {
  display: block;
  font-size: 20rpx;
  font-weight: 800;
  color: #fff6d1;
  letter-spacing: 2rpx;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

/* 顶部草皮野花边（与底部 RanchTabbar 视觉呼应） */
.ranch-my__grass-edge {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 28rpx;
  z-index: 3;
  pointer-events: none;
}

.ranch-my__grass-top {
  height: 8rpx;
  background: #92da5e;
  border-top: 3rpx solid #3d210b;
  box-sizing: border-box;
}

.ranch-my__grass-mid {
  height: 10rpx;
  background: #58a83b;
  border-bottom: 3rpx solid #356f27;
  box-sizing: border-box;
}

.ranch-my__grass-teeth {
  display: flex;
  justify-content: space-between;
  padding: 0 12rpx;
}

.ranch-my__grass-tooth {
  width: 18rpx;
  height: 8rpx;
  background: #468e32;
  border-bottom: 3rpx solid #2b5920;
}

.ranch-my__grass-tooth:nth-child(even) {
  width: 12rpx;
  height: 5rpx;
  background: #58a83b;
}

.ranch-my__flower {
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
}

.ranch-my__flower-core {
  width: 6rpx;
  height: 6rpx;
  background: #ffd64d;
}

.ranch-my__flower-core--warm {
  background: #e67e22;
}

.ranch-my__flower--left {
  left: 52rpx;
  transform: scale(0.76);
}

.ranch-my__flower--pink {
  left: 138rpx;
  top: -2rpx;
  transform: scale(0.64);
  box-shadow:
    -4rpx 0 0 #f7a1b8,
    4rpx 0 0 #f7a1b8,
    0 -4rpx 0 #f7a1b8,
    0 4rpx 0 #f7a1b8;
}

.ranch-my__flower--right {
  right: 68rpx;
  transform: scale(0.74);
  box-shadow:
    -4rpx 0 0 #ffe066,
    4rpx 0 0 #ffe066,
    0 -4rpx 0 #ffe066,
    0 4rpx 0 #ffe066;
}

/* 星夜/极光/流星模式：草皮边自动压暗融夜，与底部星夜导航栏呼应 */
.ranch-my--night {
  .ranch-my__grass-top {
    background: #5ca252;
    border-top-color: #201712;
  }

  .ranch-my__grass-mid {
    background: #3a7337;
    border-bottom-color: #234925;
  }

  .ranch-my__grass-tooth {
    background: #2f602f;
    border-bottom-color: #1e3d21;
  }

  .ranch-my__grass-tooth:nth-child(even) {
    background: #3a7337;
  }
}

/* ==================== 页面内容主区域 ==================== */
.ranch-my__content {
  position: relative;
  z-index: 4;
  padding: 0 26rpx;
  margin-top: -54rpx;
  box-sizing: border-box;
}

/* ==================== 1. 悬挂式像素牧场工牌卡 ==================== */
.ranch-my__hero {
  position: relative;
  padding-top: 22rpx;
  margin-bottom: 26rpx;
}

/* 顶部金属像素卡扣 */
.ranch-my__lanyard-hook {
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 6;
  pointer-events: none;
}

.ranch-my__lanyard-strap {
  width: 44rpx;
  height: 16rpx;
  background: #58a83b;
  border-top: 3rpx solid #3d210b;
  border-left: 3rpx solid #3d210b;
  border-right: 3rpx solid #3d210b;
  box-shadow: inset 0 4rpx 0 #92da5e;
}

.ranch-my__lanyard-clip {
  width: 84rpx;
  height: 22rpx;
  background: linear-gradient(180deg, #f3d28c 0%, #c89146 100%);
  border: 3rpx solid #3d210b;
  border-radius: 6rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow:
    inset 0 3rpx 0 rgba(255, 250, 224, 0.78),
    0 3rpx 0 rgba(61, 33, 11, 0.35);
}

.ranch-my__lanyard-hole {
  width: 34rpx;
  height: 8rpx;
  background: #3d210b;
  border-radius: 2rpx;
}

.ranch-my__badge-card {
  position: relative;
  padding: 28rpx 24rpx 24rpx;
  background: linear-gradient(180deg, #fffcf4 0%, #faefd6 64%, #f0dcb1 100%);
  border: 4rpx solid #3d210b;
  border-radius: 22rpx;
  box-shadow:
    inset 0 6rpx 0 rgba(255, 255, 255, 0.8),
    inset 0 -6rpx 0 rgba(196, 149, 86, 0.3),
    0 8rpx 0 #8a5627,
    0 12rpx 0 #3d210b,
    0 18rpx 28rpx rgba(48, 28, 10, 0.18);
  box-sizing: border-box;
}

/* 四角像素铆钉 */
.ranch-my__rivet {
  position: absolute;
  width: 10rpx;
  height: 10rpx;
  background: #b57b42;
  border: 2rpx solid #4a2a10;
  border-radius: 2rpx;
  box-shadow: inset 2rpx 2rpx 0 #ebd09d;
  pointer-events: none;
}

.ranch-my__rivet--tl { top: 12rpx; left: 12rpx; }
.ranch-my__rivet--tr { top: 12rpx; right: 12rpx; }
.ranch-my__rivet--bl { bottom: 12rpx; left: 12rpx; }
.ranch-my__rivet--br { bottom: 12rpx; right: 12rpx; }

.ranch-my__card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
  padding: 6rpx 6rpx 16rpx;
}

.ranch-my__card-brand {
  display: flex;
  align-items: center;
  gap: 10rpx;
  min-width: 0;
}

.ranch-my__lanyard-icon {
  width: 36rpx;
  height: 36rpx;
  image-rendering: pixelated;
  flex-shrink: 0;
}

.ranch-my__lanyard-text {
  font-size: 23rpx;
  font-weight: 800;
  color: #6b4826;
  letter-spacing: 0.5rpx;
}

.ranch-my__title-ribbon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  padding: 8rpx 14rpx;
  background: linear-gradient(180deg, #67b64a 0%, #448534 100%);
  border: 3rpx solid #3d210b;
  border-radius: 10rpx;
  box-shadow:
    inset 0 3rpx 0 rgba(190, 244, 146, 0.55),
    0 3rpx 0 #2b5920;
  flex-shrink: 0;
  line-height: 1;
}

.ranch-my__title-ribbon--guest {
  background: linear-gradient(180deg, #d7b786 0%, #b38952 100%);
  box-shadow:
    inset 0 3rpx 0 rgba(255, 245, 220, 0.55),
    0 3rpx 0 #704921;
}

.ranch-my__title-star {
  width: 8rpx;
  height: 8rpx;
  background: #ffd84d;
  border: 2rpx solid #3d210b;
  border-radius: 2rpx;
}

.ranch-my__title-pill {
  display: block;
  font-size: 20rpx;
  font-weight: 800;
  color: #fffbe8;
  line-height: 1;
}

.ranch-my__perforation {
  height: 0;
  border-bottom: 4rpx dashed #d5b682;
  margin: 0 4rpx;
}

/* 牧主头像 + 信息行 */
.ranch-my__profile-row {
  display: flex;
  align-items: center;
  gap: 22rpx;
  padding: 22rpx 4rpx;
}

/* 迷你像素牧场头像窗 */
.ranch-my__animal-box {
  position: relative;
  width: 162rpx;
  height: 162rpx;
  border-radius: 16rpx;
  border: 4rpx solid #3d210b;
  background: #b8e6ff;
  box-shadow:
    0 6rpx 0 #8a5627,
    0 9rpx 0 #3d210b;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: visible;
  transition: transform 0.12s ease;
}

.ranch-my__animal-box--pressed {
  transform: translate3d(0, 4rpx, 0) scale(0.97);
}

.ranch-my__diorama-sky {
  position: absolute;
  inset: 0;
  border-radius: 12rpx;
  background: linear-gradient(180deg, #98d8ff 0%, #d4f1ff 60%, #e8f8dc 60%);
  overflow: hidden;
  pointer-events: none;
}

.ranch-my__diorama-hill {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 40rpx;
  height: 22rpx;
  background: #87d05c;
  border-top: 3rpx solid #58a83b;
  pointer-events: none;
}

.ranch-my__diorama-ground {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 42rpx;
  border-radius: 0 0 12rpx 12rpx;
  background: linear-gradient(180deg, #6ab946 0%, #509934 100%);
  border-top: 3rpx solid #9ee36a;
  pointer-events: none;
}

.ranch-my__diorama-shadow {
  position: absolute;
  bottom: 16rpx;
  left: 50%;
  transform: translateX(-50%);
  width: 84rpx;
  height: 14rpx;
  border-radius: 999rpx;
  background: rgba(42, 82, 28, 0.36);
  pointer-events: none;
  z-index: 1;
}

.ranch-my__animal-sprite {
  position: relative;
  z-index: 2;
  margin-top: 4rpx;
}

.ranch-my__mood-stamp {
  position: absolute;
  right: -10rpx;
  bottom: -10rpx;
  width: 44rpx;
  height: 44rpx;
  background: #fffdf5;
  border: 3rpx solid #3d210b;
  border-radius: 10rpx;
  box-shadow: 0 3rpx 0 #3d210b;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 4;
}

.ranch-my__mood-stamp-icon {
  width: 30rpx;
  height: 30rpx;
  image-rendering: pixelated;
}

.ranch-my__placeholder-icon {
  width: 68rpx;
  height: 68rpx;
  image-rendering: pixelated;
}

.ranch-my__adopt-slot {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
}

.ranch-my__adopt-slot-text {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 5rpx 10rpx;
  background: #fffdf5;
  border: 2rpx solid #3d210b;
  border-radius: 6rpx;
  font-size: 19rpx;
  font-weight: 800;
  color: #2f6c32;
  line-height: 1;
}

/* 右侧牧主身份信息 */
.ranch-my__user-meta {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  transition: opacity 0.12s ease;
}

.ranch-my__meta--pressed {
  opacity: 0.78;
}

.ranch-my__name-line {
  display: flex;
  align-items: center;
  gap: 12rpx;
  min-width: 0;
}

.ranch-my__nickname {
  max-width: 240rpx;
  font-size: 36rpx;
  font-weight: 900;
  color: #3d210b;
  line-height: 1.15;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ranch-my__edit-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  padding: 7rpx 12rpx;
  background: #f6e7c6;
  border: 2rpx solid #8a5627;
  border-radius: 8rpx;
  box-shadow: 0 2rpx 0 #8a5627;
  flex-shrink: 0;
  line-height: 1;
}

.ranch-my__edit-chip--login {
  background: #e6f6dc;
  border-color: #3d7a31;
  box-shadow: 0 2rpx 0 #3d7a31;
}

.ranch-my__edit-text {
  display: block;
  font-size: 19rpx;
  font-weight: 800;
  color: #6b421c;
  line-height: 1;
}

.ranch-my__edit-chip--login .ranch-my__edit-text {
  color: #2c632e;
}

.ranch-my__partner-tag {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.ranch-my__partner-dot {
  width: 10rpx;
  height: 10rpx;
  background: #c89146;
  border: 2rpx solid #3d210b;
  border-radius: 2rpx;
  flex-shrink: 0;
}

.ranch-my__species-line {
  font-size: 24rpx;
  color: #6b4a2b;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ranch-my__status-row {
  display: flex;
}

.ranch-my__status-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 9rpx 14rpx;
  border-radius: 10rpx;
  background: #f2e4c4;
  border: 3rpx solid #8a5627;
  box-shadow: inset 0 2rpx 0 rgba(255, 255, 255, 0.6);
  max-width: 100%;
  box-sizing: border-box;
  line-height: 1;
}

.ranch-my__status-chip--done {
  background: #e3f6d9;
  border-color: #3a7b32;
}

.ranch-my__status-chip--off {
  background: #fff0cc;
  border-color: #b87a1c;
}

.ranch-my__status-chip--guest {
  background: #ede2cc;
  border-color: #9e815c;
}

.ranch-my__status-led {
  width: 10rpx;
  height: 10rpx;
  background: #b5874c;
  border: 2rpx solid #3d210b;
  border-radius: 2rpx;
  flex-shrink: 0;
}

.ranch-my__status-chip--done .ranch-my__status-led {
  background: #58c945;
  animation: ranch-my-led-blink 2s steps(2, end) infinite;
}

.ranch-my__status-chip--off .ranch-my__status-led {
  background: #ffb833;
}

.ranch-my__status-chip-text {
  display: block;
  font-size: 20rpx;
  font-weight: 800;
  color: #5c3a1e;
  line-height: 1.1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ranch-my__status-chip--done .ranch-my__status-chip-text {
  color: #256128;
}

.ranch-my__status-chip--off .ranch-my__status-chip-text {
  color: #87500c;
}

/* 四维牧场数据像素槽位 */
.ranch-my__metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12rpx;
  padding-top: 18rpx;
  border-top: 4rpx dashed #d5b682;
  transition: transform 0.12s ease;
}

.ranch-my__metrics--pressed {
  transform: translate3d(0, 2rpx, 0);
}

.ranch-my__metric {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
  padding: 14rpx 6rpx 12rpx;
  background: #f5e6c4;
  border: 3rpx solid #b98b4f;
  border-radius: 12rpx;
  box-shadow: inset 0 4rpx 0 rgba(128, 86, 38, 0.14);
  overflow: hidden;
}

.ranch-my__metric-bar {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6rpx;
  background: #a97841;
}

.ranch-my__metric--green .ranch-my__metric-bar {
  background: #58a83b;
}

.ranch-my__metric--warm .ranch-my__metric-bar {
  background: #e5533d;
}

.ranch-my__metric--gold .ranch-my__metric-bar {
  background: #e89c24;
}

.ranch-my__metric-val {
  font-size: 34rpx;
  font-weight: 900;
  color: #3d210b;
  line-height: 1.15;
  font-variant-numeric: tabular-nums;
}

.ranch-my__metric-val--green {
  color: #2f7533;
}

.ranch-my__metric-val--warm {
  color: #d14936;
}

.ranch-my__metric-val--gold {
  color: #b56c12;
}

.ranch-my__metric-lbl {
  font-size: 19rpx;
  font-weight: 700;
  color: #7c5c3b;
}

/* ==================== 2 & 3 & 4 & 5. 通用像素木牌公告板 ==================== */
.ranch-my__board {
  margin-bottom: 24rpx;
  background: linear-gradient(180deg, #fffcf4 0%, #f8ebd0 100%);
  border: 4rpx solid #3d210b;
  border-radius: 20rpx;
  box-shadow:
    inset 0 4rpx 0 rgba(255, 255, 255, 0.78),
    0 6rpx 0 #8a5627,
    0 10rpx 0 #3d210b,
    0 14rpx 22rpx rgba(48, 28, 10, 0.12);
  overflow: hidden;
  box-sizing: border-box;
  transition: transform 0.12s ease;
}

.ranch-my__board--pressed {
  transform: translate3d(0, 3rpx, 0);
}

.ranch-my__board-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16rpx 22rpx;
  background: linear-gradient(180deg, #f1ddb2 0%, #e4c791 100%);
  border-bottom: 3rpx solid #3d210b;
  box-shadow: inset 0 3rpx 0 rgba(255, 250, 232, 0.7);
}

.ranch-my__board-title-wrap {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.ranch-my__head-gem {
  width: 14rpx;
  height: 14rpx;
  border: 3rpx solid #3d210b;
  border-radius: 3rpx;
  box-shadow: inset 2rpx 2rpx 0 rgba(255, 255, 255, 0.65);
}

.ranch-my__head-gem--green { background: #64be45; }
.ranch-my__head-gem--gold { background: #ffd64d; }
.ranch-my__head-gem--warm { background: #e86a4c; }
.ranch-my__head-gem--wood { background: #b87e42; }

.ranch-my__board-title {
  font-size: 26rpx;
  font-weight: 900;
  color: #3d210b;
  letter-spacing: 1rpx;
  line-height: 1.1;
}

.ranch-my__board-sub {
  font-size: 20rpx;
  font-weight: 700;
  color: #7d5731;
  line-height: 1.1;
}

.ranch-my__count-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6rpx 10rpx;
  background: #3d210b;
  border-radius: 8rpx;
  line-height: 1;
}

.ranch-my__count-pill-text {
  display: block;
  font-size: 19rpx;
  font-weight: 800;
  color: #ffe37a;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

.ranch-my__board-more {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  line-height: 1;
}

.ranch-my__board-more-text {
  display: block;
  font-size: 21rpx;
  font-weight: 800;
  color: #6b431d;
  line-height: 1;
}

/* 像素勋章陈列架内容 */
.ranch-my__medal-scroll {
  width: 100%;
  white-space: nowrap;
}

.ranch-my__medal-row {
  display: inline-flex;
  align-items: center;
  gap: 14rpx;
  padding: 18rpx 20rpx;
}

.ranch-my__medal-slot {
  position: relative;
  width: 78rpx;
  height: 78rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-sizing: border-box;
}

.ranch-my__medal-slot--lit {
  background: linear-gradient(180deg, #fff8d9 0%, #f7dc84 100%);
  border: 3rpx solid #3d210b;
  box-shadow:
    inset 0 3rpx 0 rgba(255, 255, 255, 0.85),
    0 4rpx 0 #a36a1a;
}

.ranch-my__medal-slot--locked {
  background: #ede0c4;
  border: 3rpx dashed #bea06e;
  box-shadow: inset 0 3rpx 0 rgba(128, 86, 38, 0.12);
}

.ranch-my__medal-icon {
  width: 48rpx;
  height: 48rpx;
  image-rendering: pixelated;
}

.ranch-my__medal-slot--locked .ranch-my__medal-icon {
  opacity: 0.34;
  filter: grayscale(0.9);
}

.ranch-my__medal-lit-dot {
  position: absolute;
  top: -6rpx;
  right: -6rpx;
  width: 14rpx;
  height: 14rpx;
  background: #64be45;
  border: 2rpx solid #3d210b;
  border-radius: 3rpx;
  box-shadow: inset 2rpx 2rpx 0 #c6f7a8;
}

/* 像素木牌菜单行 */
.ranch-my__menu-list {
  padding: 6rpx 0;
}

.ranch-my__menu-row {
  position: relative;
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 20rpx 22rpx;
  transition: background-color 0.12s ease, transform 0.1s ease;
}

.ranch-my__menu-row + .ranch-my__menu-row {
  border-top: 2rpx dashed #dcc395;
}

.ranch-my__menu-row--pressed {
  background: rgba(214, 178, 118, 0.24);
  transform: translate3d(4rpx, 0, 0);
}

.ranch-my__menu-row--phone {
  width: 100%;
  margin: 0;
  border: none;
  border-top: 2rpx dashed #dcc395;
  border-radius: 0;
  background: transparent;
  text-align: left;
  line-height: normal;
  box-sizing: border-box;
  isolation: isolate;
}

.ranch-my__menu-row--phone::after {
  display: none;
  border: none;
}

/* 像素图标方框 */
.ranch-my__tile {
  width: 68rpx;
  height: 68rpx;
  border-radius: 14rpx;
  border: 3rpx solid #3d210b;
  box-shadow:
    inset 0 3rpx 0 rgba(255, 255, 255, 0.72),
    0 4rpx 0 rgba(61, 33, 11, 0.24);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-sizing: border-box;
}

.ranch-my__tile--green { background: linear-gradient(180deg, #e7f9dc 0%, #c4eba9 100%); }
.ranch-my__tile--sun { background: linear-gradient(180deg, #fff5d6 0%, #f9df97 100%); }
.ranch-my__tile--amber { background: linear-gradient(180deg, #ffeedb 0%, #f9cfa1 100%); }
.ranch-my__tile--sky { background: linear-gradient(180deg, #e4f4ff 0%, #b7e0fb 100%); }
.ranch-my__tile--royal { background: linear-gradient(180deg, #efeaff 0%, #d4c7f9 100%); }
.ranch-my__tile--bronze { background: linear-gradient(180deg, #f6ead4 0%, #dfc499 100%); }

.ranch-my__tile-img {
  width: 42rpx;
  height: 42rpx;
  image-rendering: pixelated;
}

.ranch-my__menu-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.ranch-my__menu-title {
  font-size: 27rpx;
  font-weight: 800;
  color: #3d210b;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ranch-my__menu-desc {
  font-size: 20rpx;
  font-weight: 600;
  color: #8a6a47;
  line-height: 1.25;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ranch-my__menu-right {
  display: flex;
  align-items: center;
  gap: 10rpx;
  flex-shrink: 0;
}

.ranch-my__value-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  max-width: 184rpx;
  padding: 8rpx 12rpx;
  background: #f3e4c3;
  border: 2rpx solid #c49c62;
  border-radius: 8rpx;
  box-sizing: border-box;
  line-height: 1;
}

.ranch-my__value-tag--green {
  background: #e4f6da;
  border-color: #5ea549;
}

.ranch-my__value-tag--warm {
  background: #fff0d8;
  border-color: #d98d3c;
}

.ranch-my__value-tag-text {
  display: block;
  font-size: 20rpx;
  font-weight: 800;
  color: #6b4926;
  line-height: 1.1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ranch-my__value-tag--green .ranch-my__value-tag-text {
  color: #2c6a2e;
}

.ranch-my__value-tag--warm .ranch-my__value-tag-text {
  color: #a85610;
}

/* ==================== 6. 牧场隐私守护羊皮纸契约 ==================== */
.ranch-my__promise {
  margin-bottom: 26rpx;
  padding: 8rpx;
  background: #fffbf0;
  border: 3rpx solid #8a5627;
  border-radius: 18rpx;
  box-shadow:
    0 5rpx 0 rgba(138, 86, 39, 0.34),
    0 8rpx 0 rgba(61, 33, 11, 0.16);
}

.ranch-my__promise-inner {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 16rpx 18rpx;
  border: 2rpx dashed #d2b27c;
  border-radius: 12rpx;
  background: linear-gradient(180deg, #fffdf7 0%, #faf0d8 100%);
}

.ranch-my__promise-seal {
  width: 58rpx;
  height: 58rpx;
  border-radius: 12rpx;
  background: #fdeae6;
  border: 3rpx solid #3d210b;
  box-shadow:
    inset 0 2rpx 0 rgba(255, 255, 255, 0.8),
    0 3rpx 0 rgba(61, 33, 11, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2rpx;
}

.ranch-my__promise-icon {
  width: 36rpx;
  height: 36rpx;
  image-rendering: pixelated;
}

.ranch-my__promise-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.ranch-my__promise-head {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.ranch-my__promise-title {
  font-size: 25rpx;
  font-weight: 900;
  color: #3d210b;
  line-height: 1.1;
}

.ranch-my__safe-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6rpx 10rpx;
  background: #e3f5d9;
  border: 2rpx solid #4a8f3b;
  border-radius: 6rpx;
  line-height: 1;
}

.ranch-my__safe-pill-text {
  display: block;
  font-size: 18rpx;
  font-weight: 800;
  color: #2b662d;
  line-height: 1;
}

.ranch-my__promise-desc {
  font-size: 21rpx;
  line-height: 1.55;
  color: #775a3b;
  font-weight: 600;
}

/* ==================== 7. 3D 像素主操作按钮 ==================== */
.ranch-my__logout-wrap {
  margin-top: 6rpx;
}

.ranch-my__px-btn {
  height: 88rpx;
  border-radius: 16rpx;
  border: 4rpx solid #3d210b;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  transition: transform 0.1s ease, box-shadow 0.1s ease;
}

.ranch-my__px-btn--wood {
  background: linear-gradient(180deg, #fff9ea 0%, #f1dab0 100%);
  box-shadow:
    inset 0 4rpx 0 rgba(255, 255, 255, 0.85),
    0 6rpx 0 #9b6b38,
    0 10rpx 0 #3d210b;
}

.ranch-my__px-btn--wood .ranch-my__px-btn-text {
  color: #6b3f19;
}

.ranch-my__px-btn--green {
  background: linear-gradient(180deg, #74c652 0%, #458a34 100%);
  box-shadow:
    inset 0 4rpx 0 rgba(196, 246, 148, 0.65),
    0 6rpx 0 #2b5920,
    0 10rpx 0 #3d210b;
}

.ranch-my__px-btn--green .ranch-my__px-btn-text {
  color: #fffbe8;
  text-shadow: 0 2rpx 0 rgba(36, 77, 26, 0.65);
}

.ranch-my__px-btn--disabled {
  opacity: 0.7;
}

.ranch-my__px-btn--pressed {
  transform: translate3d(0, 6rpx, 0);
  box-shadow:
    inset 0 3rpx 0 rgba(255, 255, 255, 0.5),
    0 2rpx 0 #3d210b;
}

.ranch-my__px-btn-text {
  display: block;
  font-size: 28rpx;
  font-weight: 900;
  letter-spacing: 2rpx;
  line-height: 1;
}

.ranch-my__bottom-spacer {
  height: calc(236rpx + constant(safe-area-inset-bottom));
  height: calc(236rpx + env(safe-area-inset-bottom));
}

/* ==================== 纯 CSS 像素微图标（零细线条违和感） ==================== */
.px-arrow {
  width: 6rpx;
  height: 6rpx;
  margin-left: 14rpx;
  margin-right: 4rpx;
  background: #6b4623;
  box-shadow:
    -6rpx -6rpx 0 #6b4623,
    -6rpx 6rpx 0 #6b4623,
    -12rpx -12rpx 0 #b88e58,
    -12rpx 12rpx 0 #b88e58;
}

.px-icon {
  position: relative;
  flex-shrink: 0;
}

/* 8-bit 像素铅笔 */
.px-icon--pencil {
  width: 4rpx;
  height: 4rpx;
  margin: 6rpx 10rpx 6rpx 4rpx;
  background: #e6a23c;
  box-shadow:
    4rpx -4rpx 0 #f5c25b,
    8rpx -8rpx 0 #f28d9f,
    -4rpx 4rpx 0 #3d210b,
    0 -4rpx 0 #3d210b,
    4rpx 0 0 #3d210b;
}

/* 8-bit 像素手机 */
.px-icon--phone {
  width: 24rpx;
  height: 36rpx;
  background: #3d210b;
  border-radius: 4rpx;
  box-shadow:
    inset 0 0 0 3rpx #3d210b,
    inset 4rpx 4rpx 0 #70b7e6,
    inset -4rpx -10rpx 0 #bce7ff;
}

.px-icon--phone::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 4rpx;
  width: 6rpx;
  height: 4rpx;
  transform: translateX(-50%);
  background: #ffd64d;
}

/* 8-bit 像素齿轮 */
.px-icon--gear {
  width: 22rpx;
  height: 22rpx;
  background: #d89645;
  border: 4rpx solid #3d210b;
  border-radius: 4rpx;
  box-sizing: border-box;
  box-shadow:
    0 -8rpx 0 -4rpx #3d210b,
    0 8rpx 0 -4rpx #3d210b,
    -8rpx 0 0 -4rpx #3d210b,
    8rpx 0 0 -4rpx #3d210b;
}

.px-icon--gear::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 8rpx;
  height: 8rpx;
  transform: translate(-50%, -50%);
  background: #fffaf0;
  border: 2rpx solid #3d210b;
  box-sizing: border-box;
}

/* ==================== 像素轻动效 ==================== */
@keyframes ranch-my-twinkle {
  0%, 100% {
    opacity: 0.95;
    transform: scale(1);
  }
  50% {
    opacity: 0.3;
    transform: scale(0.75);
  }
}

@keyframes ranch-my-cloud-drift {
  0%, 100% {
    transform: translate3d(0, 0, 0);
  }
  50% {
    transform: translate3d(12rpx, 0, 0);
  }
}

@keyframes ranch-my-led-blink {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.55;
  }
}
</style>
