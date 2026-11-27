import request from '@/utils/request'

// 查询按时积分发放列表
export function listRule(query) {
  return request({
    url: '/system/rule/list',
    method: 'get',
    params: query
  })
}

// 查询按时积分发放详细
export function getRule(ruleId) {
  return request({
    url: '/system/rule/' + ruleId,
    method: 'get'
  })
}

// 新增按时积分发放
export function addRule(data) {
  return request({
    url: '/system/rule',
    method: 'post',
    data: data
  })
}

// 修改按时积分发放
export function updateRule(data) {
  return request({
    url: '/system/rule',
    method: 'put',
    data: data
  })
}

// 删除按时积分发放
export function delRule(ruleId) {
  return request({
    url: '/system/rule/' + ruleId,
    method: 'delete'
  })
}
