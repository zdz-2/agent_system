import request from '@/utils/request'

// 扫码查询：按资产码查询当前位置（兼容 全码 / 主编号 / 主+子拼接）
export function scanQuery(code) {
  return request({
    url: '/equipment/scan/query',
    method: 'get',
    params: { code }
  })
}

// 扫码提交盘点结果
export function scanSubmit(data) {
  return request({
    url: '/equipment/scan/submit',
    method: 'post',
    data: data
  })
}

// 管理员确认位置变更
export function scanConfirm(data) {
  return request({
    url: '/equipment/scan/confirm',
    method: 'post',
    data: data
  })
}
