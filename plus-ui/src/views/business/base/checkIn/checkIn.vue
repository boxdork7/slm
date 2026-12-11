<!-- 草原每日打卡记录与统计看板 -->
<template>
  <div class="check-in-admin">
    <!-- 顶部草原概览看板 -->
    <el-row :gutter="12" class="check-in-admin__kpi-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-card__label">{{ t('今日上工牛马') }}</div>
          <div class="kpi-card__value kpi-card__value--green">{{ overview?.todayCheckIns ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-card__label">{{ t('累计打卡人次') }}</div>
          <div class="kpi-card__value">{{ overview?.totalCheckIns ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-card__label">{{ t('有效动物档案') }}</div>
          <div class="kpi-card__value">{{ overview?.activeProfiles ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-card__label">{{ t('今日摸摸头互动') }}</div>
          <div class="kpi-card__value kpi-card__value--warm">{{ overview?.todayPats ?? 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 今日热门草原 & 近 7 日趋势 -->
    <el-row v-if="overview" :gutter="12" class="check-in-admin__insight-row">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <span class="insight-title">{{ t('今日热门草原 & 工位状态分布') }}</span>
          </template>
          <div class="insight-tags">
            <span class="insight-tags__caption">{{ t('热门草原') }}：</span>
            <el-tag v-for="item in overview.topRegions" :key="item.regionId" type="success" effect="light" size="small">
              {{ item.regionName }} ({{ item.count }})
            </el-tag>
            <span v-if="!overview.topRegions.length" class="insight-empty">{{ t('今日暂无打卡') }}</span>
          </div>
          <div class="insight-tags insight-tags--mood">
            <span class="insight-tags__caption">{{ t('工位状态') }}：</span>
            <el-tag v-for="item in overview.moodStats" :key="item.moodCode" type="warning" effect="plain" size="small">
              {{ item.moodLabel }} · {{ item.count }}
            </el-tag>
            <span v-if="!overview.moodStats.length" class="insight-empty">{{ t('暂无数据') }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <span class="insight-title">{{ t('近 7 日上工趋势') }}</span>
          </template>
          <div class="trend-bars">
            <div v-for="item in overview.dailyTrend" :key="item.date" class="trend-bars__col">
              <span class="trend-bars__num">{{ item.count }}</span>
              <div class="trend-bars__track">
                <div class="trend-bars__fill" :style="{ height: `${getTrendHeight(item.count)}%` }" />
              </div>
              <span class="trend-bars__date">{{ item.date }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 检索表单 -->
    <ASearchForm ref="queryFormRef" v-model="queryParams" :visible="showSearch">
      <AFormInput label="关键词" prop="searchValue" v-model="queryParams.searchValue" @input="handleQuery" />
      <AFormInput label="用户ID" prop="userId" v-model="queryParams.userId" @input="handleUserIdInput" />
      <AFormSelect label="工位状态" prop="moodCode" v-model="queryParams.moodCode" :options="moodOptions" @change="handleQuery" />
      <AFormDate label="打卡日期" prop="checkInDate" v-model="dateRangeCheckIn" type="daterange" :auto-fill-time="false" @change="handleQuery" />
    </ASearchForm>

    <el-card shadow="hover">
      <template #header>
        <el-row :gutter="10" class="mb-2">
          <el-col :span="1.5" v-permi="['base:checkIn:export']">
            <el-button type="warning" plain icon="Download" @click="handleExport">{{ t('导出') }}</el-button>
          </el-col>
          <TableToolbar
            v-model:showSearch="showSearch"
            :table-columns="detailFields"
            :table-data="records"
            @reset-query="resetQuery"
            @query-table="refreshAll"
          />
        </el-row>
      </template>

      <el-table v-loading="isLoading" :data="records" :height="tableHeight" stripe row-key="id">
        <el-table-column :label="t('动物形象')" width="96" align="center">
          <template #default="{ row }">
            <AnimalSpritePreview
              :src="row.spriteImg"
              :frame-columns="row.frameColumns"
              :frame-rows="row.frameRows"
              :frame-interval="row.frameInterval"
            />
          </template>
        </el-table-column>
        <el-table-column :label="t('用户昵称')" prop="userNickname" min-width="110" show-overflow-tooltip>
          <template #default="{ row }">{{ row.userNickname || row.publicNickname }}</template>
        </el-table-column>
        <el-table-column :label="t('绑定动物')" prop="animalName" min-width="100" align="center" />
        <el-table-column :label="t('打卡草原')" prop="regionName" min-width="100" align="center" />
        <el-table-column :label="t('工位状态')" prop="moodLabel" min-width="110" align="center">
          <template #default="{ row }">
            <el-tag type="success" effect="light" size="small">{{ row.moodLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('工位小纸条')" prop="moodNote" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ row.moodNote || '-' }}</template>
        </el-table-column>
        <el-table-column :label="t('摸摸头')" prop="patCount" width="90" align="center" />
        <el-table-column :label="t('打卡日期')" prop="checkInDate" width="120" align="center" />
        <el-table-column :label="t('打卡时间')" prop="checkInTime" width="170" align="center" />
        <el-table-column :label="t('操作')" width="80" align="center" fixed="right">
          <template #default="{ row }">
            <el-tooltip :content="t('查看')" placement="top">
              <el-button v-permi="['base:checkIn:query']" link type="primary" icon="View" @click="handleView(row)" />
            </el-tooltip>
          </template>
        </el-table-column>
        <template #empty>{{ t('暂无草原打卡记录') }}</template>
      </el-table>

      <Pagination v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>

    <ADetail v-model="viewDialog.visible" :title="viewDialog.title" :data="viewData" :fields="detailFields" />
  </div>
</template>

<script setup lang="ts" name="CheckIn">
import { getCheckInOverview, pageCheckIns } from '@/api/business/base/checkIn/checkInApi'
import type { CheckInAdminQuery, CheckInAdminVo, CheckInOverviewVo } from '@/api/business/base/checkIn/checkInTypes'
import AnimalSpritePreview from '@/components/AnimalSpritePreview/AnimalSpritePreview.vue'
import { resolveAnimalSpriteUrl } from '@/utils/animalSprite'
import { addDateRange } from '@/utils/date'

const { t } = useI18n()
const { tableHeight, queryFormRef, showSearch } = useTableHeight()

const moodOptions = [
  { value: 'work', label: '认真搬砖' },
  { value: 'coffee', label: '咖啡续命' },
  { value: 'moyu', label: '快乐摸鱼' },
  { value: 'milk_tea', label: '奶茶续命' },
  { value: 'focus', label: '沉浸专注' },
  { value: 'low_battery', label: '电量告急' },
  { value: 'rush', label: '火力全开' },
  { value: 'overtime', label: '深夜加班' }
]

const queryParams = ref<CheckInAdminQuery>({ pageNum: 1, pageSize: 10 })
const dateRangeCheckIn = ref<[ElDateModelType, ElDateModelType]>(['', ''])
const isLoading = ref(false)
const records = ref<CheckInAdminVo[]>([])
const total = ref(0)
const overview = ref<CheckInOverviewVo | null>(null)
const viewDialog = ref<DialogState>({ visible: false, title: '' })
const viewData = ref<CheckInAdminVo>({} as CheckInAdminVo)

const detailFields = computed<FieldConfig[]>(() => [
  { prop: 'id', label: t('记录ID') },
  { prop: 'userId', label: t('用户ID') },
  { prop: 'userNickname', label: t('用户昵称') },
  { prop: 'publicNickname', label: t('公开模糊昵称') },
  { prop: 'animalName', label: t('绑定动物') },
  { prop: 'regionName', label: t('打卡草原') },
  { prop: 'moodLabel', label: t('工位状态') },
  { prop: 'moodNote', label: t('工位小纸条') },
  { prop: 'patCount', label: t('收获摸摸头') },
  { prop: 'checkInDate', label: t('打卡日期') },
  { prop: 'checkInTime', label: t('打卡时间'), type: 'datetime' },
  { prop: 'spriteImg', label: t('动物精灵图'), type: 'image' }
])

const maxTrendCount = computed(() => Math.max(1, ...(overview.value?.dailyTrend || []).map((item) => item.count)))

const getTrendHeight = (count: number) => {
  if (count <= 0) return 6
  return Math.max(14, Math.round((count / maxTrendCount.value) * 100))
}

const getList = async () => {
  isLoading.value = true
  queryParams.value.params = {}
  addDateRange(queryParams.value, dateRangeCheckIn.value, 'checkInDate')
  const [err, data] = await pageCheckIns(queryParams.value)
  if (!err) {
    records.value = data.records
    total.value = data.total
  }
  isLoading.value = false
}

const loadOverview = async () => {
  const [err, data] = await getCheckInOverview()
  if (!err) overview.value = data
}

const refreshAll = async () => {
  await Promise.all([getList(), loadOverview()])
}

const handleUserIdInput = () => {
  const raw = String(queryParams.value.userId ?? '').replace(/\D+/g, '')
  queryParams.value.userId = raw || undefined
  handleQuery()
}

const handleQuery = () => {
  queryParams.value.pageNum = 1
  getList()
}

const resetQuery = () => {
  dateRangeCheckIn.value = ['', '']
  queryFormRef.value?.resetFields()
  handleQuery()
}

const handleView = (row: CheckInAdminVo) => {
  viewData.value = {
    ...row,
    spriteImg: resolveAnimalSpriteUrl(row.spriteImg)
  }
  viewDialog.value = { visible: true, title: t('草原打卡详情') }
}

const handleExport = () => useDownload().exportExcel(t('草原打卡记录'), '/base/checkIn/exportCheckIns', queryParams.value)

onMounted(refreshAll)
onActivated(() => {
  if (!isLoading.value) refreshAll()
})
</script>

<style scoped>
.check-in-admin__kpi-row,
.check-in-admin__insight-row {
  margin-bottom: 12px;
}

.kpi-card__label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.kpi-card__value {
  margin-top: 8px;
  font-size: 28px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.kpi-card__value--green {
  color: #3e7b42;
}

.kpi-card__value--warm {
  color: #d65a44;
}

.insight-title {
  font-size: 14px;
  font-weight: 600;
}

.insight-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.insight-tags--mood {
  margin-top: 12px;
}

.insight-tags__caption {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.insight-empty {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

.trend-bars {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 10px;
  height: 92px;
}

.trend-bars__col {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  height: 100%;
}

.trend-bars__num {
  font-size: 11px;
  color: var(--el-text-color-secondary);
}

.trend-bars__track {
  flex: 1;
  width: 24px;
  border-radius: 6px;
  background: var(--el-fill-color-light);
  display: flex;
  align-items: flex-end;
  overflow: hidden;
}

.trend-bars__fill {
  width: 100%;
  border-radius: 6px;
  background: linear-gradient(180deg, #6ab261 0%, #3e7b42 100%);
}

.trend-bars__date {
  font-size: 11px;
  color: var(--el-text-color-secondary);
}
</style>
