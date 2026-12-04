import request from '@/utils/request'

// 查询资产台账列表
export function listAsset(query) {
  return request({
    url: '/equipment/asset/list',
    method: 'get',
    params: query
  })
}

// 查询资产台账总览统计
export function getAssetStats() {
  return request({
    url: '/equipment/asset/stats',
    method: 'get'
  })
}

// 查询工厂 / 保管部门下拉选项
export function getAssetOptions() {
  return request({
    url: '/equipment/asset/options',
    method: 'get'
  })
}

// 查询资产详情
export function getAsset(assetId) {
  return request({
    url: '/equipment/asset/' + assetId,
    method: 'get'
  })
}

// 修改资产（仅本地维护字段：位置、备注）
export function updateAsset(data) {
  return request({
    url: '/equipment/asset',
    method: 'put',
    data: data
  })
}
