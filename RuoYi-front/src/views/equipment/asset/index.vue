<template>
  <div class="eq-page asset-page">
    <!-- ===================== 顶部主视觉 ===================== -->
    <section class="eq-hero">
      <div class="hero-grain" aria-hidden="true"></div>
      <div class="hero-main">
        <p class="hero-eyebrow">Asset Ledger · 固定资产台账</p>
        <h1 class="hero-title">设备资产台账</h1>
        <p class="hero-desc">
          SAP 月度同步只刷新镜像字段，扫码采集的精细位置与盘点结论永久保留。
        </p>
        <div class="hero-metrics">
          <div class="metric">
            <span class="metric-label">台账总量</span>
            <span class="metric-value">{{ fmt(stats.total) }}</span>
          </div>
          <div class="metric">
            <span class="metric-label">已定位</span>
            <span class="metric-value">{{ fmt(stats.located) }}</span>
          </div>
          <div class="metric">
            <span class="metric-label">已核对</span>
            <span class="metric-value">{{ fmt(stats.checked) }}</span>
          </div>
          <div class="metric">
            <span class="metric-label">异常待处理</span>
            <span class="metric-value is-warn">{{ fmt(stats.mismatch + stats.missing) }}</span>
          </div>
        </div>
      </div>

      <div class="hero-side">
        <div class="ring" :style="{ '--p': (stats.locatedRate || 0) + '%' }">
          <div class="ring-inner">
            <span class="ring-num">{{ stats.locatedRate || 0 }}<i>%</i></span>
            <span class="ring-cap">精细位置覆盖</span>
          </div>
        </div>
        <p class="ring-note">SAP 粗位置覆盖 {{ fmt(stats.sapLocated) }} 台</p>
      </div>
    </section>

    <!-- ===================== 扫码速查 ===================== -->
    <section class="scan-strip eq-rise">
      <div class="scan-input">
        <el-icon class="scan-icon"><FullScreen /></el-icon>
        <el-input
          v-model="scanCode"
          placeholder="扫码枪 / 手输资产编号，回车即查所在位置"
          clearable
          class="scan-field"
          @keyup.enter="handleScanQuery"
        />
        <el-button class="scan-btn" type="primary" :loading="scanLoading" @click="handleScanQuery">
          查询位置
        </el-button>
      </div>

      <transition name="eq-slide">
        <div v-if="scanResult" class="scan-result" :class="{ 'is-miss': !scanResult.found }">
          <template v-if="scanResult.found">
            <div class="scan-asset">
              <span class="scan-no">{{ scanResult.assetNo }}</span>
              <span class="scan-desc">{{ scanResult.assetDesc }}</span>
            </div>
            <div class="scan-path">
              <el-icon><LocationFilled /></el-icon>
              <span v-if="scanResult.locationName">{{ scanResult.locationPath || scanResult.locationName }}</span>
              <span v-else class="is-empty">尚未登记精细位置</span>
            </div>
          </template>
          <div v-else class="scan-miss">
            <el-icon><WarningFilled /></el-icon>
            <span>{{ scanResult.message || '该编号在台账中不存在' }}</span>
          </div>
        </div>
      </transition>
    </section>

    <!-- ===================== 筛选条件 ===================== -->
    <section class="eq-card filter-card eq-rise" style="animation-delay: 60ms">
      <el-form :model="queryParams" ref="queryRef" :inline="true" class="filter-form">
        <el-form-item label="资产编号" prop="assetNo">
          <el-input v-model="queryParams.assetNo" placeholder="主编号 / 全码" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="资产描述" prop="assetDesc">
          <el-input v-model="queryParams.assetDesc" placeholder="支持模糊匹配" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="工厂" prop="plant">
          <el-input v-model="queryParams.plant" placeholder="如 20A3" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="精细位置" prop="locationId">
          <el-tree-select
            v-model="queryParams.locationId"
            :data="locationTree"
            :props="treeProps"
            value-key="locationId"
            check-strictly
            clearable
            filterable
            placeholder="选择位置"
            class="tree-select"
          />
        </el-form-item>
        <el-form-item label="核对状态" prop="checkStatus">
          <el-select v-model="queryParams.checkStatus" placeholder="全部" clearable class="status-select">
            <el-option v-for="item in CHECK_STATUS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="运行状态" prop="devStatus">
          <el-select v-model="queryParams.devStatus" placeholder="全部" clearable class="status-select">
            <el-option v-for="item in DEV_STATUS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="点检范围" prop="inspectFlag">
          <el-select v-model="queryParams.inspectFlag" placeholder="全部" clearable class="status-select">
            <el-option label="纳入点检" value="1" />
            <el-option label="不参与点检" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item class="filter-actions">
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <!-- ===================== 台账表格 ===================== -->
    <section class="eq-card table-card eq-rise" style="animation-delay: 120ms">
      <header class="card-head">
        <div class="card-head-left">
          <span class="card-title">资产明细</span>
          <span class="card-count">共 {{ fmt(total) }} 条</span>
        </div>
        <div class="card-head-right">
          <el-button v-hasPermi="['equipment:asset:import']" icon="Upload" @click="importOpen = true">
            导入 SAP 台账
          </el-button>
          <el-button icon="Printer" @click="handleQrBatch">生成二维码标签</el-button>
          <el-button v-hasPermi="['equipment:asset:export']" icon="Download" @click="handleExport">导出</el-button>
          <el-tooltip content="刷新" placement="top">
            <el-button icon="RefreshRight" circle @click="getList" />
          </el-tooltip>
        </div>
      </header>

      <el-table
        v-loading="loading"
        :data="assetList"
        row-key="assetId"
        class="eq-table"
        :header-cell-style="{ background: 'transparent' }"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="46" />
        <el-table-column label="资产编号" min-width="170">
          <template #default="{ row }">
            <div class="cell-no">
              <span class="no-main">{{ row.assetNo }}</span>
              <span v-if="row.subNo && row.subNo !== '0000'" class="no-sub">子 {{ row.subNo }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="资产信息" min-width="240">
          <template #default="{ row }">
            <div class="cell-strong">{{ row.assetDesc || '—' }}</div>
            <div class="cell-sub">
              {{ row.assetClassName || '未分类' }}<span v-if="row.modelSpec"> · {{ row.modelSpec }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="归属" min-width="180">
          <template #default="{ row }">
            <div class="cell-text">{{ row.keeperDeptName || row.keeperDept || '—' }}</div>
            <div class="cell-sub">{{ row.plant || '—' }}<span v-if="row.keeperName"> · {{ row.keeperName }}</span></div>
          </template>
        </el-table-column>

        <el-table-column label="SAP 位置" min-width="170">
          <template #default="{ row }">
            <div class="cell-text">{{ row.sapLocationName || '—' }}</div>
            <div class="cell-sub">{{ row.sapLocationCode || '' }}<span v-if="row.sapRoom"> · {{ row.sapRoom }}</span></div>
          </template>
        </el-table-column>

        <el-table-column label="精细位置" min-width="180">
          <template #default="{ row }">
            <span v-if="row.locationName" class="loc-chip">
              <el-icon><LocationFilled /></el-icon>{{ row.locationName }}
            </span>
            <span v-else class="loc-empty">未定位</span>
          </template>
        </el-table-column>

        <el-table-column label="核对状态" min-width="150">
          <template #default="{ row }">
            <span class="pill" :class="'pill-' + (row.checkStatus || '0')">
              {{ statusLabel(row.checkStatus) }}
            </span>
            <div v-if="row.lastCheckTime" class="cell-sub mt4">
              {{ row.lastCheckTime }}<span v-if="row.lastCheckBy"> · {{ row.lastCheckBy }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="运行 / 点检" min-width="160">
          <template #default="{ row }">
            <span class="pill" :class="devPill(row.devStatus)">{{ devStatusLabel(row.devStatus) }}</span>
            <div class="cell-sub mt4">
              {{ row.inspectFlag === '1' ? '纳入点检' : '不参与点检' }}
              <span v-if="row.lastInspectTime"> · {{ row.lastInspectTime }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="110" align="right" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              v-hasPermi="['equipment:asset:edit']"
              @click="handleEdit(row)"
            >定位</el-button>
          </template>
        </el-table-column>

        <template #empty>
          <div class="table-empty">
            <el-icon><Box /></el-icon>
            <p>暂无台账数据，先导入 SAP 固定资产导出表</p>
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

    <!-- ===================== 定位对话框 ===================== -->
    <el-dialog v-model="editOpen" title="登记精细位置" width="520px" append-to-body class="eq-dialog">
      <div v-if="current" class="dialog-asset">
        <span class="dialog-no">{{ current.assetNo }}</span>
        <span class="dialog-desc">{{ current.assetDesc }}</span>
      </div>
      <el-form ref="editRef" :model="editForm" :rules="editRules" label-width="88px" class="dialog-form">
        <el-form-item label="精细位置" prop="locationId">
          <el-tree-select
            v-model="editForm.locationId"
            :data="locationTree"
            :props="treeProps"
            value-key="locationId"
            check-strictly
            filterable
            placeholder="扫位置码或手动选择"
            class="tree-select-wide"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.remark" type="textarea" :rows="3" placeholder="如：3 号线 2 号工位" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editOpen = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- ===================== 导入对话框 ===================== -->
    <el-dialog v-model="importOpen" title="导入 SAP 固定资产台账" width="560px" append-to-body class="eq-dialog">
      <div class="import-tip">
        <el-icon><InfoFilled /></el-icon>
        <span>只刷新 SAP 镜像字段（描述 / 型号 / 分类 / SAP 位置 / 状态等），已采集的精细位置与盘点结论不会被覆盖。</span>
      </div>
      <el-upload
        drag
        :action="uploadUrl"
        :headers="uploadHeaders"
        :show-file-list="false"
        accept=".xlsx,.xls"
        :on-success="handleImportSuccess"
        :on-error="handleImportError"
        :before-upload="beforeImport"
        class="import-upload"
      >
        <el-icon class="upload-icon"><UploadFilled /></el-icon>
        <div class="upload-text">将 xlsx 拖到此处，或<em>点击选择文件</em></div>
        <div class="upload-hint">支持 SAP 导出的固定资产清单，表头字段自动匹配</div>
      </el-upload>
      <template #footer>
        <el-button @click="importOpen = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="EquipAsset">
import { listAsset, getAssetStats, updateAsset } from '@/api/equipment/asset'
import { locationTreeSelect } from '@/api/equipment/location'
import { scanQuery } from '@/api/equipment/scan'
import { getToken } from '@/utils/auth'

const { proxy } = getCurrentInstance()

const CHECK_STATUS = [
  { value: '0', label: '未核对' },
  { value: '1', label: '已核对' },
  { value: '2', label: '盘亏' },
  { value: '3', label: '位置不符' }
]

const DEV_STATUS = [
  { value: '0', label: '正常' },
  { value: '1', label: '待修' },
  { value: '2', label: '停用' }
]

const treeProps = { value: 'locationId', label: 'locationName', children: 'children' }

const loading = ref(false)
const assetList = ref([])
const total = ref(0)
const locationTree = ref([])
const selectedRows = ref([])
const stats = ref({ total: 0, located: 0, locatedRate: 0, checked: 0, missing: 0, mismatch: 0, sapLocated: 0 })

const scanCode = ref('')
const scanResult = ref(null)
const scanLoading = ref(false)

const editOpen = ref(false)
const editLoading = ref(false)
const importOpen = ref(false)
const current = ref(null)

const uploadUrl = import.meta.env.VITE_APP_BASE_API + '/equipment/asset/importData'
const uploadHeaders = { Authorization: 'Bearer ' + getToken() }

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    assetNo: undefined,
    assetDesc: undefined,
    plant: undefined,
    locationId: undefined,
    checkStatus: undefined,
    devStatus: undefined,
    inspectFlag: undefined
  },
  editForm: {
    assetId: undefined,
    locationId: undefined,
    remark: undefined
  },
  editRules: {
    locationId: [{ required: true, message: '请选择精细位置', trigger: 'change' }]
  }
})

const { queryParams, editForm, editRules } = toRefs(data)

/** 千分位 */
function fmt(num) {
  if (num === null || num === undefined || num === '') return '0'
  return Number(num).toLocaleString('en-US')
}

/** 核对状态文案 */
function statusLabel(status) {
  const hit = CHECK_STATUS.find(item => item.value === (status || '0'))
  return hit ? hit.label : '未核对'
}

/** 运行状态文案 */
function devStatusLabel(status) {
  const hit = DEV_STATUS.find(item => item.value === (status || '0'))
  return hit ? hit.label : '正常'
}

function devPill(status) {
  return status === '1' ? 'pill-2' : status === '2' ? 'pill-0' : 'pill-1'
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

/** 批量生成设备二维码标签（ZIP，含二维码 + 编号 + 名称 + 位置） */
function handleQrBatch() {
  const rows = selectedRows.value
  if (!rows.length) {
    proxy.$modal.msgWarning('请先勾选要打印的设备，可按住 Shift 连续多选')
    return
  }
  if (rows.length > 500) {
    proxy.$modal.msgWarning('单次最多生成 500 张，请分批导出')
    return
  }
  const assetNos = rows.map(r => r.assetNo).join(',')
  proxy.download('equipment/asset/qrcode', { assetNos }, `设备二维码标签_${rows.length}张_${new Date().getTime()}.zip`)
}

/** 台账列表 */
function getList() {
  loading.value = true
  listAsset(queryParams.value).then(res => {
    assetList.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 顶部统计 */
function getStats() {
  getAssetStats().then(res => {
    if (res.data) stats.value = { ...stats.value, ...res.data }
  }).catch(() => {})
}

/** 位置树 */
function loadTree() {
  locationTreeSelect().then(res => {
    locationTree.value = res.data || []
  }).catch(() => {})
}

/** 扫码速查 */
function handleScanQuery() {
  const code = (scanCode.value || '').trim()
  if (!code) {
    proxy.$modal.msgWarning('请先输入或扫描资产编号')
    return
  }
  scanLoading.value = true
  scanQuery(code).then(res => {
    scanResult.value = res.data
    scanLoading.value = false
  }).catch(() => {
    scanLoading.value = false
  })
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm('queryRef')
  queryParams.value.locationId = undefined
  handleQuery()
}

/** 打开定位对话框 */
function handleEdit(row) {
  current.value = row
  editForm.value = {
    assetId: row.assetId,
    locationId: row.locationId || undefined,
    remark: row.remark || undefined
  }
  editOpen.value = true
}

/** 保存位置 */
function submitEdit() {
  proxy.$refs['editRef'].validate(valid => {
    if (!valid) return
    editLoading.value = true
    updateAsset(editForm.value).then(() => {
      proxy.$modal.msgSuccess('位置已更新')
      editOpen.value = false
      editLoading.value = false
      getList()
      getStats()
    }).catch(() => {
      editLoading.value = false
    })
  })
}

/** 导出 */
function handleExport() {
  proxy.download('equipment/asset/export', { ...queryParams.value }, `设备台账_${new Date().getTime()}.xlsx`)
}

function beforeImport(file) {
  const isExcel = /\.(xlsx|xls)$/i.test(file.name)
  if (!isExcel) proxy.$modal.msgError('只支持 xlsx / xls 文件')
  return isExcel
}

function handleImportSuccess(res) {
  if (res.code === 200) {
    proxy.$modal.msgSuccess(res.msg || '导入成功')
    importOpen.value = false
    handleQuery()
    getStats()
  } else {
    proxy.$modal.msgError(res.msg || '导入失败')
  }
}

function handleImportError() {
  proxy.$modal.msgError('导入失败，请检查文件格式')
}

loadTree()
getStats()
getList()
</script>

<style lang="scss" scoped>
@use "./index.scss";
</style>
