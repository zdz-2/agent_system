import request from '@/utils/request'

// 查询盘点任务列表
export function listTask(query) {
  return request({
    url: '/equipment/task/list',
    method: 'get',
    params: query
  })
}

// 查询盘点任务详情
export function getTask(taskId) {
  return request({
    url: '/equipment/task/' + taskId,
    method: 'get'
  })
}

// 查询任务进度
export function getTaskProgress(taskId) {
  return request({
    url: '/equipment/task/progress/' + taskId,
    method: 'get'
  })
}

// 查询任务扫码记录
export function listTaskRecord(query) {
  return request({
    url: '/equipment/task/record/list',
    method: 'get',
    params: query
  })
}

// 查询任务范围内容未盘点资产（盘亏清单）
export function listUncheckedAsset(taskId) {
  return request({
    url: '/equipment/task/unchecked/' + taskId,
    method: 'get'
  })
}

// 新增盘点任务
export function addTask(data) {
  return request({
    url: '/equipment/task',
    method: 'post',
    data: data
  })
}

// 修改盘点任务
export function updateTask(data) {
  return request({
    url: '/equipment/task',
    method: 'put',
    data: data
  })
}

// 删除盘点任务
export function delTask(taskId) {
  return request({
    url: '/equipment/task/' + taskId,
    method: 'delete'
  })
}

// 结束盘点任务（未扫资产自动标记盘亏）
export function finishTask(taskId) {
  return request({
    url: '/equipment/task/finish/' + taskId,
    method: 'post'
  })
}
