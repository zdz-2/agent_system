<template>
  <div class="eq-page repair-page">
    <section class="eq-hero">
      <div class="hero-main">
        <p class="hero-eyebrow">Repair Orders · 维修工单</p>
        <h1 class="hero-title">维修工单</h1>
        <p class="hero-desc">
          点检异常自动派单，维修工扫码接单、填写对策与完工照片后闭环，设备状态同步恢复为正常。
        </p>
      </div>
      <div class="hero-side">
        <div class="hero-chip is-amber">
          <span class="chip-num">{{ fmt(stats.waiting) }}</span>
          <span class="chip-cap">待接单</span>
        </div>
        <div class="hero-chip is-blue">
          <span class="chip-num">{{ fmt(stats.repairing) }}</span>
          <span class="chip-cap">维修中</span>
        </div>
        <div class="hero-chip is-rose">
          <span class="chip-num">{{ fmt(stats.overdue) }}</span>
          <span class="chip-cap">超 24h 未接</span>
        </div>
        <div class="hero-chip is-green">
          <span class="chip-num">{{ avgHours }}<i>h</i></span>
          <span class="chip-cap">平均修复</span>
        </div>
      </div>
    </section>

    <section class="eq-card filter-card eq-rise">
      <div class="tabs">
        <button
          v-for="tab in STATUS_TABS"
          :key="tab.value"
          class="tab"
          :class="{ 'is-active': queryParams.status === tab.value }"
          @click="switchTab(tab.value)"
        >
          {{ tab.label }}
          <span v-if="tab.value === '0' && stats.waiting" class="tab-badge">{{ stats.waiting }}</span>
        </button>
      </div>
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item>
          <el-input v-model="queryParams.assetNo" placeholder="设备编号" clearable @keyup.enter="handleQuery" class="w-170" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="queryParams.repairer" placeholder="维修人" clearable @keyup.enter="handleQuery" class="w-150" />
        </el-form-item>
        <el-form-item class="filter-actions">
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="eq-card table-card eq-rise">
      <header class="card-head">
        <div class="card-head-left">
          <span class="card-title">工单清单</span>
          <span class="card-count">共 {{ fmt(total) }} 张</span>
        </div>
        <div class="card-head-right">
          <el-button v-hasPermi="['equipment:repair:export']" icon="Download" @click="handleExport">导出</el-button>
          <el-tooltip content="刷新" placement="top">
            <el-button icon="RefreshRight" circle @click="getList" />
          </el-tooltip>
        </div>
      </header>

      <el-table v-loading="loading" :data="list" class="eq-table" empty-text=" ">
        <el-table-column label="工单号" min-width="170">
          <template #default="{ row }">
            <span class="mono">{{ row.orderNo }}</span>
            <div class="cell-sub">{{ row.reportTime }}</div>
          </template>
        </el-table-column>
        <el-table-column label="设备" min-width="220">
          <template #default="{ row }">
            <div class="cell-strong">{{ row.assetName || '—' }}</div>
            <div class="cell-sub mono">{{ row.assetNo }}</div>
          </template>
        </el-table-column>
        <el-table-column label="故障描述" min-width="280">
          <template #default="{ row }">
            <div class="fault-text">{{ row.faultDesc }}</div>
            <div class="cell-sub">{{ row.locationPath || '' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="报修 / 维修" width="150">
          <template #default="{ row }">
            <div class="cell-text">{{ row.reporter || '—' }}</div>
            <div class="cell-sub">{{ row.repairer || '待接单' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="140">
          <template #default="{ row }">
            <span class="pill" :class="statusPill(row.status)">{{ statusText(row.status) }}</span>
            <div v-if="row.overdue === '1'" class="cell-sub mt4 is-overdue">已超 24 小时</div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === '0'" v-hasPermi="['equipment:repair:accept']" link type="primary" icon="Pointer" @click="handleAccept(row)">接单</el-button>
            <el-button v-if="row.status !== '2'" v-hasPermi="['equipment:repair:finish']" link type="success" icon="CircleCheck" @click="openFinish(row)">完工</el-button>
            <el-button link icon="View" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <el-icon><Tools /></el-icon>
            <p>当前没有待处理的维修工单</p>
          </div>
        </template>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </section>

    <el-drawer v-model="detailOpen" title="工单详情" size="520px" append-to-body>
      <div v-if="detail" class="order-detail">
        <div class="detail-head">
          <div>
            <p class="detail-no mono">{{ detail.orderNo }}</p>
            <p class="detail-name">{{ detail.assetName || '—' }}</p>
            <p class="detail-sub mono">{{ detail.assetNo }}</p>
          </div>
          <span class="pill" :class="statusPill(detail.status)">{{ statusText(detail.status) }}</span>
        </div>

        <div class="detail-block">
          <p class="detail-caption">故障描述</p>
          <p class="detail-text">{{ detail.faultDesc }}</p>
        </div>

        <div class="meta-grid">
          <div class="meta-item"><span>报修人</span><b>{{ detail.reporter || '—' }}</b></div>
          <div class="meta-item"><span>报修时间</span><b>{{ detail.reportTime || '—' }}</b></div>
          <div class="meta-item"><span>维修人</span><b>{{ detail.repairer || '待接单' }}</b></div>
          <div class="meta-item"><span>接单时间</span><b>{{ detail.acceptTime || '—' }}</b></div>
          <div class="meta-item"><span>位置</span><b>{{ detail.locationPath || '未登记' }}</b></div>
          <div class="meta-item"><span>完工时间</span><b>{{ detail.finishTime || '—' }}</b></div>
        </div>

        <template v-if="beforePhotos.length">
          <p class="detail-caption">故障现场</p>
          <div class="photo-grid">
            <el-image v-for="(p, i) in beforePhotos" :key="'b' + i" :src="p" :preview-src-list="beforePhotos" :initial-index="i" fit="cover" class="photo" />
          </div>
        </template>

        <template v-if="detail.solution">
          <p class="detail-caption">维修对策</p>
          <p class="detail-text">{{ detail.solution }}</p>
        </template>

        <template v-if="afterPhotos.length">
          <p class="detail-caption">完工照片</p>
          <div class="photo-grid">
            <el-image v-for="(p, i) in afterPhotos" :key="'a' + i" :src="p" :preview-src-list="afterPhotos" :initial-index="i" fit="cover" class="photo" />
          </div>
        </template>

        <div class="drawer-actions">
          <el-button v-if="detail.status === '0'" v-hasPermi="['equipment:repair:accept']" type="primary" @click="handleAccept(detail)">接单维修</el-button>
          <el-button v-if="detail.status !== '2'" v-hasPermi="['equipment:repair:finish']" type="success" @click="openFinish(detail)">提交完工</el-button>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="finishOpen" title="提交完工" width="560px" append-to-body destroy-on-close>
      <el-form ref="finishRef" :model="finishForm" :rules="finishRules" label-width="100px">
        <el-form-item label="工单">
          <span class="mono">{{ finishForm.orderNo }}</span>
        </el-form-item>
        <el-form-item label="维修对策" prop="solution">
          <el-input v-model="finishForm.solution" type="textarea" :rows="4" maxlength="512" show-word-limit placeholder="故障原因、处理过程、更换备件" />
        </el-form-item>
        <el-form-item label="完工照片">
          <image-upload v-model="finishForm.afterPhotos" :limit="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="finishOpen = false">取消</el-button>
        <el-button type="primary" :loading="finishLoading" @click="submitFinish">确认完工</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="RepairOrder">
import { computed, getCurrentInstance, reactive, ref, toRefs } from 'vue'
import { listRepairOrder, getRepairStats, getRepairOrder, acceptRepairOrder, finishRepairOrder } from '@/api/equipment/repair'

const { proxy } = getCurrentInstance()

const STATUS_TABS = [
  { label: '全部', value: '' },
  { label: '待接单', value: '0' },
  { label: '维修中', value: '1' },
  { label: '已完工', value: '2' }
]

const loading = ref(false)
const total = ref(0)
const list = ref([])
const stats = ref({ total: 0, waiting: 0, repairing: 0, finished: 0, overdue: 0, totalMinutes: 0 })
const detailOpen = ref(false)
const detail = ref(null)
const finishOpen = ref(false)
const finishLoading = ref(false)

const data = reactive({
  queryParams: { pageNum: 1, pageSize: 10, status: '', assetNo: undefined, repairer: undefined },
  finishForm: { orderId: undefined, orderNo: '', solution: '', afterPhotos: '' },
  finishRules: { solution: [{ required: true, message: '请填写故障原因与维修对策', trigger: 'blur' }] }
})
const { queryParams, finishForm, finishRules } = toRefs(data)

const avgHours = computed(() => {
  const finished = Number(stats.value.finished || 0)
  const minutes = Number(stats.value.totalMinutes || 0)
  if (!finished) return 0
  return Math.round(minutes / finished / 6) / 10
})

function fmt(n) {
  return Number(n || 0).toLocaleString('en-US')
}

function statusText(s) {
  return s === '0' ? '待接单' : s === '1' ? '维修中' : s === '2' ? '已完工' : '—'
}

function statusPill(s) {
  return s === '0' ? 'pill-3' : s === '1' ? 'pill-0' : 'pill-1'
}

function photoUrl(raw) {
  if (!raw) return []
  return raw.split(',').filter(Boolean).map(p => (p.startsWith('http') ? p : import.meta.env.VITE_APP_BASE_API + p))
}

const beforePhotos = computed(() => photoUrl(detail.value?.beforePhotos))
const afterPhotos = computed(() => photoUrl(detail.value?.afterPhotos))

function getList() {
  loading.value = true
  listRepairOrder(queryParams.value).then(res => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => { loading.value = false })
}

function getStats() {
  getRepairStats().then(res => {
    if (res.data) stats.value = { ...stats.value, ...res.data }
  }).catch(() => {})
}

function switchTab(value) {
  queryParams.value.status = value
  queryParams.value.pageNum = 1
  getList()
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.value = { pageNum: 1, pageSize: 10, status: '', assetNo: undefined, repairer: undefined }
  getList()
}

function openDetail(row) {
  getRepairOrder(row.orderId).then(res => {
    detail.value = res.data
    detailOpen.value = true
  })
}

function handleAccept(row) {
  proxy.$modal.confirm('确认接单「' + row.orderNo + '」？').then(() => acceptRepairOrder(row.orderId))
    .then(() => {
      proxy.$modal.msgSuccess('已接单，工单进入维修中')
      detailOpen.value = false
      getList()
      getStats()
    }).catch(() => {})
}

function openFinish(row) {
  finishForm.value = { orderId: row.orderId, orderNo: row.orderNo, solution: '', afterPhotos: '' }
  finishOpen.value = true
}

function submitFinish() {
  proxy.$refs['finishRef'].validate(valid => {
    if (!valid) return
    finishLoading.value = true
    finishRepairOrder(finishForm.value.orderId, {
      solution: finishForm.value.solution,
      afterPhotos: finishForm.value.afterPhotos
    }).then(() => {
      proxy.$modal.msgSuccess('已完工，设备状态恢复为正常')
      finishOpen.value = false
      finishLoading.value = false
      detailOpen.value = false
      getList()
      getStats()
    }).catch(() => { finishLoading.value = false })
  })
}

function handleExport() {
  proxy.download('equipment/repair/export', { ...queryParams.value }, `维修工单_${new Date().getTime()}.xlsx`)
}

getStats()
getList()
</script>

<style lang="scss" scoped>
@use "./index.scss";
</style>
