import request from '@/utils/request'

// 扫码取设备与点检项
export function appGetDevice(code) {
  return request({
    url: '/equipment/app/device',
    method: 'get',
    params: { code: code }
  })
}

// 提交点检
export function appSubmitInspect(data) {
  return request({
    url: '/equipment/app/check',
    method: 'post',
    data: data
  })
}

// 未关闭维修工单
export function appListOrders(params) {
  return request({
    url: '/equipment/app/orders',
    method: 'get',
    params: params
  })
}

// 工单详情
export function appGetOrder(orderId) {
  return request({
    url: '/equipment/app/order/' + orderId,
    method: 'get'
  })
}

// 接单
export function appAcceptOrder(orderId) {
  return request({
    url: '/equipment/app/order/' + orderId + '/accept',
    method: 'post'
  })
}

// 完工
export function appFinishOrder(orderId, data) {
  return request({
    url: '/equipment/app/order/' + orderId + '/finish',
    method: 'post',
    data: data
  })
}
