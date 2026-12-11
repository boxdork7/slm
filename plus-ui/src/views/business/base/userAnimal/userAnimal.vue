<!-- 用户动物档案管理 -->
<template>
  <div class="user-animal">
    <ASearchForm ref="queryFormRef" v-model="queryParams" :visible="showSearch">
      <AFormInput label="用户ID" prop="userId" v-model="queryParams.userId" @input="handleUserIdInput" />
      <AFormSelect label="绑定动物" prop="animalId" v-model="queryParams.animalId" :options="filterOptions" @change="handleQuery" />
      <AFormSelect label="档案状态" prop="status" v-model="queryParams.status" :options="sys_enable_status" @change="handleQuery" />
      <AFormDate label="创建时间" prop="createTime" v-model="dateRangeCreateTime" type="daterange" @change="handleQuery" />
    </ASearchForm>

    <el-row class="user-animal__toolbar">
      <TableToolbar
        v-model:showSearch="showSearch"
        :table-columns="detailFields"
        :table-data="profiles"
        @reset-query="resetQuery"
        @query-table="getList"
      />
    </el-row>
    <el-table v-loading="isLoading" :data="profiles" :height="tableHeight" stripe row-key="id">
      <el-table-column :label="t('用户昵称')" prop="userNickname" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.userNickname || t('未设置昵称') }}</template>
      </el-table-column>
      <el-table-column :label="t('用户ID')" prop="userId" min-width="190" show-overflow-tooltip />
      <el-table-column :label="t('绑定动物')" prop="animalName" min-width="130">
        <template #default="{ row }">{{ row.animalName || t('素材已删除') }}</template>
      </el-table-column>
      <el-table-column :label="t('精灵图')" prop="spriteImg" width="100" align="center">
        <template #default="{ row }">
          <AnimalSpritePreview
            v-if="row.spriteImg"
            :src="row.spriteImg"
            :frame-columns="row.frameColumns"
            :frame-rows="row.frameRows"
            :frame-interval="row.frameInterval"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column :label="t('素材状态')" width="110" align="center">
        <template #default="{ row }">
          <span :class="{ 'user-animal__unavailable': !row.animalAvailable }">{{ row.animalAvailable ? t('可用') : t('不可用') }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="t('档案状态')" prop="status" width="110" align="center">
        <template #default="{ row }"><DictTag :options="sys_enable_status" :value="row.status" /></template>
      </el-table-column>
      <el-table-column :label="t('创建时间')" prop="createTime" width="170" align="center" />
      <el-table-column :label="t('备注')" prop="remark" min-width="160" show-overflow-tooltip />
      <el-table-column :label="t('操作')" width="100" align="center" fixed="right">
        <template #default="{ row }">
          <el-tooltip :content="t('查看')" placement="top">
            <el-button v-permi="['base:userAnimal:query']" link type="primary" icon="View" @click="handleView(row)" />
          </el-tooltip>
          <el-tooltip :content="t('修改')" placement="top">
            <el-button v-permi="['base:userAnimal:update']" link type="success" icon="Edit" @click="handleUpdate(row)" />
          </el-tooltip>
        </template>
      </el-table-column>
      <template #empty>{{ t('暂无用户动物档案') }}</template>
    </el-table>
    <Pagination v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />

    <AModal v-model="dialog.visible" :title="dialog.title" :loading="saving" @confirm="submitForm" @cancel="dialog.visible = false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="auto">
        <el-row :gutter="10">
          <AFormInput label="用户昵称" :model-value="editingProfile?.userNickname || t('未设置昵称')" disabled span="auto" />
          <AFormInput label="用户ID" :model-value="String(editingProfile?.userId || '')" disabled span="auto" />
          <AFormSelect label="绑定动物" prop="animalId" v-model="form.animalId" :options="editOptions" :clearable="false" span="auto" />
          <AFormRadio label="档案状态" prop="status" v-model="form.status" :options="sys_enable_status" span="auto" />
          <AFormInput label="备注" prop="remark" v-model="form.remark" type="textarea" :maxlength="255" span="auto" />
        </el-row>
      </el-form>
    </AModal>
    <ADetail v-model="viewDialog.visible" :title="viewDialog.title" :data="viewData" :fields="detailFields" />
  </div>
</template>

<script setup lang="ts" name="UserAnimal">
import type { AnimalVo } from '@/api/business/base/animal/animalTypes'
import { getUserAnimal, listUserAnimalOptions, pageUserAnimals, updateUserAnimal } from '@/api/business/base/userAnimal/userAnimalApi'
import type { UserAnimalBo, UserAnimalQuery, UserAnimalVo } from '@/api/business/base/userAnimal/userAnimalTypes'
import AnimalSpritePreview from '@/components/AnimalSpritePreview/AnimalSpritePreview.vue'
import { resolveAnimalSpriteUrl } from '@/utils/animalSprite'
import { addDateRange } from '@/utils/date'
import { showConfirm, showMsgSuccess } from '@/utils/modal'
import { toValidate } from '@/utils/to'

const { t } = useI18n()
const { sys_enable_status } = useDict(DictTypes.sys_enable_status)
const { tableHeight, queryFormRef, showSearch } = useTableHeight()
const queryParams = ref<UserAnimalQuery>({ pageNum: 1, pageSize: 10 })
const dateRangeCreateTime = ref<[ElDateModelType, ElDateModelType]>(['', ''])
const profiles = ref<UserAnimalVo[]>([])
const materials = ref<AnimalVo[]>([])
const total = ref(0)
const isLoading = ref(false)
const saving = ref(false)
const formRef = ref<ElFormInstance>()
const editingProfile = ref<UserAnimalVo>()
const form = ref<UserAnimalBo>({ id: '', animalId: '', status: '1', remark: '' })
const dialog = ref<DialogState>({ visible: false, title: '' })
const viewDialog = ref<DialogState>({ visible: false, title: '' })
const viewData = ref<UserAnimalVo>({} as UserAnimalVo)

const filterOptions = computed(() => materials.value.map((animal) => ({ value: String(animal.id), label: animal.animalName })))
const editOptions = computed(() => {
  const options = materials.value.map((animal) => ({
    value: String(animal.id),
    label: animal.animalName,
    status: animal.status === '1' && animal.spriteImg ? '1' : '0'
  }))
  const current = editingProfile.value
  if (current && !options.some((option) => option.value === String(current.animalId))) {
    options.unshift({ value: String(current.animalId), label: current.animalName || t('素材已删除'), status: '0' })
  }
  return options
})
const rules: ElFormRules = {
  animalId: [{ required: true, message: t('请选择绑定动物'), trigger: 'change' }],
  status: [{ required: true, message: t('请选择档案状态'), trigger: 'change' }]
}
const detailFields = computed<FieldConfig[]>(() => [
  { prop: 'id', label: t('档案ID') },
  { prop: 'userId', label: t('用户ID') },
  { prop: 'userNickname', label: t('用户昵称') },
  { prop: 'animalId', label: t('动物ID') },
  { prop: 'animalName', label: t('绑定动物') },
  { prop: 'spriteImg', label: t('精灵图'), type: 'image' },
  { prop: 'frameColumns', label: t('精灵图列数') },
  { prop: 'frameRows', label: t('精灵图行数') },
  { prop: 'frameInterval', label: t('切帧间隔（毫秒）') },
  { prop: 'status', label: t('档案状态'), type: 'dict', dictOptions: sys_enable_status },
  { prop: 'createTime', label: t('创建时间'), type: 'datetime' },
  { prop: 'updateTime', label: t('更新时间'), type: 'datetime' },
  { prop: 'remark', label: t('备注') }
])

/** 查询档案列表，日期筛选沿用现有后台约定。 */
const getList = async () => {
  isLoading.value = true
  queryParams.value.params = {}
  addDateRange(queryParams.value, dateRangeCreateTime.value, 'createTime')
  const [err, data] = await pageUserAnimals(queryParams.value)
  if (!err) {
    profiles.value = data.records
    total.value = data.total
  }
  isLoading.value = false
}

const loadOptions = async () => {
  const [err, data] = await listUserAnimalOptions()
  if (!err) materials.value = data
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
  dateRangeCreateTime.value = ['', '']
  queryFormRef.value?.resetFields()
  handleQuery()
}

const handleView = async (row: UserAnimalVo) => {
  const [err, data] = await getUserAnimal(row.id)
  if (!err) {
    viewData.value = {
      ...data,
      spriteImg: resolveAnimalSpriteUrl(data.spriteImg)
    }
    viewDialog.value = { visible: true, title: t('用户动物档案详情') }
  }
}

const handleUpdate = async (row: UserAnimalVo) => {
  const [err, data] = await getUserAnimal(row.id)
  if (err) return
  await loadOptions()
  editingProfile.value = data
  form.value = { id: data.id, animalId: String(data.animalId), status: data.status, remark: data.remark || '' }
  dialog.value = { visible: true, title: t('修改用户动物档案') }
  await nextTick()
  formRef.value?.clearValidate()
}

/** 修改绑定前明确提示生效范围，避免误认为会重置今天的打卡。 */
const submitForm = async () => {
  const [validationError] = await toValidate(formRef)
  if (validationError || saving.value) return
  if (String(form.value.animalId) !== String(editingProfile.value?.animalId)) {
    const [cancelled] = await showConfirm(t('确认更换绑定动物？新动物将在后续打卡时使用，已有打卡记录保持不变。'))
    if (cancelled) return
  }
  saving.value = true
  const [err] = await updateUserAnimal({ ...form.value })
  saving.value = false
  if (!err) {
    showMsgSuccess(t('message.updateSuccess'))
    dialog.value.visible = false
    await getList()
  }
}

onMounted(() => {
  getList()
  loadOptions()
})
onActivated(() => {
  if (!isLoading.value) getList()
})
</script>

<style scoped>
.user-animal__toolbar {
  margin-bottom: 12px;
}

.user-animal__unavailable {
  color: var(--el-color-danger);
}
</style>
