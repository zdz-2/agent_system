import request from '@/utils/request'

// 维修工单列表
export function listRepairOrder(query) {
  return request({
    url: '/equipment/repair/list',
    method: 'get',
    params: query
  })
}

// 工单统计
export function getRepairStats() {
  return request({
    url: '/equipment/repair/stats',
    method: 'get'
  })
}

// 工单详情
export function getRepairOrder(orderId) {
  return request({
    url: '/equipment/repair/' + orderId,
    method: 'get'
  })
}

// 接单
export function acceptRepairOrder(orderId) {
  return request({
    url: '/equipment/repair/' + orderId + '/accept',
    method: 'post'
  })
}

// 完工提交
export function finishRepairOrder(orderId, data) {
  return request({
    url: '/equipment/repair/' + orderId + '/finish',
    method: 'post',
    data: data
  })
}
