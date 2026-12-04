import request from '@/utils/request'

// 查询位置列表
export function listLocation(query) {
  return request({
    url: '/equipment/location/list',
    method: 'get',
    params: query
  })
}

// 查询位置树
export function locationTreeSelect(query) {
  return request({
    url: '/equipment/location/treeselect',
    method: 'get',
    params: query
  })
}

// 查询位置详情
export function getLocation(locationId) {
  return request({
    url: '/equipment/location/' + locationId,
    method: 'get'
  })
}

// 按位置码查询（扫位置码后校验用）
export function getLocationByCode(locationCode) {
  return request({
    url: '/equipment/location/code/' + locationCode,
    method: 'get'
  })
}

// 新增位置
export function addLocation(data) {
  return request({
    url: '/equipment/location',
    method: 'post',
    data: data
  })
}

// 修改位置
export function updateLocation(data) {
  return request({
    url: '/equipment/location',
    method: 'put',
    data: data
  })
}

// 删除位置
export function delLocation(locationId) {
  return request({
    url: '/equipment/location/' + locationId,
    method: 'delete'
  })
}
