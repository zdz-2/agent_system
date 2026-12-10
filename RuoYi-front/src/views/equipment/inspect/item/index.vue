<template>
  <div class="eq-page item-page">
    <section class="eq-hero">
      <div class="hero-main">
        <p class="hero-eyebrow">Inspection Standard · 点检标准</p>
        <h1 class="hero-title">点检标准</h1>
        <p class="hero-desc">
          点检项按「单台设备 → 资产分类 → 通用」三级解析，命中即停；线体设备默认纳入点检。
        </p>
      </div>
      <div class="hero-side">
        <div class="hero-chip">
          <span class="chip-num">{{ fmt(list.length) }}</span>
          <span class="chip-cap">本页标准项</span>
        </div>
        <div class="hero-chip is-green">
          <span class="chip-num">{{ fmt(enabledCount) }}</span>
          <span class="chip-cap">启用中</span>
        </div>
        <div class="hero-chip is-blue">
          <span class="chip-num">{{ fmt(classCount) }}</span>
          <span class="chip-cap">覆盖分类</span>
        </div>
      </div>
    </section>

    <section class="eq-card filter-card eq-rise">
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="适用范围">
          <el-select v-model="queryParams.scopeType" placeholder="全部" clearable class="w-160">
            <el-option v-for="s in SCOPE_TYPES" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="点检项目">
          <el-input v-model="queryParams.itemZh" placeholder="中文项目名称" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable class="w-140">
            <el-option label="启用" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item class="filter-actions">
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button v-hasPermi="['equipment:inspectItem:add']" icon="Upload" class="import-btn" @click="importOpen = true">
        Excel 导入
      </el-button>
      <el-button v-hasPermi="['equipment:inspectItem:add']" type="primary" icon="Plus" class="add-btn" @click="openDialog()">
        新增点检项
      </el-button>
    </section>

    <section class="eq-card table-card eq-rise">
      <header class="card-head">
        <div class="card-head-left">
          <span class="card-title">标准项清单</span>
          <span class="card-count">共 {{ fmt(total) }} 项</span>
        </div>
        <el-tooltip content="刷新" placement="top">
          <el-button icon="RefreshRight" circle @click="getList" />
        </el-tooltip>
      </header>

      <el-table v-loading="loading" :data="list" class="eq-table" empty-text=" ">
        <el-table-column label="适用范围" min-width="210">
          <template #default="{ row }">
            <div class="scope-cell">
              <span class="pill" :class="'pill-' + row.scopeType">{{ scopeLabel(row) }}</span>
              <span class="cell-sub mt4">{{ row.scopeLabel || '—' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="点检项目" min-width="250">
          <template #default="{ row }">
            <div class="cell-strong">{{ row.itemZh }}</div>
            <div class="cell-sub">{{ row.itemEn || '—' }}</div>
            <div class="cell-sub">{{ row.itemVi || '—' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="录入方式" width="170">
          <template #default="{ row }">
            <span class="pill" :class="row.inputType === '1' ? 'pill-3' : 'pill-1'">
              {{ row.inputType === '1' ? '数值录入' : '状态勾选' }}
            </span>
            <div v-if="row.inputType === '1'" class="cell-sub mt4">
              {{ rangeText(row) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="80" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === '0'"
              @change="val => toggleStatus(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-hasPermi="['equipment:inspectItem:edit']" link type="primary" icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button v-hasPermi="['equipment:inspectItem:remove']" link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <el-icon><Tickets /></el-icon>
            <p>还没有点检标准，先按资产分类建一组通用项</p>
          </div>
        </template>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </section>

    <el-dialog v-model="dialogOpen" :title="form.itemId ? '编辑点检项' : '新增点检项'" width="620px" append-to-body destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px" class="dialog-form">
        <el-form-item label="适用范围" prop="scopeType">
          <el-radio-group v-model="form.scopeType" @change="onScopeChange">
            <el-radio-button value="2">按资产分类</el-radio-button>
            <el-radio-button value="1">单台设备</el-radio-button>
            <el-radio-button value="3">通用</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.scopeType === '2'" label="资产分类" prop="scopeValue">
          <el-select v-model="form.scopeValue" placeholder="选择资产分类" filterable class="full" @change="onClassChange">
            <el-option v-for="c in classes" :key="c.code" :label="c.name + '（' + c.code + '）'" :value="c.code" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.scopeType === '1'" label="设备编号" prop="scopeValue">
          <el-input v-model="form.scopeValue" placeholder="资产编号全码，如 00260001-0000" clearable />
        </el-form-item>
        <el-form-item label="点检项目" prop="itemZh">
          <el-input v-model="form.itemZh" placeholder="中文，如 润滑油位是否正常" maxlength="255" />
        </el-form-item>
        <el-form-item label="英文名称">
          <el-input v-model="form.itemEn" placeholder="English" maxlength="255" />
        </el-form-item>
        <el-form-item label="越南语名称">
          <el-input v-model="form.itemVi" placeholder="Tiếng Việt" maxlength="255" />
        </el-form-item>
        <el-form-item label="录入方式">
          <el-radio-group v-model="form.inputType">
            <el-radio-button value="0">状态勾选</el-radio-button>
            <el-radio-button value="1">数值录入</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <template v-if="form.inputType === '1'">
          <el-form-item label="单位">
            <el-input v-model="form.unit" placeholder="如 ℃ / bar / mm" maxlength="32" />
          </el-form-item>
          <el-form-item label="正常范围">
            <div class="range-row">
              <el-input-number v-model="form.minVal" :precision="2" :controls="false" placeholder="最小值" />
              <span class="range-dash">—</span>
              <el-input-number v-model="form.maxVal" :precision="2" :controls="false" placeholder="最大值" />
            </div>
          </el-form-item>
        </template>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" controls-position="right" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogOpen = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importOpen" title="Excel 导入点检标准" width="560px" append-to-body>
      <el-alert type="info" :closable="false" show-icon class="import-tip">
        <template #title>
          模板列：适用范围类型(1单台/2分类/3通用)、范围取值（资产编号或分类编码）、范围名称、
          点检项目(中文/英文/越南语)、录入类型(0勾选/1数值)、单位、正常最小值、正常最大值、显示顺序、状态(0启用/1停用)。
        </template>
      </el-alert>
      <div class="import-tpl">
        <el-button link type="primary" icon="Download" @click="handleTemplate">下载空白模板</el-button>
      </div>
      <el-upload
        drag
        :action="uploadUrl"
        :headers="uploadHeaders"
        :limit="1"
        :show-file-list="true"
        accept=".xlsx"
        :on-success="handleImportSuccess"
        :on-error="handleImportError"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">拖拽 xlsx 到此处，或<em>点击选择文件</em></div>
        <template #tip>
          <div class="el-upload__tip">导入为新增，不会覆盖已有点检项；建议先导出备份。</div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script setup name="InspectItem">
import { getCurrentInstance, reactive, ref, toRefs, computed } from 'vue'
import { listInspectItem, getInspectItem, addInspectItem, updateInspectItem, delInspectItem } from '@/api/equipment/inspect'
import { getAssetOptions } from '@/api/equipment/asset'
import { getToken } from '@/utils/auth'

const { proxy } = getCurrentInstance()

const SCOPE_TYPES = [
  { value: '1', label: '单台设备' },
  { value: '2', label: '按资产分类' },
  { value: '3', label: '通用' }
]

const loading = ref(false)
const submitLoading = ref(false)
const dialogOpen = ref(false)
const list = ref([])
const total = ref(0)
const classes = ref([])
const importOpen = ref(false)
const uploadUrl = import.meta.env.VITE_APP_BASE_API + '/equipment/inspectItem/importData'
const uploadHeaders = { Authorization: 'Bearer ' + getToken() }

const data = reactive({
  queryParams: { pageNum: 1, pageSize: 10, scopeType: undefined, itemZh: undefined, status: undefined },
  form: {},
  rules: {
    scopeType: [{ required: true, message: '请选择适用范围', trigger: 'change' }],
    scopeValue: [{ required: true, message: '请选择范围取值', trigger: 'blur' }],
    itemZh: [{ required: true, message: '点检项目不能为空', trigger: 'blur' }]
  }
})
const { queryParams, form, rules } = toRefs(data)

const enabledCount = computed(() => list.value.filter(i => i.status === '0').length)
const classCount = computed(() => new Set(list.value.filter(i => i.scopeType === '2').map(i => i.scopeValue)).size)

function fmt(n) {
  return Number(n || 0).toLocaleString('en-US')
}

function scopeLabel(row) {
  const hit = SCOPE_TYPES.find(s => s.value === row.scopeType)
  return hit ? hit.label : '—'
}

function rangeText(row) {
  const unit = row.unit ? ' ' + row.unit : ''
  const min = row.minVal === null || row.minVal === undefined ? '—' : row.minVal
  const max = row.maxVal === null || row.maxVal === undefined ? '—' : row.maxVal
  return `${min} ~ ${max}${unit}`
}

/** 下载空白模板（表头由后端 @Excel 注解生成） */
function handleTemplate() {
  proxy.download('equipment/inspectItem/template', {}, '点检标准导入模板.xlsx')
}

function handleImportSuccess(res) {
  if (res.code === 200) {
    proxy.$modal.msgSuccess(res.msg || '导入成功')
    importOpen.value = false
    getList()
  } else {
    proxy.$modal.msgError(res.msg || '导入失败')
  }
}

function handleImportError() {
  proxy.$modal.msgError('导入失败，请确认文件为 xlsx 且表头与模板一致')
}

function getList() {
  loading.value = true
  listInspectItem(queryParams.value).then(res => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => { loading.value = false })
}

function loadOptions() {
  getAssetOptions().then(res => {
    classes.value = res.data?.classes || []
  }).catch(() => {})
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.value = { pageNum: 1, pageSize: 10, scopeType: undefined, itemZh: undefined, status: undefined }
  getList()
}

function openDialog(row) {
  form.value = {
    itemId: undefined, scopeType: '2', scopeValue: '', scopeLabel: '', itemZh: '',
    itemEn: '', itemVi: '', inputType: '0', unit: '', minVal: null, maxVal: null, sortOrder: 0, remark: ''
  }
  if (row) {
    getInspectItem(row.itemId).then(res => {
      form.value = { ...res.data, inputType: res.data.inputType || '0', scopeType: res.data.scopeType || '2' }
    })
  }
  dialogOpen.value = true
}

function onScopeChange() {
  form.value.scopeValue = ''
  form.value.scopeLabel = form.value.scopeType === '3' ? '通用（全部点检设备）' : ''
}

function onClassChange(code) {
  const hit = classes.value.find(c => c.code === code)
  form.value.scopeLabel = hit ? hit.name : code
}

function submitForm() {
  proxy.$refs['formRef'].validate(valid => {
    if (!valid) return
    submitLoading.value = true
    const action = form.value.itemId ? updateInspectItem(form.value) : addInspectItem(form.value)
    action.then(() => {
      proxy.$modal.msgSuccess(form.value.itemId ? '已更新' : '已新增')
      dialogOpen.value = false
      submitLoading.value = false
      getList()
    }).catch(() => { submitLoading.value = false })
  })
}

function toggleStatus(row, val) {
  updateInspectItem({ itemId: row.itemId, status: val ? '0' : '1' }).then(() => {
    row.status = val ? '0' : '1'
    proxy.$modal.msgSuccess(val ? '已启用' : '已停用')
  }).catch(() => {})
}

function handleDelete(row) {
  proxy.$modal.confirm('确认删除点检项「' + row.itemZh + '」？').then(() => delInspectItem(row.itemId))
    .then(() => { proxy.$modal.msgSuccess('已删除'); getList() }).catch(() => {})
}

loadOptions()
getList()
</script>

<style lang="scss" scoped>
@use "./index.scss";
</style>
