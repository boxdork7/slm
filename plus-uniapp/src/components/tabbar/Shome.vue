<!-- 牛马打卡草原首页 -->
<template>
  <view
    class="shome"
    :class="[`shome--${currentScene.period}`, `shome--scene-${currentScene.id}`]"
    :style="{ backgroundColor: currentScene.bgColor }"
  >
    <!-- 像素天空底层：随 8 套主题切换，上部保持干净留白以衬托顶部胶囊与动态云层。 -->
    <image
      class="shome__background shome__sky"
      :src="currentScene.skyImg"
      mode="aspectFill"
    />

    <!-- 极光梦幻夜动态光幕呼吸层，位于雪山后方。 -->
    <view v-if="currentScene.showAuroraGlow" class="shome__aurora-glow" />

    <!-- 星夜 / 流星 / 极光闪烁星点，位于透明雪山山脊后方。 -->
    <view v-if="currentScene.showStars" class="shome__stars">
      <view
        v-for="(star, idx) in NIGHT_STARS"
        :key="idx"
        class="shome__star"
        :style="{ left: `${star.x}%`, top: `${star.y}%`, animationDelay: `${star.delay}s` }"
      />
    </view>

    <!-- 流星雨夜动态划空像素流星，位于雪山后方。 -->
    <view v-if="currentScene.showMeteors" class="shome__meteors">
      <view
        v-for="(meteor, idx) in METEOR_STREAKS"
        :key="idx"
        class="shome__meteor"
        :style="{
          left: `${meteor.x}%`,
          top: `${meteor.y}%`,
          animationDelay: `${meteor.delay}s`,
          animationDuration: `${meteor.duration}s`,
        }"
      />
    </view>

    <!-- 未开门时用轻玻璃感蒙版弱化牧场场景，突出入口与品牌标识。 -->
    <view
      v-if="showSceneGlass"
      class="shome__scene-glass"
      :class="{ 'shome__scene-glass--leaving': isOpeningGate }"
    />

    <!-- 右上天空区域的太阳，仅在晴日/朝霞/黄昏显示，下移避开微信小程序右上角胶囊按钮。 -->
    <image
      v-if="currentScene.sunOpacity > 0"
      class="shome__sun"
      :style="{ opacity: currentScene.sunOpacity, top: `${topSafePx + 12}px` }"
      src="/static/images/pixel-ranch/sun.png"
      mode="aspectFit"
    />

    <!-- 品牌标识固定在天空区域，开门后与栅栏同步上飘离场。 -->
    <image
      v-if="showRanchGate"
      class="shome__logo"
      :class="{ 'shome__logo--leaving': isOpeningGate }"
      :style="{ top: `${topSafePx}px` }"
      src="/static/images/pixel-ranch/logo.png"
      mode="aspectFit"
    />

    <!-- 远景云层位于山景后方，透过透明天空前景自然穿梭于雪山背后 -->
    <view class="shome__cloud-layer shome__cloud-layer--back" :style="cloudLayerStyle">
      <view class="shome__cloud shome__cloud--back-one">
        <image class="shome__cloud-sprite shome__cloud-sprite--large" src="/static/images/pixel-ranch/cloud-4.png" />
      </view>
      <view class="shome__cloud shome__cloud--back-two">
        <image class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-wide" src="/static/images/pixel-ranch/cloud5.png" />
      </view>
      <view class="shome__cloud shome__cloud--back-three">
        <image class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-flat" src="/static/images/pixel-ranch/cloud5.png" />
      </view>
      <view class="shome__cloud shome__cloud--back-four">
        <image class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-middle" src="/static/images/pixel-ranch/cloud5.png" />
      </view>
    </view>

    <!-- 透明天空分层草原+远山前景：8 套对应光影像素重绘，山脊与草地比例严丝合缝 -->
    <image
      class="shome__background shome__landscape"
      :src="currentScene.landscapeImg"
      mode="aspectFill"
    />

    <!-- 公共草原远景牧场风车小屋：按远近透视缩小落于远山绿丘，置于动物层下方 -->
    <view v-if="regionId === 'public'" class="shome__landmark-layer">
      <view
        class="shome__landmark-anchor"
        :class="{ 'shome__landmark-anchor--night': currentScene.dimLandmark }"
      >
        <view class="shome__landmark-shadow" />
        <image
          class="shome__landmark-sprite"
          src="/static/images/pixel-ranch/landmarks/landmark-public.png"
          mode="aspectFit"
        />
      </view>
    </view>

    <!-- 已打卡打工人的动物形象，走纯 CSS 合成层切帧并支持点击互动「摸摸头」。 -->
    <view class="shome__animal-layer">
      <view
        v-for="animal in nearbyAnimals"
        :key="`${animal.id}-${spriteRetryKey}`"
        class="shome__animal-anchor"
        :class="{
          'shome__animal-anchor--self': animal.isSelf,
          'shome__animal-anchor--spotlight': animal.isSelf && spotlightSelf,
        }"
        :style="getAnimalAnchorStyle(animal)"
        @click="openAnimalCard(animal)"
      >
        <!-- 本人专属小皇冠标签 + 工位状态像素气泡 -->
        <view v-if="animal.isSelf || animal.moodCode" class="shome__animal-overhead">
          <view v-if="animal.isSelf" class="shome__self-tag">
            <text class="shome__self-tag-text">我</text>
          </view>
          <view
            v-if="animal.moodCode"
            class="shome__mood-dot"
            :style="{
              backgroundColor: getMoodMeta(animal.moodCode).bgColor,
              borderColor: getMoodMeta(animal.moodCode).borderColor,
            }"
          >
            <image class="shome__mood-dot-icon" :src="getMoodMeta(animal.moodCode).icon" mode="aspectFit" />
          </view>
        </view>

        <!-- 摸摸头 / 抱抱自己飘心反馈 -->
        <view v-if="patBurstSceneId === String(animal.id)" class="shome__pat-burst">
          <image class="shome__pat-burst-icon" :src="RANCH_ICONS.heartPat" mode="aspectFit" />
          <text class="shome__pat-burst-text">{{ patBurstLabel }}</text>
        </view>

        <view class="shome__animal-sway" :style="{ '--sway-delay': `${animal.animationDelay}ms` }">
          <AnimalSprite
            :src="animal.spriteImg"
            :size="getAnimalSize(animal)"
            :frame-columns="animal.frameColumns"
            :frame-rows="animal.frameRows"
            :frame-interval="animal.frameInterval"
            :frame-offset="animal.frameOffset"
            :direction="animal.direction"
            :retry-key="spriteRetryKey"
            @error="handleSpriteError"
          />
        </view>
      </view>
    </view>

    <!-- 近景云层位于山景前方，形成空间层次 -->
    <view class="shome__cloud-layer shome__cloud-layer--front" :style="cloudLayerStyle">
      <view class="shome__cloud shome__cloud--front-one">
        <image class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-middle" src="/static/images/pixel-ranch/cloud5.png" />
      </view>
      <view class="shome__cloud shome__cloud--front-two">
        <image class="shome__cloud-sprite shome__cloud-sprite--small shome__cloud-sprite--small-tiny" src="/static/images/pixel-ranch/cloud5.png" />
      </view>
    </view>

    <!-- 阴雨天细密像素雨丝前景层 -->
    <view v-if="currentScene.showRain" class="shome__weather-layer shome__rain">
      <view
        v-for="(drop, idx) in RAIN_DROPS"
        :key="idx"
        class="shome__raindrop"
        :style="{
          left: `${drop.x}%`,
          height: `${drop.length}rpx`,
          animationDelay: `${drop.delay}s`,
          animationDuration: `${drop.duration}s`,
        }"
      />
    </view>

    <!-- 樱花粉霞飘落像素花瓣前景层 -->
    <view v-if="currentScene.showPetals" class="shome__weather-layer shome__petals">
      <view
        v-for="(petal, idx) in SAKURA_PETALS"
        :key="idx"
        class="shome__petal"
        :style="{
          left: `${petal.x}%`,
          animationDelay: `${petal.delay}s`,
          animationDuration: `${petal.duration}s`,
        }"
      />
    </view>

    <!-- 顶部木牌风格 HUD：彻底取代生硬白框，未打卡与已进场两种紧凑布局自然融入草原。 -->
    <view
      class="shome__hud"
      :class="showRanchGate ? 'shome__hud--gate' : 'shome__hud--entered'"
      :style="{ top: showRanchGate ? `${topSafePx + 150}px` : `${topSafePx}px` }"
      aria-live="polite"
    >
      <!-- 已进场紧凑胶囊栏 -->
      <template v-if="!showRanchGate">
        <view class="shome__top-bar">
          <view class="shome__wood-pill shome__wood-pill--region" @click="openRegionDrawer">
            <view class="shome__region-dot" :class="{ 'shome__region-dot--visiting': isVisitingOtherRegion }" />
            <text class="shome__pill-title">{{ currentRegionLabel }}</text>
            <text class="shome__pill-count">{{ currentRegionCount }}只</text>
            <wd-icon name="chevron-down" size="22rpx" color="#6B4423" />
          </view>

          <view class="shome__wood-pill shome__wood-pill--streak" @click="openMoodPopup">
            <image class="shome__pill-pixel-icon" :src="currentMoodMeta.icon" mode="aspectFit" />
            <text class="shome__pill-meta">
              {{ checkInStatus?.streakDays ? `连打${checkInStatus.streakDays}天` : (checkInStatus?.checkInTime?.slice(11, 16) || '已上工') }}
            </text>
          </view>
        </view>

        <!-- 上下班班次与到点温柔下班提醒条 -->
        <view
          v-if="userStore.isLoggedIn && checkInStatus?.checkedIn"
          class="shome__shift-bar"
          :class="{
            'shome__shift-bar--due': workShiftEval.phase === 'off_work_due',
            'shome__shift-bar--done': workShiftEval.phase === 'checked_out',
          }"
          @click="handleShiftBarClick"
        >
          <image class="shome__shift-icon" :src="RANCH_ICONS.alarmClock" mode="aspectFit" />
          <text class="shome__shift-text">{{ shiftBarText }}</text>
          <view v-if="workShiftEval.phase === 'off_work_due'" class="shome__shift-cta shome__shift-cta--due">
            <text class="shome__shift-cta-text">下班打卡</text>
          </view>
          <view v-else-if="workShiftEval.phase === 'working'" class="shome__shift-actions">
            <view class="shome__shift-mini-btn" @click.stop="ranchStore.openWorkScheduleModal(false)">
              <text class="shome__shift-mini-btn-text">改时间</text>
            </view>
            <view class="shome__shift-mini-btn shome__shift-mini-btn--out" @click.stop="handleEarlyCheckOut">
              <text class="shome__shift-mini-btn-text">下班</text>
            </view>
          </view>
          <view v-else-if="workShiftEval.phase === 'checked_out'" class="shome__shift-mini-btn" @click.stop="ranchStore.openWorkScheduleModal(false)">
            <text class="shome__shift-mini-btn-text">改班次</text>
          </view>
          <view v-else class="shome__shift-cta">
            <text class="shome__shift-cta-text">去设置</text>
          </view>
        </view>

        <!-- 正在去其他省份串门时显示「回我的草原」快捷返回条 -->
        <view v-if="isVisitingOtherRegion" class="shome__visiting-banner">
          <text class="shome__visiting-text">正在「{{ currentRegionLabel }}」串门逛草原</text>
          <view class="shome__visiting-back" @click="returnToMyGrassland">
            <text class="shome__visiting-back-text">回我的草原</text>
          </view>
        </view>
      </template>

      <!-- 未打卡门前木质公告牌 -->
      <view v-else class="shome__signboard">
        <view class="shome__signboard-row">
          <view class="shome__signboard-greeting">
            <text class="shome__signboard-title">{{ statusTitle }}</text>
            <text class="shome__signboard-sub">{{ atmosphere.greeting }}</text>
          </view>
          <view class="shome__signboard-region" @click="openRegionDrawer">
            <text class="shome__signboard-region-text">{{ currentRegionLabel }}</text>
            <wd-icon name="chevron-down" size="22rpx" color="#5C3A1E" />
          </view>
        </view>
        <view
          v-if="userStore.isLoggedIn"
          class="shome__signboard-schedule"
          :class="{ 'shome__signboard-schedule--pending': !checkInStatus?.workScheduleConfigured }"
          @click="ranchStore.openWorkScheduleModal(false)"
        >
          <image class="shome__signboard-schedule-icon" :src="RANCH_ICONS.alarmClock" mode="aspectFit" />
          <text class="shome__signboard-schedule-text">
            {{
              checkInStatus?.workScheduleConfigured
                ? `班次 ${checkInStatus.workStartTime} - ${checkInStatus.workEndTime}${checkInStatus.reminderEnabled === false ? ' · 提醒已关' : ' · 到点提醒下班'}`
                : '进草原前先设置上下班时间，到点温柔问你下班了没'
            }}
          </text>
          <text class="shome__signboard-schedule-action">
            {{ checkInStatus?.workScheduleConfigured ? '修改' : '去设置' }}
          </text>
        </view>
        <text class="shome__signboard-privacy">仅按主动选择的草原展示，绝不采集精确定位</text>
      </view>

      <!-- 异常 / 图片失败 / 空草原轻提示条 -->
      <view v-if="errorMessage" class="shome__alert-card shome__alert-card--error">
        <text class="shome__alert-text">{{ errorMessage }}</text>
        <view v-if="!busy && !showRanchGate" class="shome__alert-btn" @click="retryHome">
          <text class="shome__alert-btn-text">重试</text>
        </view>
      </view>
      <view v-else-if="failedSpriteUrls.length" class="shome__alert-card shome__alert-card--warn">
        <text class="shome__alert-text">部分动物素材加载失败，请检查网络</text>
        <view v-if="!busy" class="shome__alert-btn" @click="retryHome">
          <text class="shome__alert-btn-text">重载</text>
        </view>
      </view>
      <view v-else-if="!showRanchGate && !busy && !nearbyAnimals.length" class="shome__empty-pill">
        <text class="shome__empty-pill-text">
          {{ isVisitingOtherRegion ? '这片草原今天还没有牛马串门，换片草原看看吧' : '这片草原今天风吹草低，你是今天的先锋牛马' }}
        </text>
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
      <view v-if="!isOpeningGate" class="shome__ranch-gate-panel">
        <!-- 新用户未领养动物时的快捷选角引导 -->
        <view
          v-if="userStore.isLoggedIn && checkInStatus && !checkInStatus.animal && !checkInStatus.animalBound"
          class="shome__adopt-tip"
          @click="ranchStore.openAdoptModal(false)"
        >
          <image class="shome__adopt-tip-icon" :src="RANCH_ICONS.workBadge" mode="aspectFit" />
          <text class="shome__adopt-tip-text">还没选专属动物 · 点此先挑一只永久搭档</text>
          <wd-icon name="chevron-right" size="22rpx" color="#5C3A1E" />
        </view>

        <!-- 打卡前可选今日工位状态，一秒表达今天状态 -->
        <scroll-view class="shome__gate-moods" scroll-x :show-scrollbar="false">
          <view class="shome__gate-moods-inner">
            <view
              v-for="mood in RANCH_MOODS"
              :key="mood.code"
              class="shome__gate-mood-chip"
              :class="{ 'shome__gate-mood-chip--active': selectedMoodCode === mood.code }"
              @click="selectedMoodCode = mood.code"
            >
              <image class="shome__gate-mood-icon" :src="mood.icon" mode="aspectFit" />
              <text class="shome__gate-mood-label">{{ mood.shortLabel }}</text>
            </view>
          </view>
        </scroll-view>

        <view class="shome__ranch-gate-action">
          <wd-button
            type="primary"
            size="large"
            :loading="busy"
            custom-style="width:296rpx;height:82rpx;padding:0;color:#fff8df;font-size:30rpx;font-weight:700;letter-spacing:3rpx;background:linear-gradient(180deg,#5ba255 0%,#3e7d3c 100%);border:4rpx solid #f6dfa0;border-radius:42rpx;box-shadow:0 8rpx 0 #244d2a,0 14rpx 28rpx rgba(23,62,24,0.38);"
            @click="handleCheckIn"
          >
            {{ !userStore.isLoggedIn ? '登录并上工' : errorMessage ? '重新连接' : '开闸上工' }}
          </wd-button>
        </view>
      </view>
    </view>

    <!-- 进场后的右下角牧场快捷工具坞 -->
    <view v-if="!showRanchGate" class="shome__dock">
      <view class="shome__dock-btn" @click="openScenePopup">
        <view class="shome__dock-swatch" :style="{ backgroundColor: currentScene.bgColor }">
          <image class="shome__dock-swatch-img" :src="currentScene.skyImg" mode="aspectFill" />
          <image class="shome__dock-swatch-img" :src="currentScene.landscapeImg" mode="aspectFill" />
        </view>
        <text class="shome__dock-label">{{ currentScene.shortLabel }}</text>
      </view>
      <view class="shome__dock-btn" @click="openMoodPopup">
        <image class="shome__dock-icon" :src="currentMoodMeta.icon" mode="aspectFit" />
        <text class="shome__dock-label">状态</text>
      </view>
      <view class="shome__dock-btn" @click="locateSelf">
        <image class="shome__dock-icon" :src="RANCH_ICONS.workBadge" mode="aspectFit" />
        <text class="shome__dock-label">找自己</text>
      </view>
      <view class="shome__dock-btn" @click="retryHome">
        <wd-icon name="refresh" size="34rpx" color="#5C3A1E" />
        <text class="shome__dock-label">刷新</text>
      </view>
      <view
        v-if="canResetToday && checkInStatus?.checkedIn"
        class="shome__dock-btn shome__dock-btn--dev"
        @click="handleDevelopmentReset"
      >
        <wd-icon name="rotate" size="32rpx" color="#9E4B23" />
        <text class="shome__dock-label shome__dock-label--dev">重置</text>
      </view>
    </view>

    <!-- 弹窗 1：草原选择与全国串门抽屉 -->
    <wd-popup
      v-model="showRegionDrawer"
      position="bottom"
      :radius="32"
      :z-index="200"
      safe-area-inset-bottom
      custom-style="background:#FAF4E4;border-top:6rpx solid #C89F65;"
    >
      <view class="ranch-sheet">
        <view class="ranch-sheet__header">
          <view>
            <text class="ranch-sheet__title">{{ checkInStatus?.checkedIn ? '草原串门 · 看看各地牛马' : '选择今日上工草原' }}</text>
            <text class="ranch-sheet__sub">今日全草原共 {{ totalTodayCount }} 只牛马正在吃草 · 不采集精确定位</text>
          </view>
          <view class="ranch-sheet__close" @click="showRegionDrawer = false">
            <wd-icon name="close" size="32rpx" color="#6B4423" />
          </view>
        </view>

        <scroll-view class="ranch-sheet__region-scroll" scroll-y>
          <view class="ranch-sheet__region-grid">
            <view
              v-for="item in displayRegionList"
              :key="item.regionId"
              class="ranch-region-card"
              :class="{
                'ranch-region-card--active': item.regionId === regionId,
                'ranch-region-card--home': item.checkedInHere,
              }"
              @click="selectRegion(item.regionId)"
            >
              <view class="ranch-region-card__top">
                <text class="ranch-region-card__name">{{ item.regionName }}</text>
                <text v-if="item.checkedInHere" class="ranch-region-card__badge">我的</text>
              </view>
              <text class="ranch-region-card__count">
                {{ item.todayCount > 0 ? `${item.todayCount} 只上工` : '待开荒' }}
              </text>
            </view>
          </view>
        </scroll-view>
      </view>
    </wd-popup>

    <!-- 弹窗 2：点击草原上的动物 -> 牛马名片与「摸摸头」互动 -->
    <wd-popup
      v-model="showAnimalPopup"
      position="bottom"
      :radius="32"
      :z-index="200"
      safe-area-inset-bottom
      custom-style="background:#FAF4E4;border-top:6rpx solid #C89F65;"
    >
      <view v-if="selectedAnimal" class="ranch-sheet ranch-sheet--animal">
        <view class="ranch-animal-card">
          <view class="ranch-animal-card__stage">
            <AnimalSprite
              :src="selectedAnimal.spriteImg"
              :size="152"
              :frame-columns="selectedAnimal.frameColumns"
              :frame-rows="selectedAnimal.frameRows"
              :frame-interval="selectedAnimal.frameInterval"
              :frame-offset="selectedAnimal.frameOffset"
              direction="left"
            />
          </view>
          <view class="ranch-animal-card__info">
            <view class="ranch-animal-card__name-row">
              <text class="ranch-animal-card__nickname">
                {{ selectedAnimal.isSelf ? '我自己' : selectedAnimal.nickname }}
              </text>
              <text class="ranch-animal-card__species">{{ selectedAnimal.animalName || '草原小伙伴' }}</text>
            </view>
            <text class="ranch-animal-card__time">
              今日 {{ selectedAnimal.checkInTime || '--:--' }} 准时踏入「{{ currentRegionLabel }}」
            </text>
            <view v-if="selectedAnimal.isSelf" class="ranch-animal-card__pat-stat">
              <image class="ranch-animal-card__pat-stat-icon" :src="RANCH_ICONS.heartPat" mode="aspectFit" />
              <text class="ranch-animal-card__pat-stat-text">
                今日收到同行摸头 {{ selectedAnimal.patCount || 0 }} 次
              </text>
            </view>
            <view
              class="ranch-animal-card__mood"
              :style="{
                backgroundColor: getMoodMeta(selectedAnimal.moodCode).bgColor,
                borderColor: getMoodMeta(selectedAnimal.moodCode).borderColor,
              }"
            >
              <image class="ranch-animal-card__mood-icon" :src="getMoodMeta(selectedAnimal.moodCode).icon" mode="aspectFit" />
              <text class="ranch-animal-card__mood-label" :style="{ color: getMoodMeta(selectedAnimal.moodCode).textColor }">
                {{ getMoodMeta(selectedAnimal.moodCode).label }}
              </text>
            </view>
            <view v-if="selectedAnimal.moodNote" class="ranch-animal-card__note">
              <text class="ranch-animal-card__note-text">“{{ selectedAnimal.moodNote }}”</text>
            </view>
          </view>
        </view>

        <view class="ranch-animal-card__actions">
          <wd-button
            v-if="selectedAnimal.isSelf"
            plain
            custom-style="flex:1;height:80rpx;border-radius:40rpx;border:3rpx solid #8B5E34;color:#5C3A1E;background:#FFFDF7;font-weight:700;"
            @click="switchFromAnimalToMood"
          >
            换个工位状态
          </wd-button>
          <wd-button
            type="primary"
            :loading="patting"
            :disabled="!selectedAnimal.isSelf && Boolean(selectedAnimal.pattedByMe)"
            custom-style="flex:1.4;height:80rpx;border-radius:40rpx;background:linear-gradient(180deg,#F27D68 0%,#DC5947 100%);border:3rpx solid #FCE0B8;color:#FFFDF7;font-weight:700;box-shadow:0 6rpx 0 #9D3426;"
            @click="handlePatAnimal(selectedAnimal)"
          >
            <view class="ranch-pat-btn-inner">
              <image class="ranch-pat-btn-icon" :src="RANCH_ICONS.heartPat" mode="aspectFit" />
              <text>
                {{ selectedAnimal.isSelf
                  ? '抱抱自己'
                  : selectedAnimal.pattedByMe
                    ? `今日已摸头 (${selectedAnimal.patCount || 0})`
                    : `摸摸头 (${selectedAnimal.patCount || 0})` }}
              </text>
            </view>
          </wd-button>
        </view>
      </view>
    </wd-popup>

    <!-- 弹窗 3：修改今日工位状态与小纸条 -->
    <wd-popup
      v-model="showMoodPopup"
      position="bottom"
      :radius="32"
      :z-index="200"
      safe-area-inset-bottom
      custom-style="background:#FAF4E4;border-top:6rpx solid #C89F65;"
    >
      <view class="ranch-sheet">
        <view class="ranch-sheet__header">
          <view>
            <text class="ranch-sheet__title">更新今日工位状态</text>
            <text class="ranch-sheet__sub">让同一片草原的同行牛马知道你此刻的状态</text>
          </view>
          <view class="ranch-sheet__close" @click="showMoodPopup = false">
            <wd-icon name="close" size="32rpx" color="#6B4423" />
          </view>
        </view>

        <view class="ranch-mood-grid">
          <view
            v-for="mood in RANCH_MOODS"
            :key="mood.code"
            class="ranch-mood-tile"
            :class="{ 'ranch-mood-tile--active': editingMoodCode === mood.code }"
            @click="editingMoodCode = mood.code"
          >
            <image class="ranch-mood-tile__icon" :src="mood.icon" mode="aspectFit" />
            <text class="ranch-mood-tile__label">{{ mood.label }}</text>
          </view>
        </view>

        <view class="ranch-note-box">
          <text class="ranch-note-box__label">工位小纸条（选填，最多30字）</text>
          <wd-input
            v-model="editingMoodNote"
            :maxlength="30"
            clearable
            :placeholder="getMoodMeta(editingMoodCode).placeholder"
            custom-style="background:#FFFDF7;border:2rpx solid #DECAA3;border-radius:16rpx;padding:12rpx 20rpx;"
          />
        </view>

        <wd-button
          block
          type="primary"
          :loading="savingMood"
          custom-style="margin-top:24rpx;height:84rpx;border-radius:42rpx;background:linear-gradient(180deg,#5ba255 0%,#3e7d3c 100%);border:3rpx solid #f6dfa0;color:#fff8df;font-weight:700;box-shadow:0 6rpx 0 #244d2a;"
          @click="saveMoodUpdate"
        >
          保存今日状态
        </wd-button>
      </view>
    </wd-popup>

    <!-- 弹窗 4：首次打卡成功「今日上工证」庆祝卡片 -->
    <wd-popup
      v-model="showCheckInCard"
      position="center"
      :radius="32"
      :z-index="210"
      custom-style="width:620rpx;background:transparent;overflow:visible;"
    >
      <view v-if="checkInStatus?.animal" class="ranch-ticket">
        <view class="ranch-ticket__ribbon">
          <image class="ranch-ticket__ribbon-icon" :src="RANCH_ICONS.workBadge" mode="aspectFit" />
          <text class="ranch-ticket__ribbon-text">牛马草原 · 今日上工证</text>
        </view>
        <view class="ranch-ticket__stage">
          <AnimalSprite
            :src="checkInStatus.animal.spriteImg"
            :size="176"
            :frame-columns="checkInStatus.animal.frameColumns"
            :frame-rows="checkInStatus.animal.frameRows"
            :frame-interval="checkInStatus.animal.frameInterval"
            direction="left"
          />
        </view>
        <text class="ranch-ticket__species">{{ checkInStatus.animal.animalName }}</text>
        <text class="ranch-ticket__meta">
          {{ checkInStatus.checkInDate }} · {{ checkInStatus.checkInTime?.slice(11, 16) || '--:--' }} 落脚「{{ myCheckedInRegionLabel }}」
        </text>
        <text
          v-if="checkInStatus.workScheduleConfigured && checkInStatus.workStartTime && checkInStatus.workEndTime"
          class="ranch-ticket__schedule"
        >
          今日班次 {{ checkInStatus.workStartTime }} - {{ checkInStatus.workEndTime }}{{ checkInStatus.reminderEnabled === false ? '' : ' · 到点提醒下班' }}
        </text>
        <view class="ranch-ticket__stats">
          <view class="ranch-ticket__stat">
            <text class="ranch-ticket__stat-val">{{ checkInStatus.streakDays || 1 }}</text>
            <text class="ranch-ticket__stat-lbl">连续上工(天)</text>
          </view>
          <view class="ranch-ticket__divider" />
          <view class="ranch-ticket__stat">
            <text class="ranch-ticket__stat-val">{{ checkInStatus.totalDays || 1 }}</text>
            <text class="ranch-ticket__stat-lbl">累计打卡(天)</text>
          </view>
        </view>
        <wd-button
          block
          type="primary"
          custom-style="height:80rpx;border-radius:40rpx;background:linear-gradient(180deg,#5ba255 0%,#3e7d3c 100%);border:3rpx solid #f6dfa0;color:#fff8df;font-weight:700;"
          @click="showCheckInCard = false"
        >
          去草原打招呼
        </wd-button>
      </view>
    </wd-popup>

    <!-- 弹窗 5：草原天色与天气主题切换 -->
    <wd-popup
      v-model="showScenePopup"
      position="bottom"
      :radius="32"
      :z-index="200"
      safe-area-inset-bottom
      custom-style="background:#FAF4E4;border-top:6rpx solid #C89F65;"
    >
      <view class="ranch-sheet">
        <view class="ranch-sheet__header">
          <view>
            <text class="ranch-sheet__title">切换草原天色</text>
            <text class="ranch-sheet__sub">草原远山与天空分层联动，支持随上海时辰自动变化</text>
          </view>
          <view class="ranch-sheet__close" @click="showScenePopup = false">
            <wd-icon name="close" size="32rpx" color="#6B4423" />
          </view>
        </view>

        <view
          class="ranch-scene-auto"
          :class="{ 'ranch-scene-auto--active': ranchStore.scenePreference === 'auto' }"
          @click="selectScene('auto')"
        >
          <view class="ranch-scene-auto__info">
            <text class="ranch-scene-auto__title">随上海时辰自动切换</text>
            <text class="ranch-scene-auto__desc">当前时辰对应「{{ autoSceneMeta.label }}」</text>
          </view>
          <view class="ranch-scene-auto__tag">
            <text class="ranch-scene-auto__tag-text">{{ ranchStore.scenePreference === 'auto' ? '已启用' : '开启' }}</text>
          </view>
        </view>

        <view class="ranch-scene-grid">
          <view
            v-for="scene in RANCH_SCENES"
            :key="scene.id"
            class="ranch-scene-card"
            :class="{
              'ranch-scene-card--active': ranchStore.scenePreference === scene.id,
              'ranch-scene-card--current': ranchStore.scenePreference === 'auto' && currentScene.id === scene.id,
            }"
            @click="selectScene(scene.id)"
          >
            <view class="ranch-scene-card__thumb" :style="{ backgroundColor: scene.bgColor }">
              <image class="ranch-scene-card__layer" :src="scene.skyImg" mode="aspectFill" />
              <image class="ranch-scene-card__layer" :src="scene.landscapeImg" mode="aspectFill" />
              <view v-if="ranchStore.scenePreference === scene.id" class="ranch-scene-card__badge">
                <text class="ranch-scene-card__badge-text">当前</text>
              </view>
            </view>
            <text class="ranch-scene-card__name">{{ scene.label }}</text>
            <text class="ranch-scene-card__desc">{{ scene.description }}</text>
          </view>
        </view>
      </view>
    </wd-popup>
  </view>
</template>

<script lang="ts" setup>
import type { NearbyAnimalVo } from '@/api/app/home/homeTypes'
import type { CheckInRegionStatVo, CheckInRegionVo, CheckInStatusVo } from '@/api/app/checkIn/checkInTypes'
import { listNearbyAnimals } from '@/api/app/home/homeApi'
import {
  addCheckIn,
  checkOutToday,
  getDevelopmentResetAvailable,
  getTodayCheckIn,
  listCheckInRegions,
  listRegionStats,
  patAnimal,
  resetTodayCheckIn,
  updateTodayMood,
} from '@/api/app/checkIn/checkInApi'
import AnimalSprite from '@/components/ranch/AnimalSprite.vue'
import { useRanchStore } from '@/stores/modules/ranch'
import { isMpWeixin } from '@/utils/platform'
import {
  RANCH_ICONS,
  RANCH_MOODS,
  RANCH_SCENES,
  getAutoSceneId,
  getMoodMeta,
  getRanchAtmosphere,
  getRanchSceneById,
  resolveRanchScene,
  type RanchScenePreference,
} from '@/utils/ranchMood'
import { getRanchTopSafePx } from '@/utils/ranchSafeArea'
import { evaluateWorkShift } from '@/utils/ranchWorkSchedule'
import { resolveAnimalSpriteUrl } from '@/utils/animalSprite'
import { SystemConfig } from '@/systemConfig'
import { useMessage, useToast } from '@/wd'

const DEFAULT_FRAME_COLUMNS = 3
const DEFAULT_FRAME_ROWS = 2
const NEAREST_DEPTH = 74
const FARTHEST_DEPTH = 48
const NEAREST_ANIMAL_SIZE = 168
const FARTHEST_ANIMAL_SIZE = 82
const CLOSED_GATE_IMAGE = '/static/images/pixel-ranch/exec-41768fd8-7f41-41f8-a441-151f908fd6a5.png'
const OPEN_GATE_IMAGE = '/static/images/pixel-ranch/exec-c552e95e-063d-49a9-9fb0-8b3b05996b2f.png'
const GATE_EXIT_DURATION = 1500

const NIGHT_STARS = [
  { x: 12, y: 11, delay: 0 },
  { x: 26, y: 7, delay: 0.7 },
  { x: 42, y: 14, delay: 1.4 },
  { x: 58, y: 9, delay: 0.3 },
  { x: 74, y: 16, delay: 1.9 },
  { x: 86, y: 12, delay: 1.1 },
  { x: 18, y: 22, delay: 2.2 },
  { x: 64, y: 21, delay: 0.9 },
]

const METEOR_STREAKS = [
  { x: 18, y: 6, delay: 0.2, duration: 4.6 },
  { x: 52, y: 4, delay: 1.8, duration: 5.2 },
  { x: 78, y: 9, delay: 3.1, duration: 4.4 },
  { x: 34, y: 12, delay: 4.5, duration: 5.6 },
]

const RAIN_DROPS = Array.from({ length: 24 }, (_, idx) => ({
  x: (idx * 17 + 5) % 98,
  length: 28 + (idx % 4) * 10,
  delay: Number(((idx * 0.19) % 1.8).toFixed(2)),
  duration: Number((0.72 + (idx % 5) * 0.11).toFixed(2)),
}))

const SAKURA_PETALS = Array.from({ length: 14 }, (_, idx) => ({
  x: (idx * 23 + 7) % 96,
  delay: Number(((idx * 0.65) % 6.5).toFixed(2)),
  duration: Number((6.2 + (idx % 4) * 1.3).toFixed(2)),
}))

/** 接口数据加载完成前不渲染动物，避免本地演示数据闪现。 */
const nearbyAnimals = ref<NearbyAnimalVo[]>([])
const failedSpriteUrls = ref<string[]>([])
const spriteRetryKey = ref(0)
const isOpeningGate = ref(false)
const showRanchGate = ref(true)
const showSceneGlass = ref(true)

const userStore = useUserStore()
const ranchStore = useRanchStore()
const tabbarStore = useTabbarStore()
const toast = useToast()
const message = useMessage()

const canResetToday = ref(false)
const topSafePx = getRanchTopSafePx(8)
const busy = ref(false)
const errorMessage = ref('')
const regionId = ref('public')
const regions = ref<CheckInRegionVo[]>([{ value: 'public', label: '公共草原' }])
const regionStats = ref<CheckInRegionStatVo[]>([])
const checkInStatus = ref<CheckInStatusVo | null>(null)

/** 打卡前按上海时辰智能预选工位状态，减少操作成本。 */
const sceneTick = ref(Date.now())
const atmosphere = ref(getRanchAtmosphere())
const autoSceneMeta = computed(() => getRanchSceneById(getAutoSceneId(new Date(sceneTick.value))))
const currentScene = computed(() => resolveRanchScene(ranchStore.scenePreference, new Date(sceneTick.value)))
const cloudLayerStyle = computed(() => ({
  opacity: currentScene.value.cloudOpacity,
  filter: currentScene.value.cloudFilter,
}))
const selectedMoodCode = ref(
  atmosphere.value.period === 'night'
    ? 'overtime'
    : atmosphere.value.period === 'dawn'
      ? 'coffee'
      : 'work',
)

/** 抽屉与弹窗状态 */
const showRegionDrawer = ref(false)
const showScenePopup = ref(false)
const showAnimalPopup = ref(false)
const selectedAnimal = ref<NearbyAnimalVo | null>(null)
const showMoodPopup = ref(false)
const editingMoodCode = ref('work')
const editingMoodNote = ref('')
const savingMood = ref(false)
const patting = ref(false)
const patBurstSceneId = ref('')
const patBurstLabel = ref('+1')
const spotlightSelf = ref(false)

const SELF_HUG_MESSAGES = [
  '摸了摸自己的头，今天也要元气满满呀',
  '辛苦啦，记得抬头歇歇眼、喝口温水',
  '慢慢来也没关系，今天的你已经很棒了',
  '给认真搬砖的自己充一格满格电',
  '天大的事，先深呼吸三秒再说',
  '草原的风吹过来啦，烦恼先放草地上吧',
]
let selfHugCursor = 0
const showCheckInCard = ref(false)
const adoptPromptDismissed = ref(false)
let regionsLoaded = false
let devResetChecked = false

let gateExitTimer: ReturnType<typeof setTimeout> | undefined
let refreshTimer: ReturnType<typeof setInterval> | undefined
let clockTimer: ReturnType<typeof setInterval> | undefined
let spotlightTimer: ReturnType<typeof setTimeout> | undefined
let patBurstTimer: ReturnType<typeof setTimeout> | undefined
let disposed = false

const workShiftEval = computed(() => {
  const status = checkInStatus.value
  return evaluateWorkShift({
    checkedIn: status?.checkedIn,
    checkedOut: status?.checkedOut,
    checkInDate: status?.checkInDate,
    checkInTime: status?.checkInTime,
    checkOutTime: status?.checkOutTime,
    workStartTime: status?.workStartTime,
    workEndTime: status?.workEndTime,
    workScheduleConfigured: status?.workScheduleConfigured,
    now: new Date(sceneTick.value),
  })
})

const shiftBarText = computed(() => {
  const status = checkInStatus.value
  const evalState = workShiftEval.value
  if (evalState.phase === 'off_work_due') {
    return evalState.overtimeMinutes >= 1
      ? `已过 ${status?.workEndTime} 下班点 ${evalState.statusText.replace('已到点 · ', '')}，下班了吗？`
      : `已到 ${status?.workEndTime} 下班时间啦，今天下班了吗？`
  }
  if (evalState.phase === 'checked_out') {
    return evalState.workedDurationText
      ? `${evalState.statusText} · 上工 ${evalState.workedDurationText}`
      : `${evalState.statusText} · 辛苦啦`
  }
  if (evalState.phase === 'working') {
    return `班次 ${status?.workStartTime}-${status?.workEndTime} · ${evalState.statusText}`
  }
  return '还没设置上下班时间，设置后到点温柔提醒下班'
})

const statusTitle = computed(() => {
  if (busy.value) return '正在连接草原...'
  if (!userStore.isLoggedIn && userStore.manualLoggedOut) return '已退出登录，点击下方随时回来上工'
  if (checkInStatus.value?.checkedIn) return '今日已上工'
  if (errorMessage.value) return '草原暂未连接'
  return '今天也来草原上工吧'
})

const currentRegionLabel = computed(() => {
  const found = regions.value.find((item) => item.value === regionId.value)
  return found?.label || '公共草原'
})

const myCheckedInRegionLabel = computed(() => {
  const targetId = checkInStatus.value?.regionId || 'public'
  const found = regions.value.find((item) => item.value === targetId)
  return found?.label || '公共草原'
})

const isVisitingOtherRegion = computed(() => {
  return Boolean(
    checkInStatus.value?.checkedIn
    && checkInStatus.value.regionId
    && regionId.value !== checkInStatus.value.regionId,
  )
})

const currentRegionCount = computed(() => {
  const stat = regionStats.value.find((item) => item.regionId === regionId.value)
  return Math.max(stat?.todayCount ?? 0, nearbyAnimals.value.length)
})

const totalTodayCount = computed(() => {
  if (!regionStats.value.length) return nearbyAnimals.value.length
  return regionStats.value.reduce((sum, item) => sum + (item.todayCount || 0), 0)
})

const currentMoodMeta = computed(() => getMoodMeta(checkInStatus.value?.moodCode || selectedMoodCode.value))

const displayRegionList = computed<CheckInRegionStatVo[]>(() => {
  if (regionStats.value.length) {
    return regionStats.value
  }
  return regions.value.map((region) => ({
    regionId: region.value,
    regionName: region.label,
    todayCount: region.value === regionId.value ? nearbyAnimals.value.length : 0,
    checkedInHere: Boolean(checkInStatus.value?.checkedIn && checkInStatus.value.regionId === region.value),
  }))
})

/** 将接口数据约束在精灵图支持的渲染范围内，避免单条异常数据破坏草原布局。 */
function normalizeNearbyAnimals(animals: NearbyAnimalVo[]): NearbyAnimalVo[] {
  return animals
    .filter((animal) => Boolean(animal.spriteImg))
    .map((animal) => {
      const frameColumns = Math.min(20, Math.max(1, animal.frameColumns || DEFAULT_FRAME_COLUMNS))
      const frameRows = Math.min(20, Math.max(1, animal.frameRows || DEFAULT_FRAME_ROWS))
      // 将后端 48~88 的纵向分布平滑映射到 48~74，彻底避开底部悬浮导航栏与凸起草原徽章，保证每只动物均可点击。
      const rawY = Math.min(88, Math.max(48, animal.positionY))
      const mappedY = Math.round((FARTHEST_DEPTH + ((rawY - 48) / 40) * (NEAREST_DEPTH - FARTHEST_DEPTH)) * 10) / 10
      return {
        ...animal,
        spriteImg: resolveAnimalSpriteUrl(animal.spriteImg, SystemConfig.api.baseUrl),
        direction: animal.direction === 'left' ? 'left' : 'right',
        frameColumns,
        frameRows,
        frameInterval: Math.min(5000, Math.max(80, animal.frameInterval || 280)),
        positionX: Math.min(80, Math.max(12, animal.positionX)),
        positionY: mappedY,
        frameOffset: Math.abs(animal.frameOffset) % Math.max(1, frameColumns * frameRows),
        animationDelay: Math.max(0, animal.animationDelay),
        patCount: animal.patCount ?? 0,
        pattedByMe: Boolean(animal.pattedByMe),
      }
    })
}

/** 根据纵向位置换算景深尺寸，让远处动物更小、近处动物更大。 */
function getAnimalSize(animal: NearbyAnimalVo) {
  const depthRatio = (animal.positionY - FARTHEST_DEPTH) / (NEAREST_DEPTH - FARTHEST_DEPTH)
  return Math.round(FARTHEST_ANIMAL_SIZE + (NEAREST_ANIMAL_SIZE - FARTHEST_ANIMAL_SIZE) * depthRatio)
}

/** 根据动物位置生成锚点定位样式，层级随纵坐标递增呈现前后遮挡。 */
function getAnimalAnchorStyle(animal: NearbyAnimalVo) {
  return {
    left: `${animal.positionX}%`,
    top: `${animal.positionY}%`,
    zIndex: String(Math.round(animal.positionY)),
  }
}

/** 加载接口数据；接口失败时保留空状态，避免展示与真实打卡不一致的演示动物。 */
async function loadNearbyAnimals() {
  const [err, data] = await listNearbyAnimals(regionId.value)
  if (!err) {
    nearbyAnimals.value = normalizeNearbyAnimals(data || [])
    failedSpriteUrls.value = failedSpriteUrls.value.filter((url) => nearbyAnimals.value.some((animal) => animal.spriteImg === url))
  } else {
    throw err
  }
}

async function loadRegionStats() {
  const [err, data] = await listRegionStats()
  if (!err && data) {
    regionStats.value = data
    ranchStore.setRegionStats(data)
  }
}

/** 记录图片加载失败，让真机网络或素材配置问题可见且可以重试。 */
function handleSpriteError(url: string) {
  if (!failedSpriteUrls.value.includes(url)) failedSpriteUrls.value.push(url)
}

/** 重建图片节点，确保同一地址加载失败后也会重新发起加载。 */
async function retryHome() {
  if (busy.value) return
  failedSpriteUrls.value = []
  spriteRetryKey.value += 1
  await refreshHome()
}

/** 退出登录后还原关门态，避免界面残留上次登录的草原与动物数据。 */
function resetLoggedOutView() {
  if (gateExitTimer) clearTimeout(gateExitTimer)
  checkInStatus.value = null
  nearbyAnimals.value = []
  regionStats.value = []
  selectedAnimal.value = null
  errorMessage.value = ''
  canResetToday.value = false
  regionsLoaded = false
  devResetChecked = false
  showRegionDrawer.value = false
  showScenePopup.value = false
  showAnimalPopup.value = false
  showMoodPopup.value = false
  showCheckInCard.value = false
  adoptPromptDismissed.value = false
  isOpeningGate.value = false
  showRanchGate.value = true
  showSceneGlass.value = true
  ranchStore.reset()
}

/** 先等应用租户初始化，再按需登录；用户主动退出时仅在显式交互操作中重新登录。 */
async function ensureLogin(allowInteractiveLogin = false): Promise<boolean> {
  await initializeApp()
  if (!userStore.isLoggedIn) {
    if (!isMpWeixin) {
      if (allowInteractiveLogin) {
        uni.navigateTo({ url: '/pages/auth/login' })
        return false
      }
      resetLoggedOutView()
      return false
    }
    if (userStore.manualLoggedOut && !allowInteractiveLogin) {
      resetLoggedOutView()
      return false
    }
    const [err] = await userStore.loginWithMiniapp()
    if (err) throw err
    await userStore.fetchUserInfo(true)
  }
  return true
}

/** 今日状态决定是否开门，不能因点击按钮提前展示打卡成功。 */
async function loadStatus(preserveViewingRegion = false) {
  const [err, data] = await getTodayCheckIn()
  if (err) {
    if ((err as Error & { code?: number }).code === 401) {
      userStore.clearLocalSession()
      checkInStatus.value = null
      ranchStore.setCheckInStatus(null)
      nearbyAnimals.value = []
    }
    throw err
  }
  checkInStatus.value = data
  ranchStore.setCheckInStatus(data)
  if (data.checkedIn) {
    if (data.moodCode) {
      selectedMoodCode.value = data.moodCode
    }
    if (!preserveViewingRegion) {
      regionId.value = data.regionId || 'public'
      ranchStore.setViewingRegion(regionId.value)
    }
    if (showRanchGate.value && !isOpeningGate.value) openRanchGate()
  } else if (!showRanchGate.value || isOpeningGate.value) {
    if (gateExitTimer) clearTimeout(gateExitTimer)
    isOpeningGate.value = false
    showRanchGate.value = true
    showSceneGlass.value = true
  }
  if (!data.checkedIn && !data.animal && !data.animalBound && !adoptPromptDismissed.value) {
    ranchStore.openAdoptModal(false)
  }
}

async function refreshHome(preserveViewingRegion = false) {
  if (busy.value || disposed) return
  busy.value = true
  errorMessage.value = ''
  sceneTick.value = Date.now()
  atmosphere.value = getRanchAtmosphere()
  try {
    const loggedIn = await ensureLogin(false)
    if (!loggedIn) return
    if (import.meta.env.VITE_APP_ENV === 'development' && !devResetChecked) {
      const [developmentError, available] = await getDevelopmentResetAvailable()
      canResetToday.value = !developmentError && available === true
      devResetChecked = true
    }
    if (!regionsLoaded || regions.value.length <= 1) {
      const [regionsError, data] = await listCheckInRegions()
      if (regionsError) throw regionsError
      regions.value = data
      regionsLoaded = true
    }
    const pendingRegion = ranchStore.consumePendingVisitRegion()
    if (pendingRegion) {
      regionId.value = pendingRegion
    }
    await loadStatus(Boolean(pendingRegion) || preserveViewingRegion)
    await Promise.all([loadNearbyAnimals(), loadRegionStats()])
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载失败，请重试'
  } finally {
    busy.value = false
    // 若加载期间有跨标签「去串门」请求到达，立即补切区域，避免被吞掉。
    if (ranchStore.pendingVisitRegionId && !disposed) {
      refreshHome(true)
    }
  }
}

function openRegionDrawer() {
  if (busy.value) return
  showRegionDrawer.value = true
  if (userStore.isLoggedIn) {
    loadRegionStats()
  }
}

async function selectRegion(targetRegionId: string) {
  showRegionDrawer.value = false
  if (targetRegionId === regionId.value || busy.value) return
  regionId.value = targetRegionId
  ranchStore.setViewingRegion(targetRegionId)
  nearbyAnimals.value = []
  if (!userStore.isLoggedIn) return
  busy.value = true
  errorMessage.value = ''
  try {
    await Promise.all([loadNearbyAnimals(), loadRegionStats()])
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载失败，请重试'
  } finally {
    busy.value = false
  }
}

async function returnToMyGrassland() {
  const homeRegion = checkInStatus.value?.regionId || 'public'
  await selectRegion(homeRegion)
}

function openAnimalCard(animal: NearbyAnimalVo) {
  selectedAnimal.value = animal
  showAnimalPopup.value = true
}

function openMoodPopup() {
  if (!checkInStatus.value?.checkedIn) {
    toast.info('先开闸打卡，就可以随时切换状态啦')
    return
  }
  editingMoodCode.value = checkInStatus.value.moodCode || 'work'
  editingMoodNote.value = checkInStatus.value.moodNote || ''
  showMoodPopup.value = true
}

function openScenePopup() {
  sceneTick.value = Date.now()
  showScenePopup.value = true
}

function selectScene(preference: RanchScenePreference) {
  ranchStore.setScenePreference(preference)
  sceneTick.value = Date.now()
  showScenePopup.value = false
  if (preference === 'auto') {
    toast.success(`已开启自动时辰（当前：${autoSceneMeta.value.label}）`)
  } else {
    toast.success(`已切换为「${getRanchSceneById(preference).label}」`)
  }
}

function switchFromAnimalToMood() {
  showAnimalPopup.value = false
  openMoodPopup()
}

async function saveMoodUpdate() {
  if (savingMood.value) return
  savingMood.value = true
  const [err, data] = await updateTodayMood({
    moodCode: editingMoodCode.value,
    moodNote: editingMoodNote.value.trim(),
  })
  savingMood.value = false
  if (err) {
    toast.error(err.message || '状态更新失败，请重试')
    return
  }
  checkInStatus.value = data
  ranchStore.setCheckInStatus(data)
  ranchStore.bumpVersion()
  selectedMoodCode.value = data.moodCode || editingMoodCode.value
  showMoodPopup.value = false
  toast.success('今日工位状态已更新')
  await loadNearbyAnimals()
}

async function handlePatAnimal(animal: NearbyAnimalVo) {
  if (patting.value) return
  // 点击自己为轻量情绪打气彩蛋，不计入同行摸头数，也不飘 +1 避免误解。
  if (animal.isSelf) {
    const cheer = SELF_HUG_MESSAGES[selfHugCursor % SELF_HUG_MESSAGES.length]
    selfHugCursor += 1
    triggerPatBurst(String(animal.id), '加油')
    toast.success(cheer)
    return
  }
  patting.value = true
  const [err, result] = await patAnimal({
    sceneId: String(animal.id),
    regionId: regionId.value,
  })
  patting.value = false
  if (err) {
    toast.error(err.message || '摸摸头失败，请稍后重试')
    return
  }
  animal.patCount = result.patCount
  if (!result.selfPat) {
    animal.pattedByMe = true
  }
  const targetInList = nearbyAnimals.value.find((item) => String(item.id) === String(animal.id))
  if (targetInList) {
    targetInList.patCount = result.patCount
    if (!result.selfPat) {
      targetInList.pattedByMe = true
    }
  }
  triggerPatBurst(String(animal.id), result.newlyPatted ? '+1' : '已摸头')
  toast.success(result.message || '摸摸头成功')
  if (result.newlyPatted) {
    ranchStore.bumpVersion()
  }
}

function triggerPatBurst(sceneId: string, label = '+1') {
  patBurstSceneId.value = sceneId
  patBurstLabel.value = label
  if (patBurstTimer) clearTimeout(patBurstTimer)
  patBurstTimer = setTimeout(() => {
    patBurstSceneId.value = ''
  }, 1300)
}

async function locateSelf() {
  if (isVisitingOtherRegion.value) {
    await returnToMyGrassland()
  }
  const selfAnimal = nearbyAnimals.value.find((item) => item.isSelf)
  if (!selfAnimal) {
    toast.info('当前草原未找到你的动物，请刷新试试')
    return
  }
  spotlightSelf.value = true
  if (spotlightTimer) clearTimeout(spotlightTimer)
  spotlightTimer = setTimeout(() => {
    spotlightSelf.value = false
  }, 2400)
  toast.success(`你的${selfAnimal.animalName || '小伙伴'}正发光呢`)
}

function handleShiftBarClick() {
  if (workShiftEval.value.phase === 'off_work_due') {
    ranchStore.openOffWorkModal()
    return
  }
  ranchStore.openWorkScheduleModal(false)
}

async function handleEarlyCheckOut() {
  if (busy.value || !checkInStatus.value?.checkedIn || checkInStatus.value.checkedOut) return
  const endTime = checkInStatus.value.workEndTime || '18:00'
  const { action } = await message.confirm({
    title: '提前下班打卡',
    msg: `还没到计划的 ${endTime} 下班时间，今天已经收工准备打下班卡了吗？`,
    confirmButtonText: '下班啦，打卡',
    cancelButtonText: '继续搬砖',
  })
  if (action !== 'confirm') return
  const [err, data] = await checkOutToday()
  if (err || !data) {
    toast.error(err?.message || '下班打卡失败，请重试')
    return
  }
  checkInStatus.value = data
  ranchStore.setCheckInStatus(data)
  ranchStore.bumpVersion()
  toast.success('下班打卡成功，早点回去好好休息呀！')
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
  ranchStore.clearOffWorkReminderState()
  ranchStore.bumpVersion()
  await refreshHome()
  toast.success('已重置，可以重新打卡')
}

async function handleCheckIn() {
  if (busy.value) return
  if (userStore.isLoggedIn && errorMessage.value) {
    await refreshHome()
    return
  }
  busy.value = true
  errorMessage.value = ''
  try {
    const loggedIn = await ensureLogin(true)
    if (!loggedIn) return
    // 先刷新服务端日期，覆盖跨午夜和另一台设备已打卡的情况。
    await loadStatus(true)
    if (!checkInStatus.value?.checkedIn && !checkInStatus.value?.animal && !checkInStatus.value?.animalBound) {
      ranchStore.openAdoptModal(true)
      return
    }
    // 进草原前需先设置上下班时间，方便后续到点温柔提醒下班打卡。
    if (!checkInStatus.value?.checkedIn && !checkInStatus.value?.workScheduleConfigured) {
      ranchStore.openWorkScheduleModal(true)
      return
    }
    let newlyCreated = false
    if (!checkInStatus.value?.checkedIn) {
      const [err, data] = await addCheckIn({
        regionId: regionId.value,
        moodCode: selectedMoodCode.value,
        workStartTime: checkInStatus.value?.workStartTime || undefined,
        workEndTime: checkInStatus.value?.workEndTime || undefined,
      })
      if (err) throw err
      checkInStatus.value = data
      ranchStore.setCheckInStatus(data)
      regionId.value = data.regionId || 'public'
      ranchStore.setViewingRegion(regionId.value)
      newlyCreated = Boolean(data.newlyCheckedIn)
      ranchStore.bumpVersion()
      toast.success(newlyCreated ? '开闸成功，你的动物已进入草原' : '今日已上工')
    } else {
      toast.success('今日已上工')
    }
    openRanchGate(newlyCreated)
    await Promise.all([loadNearbyAnimals(), loadRegionStats()])
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '打卡失败，请重试'
  } finally {
    busy.value = false
  }
}

/** 外部（顶层领养弹窗）完成领养或跳过时的回调接口。 */
async function continueCheckInAfterAdopt() {
  if (ranchStore.checkInStatus) {
    checkInStatus.value = ranchStore.checkInStatus
  }
  await handleCheckIn()
}

/** 外部（顶层上下班时间设置弹窗）保存班次后的续接打卡接口。 */
async function continueCheckInAfterSchedule() {
  if (ranchStore.checkInStatus) {
    checkInStatus.value = ranchStore.checkInStatus
  }
  await handleCheckIn()
}

function markAdoptSkipped() {
  adoptPromptDismissed.value = true
}

defineExpose({
  continueCheckInAfterAdopt,
  continueCheckInAfterSchedule,
  markAdoptSkipped,
})

function startRefreshTimer() {
  stopRefreshTimer()
  refreshTimer = setInterval(() => {
    if (tabbarStore.currentTab === 0 && userStore.isLoggedIn) {
      refreshHome(true)
    }
  }, 60000)
  clockTimer = setInterval(() => {
    sceneTick.value = Date.now()
  }, 30000)
}

function stopRefreshTimer() {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = undefined
  }
  if (clockTimer) {
    clearInterval(clockTimer)
    clockTimer = undefined
  }
}

/** 切换至开门素材，并在出场动画结束后移除栅栏，首次打卡展示上工证庆祝。 */
function openRanchGate(showCelebration = false) {
  if (isOpeningGate.value) {
    return
  }

  isOpeningGate.value = true
  gateExitTimer = setTimeout(() => {
    showRanchGate.value = false
    showSceneGlass.value = false
    if (showCelebration) {
      showCheckInCard.value = true
    }
  }, GATE_EXIT_DURATION)
}

watch(
  () => ranchStore.pendingVisitRegionId,
  (target) => {
    if (target) {
      refreshHome(true)
    }
  },
)

watch(
  () => ranchStore.checkInStatus,
  (nextStatus) => {
    if (nextStatus && nextStatus !== checkInStatus.value) {
      checkInStatus.value = nextStatus
    }
  },
)

watch(
  () => userStore.isLoggedIn,
  (loggedIn) => {
    if (!loggedIn) {
      resetLoggedOutView()
      return
    }
    refreshHome(true)
  },
)

onMounted(() => {
  refreshHome()
  startRefreshTimer()
})

onShow(() => {
  startRefreshTimer()
  if (tabbarStore.currentTab === 0 && userStore.isLoggedIn) {
    refreshHome(true)
  }
})

onHide(() => {
  stopRefreshTimer()
})

onBeforeUnmount(() => {
  disposed = true
  if (gateExitTimer) clearTimeout(gateExitTimer)
  stopRefreshTimer()
  if (spotlightTimer) clearTimeout(spotlightTimer)
  if (patBurstTimer) clearTimeout(patBurstTimer)
})
</script>

<style lang="scss" scoped>
.shome {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #67b6f4;
}

.shome__background {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 100%;
  image-rendering: pixelated;
}

.shome__sky {
  z-index: 0;
}

.shome__aurora-glow {
  position: absolute;
  top: 0;
  left: -12%;
  right: -12%;
  height: 36vh;
  z-index: 1;
  pointer-events: none;
  background: radial-gradient(ellipse at 50% 42%, rgba(86, 255, 206, 0.24) 0%, rgba(124, 134, 255, 0.1) 52%, rgba(0, 0, 0, 0) 80%);
  animation: aurora-breathe 6.4s ease-in-out infinite alternate;
}

.shome__stars {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 36vh;
  z-index: 1;
  pointer-events: none;
}

.shome__star {
  position: absolute;
  width: 8rpx;
  height: 8rpx;
  background: #fff6c2;
  box-shadow: 0 0 12rpx rgba(255, 244, 184, 0.9);
  animation: star-twinkle 2.8s ease-in-out infinite;
}

.shome__meteors {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 38vh;
  z-index: 1;
  overflow: hidden;
  pointer-events: none;
}

.shome__meteor {
  position: absolute;
  width: 92rpx;
  height: 4rpx;
  border-radius: 2rpx;
  background: linear-gradient(90deg, rgba(164, 212, 255, 0) 0%, rgba(212, 240, 255, 0.72) 64%, #fffbe0 100%);
  box-shadow: 0 0 10rpx rgba(255, 248, 204, 0.85);
  opacity: 0;
  transform: rotate(28deg);
  animation: meteor-shoot 4.8s linear infinite;
}

.shome__weather-layer {
  position: absolute;
  inset: 0;
  z-index: 4;
  overflow: hidden;
  pointer-events: none;
}

.shome__raindrop {
  position: absolute;
  top: -80rpx;
  width: 3rpx;
  background: linear-gradient(180deg, rgba(210, 232, 248, 0) 0%, rgba(218, 238, 255, 0.68) 100%);
  transform: rotate(12deg);
  animation: rain-fall 0.85s linear infinite;
}

.shome__petal {
  position: absolute;
  top: -32rpx;
  width: 12rpx;
  height: 8rpx;
  border-radius: 6rpx 2rpx 6rpx 2rpx;
  background: #ffb7d0;
  box-shadow: 0 0 6rpx rgba(255, 198, 222, 0.75);
  animation: petal-drift 7.2s linear infinite;
}

.shome__scene-glass {
  position: absolute;
  inset: 0;
  z-index: 5;
  background: linear-gradient(180deg, rgba(242, 251, 255, 0.2), rgba(230, 247, 255, 0.12));
  box-sizing: border-box;
  pointer-events: none;
}

.shome__scene-glass--leaving {
  animation: ranch-glass-fade-away 1.5s ease-in forwards;
}

.shome__sun {
  position: absolute;
  top: calc(168rpx + env(safe-area-inset-top));
  right: 24rpx;
  z-index: 1;
  width: 176rpx;
  height: 176rpx;
  pointer-events: none;
  transition: opacity 0.5s ease;
}

.shome__logo {
  position: absolute;
  top: calc(92rpx + env(safe-area-inset-top));
  left: 50%;
  z-index: 5;
  width: 420rpx;
  height: 310rpx;
  margin-left: -210rpx;
  pointer-events: none;
  transform-origin: center bottom;
}

.shome__logo--leaving {
  animation: ranch-logo-float-away 1.5s cubic-bezier(0.22, 0.61, 0.36, 1) forwards;
}

.shome__cloud-layer {
  position: absolute;
  inset: 0;
  pointer-events: none;
  transition: opacity 0.45s ease, filter 0.45s ease;
}

.shome__cloud-layer--back {
  z-index: 1;
}

.shome__landscape {
  z-index: 2;
}

/* 公共草原远景牧场风车小屋：贴合远景绿坡的透视比例 */
.shome__landmark-layer {
  position: absolute;
  inset: 0;
  z-index: 2;
  pointer-events: none;
}

.shome__landmark-anchor {
  position: absolute;
  left: 22%;
  bottom: 58.5%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  opacity: 0.93;
}

.shome__landmark-anchor--night {
  filter: brightness(0.76) saturate(0.9);
}

.shome__landmark-sprite {
  display: block;
  width: 118rpx;
  height: 110rpx;
  image-rendering: pixelated;
  filter: drop-shadow(0 3rpx 4rpx rgba(28, 66, 26, 0.22));
}

.shome__landmark-shadow {
  position: absolute;
  bottom: 2rpx;
  width: 82%;
  height: 12rpx;
  border-radius: 50%;
  background: radial-gradient(ellipse at center, rgba(35, 86, 28, 0.32) 0%, rgba(35, 86, 28, 0) 74%);
}

.shome__animal-layer {
  position: absolute;
  inset: 0;
  z-index: 3;
  pointer-events: none;
}

.shome__animal-anchor {
  position: absolute;
  transform: translate3d(-50%, -50%, 0);
  pointer-events: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.shome__animal-anchor--self {
  filter: drop-shadow(0 0 10rpx rgba(255, 240, 152, 0.95));
}

.shome__animal-anchor--spotlight {
  animation: self-spotlight-pulse 0.6s ease-in-out 4;
}

.shome__animal-overhead {
  position: absolute;
  top: -34rpx;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 6rpx;
  z-index: 2;
  pointer-events: none;
}

.shome__self-tag {
  height: 30rpx;
  padding: 0 12rpx;
  border-radius: 999rpx;
  background: linear-gradient(180deg, #ffdf6b 0%, #eba829 100%);
  border: 2rpx solid #6b4423;
  box-shadow: 0 3rpx 0 rgba(107, 68, 35, 0.45);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  white-space: nowrap;
}

.shome__self-tag-text {
  font-size: 18rpx;
  font-weight: 700;
  color: #4b2b10;
  line-height: 1;
}

.shome__mood-dot {
  width: 34rpx;
  height: 34rpx;
  border-radius: 50%;
  border: 2rpx solid #7cb373;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 3rpx 8rpx rgba(36, 61, 32, 0.2);
}

.shome__mood-dot-icon {
  width: 24rpx;
  height: 24rpx;
  image-rendering: pixelated;
}

.shome__pat-burst {
  position: absolute;
  top: -54rpx;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 4rpx;
  z-index: 5;
  pointer-events: none;
  animation: pat-heart-rise 1.2s ease-out forwards;
}

.shome__pat-burst-icon {
  width: 36rpx;
  height: 36rpx;
  image-rendering: pixelated;
}

.shome__pat-burst-text {
  font-size: 24rpx;
  font-weight: 800;
  color: #ff5647;
  text-shadow: 0 2rpx 0 #fff;
}

.shome__animal-sway {
  transform-origin: center bottom;
  animation: animal-sway 2.8s ease-in-out var(--sway-delay) infinite alternate;
}

.shome__cloud-layer--front {
  z-index: 4;
}

/* 顶部暖木牌 HUD */
.shome__hud {
  position: absolute;
  left: 24rpx;
  right: 24rpx;
  z-index: 7;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.shome__hud--gate {
  top: calc(396rpx + env(safe-area-inset-top));
}

.shome__hud--entered {
  top: calc(108rpx + env(safe-area-inset-top));
}

.shome__top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
}

.shome__wood-pill {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 12rpx 20rpx;
  background: rgba(255, 250, 236, 0.94);
  border: 3rpx solid #b38045;
  border-radius: 999rpx;
  box-shadow: 0 6rpx 0 rgba(107, 68, 35, 0.22), 0 8rpx 20rpx rgba(41, 61, 35, 0.14);
}

.shome__region-dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: #4ea04b;
  box-shadow: 0 0 0 4rpx rgba(78, 160, 75, 0.22);
}

.shome__region-dot--visiting {
  background: #e5932e;
  box-shadow: 0 0 0 4rpx rgba(229, 147, 46, 0.25);
}

.shome__pill-title {
  max-width: 240rpx;
  font-size: 26rpx;
  font-weight: 700;
  color: #462b12;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.shome__pill-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 600;
  color: #3d7b3a;
  padding: 5rpx 10rpx;
  background: #e9f5e6;
  border-radius: 999rpx;
  line-height: 1;
}

.shome__pill-pixel-icon {
  width: 30rpx;
  height: 30rpx;
  image-rendering: pixelated;
}

.shome__pill-meta {
  font-size: 23rpx;
  font-weight: 700;
  color: #5c3a1e;
}

.shome__visiting-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 20rpx;
  background: rgba(255, 244, 214, 0.94);
  border: 2rpx solid #d89b42;
  border-radius: 20rpx;
}

.shome__visiting-text {
  font-size: 22rpx;
  color: #7d4c16;
  font-weight: 600;
}

.shome__visiting-back {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 9rpx 16rpx;
  border-radius: 999rpx;
  background: #4b8a46;
  line-height: 1;
}

.shome__visiting-back-text {
  display: block;
  font-size: 20rpx;
  color: #fff8df;
  font-weight: 700;
  line-height: 1;
}

.shome__shift-bar {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 10rpx 16rpx;
  background: rgba(255, 250, 236, 0.93);
  border: 2rpx solid #c89f65;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 14rpx rgba(63, 39, 17, 0.12);
}

.shome__shift-bar--due {
  background: linear-gradient(90deg, rgba(255, 241, 206, 0.96) 0%, rgba(255, 228, 173, 0.96) 100%);
  border-color: #d9822b;
  box-shadow: 0 4rpx 16rpx rgba(217, 130, 43, 0.28);
}

.shome__shift-bar--done {
  background: rgba(235, 248, 232, 0.94);
  border-color: #6ea864;
}

.shome__shift-icon {
  width: 28rpx;
  height: 28rpx;
  flex-shrink: 0;
  image-rendering: pixelated;
}

.shome__shift-text {
  flex: 1;
  min-width: 0;
  font-size: 21rpx;
  font-weight: 700;
  color: #553517;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.shome__shift-bar--due .shome__shift-text {
  color: #8c3d0c;
}

.shome__shift-bar--done .shome__shift-text {
  color: #2c622e;
}

.shome__shift-actions {
  display: flex;
  align-items: center;
  gap: 8rpx;
  flex-shrink: 0;
}

.shome__shift-mini-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: #f2e2bf;
  border: 2rpx solid #c89f65;
  flex-shrink: 0;
  line-height: 1;
}

.shome__shift-mini-btn--out {
  background: #e7f4e2;
  border-color: #6ea864;
}

.shome__shift-mini-btn-text {
  display: block;
  font-size: 19rpx;
  font-weight: 700;
  color: #5c3a1e;
  line-height: 1;
}

.shome__shift-mini-btn--out .shome__shift-mini-btn-text {
  color: #2c622e;
}

.shome__shift-cta {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  background: #4b8a46;
  flex-shrink: 0;
  line-height: 1;
}

.shome__shift-cta--due {
  background: linear-gradient(180deg, #ef8b38 0%, #d4651c 100%);
  box-shadow: 0 3rpx 0 #9c420b;
}

.shome__shift-cta-text {
  display: block;
  font-size: 20rpx;
  font-weight: 700;
  color: #fff9e6;
  line-height: 1;
}

.shome__signboard-schedule {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 10rpx 14rpx;
  border-radius: 16rpx;
  background: #f6ead0;
  border: 2rpx solid #d4b074;
}

.shome__signboard-schedule--pending {
  background: #fff1cc;
  border-color: #e09a3b;
}

.shome__signboard-schedule-icon {
  width: 28rpx;
  height: 28rpx;
  flex-shrink: 0;
  image-rendering: pixelated;
}

.shome__signboard-schedule-text {
  flex: 1;
  min-width: 0;
  font-size: 21rpx;
  font-weight: 700;
  color: #5c3a1e;
}

.shome__signboard-schedule--pending .shome__signboard-schedule-text {
  color: #8d430d;
}

.shome__signboard-schedule-action {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 800;
  color: #3d7b3a;
  padding: 7rpx 14rpx;
  border-radius: 999rpx;
  background: #e7f4e2;
  flex-shrink: 0;
  line-height: 1;
}

.shome__signboard-schedule--pending .shome__signboard-schedule-action {
  color: #fff8df;
  background: #d97a26;
}

.shome__signboard {
  padding: 20rpx 24rpx;
  background: rgba(255, 249, 234, 0.94);
  border: 4rpx solid #a57138;
  border-radius: 24rpx;
  box-shadow: 0 8rpx 0 rgba(97, 60, 27, 0.28), 0 14rpx 28rpx rgba(28, 49, 29, 0.18);
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.shome__signboard-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.shome__signboard-greeting {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  min-width: 0;
}

.shome__signboard-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #3f2711;
}

.shome__signboard-sub {
  font-size: 22rpx;
  color: #7d5b3b;
}

.shome__signboard-region {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 10rpx 18rpx;
  background: #f3e4c3;
  border: 2rpx solid #b98647;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.shome__signboard-region-text {
  font-size: 24rpx;
  font-weight: 700;
  color: #4f2f12;
}

.shome__signboard-privacy {
  font-size: 20rpx;
  color: #8a7257;
}

.shome__alert-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
  padding: 14rpx 20rpx;
  border-radius: 18rpx;
  border: 2rpx solid #df9b7a;
  background: rgba(255, 244, 239, 0.95);
}

.shome__alert-card--warn {
  border-color: #dfb76a;
  background: rgba(255, 250, 234, 0.95);
}

.shome__alert-text {
  font-size: 22rpx;
  color: #8c3420;
  flex: 1;
}

.shome__alert-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 9rpx 18rpx;
  border-radius: 999rpx;
  background: #cf5640;
  line-height: 1;
}

.shome__alert-btn-text {
  display: block;
  font-size: 22rpx;
  font-weight: 600;
  color: #fff;
  line-height: 1;
}

.shome__empty-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  align-self: center;
  padding: 12rpx 24rpx;
  background: rgba(255, 250, 236, 0.9);
  border: 2rpx solid #c4a36d;
  border-radius: 999rpx;
  line-height: 1;
}

.shome__empty-pill-text {
  display: block;
  font-size: 22rpx;
  color: #6b4b2a;
  line-height: 1.2;
}

/* 入口栅栏与门前工位状态快捷栏 */
.shome__ranch-gate {
  position: absolute;
  bottom: calc(128rpx + constant(safe-area-inset-bottom));
  bottom: calc(128rpx + env(safe-area-inset-bottom));
  left: -20%;
  z-index: 6;
  width: 140%;
  height: 704rpx;
  overflow: visible;
  transform-origin: center bottom;
}

.shome__ranch-gate--opening {
  animation: ranch-gate-fade-away 1.5s ease-in forwards;
}

.shome__ranch-gate-image {
  position: absolute;
  bottom: -147rpx;
  left: -44rpx;
  width: 108%;
  z-index: 0;
}

.shome__ranch-gate-panel {
  position: absolute;
  bottom: 144rpx;
  left: 50%;
  z-index: 2;
  width: 71.4%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20rpx;
}

.shome__adopt-tip {
  display: inline-flex;
  align-items: center;
  gap: 10rpx;
  padding: 10rpx 22rpx;
  border-radius: 999rpx;
  background: rgba(255, 250, 236, 0.94);
  border: 3rpx solid #d4b072;
  box-shadow: 0 4rpx 14rpx rgba(63, 39, 17, 0.22);
}

.shome__adopt-tip-icon {
  width: 28rpx;
  height: 28rpx;
  image-rendering: pixelated;
}

.shome__adopt-tip-text {
  font-size: 22rpx;
  font-weight: 700;
  color: #5c3a1e;
}

.shome__gate-moods {
  width: 100%;
  height: auto;
  flex: none;
  white-space: nowrap;
}

.shome__gate-moods-inner {
  display: inline-flex;
  gap: 12rpx;
  padding: 4rpx 24rpx;
}

.shome__gate-mood-chip {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  padding: 10rpx 18rpx;
  background: rgba(255, 249, 234, 0.92);
  border: 3rpx solid #9d6f3c;
  border-radius: 999rpx;
  transition: transform 0.15s ease;
}

.shome__gate-mood-chip--active {
  background: #fff3c4;
  border-color: #f4c64b;
  box-shadow: 0 4rpx 0 #70491e, 0 0 0 3rpx rgba(244, 198, 75, 0.45);
  transform: translateY(-4rpx);
}

.shome__gate-mood-icon {
  width: 30rpx;
  height: 30rpx;
  image-rendering: pixelated;
}

.shome__gate-mood-label {
  font-size: 22rpx;
  font-weight: 700;
  color: #4c2e13;
}

.shome__ranch-gate-action {
  display: flex;
  justify-content: center;
}

/* 右下角牧场工具坞 */
.shome__dock {
  position: absolute;
  right: 24rpx;
  bottom: calc(184rpx + constant(safe-area-inset-bottom));
  bottom: calc(184rpx + env(safe-area-inset-bottom));
  z-index: 8;
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.shome__dock-btn {
  width: 88rpx;
  height: 88rpx;
  border-radius: 24rpx;
  background: rgba(255, 250, 236, 0.94);
  border: 3rpx solid #b38045;
  box-shadow: 0 6rpx 0 rgba(107, 68, 35, 0.26);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
}

.shome__dock-btn--dev {
  border-color: #d6855c;
  background: rgba(255, 242, 232, 0.94);
}

.shome__dock-icon {
  width: 36rpx;
  height: 36rpx;
  image-rendering: pixelated;
}

.shome__dock-swatch {
  position: relative;
  width: 38rpx;
  height: 38rpx;
  border-radius: 10rpx;
  overflow: hidden;
  border: 2rpx solid #8b5e34;
}

.shome__dock-swatch-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  image-rendering: pixelated;
}

.shome__dock-label {
  font-size: 18rpx;
  font-weight: 700;
  color: #5c3a1e;
  line-height: 1;
}

.shome__dock-label--dev {
  color: #9e4b23;
}

/* 统一羊皮纸弹窗样式 */
.ranch-sheet {
  padding: 28rpx 32rpx 36rpx;
}

.ranch-sheet__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.ranch-sheet__title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #3f2711;
}

.ranch-sheet__sub {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #84694d;
}

.ranch-sheet__close {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #efe2c4;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ranch-sheet__region-scroll {
  height: 52vh;
  flex: none;
}

.ranch-sheet__region-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  padding-bottom: 12rpx;
}

.ranch-region-card {
  padding: 18rpx 16rpx;
  background: #fffdf7;
  border: 2rpx solid #e0cfa9;
  border-radius: 18rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.ranch-region-card--active {
  background: #edf7ea;
  border-color: #4f944a;
  box-shadow: 0 4rpx 0 rgba(79, 148, 74, 0.25);
}

.ranch-region-card--home {
  border-color: #d99b38;
}

.ranch-region-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6rpx;
}

.ranch-region-card__name {
  font-size: 26rpx;
  font-weight: 700;
  color: #3f2711;
}

.ranch-region-card__badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 18rpx;
  font-weight: 700;
  color: #fff;
  background: #d99326;
  padding: 5rpx 8rpx;
  border-radius: 8rpx;
  line-height: 1;
}

.ranch-region-card__count {
  font-size: 20rpx;
  color: #6b7d68;
}

/* 动物名片弹窗 */
.ranch-animal-card {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 20rpx;
  background: #fffdf7;
  border: 3rpx solid #dfc89c;
  border-radius: 24rpx;
}

.ranch-animal-card__stage {
  width: 176rpx;
  height: 176rpx;
  border-radius: 22rpx;
  background: radial-gradient(circle at 50% 65%, #d6f0bf 0%, #b2df9c 68%, #98cf84 100%);
  border: 3rpx solid #81b86d;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ranch-animal-card__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.ranch-animal-card__name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.ranch-animal-card__nickname {
  font-size: 32rpx;
  font-weight: 700;
  color: #3f2711;
}

.ranch-animal-card__species {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 600;
  color: #3d7b3a;
  background: #e9f5e6;
  padding: 7rpx 14rpx;
  border-radius: 999rpx;
  line-height: 1;
}

.ranch-animal-card__time {
  font-size: 22rpx;
  color: #84694d;
}

.ranch-animal-card__pat-stat {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  align-self: flex-start;
  padding: 4rpx 14rpx;
  border-radius: 999rpx;
  background: #fff3ee;
  border: 2rpx solid #f1c3b6;
}

.ranch-animal-card__pat-stat-icon {
  width: 24rpx;
  height: 24rpx;
  image-rendering: pixelated;
}

.ranch-animal-card__pat-stat-text {
  font-size: 20rpx;
  font-weight: 700;
  color: #b84a37;
}

.ranch-animal-card__mood {
  align-self: flex-start;
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 6rpx 14rpx;
  border-radius: 999rpx;
  border: 2rpx solid #7cb373;
}

.ranch-animal-card__mood-icon {
  width: 26rpx;
  height: 26rpx;
  image-rendering: pixelated;
}

.ranch-animal-card__mood-label {
  font-size: 22rpx;
  font-weight: 700;
}

.ranch-animal-card__note {
  padding: 10rpx 14rpx;
  background: #faf3e0;
  border-radius: 12rpx;
}

.ranch-animal-card__note-text {
  font-size: 22rpx;
  color: #5c3a1e;
}

.ranch-animal-card__actions {
  display: flex;
  gap: 16rpx;
  margin-top: 24rpx;
}

.ranch-pat-btn-inner {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
}

.ranch-pat-btn-icon {
  width: 30rpx;
  height: 30rpx;
  image-rendering: pixelated;
}

/* 状态选择网格 */
.ranch-mood-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14rpx;
}

.ranch-mood-tile {
  padding: 18rpx 8rpx;
  background: #fffdf7;
  border: 2rpx solid #e0cfa9;
  border-radius: 18rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
}

.ranch-mood-tile--active {
  background: #edf7ea;
  border-color: #4f944a;
  box-shadow: 0 4rpx 0 rgba(79, 148, 74, 0.26);
}

.ranch-mood-tile__icon {
  width: 48rpx;
  height: 48rpx;
  image-rendering: pixelated;
}

.ranch-mood-tile__label {
  font-size: 22rpx;
  font-weight: 700;
  color: #462b12;
}

.ranch-note-box {
  margin-top: 20rpx;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.ranch-note-box__label {
  font-size: 22rpx;
  font-weight: 600;
  color: #7d5b3b;
}

/* 天色与天气主题选择弹窗 */
.ranch-scene-auto {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 18rpx 22rpx;
  margin-bottom: 20rpx;
  border-radius: 20rpx;
  background: #fffdf7;
  border: 3rpx solid #dfc89c;
}

.ranch-scene-auto--active {
  background: #edf7ea;
  border-color: #4f944a;
  box-shadow: 0 4rpx 0 rgba(79, 148, 74, 0.24);
}

.ranch-scene-auto__info {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.ranch-scene-auto__title {
  font-size: 26rpx;
  font-weight: 700;
  color: #3f2711;
}

.ranch-scene-auto__desc {
  font-size: 21rpx;
  color: #7c6247;
}

.ranch-scene-auto__tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 9rpx 18rpx;
  border-radius: 999rpx;
  background: #4b8a46;
  line-height: 1;
}

.ranch-scene-auto__tag-text {
  display: block;
  font-size: 21rpx;
  font-weight: 700;
  color: #fff8df;
  line-height: 1;
}

.ranch-scene-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14rpx;
}

.ranch-scene-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10rpx 8rpx 12rpx;
  border-radius: 18rpx;
  background: #fffdf7;
  border: 3rpx solid #e0cfa9;
}

.ranch-scene-card--active {
  background: #edf7ea;
  border-color: #4f944a;
  box-shadow: 0 4rpx 0 rgba(79, 148, 74, 0.26);
}

.ranch-scene-card--current {
  border-color: #d99b38;
}

.ranch-scene-card__thumb {
  position: relative;
  width: 100%;
  height: 152rpx;
  border-radius: 12rpx;
  overflow: hidden;
  border: 2rpx solid rgba(92, 58, 30, 0.2);
}

.ranch-scene-card__layer {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  image-rendering: pixelated;
}

.ranch-scene-card__badge {
  position: absolute;
  top: 6rpx;
  right: 6rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 5rpx 8rpx;
  border-radius: 8rpx;
  background: rgba(58, 125, 56, 0.92);
  line-height: 1;
}

.ranch-scene-card__badge-text {
  display: block;
  font-size: 16rpx;
  font-weight: 700;
  color: #fff8df;
  line-height: 1;
}

.ranch-scene-card__name {
  margin-top: 8rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: #3f2711;
  line-height: 1.2;
}

.ranch-scene-card__desc {
  margin-top: 4rpx;
  font-size: 17rpx;
  color: #84694d;
  text-align: center;
  line-height: 1.25;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 首次打卡庆祝卡片 */
.ranch-ticket {
  padding: 32rpx 32rpx 36rpx;
  background: #faf4e4;
  border: 6rpx solid #b38045;
  border-radius: 32rpx;
  box-shadow: 0 14rpx 36rpx rgba(42, 26, 10, 0.34);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.ranch-ticket__ribbon {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 8rpx 22rpx;
  background: #4b8a46;
  border-radius: 999rpx;
}

.ranch-ticket__ribbon-icon {
  width: 28rpx;
  height: 28rpx;
  image-rendering: pixelated;
}

.ranch-ticket__ribbon-text {
  font-size: 24rpx;
  font-weight: 700;
  color: #fff8df;
}

.ranch-ticket__stage {
  margin-top: 24rpx;
  width: 220rpx;
  height: 220rpx;
  border-radius: 28rpx;
  background: radial-gradient(circle at 50% 65%, #d9f3c3 0%, #addc97 70%, #8fc879 100%);
  border: 4rpx solid #7ab266;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ranch-ticket__species {
  margin-top: 18rpx;
  font-size: 36rpx;
  font-weight: 800;
  color: #3f2711;
}

.ranch-ticket__meta {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #7d5b3b;
}

.ranch-ticket__schedule {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-top: 8rpx;
  padding: 9rpx 18rpx;
  border-radius: 999rpx;
  background: #f5ebd1;
  border: 2rpx solid #d8b982;
  font-size: 20rpx;
  font-weight: 700;
  color: #6b4824;
  line-height: 1;
}

.ranch-ticket__stats {
  width: 100%;
  margin: 24rpx 0 28rpx;
  padding: 18rpx 0;
  background: #fffdf7;
  border: 2rpx solid #e0cfa9;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: space-around;
}

.ranch-ticket__stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.ranch-ticket__stat-val {
  font-size: 38rpx;
  font-weight: 800;
  color: #3d7b3a;
}

.ranch-ticket__stat-lbl {
  font-size: 20rpx;
  color: #84694d;
}

.ranch-ticket__divider {
  width: 2rpx;
  height: 48rpx;
  background: #e7d9ba;
}

/* 云层与场景动画（保留原牧场云朵景深运动） */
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
  transform: translate(-24rpx, -70rpx);
}

.shome__cloud-sprite--small {
  width: 512rpx;
  height: 341rpx;
}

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

@keyframes animal-sway {
  0% { transform: translate3d(0, 0, 0) rotate(-1deg); }
  100% { transform: translate3d(0, -4rpx, 0) rotate(1deg); }
}

@keyframes self-spotlight-pulse {
  0%, 100% { filter: drop-shadow(0 0 10rpx rgba(255, 240, 152, 0.95)); }
  50% { filter: drop-shadow(0 0 28rpx rgba(255, 206, 68, 1)); }
}

@keyframes pat-heart-rise {
  0% { opacity: 0; transform: translate3d(-50%, 10rpx, 0) scale(0.7); }
  25% { opacity: 1; transform: translate3d(-50%, -14rpx, 0) scale(1.1); }
  100% { opacity: 0; transform: translate3d(-50%, -68rpx, 0) scale(0.95); }
}

@keyframes star-twinkle {
  0%, 100% { opacity: 0.3; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.2); }
}

@keyframes aurora-breathe {
  0% { opacity: 0.45; transform: translate3d(-2%, 0, 0) scaleY(0.96); }
  100% { opacity: 0.9; transform: translate3d(2%, -8rpx, 0) scaleY(1.06); }
}

@keyframes meteor-shoot {
  0% { opacity: 0; transform: translate3d(-40rpx, -20rpx, 0) rotate(28deg) scaleX(0.3); }
  6% { opacity: 1; }
  22% { opacity: 0; transform: translate3d(240rpx, 128rpx, 0) rotate(28deg) scaleX(1.1); }
  100% { opacity: 0; transform: translate3d(240rpx, 128rpx, 0) rotate(28deg) scaleX(1.1); }
}

@keyframes rain-fall {
  0% { opacity: 0; transform: translate3d(18rpx, 0, 0) rotate(12deg); }
  12% { opacity: 0.72; }
  88% { opacity: 0.64; }
  100% { opacity: 0; transform: translate3d(-120rpx, 108vh, 0) rotate(12deg); }
}

@keyframes petal-drift {
  0% { opacity: 0; transform: translate3d(0, 0, 0) rotate(0deg); }
  10% { opacity: 0.92; }
  50% { opacity: 0.85; transform: translate3d(-48rpx, 48vh, 0) rotate(160deg); }
  90% { opacity: 0.7; }
  100% { opacity: 0; transform: translate3d(32rpx, 102vh, 0) rotate(330deg); }
}

@keyframes ranch-gate-fade-away {
  0% { opacity: 1; transform: translate3d(0, 0, 0); }
  35% { opacity: 0.92; }
  100% { opacity: 0; transform: translate3d(0, 72rpx, 0); }
}

@keyframes ranch-logo-float-away {
  0% { opacity: 1; transform: translate3d(0, 0, 0) scale(1); }
  100% { opacity: 0; transform: translate3d(0, -260rpx, 0) scale(0.9); }
}

@keyframes ranch-glass-fade-away {
  from { opacity: 1; }
  to { opacity: 0; }
}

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
  0% { transform: translate3d(-350rpx, 0, 0); }
  50% { transform: translate3d(280rpx, 10rpx, 0); }
  100% { transform: translate3d(900rpx, 0, 0); }
}
</style>
