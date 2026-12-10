import jsQR from 'jsqr'

/**
 * 手机端扫码工具
 *
 * 1) normalizeAssetCode：把扫码得到的原始文本清洗成资产编号
 *    - 兼容纯编号：001603000003-0000
 *    - 兼容带前缀：ASSET:001603000003-0000 / EQ-001603000003-0000
 *    - 兼容网址：http://ip/m/device?code=001603000003-0000
 *    - 兼容全角字符与首尾空白 / 换行
 * 2) createScanner：摄像头取景 + 逐帧解码，优先用浏览器原生 BarcodeDetector，
 *    不支持时退回 jsQR（iOS Safari 走这条）
 */

/** 全角转半角，并去掉零宽字符 */
function toHalfWidth(text) {
  return text
    .replace(/[\uFF01-\uFF5E]/g, ch => String.fromCharCode(ch.charCodeAt(0) - 0xfee0))
    .replace(/\u3000/g, ' ')
    .replace(/[\u200B-\u200D\uFEFF]/g, '')
}

/** 从扫码文本里取出资产编号 */
export function normalizeAssetCode(raw) {
  if (!raw) return ''
  let text = toHalfWidth(String(raw)).trim()
  if (!text) return ''

  // 网址形态：优先取 code / assetNo / asset_no 参数
  if (/^https?:\/\//i.test(text)) {
    try {
      const url = new URL(text)
      const keys = ['code', 'assetNo', 'asset_no', 'no', 'asset']
      for (const key of keys) {
        const val = url.searchParams.get(key)
        if (val) {
          text = val
          break
        }
      }
      if (text === String(raw).trim()) {
        // 没有参数则取最后一段路径
        const seg = url.pathname.split('/').filter(Boolean).pop()
        if (seg) text = seg
      }
    } catch (e) {
      // 非法 URL 当作普通文本继续处理
    }
  }

  // 去掉常见前缀：ASSET: / EQ: / SN: / 编号:
  text = text.replace(/^\s*(asset|eq|sn|code|no|编号|资产编号)\s*[:：=\-]\s*/i, '').trim()

  // 命中「主编号-子编号」或纯数字编号时直接返回
  const strict = text.match(/\d{6,}[-_]\d{1,6}/)
  if (strict) return strict[0].replace('_', '-')

  const digits = text.match(/\d{6,}/)
  if (digits) return digits[0]

  return text
}

/** 浏览器是否具备摄像头调用条件 */
export function cameraSupport() {
  const secure = window.isSecureContext || location.hostname === 'localhost' || location.hostname === '127.0.0.1'
  return Boolean(navigator.mediaDevices?.getUserMedia) && secure
}

/** 用图片文件解码（相册兜底） */
export function decodeImageFile(file) {
  return new Promise((resolve, reject) => {
    const url = URL.createObjectURL(file)
    const img = new Image()
    img.onload = () => {
      try {
        const max = 1800
        const scale = Math.min(1, max / Math.max(img.width, img.height))
        const canvas = document.createElement('canvas')
        canvas.width = Math.round(img.width * scale)
        canvas.height = Math.round(img.height * scale)
        const ctx = canvas.getContext('2d')
        ctx.drawImage(img, 0, 0, canvas.width, canvas.height)
        const data = ctx.getImageData(0, 0, canvas.width, canvas.height)
        const hit = jsQR(data.data, canvas.width, canvas.height, { inversionAttempts: 'attemptBoth' })
        URL.revokeObjectURL(url)
        if (hit?.data) resolve(hit.data)
        else reject(new Error('no-qr'))
      } catch (e) {
        URL.revokeObjectURL(url)
        reject(e)
      }
    }
    img.onerror = () => {
      URL.revokeObjectURL(url)
      reject(new Error('bad-image'))
    }
    img.src = url
  })
}

/**
 * 打开摄像头并持续解码
 *
 * @param {HTMLVideoElement} video
 * @param {(text: string) => void} onDecoded 解码成功回调（只回调一次）
 * @param {(err: Error) => void} onError
 * @returns {Promise<{stop: () => void, setTorch: (on: boolean) => Promise<boolean>, torchable: boolean}>}
 */
export async function startScan(video, onDecoded, onError) {
  const stream = await navigator.mediaDevices.getUserMedia({
    audio: false,
    video: {
      facingMode: { ideal: 'environment' },
      width: { ideal: 1280 },
      height: { ideal: 720 },
      // 近距离对焦标签上的小二维码，不支持的机型会自动忽略
      advanced: [{ focusMode: 'continuous' }]
    }
  })

  video.srcObject = stream
  video.setAttribute('playsinline', 'true')
  video.muted = true
  await video.play().catch(() => {})

  const canvas = document.createElement('canvas')
  const ctx = canvas.getContext('2d', { willReadFrequently: true })

  let stopped = false
  let raf = 0
  let lastTry = 0
  let detector = null

  // 原生解码器（安卓 Chrome / Edge，速度快）
  try {
    if ('BarcodeDetector' in window) {
      const formats = await window.BarcodeDetector.getSupportedFormats()
      if (formats?.includes('qr_code')) detector = new window.BarcodeDetector({ formats: ['qr_code'] })
    }
  } catch (e) {
    detector = null
  }

  const stop = () => {
    stopped = true
    if (raf) cancelAnimationFrame(raf)
    stream.getTracks().forEach(t => t.stop())
    video.srcObject = null
  }

  const succeed = text => {
    if (stopped) return
    stop()
    // 现场嘈杂，靠震动确认已扫到
    try { navigator.vibrate?.(60) } catch (e) { /* 忽略 */ }
    onDecoded(text)
  }

  const tick = async now => {
    if (stopped) return
    raf = requestAnimationFrame(tick)

    // 约 10 帧/秒，兼顾识别率与手机发热
    if (now - lastTry < 90) return
    lastTry = now
    if (!video.videoWidth || video.readyState < 2) return

    try {
      if (detector) {
        const codes = await detector.detect(video)
        if (codes?.length) {
          succeed(codes[0].rawValue)
          return
        }
        return
      }

      const max = 640
      const scale = Math.min(1, max / Math.max(video.videoWidth, video.videoHeight))
      canvas.width = Math.round(video.videoWidth * scale)
      canvas.height = Math.round(video.videoHeight * scale)
      ctx.drawImage(video, 0, 0, canvas.width, canvas.height)
      const data = ctx.getImageData(0, 0, canvas.width, canvas.height)
      const hit = jsQR(data.data, canvas.width, canvas.height, { inversionAttempts: 'dontInvert' })
      if (hit?.data) succeed(hit.data)
    } catch (e) {
      // 单帧失败忽略，继续下一帧
    }
  }

  raf = requestAnimationFrame(tick)

  // 手电筒（部分安卓机支持）
  const track = stream.getVideoTracks()[0]
  const torchable = Boolean(track?.getCapabilities?.().torch)
  const setTorch = async on => {
    if (!torchable) return false
    try {
      await track.applyConstraints({ advanced: [{ torch: on }] })
      return true
    } catch (e) {
      return false
    }
  }

  return { stop, setTorch, torchable }
}
