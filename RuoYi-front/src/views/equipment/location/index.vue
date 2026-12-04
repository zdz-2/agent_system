<template>
  <div class="eq-page location-page">
    <!-- ===================== 页头 ===================== -->
    <header class="loc-head">
      <div class="loc-head-text">
        <p class="eyebrow">Location Registry · 位置库</p>
        <h1>精细位置与位置码</h1>
        <p class="sub">
          位置码就是贴在现场的那张二维码；扫它就知道盘点员站在哪儿，再连扫设备即完成关系绑定。
        </p>
      </div>
      <div class="loc-head-actions">
        <el-button v-hasPermi="['equipment:location:add']" type="primary" icon="Plus" @click="handleAdd()">
          新增位置
        </el-button>
        <el-button icon="Refresh" @click="loadTree">刷新</el-button>
      </div>
    </header>

    <div class="loc-body">
      <!-- ===================== 位置树 ===================== -->
      <aside class="eq-card tree-pane eq-rise">
        <div class="pane-head">
          <div class="pane-title">
            <span class="card-title">位置结构</span>
            <span class="pane-count">{{ nodeCount }} 个节点</span>
          </div>
        </div>

        <el-input
          v-model="keyword"
          placeholder="搜索位置名称 / 编码"
          clearable
          class="tree-search"
          prefix-icon="Search"
        />

        <el-scrollbar class="tree-scroll">
          <el-tree
            ref="treeRef"
            :data="tree"
            :props="treeProps"
            node-key="locationId"
            highlight-current
            default-expand-all
            :expand-on-click-node="false"
            :filter-node-method="filterNode"
            class="loc-tree"
            @node-click="handleNodeClick"
          >
            <template #default="{ data }">
              <div class="tree-node">
                <span class="node-code">{{ data.locationCode }}</span>
                <span class="node-name">{{ data.locationName }}</span>
                <span class="node-type">{{ typeLabel(data.locationType) }}</span>
              </div>
            </template>
          </el-tree>

          <div v-if="!tree.length" class="pane-empty">
            <el-icon><Files /></el-icon>
            <p>还没有位置，先建厂区/楼栋/线体</p>
          </div>
        </el-scrollbar>

        <footer class="pane-foot">
          <el-icon><Postcard /></el-icon>
          <span>位置码即二维码内容，建议不可变</span>
        </footer>
      </aside>

      <!-- ===================== 右侧内容 ===================== -->
      <main class="loc-main">
        <!-- 位置详情 -->
        <section v-if="selected" class="eq-card detail-card eq-rise" key="detail">
          <div class="detail-head">
            <div class="detail-id">
              <div class="detail-name">{{ selected.locationName }}</div>
              <div class="detail-tags">
                <span class="code-chip">{{ selected.locationCode }}</span>
                <span class="type-chip">{{ typeLabel(selected.locationType) }}</span>
                <span class="pill" :class="selected.status === '0' ? 'pill-1' : 'pill-0'">
                  {{ selected.status === '0' ? '启用' : '停用' }}
                </span>
              </div>
            </div>
            <div class="detail-actions">
              <el-button v-hasPermi="['equipment:location:add']" icon="Plus" @click="handleAdd(selected)">新增下级</el-button>
              <el-button v-hasPermi="['equipment:location:edit']" icon="EditPen" @click="handleEdit">编辑</el-button>
              <el-button v-hasPermi="['equipment:location:remove']" icon="Delete" class="danger-btn" @click="handleDelete">删除</el-button>
            </div>
          </div>

          <div class="detail-grid">
            <div class="grid-item">
              <span class="grid-label">层级路径</span>
              <span class="grid-value">{{ selected.locationName }}</span>
            </div>
            <div class="grid-item">
              <span class="grid-label">父级位置</span>
              <span class="grid-value">{{ parentName || '顶级节点' }}</span>
            </div>
            <div class="grid-item">
              <span class="grid-label">下辖资产</span>
              <span class="grid-value is-figure">{{ fmt(total) }} 台</span>
            </div>
            <div class="grid-item">
              <span class="grid-label">备注</span>
              <span class="grid-value is-muted">{{ selected.remark || '—' }}</span>
            </div>
          </div>
        </section>

        <!-- 未选中 -->
        <section v-else class="eq-card placeholder-card eq-rise">
          <div class="placeholder">
            <div class="placeholder-icon">
              <el-icon><Aim /></el-icon>
            </div>
            <h3>从左侧选择一个位置</h3>
            <p>选中节点后会列出该位置下已绑定的资产，便于核对与补录。</p>
            <div class="placeholder-steps">
              <span>建位置</span><i></i><span>贴位置码</span><i></i><span>扫码绑定资产</span>
            </div>
          </div>
        </section>

        <!-- 下辖资产 -->
        <section v-if="selected" class="eq-card asset-pane eq-rise" style="animation-delay: 60ms">
          <header class="card-head">
            <div class="card-head-left">
              <span class="card-title">该位置下的资产</span>
              <span class="card-count">{{ fmt(total) }} 台</span>
            </div>
            <div class="card-head-right">
              <el-button icon="RefreshRight" circle @click="getAssetList" />
            </div>
          </header>

          <el-table v-loading="loading" :data="assetList" row-key="assetId" :header-cell-style="{ background: 'transparent' }">
            <el-table-column label="资产编号" min-width="150">
              <template #default="{ row }">
                <span class="mono">{{ row.assetNo }}</span>
              </template>
            </el-table-column>
            <el-table-column label="资产信息" min-width="200">
              <template #default="{ row }">
                <div class="cell-strong">{{ row.assetDesc || '—' }}</div>
                <div class="cell-sub">{{ row.assetClassName || '未分类' }}<span v-if="row.modelSpec"> · {{ row.modelSpec }}</span></div>
              </template>
            </el-table-column>
            <el-table-column label="SAP 位置" min-width="150">
              <template #default="{ row }">
                <div class="cell-text">{{ row.sapLocationName || '—' }}</div>
                <div class="cell-sub">{{ row.sapLocationCode || '' }}</div>
              </template>
            </el-table-column>
            <el-table-column label="核对状态" width="130">
              <template #default="{ row }">
                <span class="pill" :class="'pill-' + (row.checkStatus || '0')">{{ statusLabel(row.checkStatus) }}</span>
              </template>
            </el-table-column>
            <template #empty>
              <div class="table-empty">
                <el-icon><Box /></el-icon>
                <p>该位置还没有绑定资产，扫码登记后会自动出现在这里</p>
              </div>
            </template>
          </el-table>

          <pagination
            v-show="total > 0"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            @pagination="getAssetList"
          />
        </section>
      </main>
    </div>

    <!-- ===================== 位置表单 ===================== -->
    <el-dialog v-model="open" :title="title" width="540px" append-to-body class="eq-dialog">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="dialog-form">
        <el-form-item label="上级位置">
          <el-tree-select
            v-model="form.parentId"
            :data="tree"
            :props="treeProps"
            value-key="locationId"
            check-strictly
            clearable
            filterable
            placeholder="不选则为顶级节点"
            class="tree-select-wide"
          />
        </el-form-item>
        <el-form-item label="位置编码" prop="locationCode">
          <el-input v-model="form.locationCode" placeholder="如 VN-QC1-A-L3-01，即二维码内容" />
        </el-form-item>
        <el-form-item label="位置名称" prop="locationName">
          <el-input v-model="form.locationName" placeholder="如 A 栋 3 楼层 1 号线体" />
        </el-form-item>
        <el-form-item label="位置类型" prop="locationType">
          <el-select v-model="form.locationType" class="full">
            <el-option v-for="item in LOCATION_TYPE" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio v-for="dict in sys_normal_disable" :key="dict.value" :value="dict.value">{{ dict.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="如：贴码位置、责任人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="EquipLocation">
import { listLocation, locationTreeSelect, getLocation, addLocation, updateLocation, delLocation } from '@/api/equipment/location'
import { listAsset } from '@/api/equipment/asset'

const { proxy } = getCurrentInstance()
const { sys_normal_disable } = useDict('sys_normal_disable')

const LOCATION_TYPE = [
  { value: '1', label: '厂区' },
  { value: '2', label: '楼栋' },
  { value: '3', label: '楼层' },
  { value: '4', label: '区域 / 线体' },
  { value: '5', label: '工位 / 机架' }
]

const CHECK_STATUS = [
  { value: '0', label: '未核对' },
  { value: '1', label: '已核对' },
  { value: '2', label: '盘亏' },
  { value: '3', label: '位置不符' }
]

const treeProps = { value: 'locationId', label: 'locationName', children: 'children' }

const tree = ref([])
const treeRef = ref(null)
const keyword = ref('')
const selected = ref(null)
const parentName = computed(() => {
  if (!selected.value || !selected.value.parentId) return ''
  const walk = list => {
    for (const node of list) {
      if (node.locationId === selected.value.parentId) return node.locationName
      if (node.children && node.children.length) {
        const hit = walk(node.children)
        if (hit) return hit
      }
    }
    return ''
  }
  return walk(tree.value)
})

const assetList = ref([])
const total = ref(0)
const loading = ref(false)

const open = ref(false)
const saving = ref(false)
const title = ref('')

const nodeCount = computed(() => {
  const count = list => list.reduce((acc, node) => acc + 1 + (node.children ? count(node.children) : 0), 0)
  return count(tree.value)
})

const data = reactive({
  queryParams: { pageNum: 1, pageSize: 10, locationId: undefined },
  form: {
    locationId: undefined,
    parentId: 0,
    locationCode: undefined,
    locationName: undefined,
    locationType: '4',
    orderNum: 1,
    status: '0',
    remark: undefined
  },
  rules: {
    locationCode: [
      { required: true, message: '位置编码不能为空', trigger: 'blur' },
      { max: 64, message: '长度不能超过 64 个字符', trigger: 'blur' }
    ],
    locationName: [{ required: true, message: '位置名称不能为空', trigger: 'blur' }]
  }
})

const { queryParams, form, rules } = toRefs(data)

function fmt(num) {
  if (num === null || num === undefined) return '0'
  return Number(num).toLocaleString('en-US')
}

function typeLabel(type) {
  const hit = LOCATION_TYPE.find(item => item.value === (type || '4'))
  return hit ? hit.label : '区域 / 线体'
}

function statusLabel(status) {
  const hit = CHECK_STATUS.find(item => item.value === (status || '0'))
  return hit ? hit.label : '未核对'
}

function filterNode(value, data) {
  if (!value) return true
  const text = String(value).toLowerCase()
  return (
    (data.locationName || '').toLowerCase().includes(text) ||
    (data.locationCode || '').toLowerCase().includes(text)
  )
}

watch(keyword, val => {
  treeRef.value && treeRef.value.filter(val)
})

/** 位置树 */
function loadTree() {
  locationTreeSelect().then(res => {
    tree.value = res.data || []
    if (selected.value) {
      const find = list => {
        for (const node of list) {
          if (node.locationId === selected.value.locationId) return node
          if (node.children && node.children.length) {
            const hit = find(node.children)
            if (hit) return hit
          }
        }
        return null
      }
      const hit = find(tree.value)
      if (hit) selected.value = hit
    }
  }).catch(() => {})
}

/** 选中节点 */
function handleNodeClick(data) {
  selected.value = data
  queryParams.value.locationId = data.locationId
  queryParams.value.pageNum = 1
  getAssetList()
}

/** 该位置下资产 */
function getAssetList() {
  if (!queryParams.value.locationId) return
  loading.value = true
  listAsset(queryParams.value).then(res => {
    assetList.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

function reset() {
  form.value = {
    locationId: undefined,
    parentId: 0,
    locationCode: undefined,
    locationName: undefined,
    locationType: '4',
    orderNum: 1,
    status: '0',
    remark: undefined
  }
  proxy.resetForm('formRef')
}

/** 新增（传父节点则新增下级） */
function handleAdd(parent) {
  reset()
  if (parent && parent.locationId) {
    form.value.parentId = parent.locationId
  }
  title.value = parent && parent.locationId ? '新增下级位置' : '新增位置'
  open.value = true
}

/** 编辑 */
function handleEdit() {
  reset()
  getLocation(selected.value.locationId).then(res => {
    form.value = { ...res.data }
    if (!form.value.parentId) form.value.parentId = 0
    title.value = '修改位置'
    open.value = true
  })
}

/** 保存 */
function submitForm() {
  proxy.$refs['formRef'].validate(valid => {
    if (!valid) return
    saving.value = true
    const payload = { ...form.value }
    // 顶级节点统一用 0，避免 parent_id 为 null 时树结构判定异常
    if (!payload.parentId) payload.parentId = 0
    const request = payload.locationId ? updateLocation(payload) : addLocation(payload)
    request.then(() => {
      proxy.$modal.msgSuccess(payload.locationId ? '修改成功' : '新增成功')
      open.value = false
      saving.value = false
      loadTree()
    }).catch(() => {
      saving.value = false
    })
  })
}

/** 删除 */
function handleDelete() {
  proxy.$modal.confirm(`确认删除位置「${selected.value.locationName}」？`).then(() => {
    return delLocation(selected.value.locationId)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    selected.value = null
    assetList.value = []
    total.value = 0
    queryParams.value.locationId = undefined
    loadTree()
  }).catch(() => {})
}

loadTree()
</script>

<style lang="scss" scoped>
@use "./index.scss";
</style>
