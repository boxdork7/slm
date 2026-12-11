<!-- 动物精灵图管理 -->
<template>
  <div>
    <ASearchForm ref="queryFormRef" v-model="queryParams" :visible="showSearch">
      <AFormInput label="模糊搜索" prop="searchValue" v-model="queryParams.searchValue" @input="handleQuery" />
      <AFormInput label="动物名称" prop="animalName" v-model="queryParams.animalName" @input="handleQuery" />
      <AFormSelect label="状态" prop="status" v-model="queryParams.status" :options="sys_enable_status" @change="handleQuery" />
      <AFormDate v-model="dateRangeCreateTime" prop="createTime" type="daterange" label="创建时间" @change="handleQuery" />
    </ASearchForm>

    <el-card shadow="hover">
      <template #header>
        <el-row :gutter="10" class="mb-2">
          <el-col :span="1.5" v-permi="['base:animal:add']"
            ><el-button type="primary" plain icon="Plus" @click="handleAdd">{{ t('新增') }}</el-button></el-col
          >
          <el-col :span="1.5" v-permi="['base:animal:update']"
            ><el-button type="success" plain icon="Edit" :disabled="selectionItems.length !== 1" @click="handleUpdate()">{{
              t('修改')
            }}</el-button></el-col
          >
          <el-col :span="1.5" v-permi="['base:animal:delete']"
            ><el-button type="danger" plain icon="Delete" :disabled="selectionItems.length === 0" @click="handleDelete()">{{
              t('删除')
            }}</el-button></el-col
          >
          <el-col :span="1.5" v-permi="['base:animal:export']"
            ><el-button type="warning" plain icon="Download" @click="handleExport">{{ t('导出') }}</el-button></el-col
          >
          <TableToolbar
            v-model:showSearch="showSearch"
            :table-columns="detailFields"
            :table-data="animalList"
            @reset-query="resetQuery"
            @query-table="getList"
          />
        </el-row>
      </template>

      <el-table ref="animalTableRef" v-loading="isLoading" :data="animalList" :height="tableHeight" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column :label="t('动物名称')" prop="animalName" align="center" min-width="120" />
        <el-table-column :label="t('精灵图')" prop="spriteImg" align="center" width="100"
          ><template #default="{ row }"
            ><AnimalSpritePreview
              :src="row.spriteImg"
              :frame-columns="row.frameColumns"
              :frame-rows="row.frameRows"
              :frame-interval="row.frameInterval" /></template
        ></el-table-column>
        <el-table-column :label="t('帧布局')" align="center" min-width="100"
          ><template #default="{ row }">{{ row.frameColumns }} × {{ row.frameRows }}</template></el-table-column
        >
        <el-table-column :label="t('切帧间隔')" prop="frameInterval" align="center" min-width="110"
          ><template #default="{ row }">{{ row.frameInterval }} ms</template></el-table-column
        >
        <el-table-column :label="t('排序值')" prop="sortOrder" align="center" min-width="90" />
        <el-table-column :label="t('状态')" prop="status" align="center" min-width="90">
          <template #default="{ row }">
            <AFormSwitch v-if="canUpdateAnimal" v-model="row.status" @change="handleStatusChange(row)" />
            <DictTag v-else :options="sys_enable_status" :value="row.status" />
          </template>
        </el-table-column>
        <el-table-column :label="t('创建时间')" prop="createTime" align="center" width="170" />
        <el-table-column :label="t('备注')" prop="remark" align="center" min-width="160" show-overflow-tooltip />
        <el-table-column :label="t('操作')" align="center" fixed="right" width="120">
          <template #default="{ row }">
            <el-tooltip :content="t('查看')" placement="top"
              ><el-button v-permi="['base:animal:query']" link type="primary" icon="View" @click="handleView(row)"
            /></el-tooltip>
            <el-tooltip :content="t('修改')" placement="top"
              ><el-button v-permi="['base:animal:update']" link type="success" icon="Edit" @click="handleUpdate(row)"
            /></el-tooltip>
            <el-tooltip :content="t('删除')" placement="top"
              ><el-button v-permi="['base:animal:delete']" link type="danger" icon="Delete" @click="handleDelete(row)"
            /></el-tooltip>
          </template>
        </el-table-column>
      </el-table>
      <Pagination v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>

    <AModal v-model="dialog.visible" :title="dialog.title" :loading="buttonLoading" @confirm="submitForm" @cancel="cancel">
      <el-form ref="animalFormRef" :model="form" :rules="rules" label-width="auto">
        <el-row :gutter="10">
          <AFormInput label="动物名称" v-model="form.animalName" :maxlength="100" prop="animalName" span="auto" />
          <AFormImgUpload label="动物精灵图" v-model="form.spriteImg" prop="spriteImg" span="auto" />
          <AFormInput label="精灵图列数" v-model="form.frameColumns" type="number" prop="frameColumns" span="auto" />
          <AFormInput label="精灵图行数" v-model="form.frameRows" type="number" prop="frameRows" span="auto" />
          <AFormInput label="切帧间隔（毫秒）" v-model="form.frameInterval" type="number" prop="frameInterval" span="auto" />
          <AFormInput label="排序值" v-model="form.sortOrder" type="number" prop="sortOrder" span="auto" />
          <AFormRadio label="状态" v-model="form.status" prop="status" :options="sys_enable_status" span="auto" />
          <AFormInput label="备注" v-model="form.remark" type="textarea" :maxlength="255" prop="remark" span="auto" />
        </el-row>
      </el-form>
    </AModal>
    <ADetail v-model="viewDialog.visible" :title="viewDialog.title" :data="viewData" :fields="detailFields" />
  </div>
</template>

<script setup lang="ts" name="Animal">
import { addAnimal, deleteAnimals, getAnimal, pageAnimals, updateAnimal } from '@/api/business/base/animal/animalApi'
import type { AnimalBo, AnimalQuery, AnimalVo } from '@/api/business/base/animal/animalTypes'
import AnimalSpritePreview from '@/components/AnimalSpritePreview/AnimalSpritePreview.vue'
import { resolveAnimalSpriteUrl, stripPresignedQuery } from '@/utils/animalSprite'
import { isTrue, toggleStatus } from '@/utils/boolean'
import { addDateRange } from '@/utils/date'
import { showConfirm, showMsgSuccess } from '@/utils/modal'
import { toValidate } from '@/utils/to'

/** 动物精灵图状态字典数据 */
const { sys_enable_status } = useDict(DictTypes.sys_enable_status)
const { t } = useI18n()
const { hasPermission } = useAuth()
const canUpdateAnimal = computed(() => hasPermission('base:animal:update'))
const { tableHeight, queryFormRef, showSearch } = useTableHeight()
const queryParams = ref<AnimalQuery>({ pageNum: 1, pageSize: 10, orderByColumn: 'sortOrder', isAsc: 'asc' })
const dateRangeCreateTime = ref<[ElDateModelType, ElDateModelType]>(['', ''])
const isLoading = ref(true)
const animalList = ref<AnimalVo[]>([])
const total = ref(0)
const animalTableRef = ref()
const selectionItems = ref<AnimalVo[]>([])

/** 查询动物精灵图列表。 */
const getList = async () => {
  isLoading.value = true
  queryParams.value.params = {}
  addDateRange(queryParams.value, dateRangeCreateTime.value, 'createTime')
  const [err, data] = await pageAnimals(queryParams.value)
  if (!err) {
    animalList.value = data.records
    total.value = data.total
  }
  isLoading.value = false
}

/** 搜索动物精灵图。 */
const handleQuery = () => {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置动物精灵图搜索条件。 */
const resetQuery = () => {
  dateRangeCreateTime.value = ['', '']
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 保存表格多选结果。 */
const handleSelectionChange = (selection: AnimalVo[]) => {
  selectionItems.value = selection
}

/** 导出动物精灵图。 */
const handleExport = () => useDownload().exportExcel(t('Animal Data', '动物精灵图'), '/base/animal/exportAnimals', queryParams.value)

/** 删除动物精灵图。 */
const handleDelete = async (row?: AnimalVo) => {
  const idsToDelete = row ? [row.id] : selectionItems.value.map((item) => item.id)
  if (idsToDelete.length === 0) return
  const itemsToDelete = row ? row.animalName || row.id : selectionItems.value.map((item) => item.animalName || item.id).join(', ')
  const [confirmErr] = await showConfirm(`${t('是否确认删除')}${itemsToDelete}`)
  if (confirmErr) return
  const [deleteErr] = await deleteAnimals(idsToDelete)
  if (!deleteErr) {
    showMsgSuccess(t('message.deleteSuccess'))
    await getList()
  }
}

const initFormData: AnimalBo = {
  id: undefined,
  animalName: undefined,
  spriteImg: undefined,
  frameColumns: 3,
  frameRows: 2,
  frameInterval: 280,
  sortOrder: 999,
  status: '1',
  remark: undefined
}
const animalFormRef = ref<ElFormInstance>()
const buttonLoading = ref(false)
const dialog = ref<DialogState>({ visible: false, title: '' })
const form = ref<AnimalBo>({ ...initFormData })
const rules = ref<ElFormRules>({
  animalName: [{ required: true, message: t('动物名称不能为空'), trigger: 'blur' }],
  spriteImg: [{ required: true, message: t('动物精灵图不能为空'), trigger: 'change' }],
  frameColumns: [{ required: true, message: t('精灵图列数不能为空'), trigger: 'blur' }],
  frameRows: [{ required: true, message: t('精灵图行数不能为空'), trigger: 'blur' }],
  frameInterval: [{ required: true, message: t('切帧间隔不能为空'), trigger: 'blur' }]
})

/** 重置动物精灵图表单。 */
const reset = () => {
  form.value = { ...initFormData }
  animalFormRef.value?.resetFields()
}

/** 关闭动物精灵图编辑弹窗。 */
const cancel = () => {
  reset()
  dialog.value.visible = false
}

/** 打开新增动物精灵图弹窗。 */
const handleAdd = () => {
  reset()
  dialog.value = { visible: true, title: `${t('新增')}${t('动物精灵图')}` }
}

/** 打开动物精灵图编辑弹窗。 */
const handleUpdate = async (row?: AnimalVo) => {
  const itemToEdit = row || selectionItems.value[0]
  if (!itemToEdit) return
  reset()
  const [err, data] = await getAnimal(itemToEdit.id)
  if (!err) {
    Object.assign(form.value, data)
    dialog.value = { visible: true, title: `${t('修改')}${t('动物精灵图')}` }
  }
}

/** 保存动物精灵图。 */
const submitForm = async () => {
  const [validateErr] = await toValidate(animalFormRef)
  if (validateErr) return
  buttonLoading.value = true
  let err: Error | null
  if (form.value.id) {
    ;[err] = await updateAnimal(form.value)
  } else {
    ;[err] = await addAnimal(form.value)
  }
  if (!err) {
    showMsgSuccess(form.value.id ? t('message.updateSuccess') : t('message.addSuccess'))
    dialog.value.visible = false
    await getList()
  }
  buttonLoading.value = false
}

/** 切换动物精灵图状态。 */
const handleStatusChange = async (row: AnimalVo) => {
  const text = isTrue(row.status) ? t('启用') : t('停用')
  const [confirmErr] = await showConfirm(`${t('是否确认')}${text}${row.animalName || row.id}?`)
  if (confirmErr) {
    row.status = toggleStatus(row.status)
    return
  }
  const [updateErr] = await updateAnimal({
    ...row,
    spriteImg: stripPresignedQuery(row.spriteImg)
  })
  if (!updateErr) {
    await getList()
    showMsgSuccess(`${text}${t('成功')}`)
  } else row.status = toggleStatus(row.status)
}

const viewDialog = ref<DialogState>({ visible: false, title: '' })
const viewData = ref<AnimalVo>({} as AnimalVo)
const detailFields = computed<FieldConfig[]>(() => [
  { prop: 'id', label: t('id', '主键ID') },
  { prop: 'animalName', label: t('动物名称') },
  { prop: 'spriteImg', label: t('动物精灵图'), type: 'image' },
  { prop: 'frameColumns', label: t('精灵图列数') },
  { prop: 'frameRows', label: t('精灵图行数') },
  { prop: 'frameInterval', label: t('切帧间隔（毫秒）') },
  { prop: 'sortOrder', label: t('排序值') },
  { prop: 'status', label: t('状态'), type: 'dict', dictOptions: sys_enable_status },
  { prop: 'createTime', label: t('创建时间'), type: 'datetime' },
  { prop: 'updateTime', label: t('更新时间'), type: 'datetime' },
  { prop: 'remark', label: t('备注') }
])

/** 查看动物精灵图详情。 */
const handleView = async (row: AnimalVo) => {
  const [err, data] = await getAnimal(row.id)
  if (!err) {
    viewData.value = {
      ...data,
      spriteImg: resolveAnimalSpriteUrl(data.spriteImg)
    }
    viewDialog.value = { visible: true, title: `${t('查看')}${t('动物精灵图')}` }
  }
}

onMounted(getList)
onActivated(() => {
  if (!isLoading.value) getList()
})
</script>
