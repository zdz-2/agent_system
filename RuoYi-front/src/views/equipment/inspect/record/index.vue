<template>
  <div class="eq-page record-page">
    <section class="eq-hero">
      <div class="hero-main">
        <p class="hero-eyebrow">Inspection Records · 点检记录</p>
        <h1 class="hero-title">点检记录</h1>
        <p class="hero-desc">
          每次扫码点检都会留下完整快照：点检项逐条结果、现场照片、异常自动派生的维修工单，都可回溯。
        </p>
      </div>
      <div class="hero-side">
        <div class="hero-chip is-blue">
          <span class="chip-num">{{ fmt(stats.total) }}</span>
          <span class="chip-cap">累计点检</span>
        </div>
        <div class="hero-chip">
          <span class="chip-num">{{ fmt(stats.today) }}</span>
          <span class="chip-cap">今日点检</span>
        </div>
        <div class="hero-chip is-amber">
          <span class="chip-num">{{ fmt(stats.todayAbnormal) }}</span>
          <span class="chip-cap">今日异常</span>
        </div>
        <div class="hero-chip is-rose">
          <span class="chip-num">{{ abnormalRate }}<i>%</i></span>
          <span class="chip-cap">异常率</span>
        </div>
      </div>
    </section>

    <section class="eq-card filter-card eq-rise">
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="设备编号">
          <el-input v-model="queryParams.assetNo" placeholder="资产编号" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="点检人">
          <el-input v-model="queryParams.inspector" placeholder="姓名 / 账号" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="结论">
          <el-select v-model="queryParams.result" placeholder="全部" clearable class="w-140">
            <el-option label="正常" value="0" />
            <el-option label="异常" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="点检日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="开始"
            end-placeholder="结束"
            class="w-260"
          />
        </el-form-item>
        <el-form-item class="filter-actions">
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button v-hasPermi="['equipment:inspectRecord:export']" icon="Download" class="export-btn" @click="handleExport">
        导出
      </el-button>
    </section>

    <section class="eq-card table-card eq-rise">
      <header class="card-head">
        <div class="card-head-left">
          <span class="card-title">点检流水</span>
          <span class="card-count">共 {{ fmt(total) }} 条</span>
        </div>
        <el-tooltip content="刷新" placement="top">
          <el-button icon="RefreshRight" circle @click="getList" />
        </el-tooltip>
      </header>

      <el-table v-loading="loading" :data="list" class="eq-table" empty-text=" ">
        <el-table-column label="点检单号" min-width="180">
          <template #default="{ row }">
            <span class="mono">{{ row.recordNo }}</span>
            <div class="cell-sub">{{ row.createTime || row.checkTime }}</div>
          </template>
        </el-table-column>
        <el-table-column label="设备" min-width="230">
          <template #default="{ row }">
            <div class="cell-strong">{{ row.assetName || '—' }}</div>
            <div class="cell-sub mono">{{ row.assetNo }}</div>
          </template>
        </el-table-column>
        <el-table-column label="点检位置" min-width="200">
          <template #default="{ row }">
            <div class="cell-text">{{ row.locationPath || '未登记精细位置' }}</div>
            <div class="cell-sub">{{ row.locationCode || '' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="点检人" width="120">
          <template #default="{ row }">
            <span class="cell-text">{{ row.inspector || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="点检时间" width="170">
          <template #default="{ row }">
            <span class="cell-text">{{ row.checkTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="结论" width="130">
          <template #default="{ row }">
            <span class="pill" :class="row.result === '1' ? 'pill-2' : 'pill-1'">
              {{ row.result === '1' ? '异常' : '正常' }}
            </span>
            <div v-if="row.result === '1'" class="cell-sub mt4">{{ row.abnormalCount }} 项异常</div>
          </template>
        </el-table-column>
        <el-table-column label="维修工单" width="160">
          <template #default="{ row }">
            <span v-if="row.orderNo" class="mono">{{ row.orderNo }}</span>
            <span v-else class="cell-sub">—</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" icon="View" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <el-icon><Document /></el-icon>
            <p>还没有点检记录，手机扫码提交后会自动汇总到这里</p>
          </div>
        </template>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </section>

    <el-drawer v-model="detailOpen" title="点检单详情" size="560px" append-to-body>
      <div v-if="detail" class="detail-body">
        <div class="detail-head">
          <div>
            <p class="detail-no mono">{{ detail.recordNo }}</p>
            <p class="detail-name">{{ detail.assetName || '—' }}</p>
            <p class="detail-sub mono">{{ detail.assetNo }}</p>
          </div>
          <span class="pill" :class="detail.result === '1' ? 'pill-2' : 'pill-1'">
            {{ detail.result === '1' ? '异常' : '正常' }}
          </span>
        </div>

        <div class="detail-meta">
          <div class="meta-item"><span>点检人</span><b>{{ detail.inspector || '—' }}</b></div>
          <div class="meta-item"><span>点检时间</span><b>{{ detail.checkTime }}</b></div>
          <div class="meta-item"><span>位置</span><b>{{ detail.locationPath || '未登记' }}</b></div>
          <div class="meta-item"><span>维修工单</span><b>{{ detail.orderNo || '无' }}</b></div>
        </div>

        <p class="detail-caption">点检项明细</p>
        <div class="detail-items">
          <div v-for="(item, idx) in parsedDetails" :key="idx" class="detail-item" :class="{ 'is-bad': item.result === '1' }">
            <div class="item-label">
              <span class="item-index">{{ idx + 1 }}</span>
              <div>
                <p class="item-zh">{{ item.itemZh }}</p>
                <p v-if="item.itemEn || item.itemVi" class="item-tr">{{ item.itemEn }}<span v-if="item.itemVi"> · {{ item.itemVi }}</span></p>
              </div>
            </div>
            <div class="item-value">
              <span v-if="item.inputType === '1'">{{ item.value ?? '—' }}<i>{{ item.unit }}</i></span>
              <span v-else>{{ item.result === '1' ? '异常' : '正常' }}</span>
              <em v-if="item.inputType === '1' && item.minVal !== null">标准 {{ item.minVal }} ~ {{ item.maxVal }}{{ item.unit }}</em>
            </div>
          </div>
        </div>

        <template v-if="photoList.length">
          <p class="detail-caption">现场照片</p>
          <div class="photo-grid">
            <el-image
              v-for="(p, i) in photoList"
              :key="i"
              :src="p"
              :preview-src-list="photoList"
              :initial-index="i"
              fit="cover"
              class="photo"
            />
          </div>
        </template>

        <template v-if="detail.remark">
          <p class="detail-caption">备注</p>
          <div class="detail-remark">{{ detail.remark }}</div>
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<script setup name="InspectRecord">
import { computed, getCurrentInstance, reactive, ref, toRefs } from 'vue'
import { listInspectRecord, getInspectStats, getInspectRecord } from '@/api/equipment/inspect'

const { proxy } = getCurrentInstance()

const loading = ref(false)
const total = ref(0)
const list = ref([])
const stats = ref({ total: 0, today: 0, todayAbnormal: 0, abnormal: 0 })
const dateRange = ref([])
const detailOpen = ref(false)
const detail = ref(null)

const data = reactive({
  queryParams: { pageNum: 1, pageSize: 10, assetNo: undefined, inspector: undefined, result: undefined }
})
const { queryParams } = toRefs(data)

const abnormalRate = computed(() => {
  const t = Number(stats.value.total || 0)
  const a = Number(stats.value.abnormal || 0)
  return t === 0 ? 0 : Math.round(a * 1000 / t) / 10
})

const parsedDetails = computed(() => {
  if (!detail.value?.detailJson) return []
  try {
    const arr = JSON.parse(detail.value.detailJson)
    return Array.isArray(arr) ? arr : []
  } catch (e) {
    return []
  }
})

const photoList = computed(() => {
  const raw = detail.value?.photoUrls || ''
  if (!raw) return []
  return raw.split(',').filter(Boolean).map(p => (p.startsWith('http') ? p : import.meta.env.VITE_APP_BASE_API + p))
})

function fmt(n) {
  return Number(n || 0).toLocaleString('en-US')
}

function buildParams() {
  const params = { ...queryParams.value }
  if (dateRange.value && dateRange.value.length === 2) {
    params['params[beginTime]'] = dateRange.value[0]
    params['params[endTime]'] = dateRange.value[1]
  }
  return params
}

function getList() {
  loading.value = true
  listInspectRecord(buildParams()).then(res => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => { loading.value = false })
}

function getStats() {
  getInspectStats().then(res => {
    if (res.data) stats.value = { ...stats.value, ...res.data }
  }).catch(() => {})
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.value = { pageNum: 1, pageSize: 10, assetNo: undefined, inspector: undefined, result: undefined }
  dateRange.value = []
  getList()
}

function openDetail(row) {
  getInspectRecord(row.recordId).then(res => {
    detail.value = res.data
    detailOpen.value = true
  })
}

function handleExport() {
  proxy.download('equipment/inspectRecord/export', buildParams(), `点检记录_${new Date().getTime()}.xlsx`)
}

getStats()
getList()
</script>

<style lang="scss" scoped>
@use "./index.scss";
</style>
