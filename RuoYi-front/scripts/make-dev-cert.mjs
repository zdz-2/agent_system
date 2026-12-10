/**
 * 生成手机端调试用的 HTTPS 自签证书
 *
 * 为什么需要：手机浏览器只在 https / localhost 下允许网页调用摄像头，
 * 用 http://内网IP 打开时 getUserMedia 会被直接拒绝（页面只能走拍照识别）。
 *
 * 用法：npm run dev:https（会自动先生成本证书）
 * 产物：certs/dev-key.pem、certs/dev-cert.pem
 *
 * 证书会把本机所有 IPv4 写进 subjectAltName，避免手机访问 IP 时提示"名称不匹配"。
 * 自签证书仍需在手机上点一次"继续访问"；想彻底免提示，可把 cert 装进手机受信任根证书。
 */
import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import selfsigned from 'selfsigned'

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const outDir = path.join(root, 'certs')

function localIPv4() {
  const list = []
  const ifaces = os.networkInterfaces()
  for (const name of Object.keys(ifaces)) {
    for (const item of ifaces[name] || []) {
      if (item.family === 'IPv4' && !item.internal) list.push(item.address)
    }
  }
  return [...new Set(list)]
}

const ips = localIPv4()
const altNames = [
  { type: 2, value: 'localhost' },
  { type: 7, ip: '127.0.0.1' },
  ...ips.map(ip => ({ type: 7, ip }))
]

const pems = await selfsigned.generate(
  [{ name: 'commonName', value: 'te-equipment-dev' }],
  {
    days: 3650,
    keySize: 2048,
    algorithm: 'sha256',
    extensions: [
      { name: 'basicConstraints', cA: true },
      { name: 'subjectAltName', altNames }
    ]
  }
)

fs.mkdirSync(outDir, { recursive: true })
fs.writeFileSync(path.join(outDir, 'dev-key.pem'), pems.private)
fs.writeFileSync(path.join(outDir, 'dev-cert.pem'), pems.cert)

console.log('[cert] generated for: localhost, 127.0.0.1' + (ips.length ? ', ' + ips.join(', ') : ''))

// 回读证书，确认 IP 真的进了 SAN（否则手机仍会提示名称不匹配）
try {
  const { X509Certificate } = await import('node:crypto')
  const info = new X509Certificate(pems.cert)
  console.log('[cert] SAN: ' + String(info.subjectAltName || '').split('\n').join(', '))
} catch (e) {
  console.log('[cert] SAN check skipped: ' + e.message)
}

console.log('[cert] output: certs/dev-cert.pem, certs/dev-key.pem')
console.log('[cert] 手机访问 https://<上面任一 IP>，首次提示不安全时点「继续访问」')
