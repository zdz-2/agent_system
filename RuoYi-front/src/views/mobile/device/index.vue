<template>
  <div class="m-app">
    <header class="m-top">
      <div class="m-brand">
        <span class="dot"></span>
        <span>{{ tr('brand') }}</span>
      </div>
      <div class="m-lang">
        <button v-for="l in LANGS" :key="l.code" :class="{ on: lang === l.code }" @click="setLang(l.code)">
          {{ l.label }}
        </button>
      </div>
    </header>

    <nav class="m-tabs">
      <button :class="{ on: tab === 'check' }" @click="tab = 'check'">{{ tr('tabCheck') }}</button>
      <button :class="{ on: tab === 'repair' }" @click="openRepair">{{ tr('tabRepair') }}</button>
    </nav>

    <!-- ================= 点检 ================= -->
    <section v-if="tab === 'check'" class="m-section">
      <div v-if="!device" class="m-card m-scan">
        <h2>{{ tr('scanTitle') }}</h2>
        <p class="hint">{{ tr('scanHint') }}</p>

        <button class="m-btn primary scan-open" @click="primaryScan">
          <span v-if="camReady" class="scan-ico"></span>
          {{ camReady ? tr('openCamera') : tr('shootScan') }}
        </button>
        <input ref="pickRef" type="file" accept="image/*" hidden @change="onScanImage" />

        <div v-if="!camReady" class="scan-https">
          <p class="s-h">{{ tr('httpsWhy') }}</p>
          <p class="s-p">{{ tr('httpsHow') }}</p>
          <a :href="httpsUrl" class="s-link">{{ httpsUrl }}</a>
          <p v-if="isDev" class="s-cmd">npm run dev:https</p>
        </div>

        <p class="scan-split">{{ tr('orManual') }}</p>

        <input v-model="code" class="m-input" :placeholder="tr('codePlaceholder')" @keyup.enter="loadDevice()" />
        <div class="scan-row">
          <button class="m-btn primary" :disabled="loading" @click="loadDevice()">{{ tr('query') }}</button>
          <label class="m-btn ghost file-btn">
            <input type="file" accept="image/*" hidden @change="onScanImage" />
            {{ tr('fromAlbum') }}
          </label>
        </div>
        <p v-if="errMsg" class="m-err">{{ errMsg }}</p>
        <p class="scan-note">{{ tr('scanNote') }}</p>
      </div>

      <template v-else>
        <p v-if="errMsg" class="m-err m-err-top">{{ errMsg }}</p>
        <div class="m-device">
          <p class="d-eyebrow">{{ device.assetClassName }} · {{ device.plant }}</p>
          <h1 class="d-name">{{ assetName }}</h1>
          <p class="d-no">{{ device.assetNo }}</p>
          <div class="d-chips">
            <span class="chip" :class="device.devStatus === '1' ? 'is-bad' : 'is-ok'">{{ statusText }}</span>
            <span v-if="device.openOrderNo" class="chip is-warn">{{ tr('orderNo') }} {{ device.openOrderNo }}</span>
          </div>

          <!-- 扫码的核心目的：一眼看到设备在哪 -->
          <div class="d-loc">
            <p class="d-loc-label">{{ tr('location') }}</p>
            <p class="d-loc-path">{{ device.locationPath || tr('noLocation') }}</p>
            <div v-if="locCrumbs.length" class="d-loc-crumbs">
              <span v-for="(c, i) in locCrumbs" :key="i">{{ c }}</span>
            </div>
            <div class="d-loc-foot">
              <span>{{ tr('keeper') }} {{ device.keeperName || device.keeperDeptName || '—' }}</span>
              <button class="d-loc-rescan" @click="openScanner">{{ tr('rescan') }}</button>
            </div>
          </div>

          <div class="d-meta">
            <div><span>{{ tr('model') }}</span><b>{{ device.modelSpec || '—' }}</b></div>
            <div><span>{{ tr('lastCheck') }}</span><b>{{ device.lastInspectTime || tr('neverChecked') }}</b></div>
          </div>
        </div>

        <div v-if="doneInfo" class="m-card m-result" :class="{ bad: doneInfo.bad }">
          <div class="r-icon">{{ doneInfo.bad ? '!' : '✓' }}</div>
          <h3>{{ doneInfo.bad ? tr('resultBad') : tr('resultOk') }}</h3>
          <p v-if="doneInfo.orderNo">{{ tr('orderNo') }}：<b>{{ doneInfo.orderNo }}</b></p>
          <button class="m-btn ghost" @click="resetScan">{{ tr('continueScan') }}</button>        </div>

        <template v-else>
          <div v-if="!items.length" class="m-card m-empty">{{ tr('noItems') }}</div>

          <div v-else class="m-card">
            <h3 class="c-title">{{ tr('itemsTitle') }}<span class="c-count">{{ items.length }}</span></h3>
            <p class="hint">{{ tr('itemsHint') }}</p>

            <div v-for="(item, idx) in items" :key="item.itemId" class="m-item">
              <div class="i-head">
                <span class="i-idx">{{ idx + 1 }}</span>
                <div class="i-name">
                  <p class="i-zh">{{ pickText(item, 'item') }}</p>
                  <p v-if="item.itemEn || item.itemVi" class="i-tr">{{ item.itemEn }}<span v-if="item.itemVi"> · {{ item.itemVi }}</span></p>
                </div>
              </div>

              <div v-if="item.inputType === '1'" class="i-num">
                <input
                  v-model="answers[item.itemId].value"
                  type="number"
                  inputmode="decimal"
                  :placeholder="tr('valuePlaceholder')"
                  class="num-input"
                  :class="{ ng: isOutOfRange(item) }"
                />
                <span class="num-unit">{{ item.unit }}</span>
                <span class="num-range">{{ tr('standard') }} {{ item.minVal ?? '—' }} ~ {{ item.maxVal ?? '—' }}</span>
              </div>

              <div v-else class="i-toggle">
                <button
                  :class="{ ok: answers[item.itemId].result === '0' }"
                  @click="answers[item.itemId].result = '0'"
                >{{ tr('normal') }}</button>
                <button
                  :class="{ ng: answers[item.itemId].result === '1' }"
                  @click="answers[item.itemId].result = '1'"
                >{{ tr('abnormal') }}</button>
              </div>
            </div>
          </div>

          <div v-if="items.length" class="m-card">
            <h3 class="c-title">{{ tr('photos') }}</h3>
            <div class="m-photos">
              <div v-for="(p, i) in photos" :key="i" class="thumb">
                <img :src="fullUrl(p)" alt="" />
                <button class="del" @click="photos.splice(i, 1)">×</button>
              </div>
              <label class="add">
                <input type="file" accept="image/*" capture="environment" hidden @change="onPhoto" />
                <span class="plus">+</span>
                <span class="cap">{{ tr('takePhoto') }}</span>
              </label>
            </div>

            <h3 class="c-title mt">{{ tr('remark') }}</h3>
            <textarea v-model="remark" class="m-textarea" :placeholder="tr('remarkPlaceholder')" />
          </div>

          <div v-if="items.length" class="m-footer">
            <button class="m-btn primary wide" :disabled="submitting" @click="submit">
              {{ submitting ? tr('submitting') : tr('submit') }}
            </button>
          </div>
        </template>
      </template>
    </section>

    <!-- ================= 维修 ================= -->
    <section v-else class="m-section">
      <div class="m-card">
        <h3 class="c-title">{{ tr('ordersTitle') }}<span class="c-count">{{ orders.length }}</span></h3>
        <p v-if="!orders.length" class="m-empty-text">{{ tr('ordersEmpty') }}</p>

        <div v-for="o in orders" :key="o.orderId" class="m-order">
          <div class="o-head">
            <span class="o-no">{{ o.orderNo }}</span>
            <span class="chip" :class="o.status === '0' ? 'is-warn' : 'is-ok'">{{ orderStatus(o.status) }}</span>
          </div>
          <p class="o-asset">{{ o.assetName }}<i>{{ o.assetNo }}</i></p>
          <p class="o-fault">{{ o.faultDesc }}</p>
          <p class="o-sub">{{ o.locationPath || '' }} · {{ o.reportTime }}</p>

          <div class="o-actions">
            <button v-if="o.status === '0'" class="m-btn small" @click="accept(o)">{{ tr('accept') }}</button>
            <button v-if="o.status !== '2'" class="m-btn small ghost" @click="openFinish(o)">{{ tr('finish') }}</button>
          </div>

          <div v-if="finishing && finishing.orderId === o.orderId" class="o-finish">
            <textarea v-model="finishForm.solution" class="m-textarea" :placeholder="tr('solutionPlaceholder')" />
            <div class="m-photos">
              <div v-for="(p, i) in finishForm.afterPhotos" :key="i" class="thumb">
                <img :src="fullUrl(p)" alt="" />
                <button class="del" @click="finishForm.afterPhotos.splice(i, 1)">×</button>
              </div>
              <label class="add">
                <input type="file" accept="image/*" capture="environment" hidden @change="onAfterPhoto" />
                <span class="plus">+</span>
                <span class="cap">{{ tr('afterPhotos') }}</span>
              </label>
            </div>
            <div class="o-finish-actions">
              <button class="m-btn small ghost" @click="finishing = null">{{ tr('cancel') }}</button>
              <button class="m-btn small" :disabled="finishLoading" @click="submitFinish">{{ tr('confirmFinish') }}</button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ================= 摄像头扫码层 ================= -->
    <div v-if="scanning" class="m-scanner">
      <video ref="videoRef" class="scan-video" playsinline muted autoplay></video>
      <div class="scan-mask">
        <div class="scan-window">
          <i class="c tl"></i><i class="c tr"></i><i class="c bl"></i><i class="c br"></i>
          <div class="scan-line"></div>
        </div>
        <p class="scan-tip">{{ scanTip }}</p>
        <p class="scan-code" v-if="code">{{ code }}</p>
      </div>

      <div class="scan-bar">
        <button class="scan-btn" @click="toggleTorch">{{ torching ? tr('torchOff') : tr('torchOn') }}</button>
        <label class="scan-btn">
          <input type="file" accept="image/*" hidden @change="onScanImage" />
          {{ tr('fromAlbum') }}
        </label>
        <button class="scan-btn close" @click="closeScanner">{{ tr('cancel') }}</button>
      </div>
      <p v-if="scanErr" class="scan-err">{{ scanErr }}</p>
    </div>
  </div>
</template>

<script setup name="MobileDevice">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'
import { LANGS, pick, t } from '../lang'
import { cameraSupport, decodeImageFile, normalizeAssetCode, startScan } from '../scan'
import { appGetDevice, appSubmitInspect, appListOrders, appAcceptOrder, appFinishOrder } from '@/api/equipment/app'

const route = useRoute()

const lang = ref(localStorage.getItem('m_lang') || 'zh')
const tab = ref('check')
const code = ref(route.query.code || '')
const device = ref(null)
const items = ref([])
const answers = ref({})
const photos = ref([])
const remark = ref('')
const loading = ref(false)
const submitting = ref(false)
const errMsg = ref('')
const doneInfo = ref(null)

const orders = ref([])
const finishing = ref(null)
const finishLoading = ref(false)
const finishForm = reactive({ solution: '', afterPhotos: [] })

const scanning = ref(false)
const scanErr = ref('')
const scanTip = ref('')
const torching = ref(false)
const videoRef = ref(null)
const pickRef = ref(null)
/** 内网 http 页面浏览器会禁掉 getUserMedia，此时改走「拍照识别」 */
const camReady = cameraSupport()
const isDev = import.meta.env.DEV
/** 当前页面的 https 版本地址，方便直接点过去用实时扫码 */
const httpsUrl = computed(() => {
  if (typeof window === 'undefined') return ''
  const u = new URL(window.location.href)
  u.protocol = 'https:'
  if (u.port === '80') u.port = ''
  return u.origin + '/m/device'
})
let scanner = null

/** 主按钮：能用摄像头就实时扫，不能就调系统相机拍照后解码 */
function primaryScan() {
  if (camReady) openScanner()
  else pickRef.value?.click()
}

const tr = key => t(lang.value, key)
const assetName = computed(() => pick(lang.value, device.value || {}, 'name'))

/** 位置路径按「-」拆成面包屑，例如 5E栋-2F SMT车间-BU23-越南兰州 */
const locCrumbs = computed(() => {
  const path = device.value?.locationPath
  if (!path || path === '—') return []
  return path.split(/[-—/|]/).map(s => s.trim()).filter(Boolean)
})

const statusText = computed(() => {
  const s = device.value?.devStatus
  if (s === '1') return lang.value === 'zh' ? '待修' : lang.value === 'vi' ? 'Chờ sửa' : 'Repairing'
  if (s === '2') return lang.value === 'zh' ? '停用' : lang.value === 'vi' ? 'Ngừng dùng' : 'Disabled'
  return lang.value === 'zh' ? '正常' : lang.value === 'vi' ? 'Bình thường' : 'Normal'
})

function pickText(row, base) {
  // 点检项的字段是 itemZh / itemEn / itemVi
  const suffix = lang.value === 'vi' ? 'Vi' : lang.value === 'en' ? 'En' : 'Zh'
  return row[base + suffix] || row[base + 'Zh'] || '—'
}

function fullUrl(p) {
  if (!p) return ''
  return p.startsWith('http') ? p : import.meta.env.VITE_APP_BASE_API + p
}

function setLang(l) {
  lang.value = l
  localStorage.setItem('m_lang', l)
}

function initAnswers(list) {
  const map = {}
  list.forEach(i => {
    map[i.itemId] = { itemId: i.itemId, result: '0', value: null }
  })
  answers.value = map
}

function loadDevice(raw) {
  const c = typeof raw === 'string' ? raw.trim() : (code.value || '').trim()
  if (!c) {
    errMsg.value = tr('needCode')
    return
  }
  loading.value = true
  errMsg.value = ''
  appGetDevice(c).then(res => {
    const data = res.data
    if (!data || !data.found) {
      errMsg.value = data?.message || tr('notFound')
      device.value = null
      loading.value = false
      return
    }
    device.value = data
    items.value = data.items || []
    initAnswers(items.value)
    photos.value = []
    remark.value = ''
    doneInfo.value = null
    loading.value = false
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }).catch(() => { loading.value = false })
}

/* ---------------- 摄像头扫码 ---------------- */

function openScanner() {
  errMsg.value = ''
  scanErr.value = ''
  if (!cameraSupport()) {
    errMsg.value = tr('needHttps')
    return
  }
  scanning.value = true
  scanTip.value = tr('scanTip')
  torching.value = false

  nextTick(async () => {
    try {
      scanner = await startScan(videoRef.value, onDecoded, () => {})
    } catch (err) {
      const name = err?.name || ''
      if (name === 'NotAllowedError' || name === 'SecurityError') scanErr.value = tr('camDenied')
      else if (name === 'NotFoundError' || name === 'DevicesNotFoundError') scanErr.value = tr('camNotFound')
      else if (name === 'NotReadableError') scanErr.value = tr('camBusy')
      else scanErr.value = tr('camFail')
      scanning.value = false
    }
  })
}

function onDecoded(text) {
  const parsed = normalizeAssetCode(text)
  closeScanner()
  if (!parsed || !/\d/.test(parsed)) {
    errMsg.value = tr('notDeviceQr')
    return
  }
  code.value = parsed
  loadDevice(parsed)
}

function closeScanner() {
  if (scanner) {
    try { scanner.stop() } catch (e) { /* 忽略 */ }
    scanner = null
  }
  scanning.value = false
  torching.value = false
}

async function toggleTorch() {
  if (!scanner?.torchable) {
    scanErr.value = tr('noTorch')
    return
  }
  const ok = await scanner.setTorch(!torching.value)
  if (ok) torching.value = !torching.value
}

/** 相册选图兜底：没有摄像头 / 无 HTTPS 时也能识别 */
async function onScanImage(e) {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file) return
  scanErr.value = ''
  try {
    const text = await decodeImageFile(file)
    onDecoded(text)
  } catch (err) {
    const msg = tr('albumFail')
    if (scanning.value) scanErr.value = msg
    else errMsg.value = msg
  }
}

onBeforeUnmount(closeScanner)

function isOutOfRange(item) {
  const v = answers.value[item.itemId]?.value
  if (v === null || v === undefined || v === '') return false
  const num = Number(v)
  if (Number.isNaN(num)) return true
  if (item.minVal !== null && item.minVal !== undefined && num < Number(item.minVal)) return true
  if (item.maxVal !== null && item.maxVal !== undefined && num > Number(item.maxVal)) return true
  return false
}

function upload(file) {
  const fd = new FormData()
  fd.append('file', file)
  // 不手动指定 Content-Type，交给浏览器自动带上 multipart boundary
  return request({ url: '/common/upload', method: 'post', data: fd, headers: { repeatSubmit: false } })
}

function compress(file) {
  return new Promise(resolve => {
    const reader = new FileReader()
    reader.onload = () => {
      const img = new Image()
      img.onload = () => {
        const max = 1280
        let { width, height } = img
        if (width > max || height > max) {
          const scale = max / Math.max(width, height)
          width = Math.round(width * scale)
          height = Math.round(height * scale)
        }
        const canvas = document.createElement('canvas')
        canvas.width = width
        canvas.height = height
        canvas.getContext('2d').drawImage(img, 0, 0, width, height)
        canvas.toBlob(blob => resolve(new File([blob], file.name, { type: 'image/jpeg' })), 'image/jpeg', 0.8)
      }
      img.src = reader.result
    }
    reader.readAsDataURL(file)
  })
}

async function onPhoto(e) {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file) return
  try {
    const small = await compress(file)
    const res = await upload(small)
    if (res.code === 200) photos.value.push(res.url)
    else errMsg.value = res.msg || tr('uploadFail')
  } catch (err) {
    errMsg.value = tr('uploadFail')
  }
}

async function onAfterPhoto(e) {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file) return
  try {
    const small = await compress(file)
    const res = await upload(small)
    if (res.code === 200) finishForm.afterPhotos.push(res.url)
  } catch (err) {
    errMsg.value = tr('uploadFail')
  }
}

function submit() {
  for (const item of items.value) {
    const a = answers.value[item.itemId]
    if (item.inputType === '1') {
      if (a.value === null || a.value === undefined || a.value === '') {
        errMsg.value = tr('needValue') + pickText(item, 'item')
        return
      }
    }
  }
  submitting.value = true
  errMsg.value = ''
  const payload = {
    assetNo: device.value.assetNo,
    answers: items.value.map(i => ({
      itemId: i.itemId,
      result: answers.value[i.itemId].result,
      value: i.inputType === '1' ? answers.value[i.itemId].value : null
    })),
    photos: photos.value,
    remark: remark.value,
    terminal: navigator.userAgent
  }
  appSubmitInspect(payload).then(res => {
    const data = res.data || {}
    doneInfo.value = { bad: data.lastInspectResult === '1', orderNo: data.orderNo, message: data.message }
    submitting.value = false
  }).catch(() => { submitting.value = false })
}

function resetScan() {
  device.value = null
  items.value = []
  answers.value = {}
  photos.value = []
  remark.value = ''
  doneInfo.value = null
  code.value = ''
  errMsg.value = ''
  if (cameraSupport()) nextTick(() => openScanner())
}

function openRepair() {
  tab.value = 'repair'
  appListOrders({ status: '' }).then(res => {
    orders.value = (res.data || []).filter(o => o.status !== '2')
  }).catch(() => {})
}

function orderStatus(s) {
  return s === '0' ? tr('waiting') : s === '1' ? tr('repairing') : tr('done')
}

function accept(o) {
  appAcceptOrder(o.orderId).then(() => {
    o.status = '1'
    o.repairer = 'me'
  }).catch(() => {})
}

function openFinish(o) {
  finishing.value = o
  finishForm.solution = ''
  finishForm.afterPhotos = []
}

function submitFinish() {
  if (!finishForm.solution.trim()) {
    errMsg.value = tr('solutionPlaceholder')
    return
  }
  finishLoading.value = true
  appFinishOrder(finishing.value.orderId, {
    solution: finishForm.solution,
    afterPhotos: finishForm.afterPhotos.join(',')
  }).then(() => {
    orders.value = orders.value.filter(x => x.orderId !== finishing.value.orderId)
    finishing.value = null
    finishLoading.value = false
  }).catch(() => { finishLoading.value = false })
}

onMounted(() => {
  if (code.value) loadDevice()
})</script>

<style lang="scss" scoped>
@use "./index.scss";
</style>
