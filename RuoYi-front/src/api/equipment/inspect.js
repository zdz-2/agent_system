import request from '@/utils/request'

// 点检标准列表
export function listInspectItem(query) {
  return request({
    url: '/equipment/inspectItem/list',
    method: 'get',
    params: query
  })
}

// 点检标准详情
export function getInspectItem(itemId) {
  return request({
    url: '/equipment/inspectItem/' + itemId,
    method: 'get'
  })
}

// 新增点检标准
export function addInspectItem(data) {
  return request({
    url: '/equipment/inspectItem',
    method: 'post',
    data: data
  })
}

// 修改点检标准
export function updateInspectItem(data) {
  return request({
    url: '/equipment/inspectItem',
    method: 'put',
    data: data
  })
}

// 删除点检标准
export function delInspectItem(itemIds) {
  return request({
    url: '/equipment/inspectItem/' + itemIds,
    method: 'delete'
  })
}

// 点检记录列表
export function listInspectRecord(query) {
  return request({
    url: '/equipment/inspectRecord/list',
    method: 'get',
    params: query
  })
}

// 点检记录统计
export function getInspectStats() {
  return request({
    url: '/equipment/inspectRecord/stats',
    method: 'get'
  })
}

// 点检记录详情
export function getInspectRecord(recordId) {
  return request({
    url: '/equipment/inspectRecord/' + recordId,
    method: 'get'
  })
}
