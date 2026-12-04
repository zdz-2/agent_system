<template>
  <div class="eq-page task-page">
    <!-- ===================== 页头 ===================== -->
    <header class="task-head">
      <div class="task-head-text">
        <p class="eyebrow">Check Campaign · 盘点作业</p>
        <h1>盘点任务</h1>
        <p class="sub">
          一次任务锁定一批设备；关门时未扫码的资产自动记为盘亏，扫码流水全部留痕可追溯。
        </p>
      </div>
      <div class="task-head-actions">
        <el-button v-hasPermi="['equipment:task:add']" type="primary" icon="Plus" @click="handleAdd">新建任务</el-button>
        <el-button icon="Refresh" @click="getList">刷新</el-button>
      </div>
    </header>

    <!-- ===================== 任务列表 ===================== -->
    <section class="eq-card task-card eq-rise">
      <header class="card-head">
        <div class="card-head-left">
          <span class="card-title">任务列表</span>
          <span class="card-count">{{ total }} 个任务</span>
        </div>
        <div class="card-head-right">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable class="status-select" @change="handleQuery">
            <el-option v-for="item in TASK_STATUS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-input
            v-model="queryParams.taskName"
            placeholder="任务名称 / 编号"
            clearable
            class="search-input"
            prefix-icon="Search"
            @keyup.enter="handleQuery"
            @clear="handleQuery"
          />
        </div>
      </header>

      <el-table v-loading="loading" :data="taskList" row-key="taskId" :header-cell-style="{ background: 'transparent' }">
        <el-table-column label="任务" min-width="220">
          <template #default="{ row }">
            <div class="cell-strong">{{ row.taskName || '未命名任务' }}</div>
            <div class="cell-sub mono-sub">{{ row.taskNo }}</div>
          </template>
        </el-table-column>

        <el-table-column label="范围" min-width="150">
          <template #default="{ row }">
            <div class="cell-text">{{ row.plant || '全部工厂' }}</div>
            <div class="cell-sub">{{ scopeLabel(row) }}</div>
          </template>
        </el-table-column>

        <el-table-column label="进度" min-width="220">
          <template #default="{ row }">
            <div class="progress-cell">
              <div class="bar">
                <span class="bar-fill" :style="{ width: percent(row) + '%' }"></span>
              </div>
              <div class="bar-meta">
                <span class="bar-num">{{ row.scanCount || 0 }} / {{ row.planCount || 0 }}</span>
                <span class="bar-pct">{{ percent(row) }}%</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="差异" width="96" align="center">
          <template #default="{ row }">
            <span class="diff-num" :class="{ 'is-alert': (row.diffCount || 0) > 0 }">{{ row.diffCount || 0 }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <span class="task-pill" :class="'task-' + (row.status || '0')">{{ statusLabel(row.status) }}</span>
            <div class="cell-sub mt4">{{ shortTime(row.createTime) }}</div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="210" align="right" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status !== '2' && row.status !== '3'"
              link
              type="primary"
              v-hasPermi="['equipment:task:edit']"
              @click="handleFinish(row)"
            >结束</el-button>
            <el-button link type="danger" v-hasPermi="['equipment:task:remove']" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>

        <template #empty>
          <div class="table-empty">
            <el-icon><Tickets /></el-icon>
            <p>还没有盘点任务，新建一个就能开始扫码</p>
          </div>
        </template>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </section>

    <!-- ===================== 任务详情抽屉 ===================== -->
    <el-drawer v-model="detailOpen" :with-header="false" size="760px" class="eq-drawer" append-to-body>
      <div v-if="current" class="drawer-wrap">
        <header class="drawer-head">
          <div class="drawer-title">
            <span class="drawer-eyebrow">CHECK TASK</span>
            <h2>{{ current.taskName || '未命名任务' }}</h2>
            <div class="drawer-meta">
              <span class="mono-chip">{{ current.taskNo }}</span>
              <span class="task-pill" :class="'task-' + (current.status || '0')">{{ statusLabel(current.status) }}</span>
              <span class="meta-text">{{ current.plant || '全部工厂' }} · {{ scopeLabel(current) }}</span>
            </div>
          </div>
          <el-button icon="Close" circle class="drawer-close" @click="detailOpen = false" />
        </header>

        <div class="drawer-kpi">
          <el-progress
            type="dashboard"
            :percentage="progressPercent"
            :width="128"
            :stroke-width="10"
            :color="gaugeColor"
            class="gauge"
          >
            <template #default="{ percentage }">
              <span class="gauge-num">{{ percentage }}<i>%</i></span>
              <span class="gauge-cap">完成度</span>
            </template>
          </el-progress>

          <div class="kpi-grid">
            <div class="kpi">
              <span class="kpi-label">计划台数</span>
              <span class="kpi-value">{{ progress.planCount || current.planCount || 0 }}</span>
            </div>
            <div class="kpi">
              <span class="kpi-label">已扫台数</span>
              <span class="kpi-value">{{ progress.scanCount || current.scanCount || 0 }}</span>
            </div>
            <div class="kpi">
              <span class="kpi-label">差异台数</span>
              <span class="kpi-value" :class="{ 'is-alert': (progress.diffCount || 0) > 0 }">{{ progress.diffCount || 0 }}</span>
            </div>
            <div class="kpi">
              <span class="kpi-label">未扫（盘亏）</span>
              <span class="kpi-value">{{ progress.unscannedCount || 0 }}</span>
            </div>
          </div>
        </div>

        <el-tabs v-model="detailTab" class="drawer-tabs">
          <el-tab-pane label="扫码流水" name="record">
            <el-table v-loading="recordLoading" :data="recordList" row-key="recordId" size="small">
              <el-table-column label="资产编号" min-width="140">
                <template #default="{ row }"><span class="mono">{{ row.assetNo }}</span></template>
              </el-table-column>
              <el-table-column label="描述" min-width="150" prop="assetDesc" show-overflow-tooltip />
              <el-table-column label="扫描位置" min-width="140">
                <template #default="{ row }">
                  <span class="cell-text">{{ row.scanLocationName || row.scanLocationCode || '—' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="结果" width="110">
                <template #default="{ row }">
                  <span class="pill" :class="'pill-' + resultTone(row.checkResult)">{{ resultLabel(row.checkResult) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="时间" width="150">
                <template #default="{ row }"><span class="cell-sub">{{ row.scanTime }}</span></template>
              </el-table-column>
              <template #empty>
                <div class="table-empty"><p>还没有扫码记录</p></div>
              </template>
            </el-table>
          </el-tab-pane>

          <el-tab-pane :label="`盘亏清单 ${progress.unscannedCount || 0}`" name="unchecked">
            <el-table v-loading="uncheckedLoading" :data="uncheckedList" row-key="assetId" size="small">
              <el-table-column label="资产编号" min-width="140">
                <template #default="{ row }"><span class="mono">{{ row.assetNo }}</span></template>
              </el-table-column>
              <el-table-column label="描述" min-width="160" prop="assetDesc" show-overflow-tooltip />
              <el-table-column label="SAP 位置" min-width="130">
                <template #default="{ row }">
                  <span class="cell-text">{{ row.sapLocationName || '—' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="保管人" width="110">
                <template #default="{ row }"><span class="cell-sub">{{ row.keeperName || '—' }}</span></template>
              </el-table-column>
              <template #empty>
                <div class="table-empty"><p>范围内资产已全部扫码</p></div>
              </template>
            </el-table>
          </el-tab-pane>
        </el-tabs>

        <footer class="drawer-foot">
          <span class="foot-hint">结束后会把未扫码资产标记为盘亏，建议先完成现场采集</span>
          <div class="foot-actions">
            <el-button @click="detailOpen = false">关闭</el-button>
            <el-button
              v-if="current.status !== '2' && current.status !== '3'"
              type="primary"
              v-hasPermi="['equipment:task:edit']"
              @click="handleFinish(current)"
            >结束任务</el-button>
          </div>
        </footer>
      </div>
    </el-drawer>

    <!-- ===================== 新建任务 ===================== -->
    <el-dialog v-model="open" title="新建盘点任务" width="560px" append-to-body class="eq-dialog">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px" class="dialog-form">
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="form.taskName" placeholder="如：2026-12 质检区设备盘点" />
        </el-form-item>
        <el-form-item label="盘点工厂">
          <el-select v-model="form.plant" clearable placeholder="不选则全部工厂" class="full">
            <el-option v-for="p in options.plants" :key="p" :label="p" :value="p" />
          </el-select>
        </el-form-item>
        <el-form-item label="盘点范围">
          <el-radio-group v-model="form.scopeType" class="scope-group">
            <el-radio-button v-for="item in SCOPE_TYPE" :key="item.value" :value="item.value">{{ item.label }}</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.scopeType === '2'" label="选择位置" prop="locationIds">
          <el-tree-select
            v-model="form.locationIds"
            :data="tree"
            :props="treeProps"
            value-key="locationId"
            multiple
            check-strictly
            filterable
            collapse-tags
            collapse-tags-tooltip
            placeholder="可多选楼层 / 线体"
            class="tree-select-wide"
          />
        </el-form-item>
        <el-form-item v-if="form.scopeType === '3'" label="保管部门" prop="depts">
          <el-select
            v-model="form.depts"
            multiple
            filterable
            collapse-tags
            collapse-tags-tooltip
            placeholder="按台账的保管部门编码"
            class="full"
          >
            <el-option
              v-for="d in options.depts"
              :key="d.code"
              :label="d.name ? d.name + '（' + d.code + '）' : d.code"
              :value="d.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="如：仅盘产线设备，房屋与土地不计" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">创建并统计</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="EquipCheckTask">
import { listTask, getTaskProgress, listTaskRecord, listUncheckedAsset, addTask, delTask, finishTask } from '@/api/equipment/task'
import { locationTreeSelect } from '@/api/equipment/location'
import { getAssetOptions } from '@/api/equipment/asset'

const { proxy } = getCurrentInstance()

const TASK_STATUS = [
  { value: '0', label: '待开始' },
  { value: '1', label: '进行中' },
  { value: '2', label: '已完成' },
  { value: '3', label: '已关闭' }
]

const SCOPE_TYPE = [
  { value: '1', label: '全量' },
  { value: '2', label: '按位置' },
  { value: '3', label: '按部门' }
]

const RESULT_MAP = {
  '1': { label: '核对正常', tone: 1 },
  '2': { label: '位置不符', tone: 3 },
  '3': { label: '待报废', tone: 0 },
  '4': { label: '盘盈', tone: 2 }
}

const treeProps = { value: 'locationId', label: 'locationName', children: 'children' }

const taskList = ref([])
const total = ref(0)
const loading = ref(false)
const tree = ref([])
const options = ref({ plants: [], depts: [] })

const open = ref(false)
const saving = ref(false)

const detailOpen = ref(false)
const current = ref(null)
const detailTab = ref('record')
const progress = ref({})
const recordList = ref([])
const recordLoading = ref(false)
const uncheckedList = ref([])
const uncheckedLoading = ref(false)

const progressPercent = computed(() => {
  const plan = progress.value.planCount || 0
  const scan = progress.value.scanCount || 0
  if (!plan) return scan ? 100 : 0
  return Math.min(100, Math.round((scan / plan) * 100))
})

const gaugeColor = computed(() => {
  if (progressPercent.value >= 100) return '#16a34a'
  if (progressPercent.value >= 60) return '#2f6bff'
  return '#d97706'
})

const data = reactive({
  queryParams: { pageNum: 1, pageSize: 10, taskName: undefined, status: undefined },
  form: {
    taskName: undefined,
    plant: undefined,
    scopeType: '1',
    locationIds: [],
    depts: [],
    remark: undefined
  },
  rules: {
    taskName: [{ required: true, message: '任务名称不能为空', trigger: 'blur' }],
    locationIds: [{ required: true, type: 'array', min: 1, message: '请至少选择一个位置', trigger: 'change' }],
    depts: [{ required: true, type: 'array', min: 1, message: '请至少选择一个部门', trigger: 'change' }]
  }
})

const { queryParams, form, rules } = toRefs(data)

function scopeLabel(row) {
  const type = row.scopeType || '1'
  if (type === '2') {
    const count = (row.scopeValue || '').split(',').filter(Boolean).length
    return `按位置 · ${count} 处`
  }
  if (type === '3') {
    const count = (row.scopeValue || '').split(',').filter(Boolean).length
    return `按部门 · ${count} 个`
  }
  return '全量盘点'
}

function statusLabel(status) {
  const hit = TASK_STATUS.find(item => item.value === (status || '0'))
  return hit ? hit.label : '待开始'
}

function resultLabel(result) {
  const hit = RESULT_MAP[result || '1']
  return hit ? hit.label : '核对正常'
}

function resultTone(result) {
  const hit = RESULT_MAP[result || '1']
  return hit ? hit.tone : 1
}

function percent(row) {
  const plan = row.planCount || 0
  const scan = row.scanCount || 0
  if (!plan) return scan ? 100 : 0
  return Math.min(100, Math.round((scan / plan) * 100))
}

function shortTime(time) {
  if (!time) return ''
  return String(time).slice(0, 16)
}

/** 任务列表 */
function getList() {
  loading.value = true
  listTask(queryParams.value).then(res => {
    taskList.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 位置树 */
function loadTree() {
  locationTreeSelect().then(res => {
    tree.value = res.data || []
  }).catch(() => {})
}

/** 下拉选项 */
function loadOptions() {
  getAssetOptions().then(res => {
    options.value = { plants: [], depts: [], ...(res.data || {}) }
  }).catch(() => {})
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function reset() {
  form.value = {
    taskName: undefined,
    plant: undefined,
    scopeType: '1',
    locationIds: [],
    depts: [],
    remark: undefined
  }
  proxy.resetForm('formRef')
}

function handleAdd() {
  reset()
  open.value = true
}

/** 创建任务 */
function submitForm() {
  proxy.$refs['formRef'].validate(valid => {
    if (!valid) return
    const payload = { ...form.value }
    if (payload.scopeType === '1') {
      payload.scopeValue = ''
    } else if (payload.scopeType === '2') {
      payload.scopeValue = (payload.locationIds || []).join(',')
    } else {
      payload.scopeValue = (payload.depts || []).join(',')
    }
    delete payload.locationIds
    delete payload.depts

    saving.value = true
    addTask(payload).then(() => {
      proxy.$modal.msgSuccess('任务已创建，计划台数已统计')
      open.value = false
      saving.value = false
      getList()
    }).catch(() => {
      saving.value = false
    })
  })
}

/** 打开详情 */
function openDetail(row) {
  current.value = row
  progress.value = { planCount: row.planCount, scanCount: row.scanCount, diffCount: row.diffCount }
  recordList.value = []
  uncheckedList.value = []
  detailTab.value = 'record'
  detailOpen.value = true
  refreshDetail(row.taskId)
}

function refreshDetail(taskId) {
  getTaskProgress(taskId).then(res => {
    progress.value = res.data || {}
  }).catch(() => {})
  loadRecords(taskId)
  loadUnchecked(taskId)
}

function loadRecords(taskId) {
  recordLoading.value = true
  listTaskRecord({ taskId, pageNum: 1, pageSize: 50 }).then(res => {
    recordList.value = res.rows || []
    recordLoading.value = false
  }).catch(() => {
    recordLoading.value = false
  })
}

function loadUnchecked(taskId) {
  uncheckedLoading.value = true
  listUncheckedAsset(taskId).then(res => {
    uncheckedList.value = res.rows || []
    uncheckedLoading.value = false
  }).catch(() => {
    uncheckedLoading.value = false
  })
}

/** 结束任务 */
function handleFinish(row) {
  proxy.$modal.confirm(`结束任务「${row.taskName || row.taskNo}」？未扫码的范围内资产将被标记为盘亏。`).then(() => {
    return finishTask(row.taskId)
  }).then(res => {
    proxy.$modal.msgSuccess(res.msg || '任务已结束')
    getList()
    if (detailOpen.value && current.value && current.value.taskId === row.taskId) {
      current.value = { ...current.value, status: '2' }
      refreshDetail(row.taskId)
    }
  }).catch(() => {})
}

/** 删除任务 */
function handleDelete(row) {
  proxy.$modal.confirm(`确认删除任务「${row.taskName || row.taskNo}」？记录将一并删除。`).then(() => {
    return delTask(row.taskId)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

loadTree()
loadOptions()
getList()
</script>

<style lang="scss" scoped>
@use "./index.scss";
</style>
