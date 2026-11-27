import request from '@/utils/request'

export function listActivity(query) {
  return request({
    url: '/system/activity/list',
    method: 'get',
    params: query
  })
}

export function getActivity(activityId) {
  return request({
    url: '/system/activity/' + activityId,
    method: 'get'
  })
}

export function signupActivity(data) {
  return request({
    url: '/system/signup',
    method: 'post',
    data: data
  })
}

export function listActivitySignup(query) {
  return request({
    url: '/system/signup/list',
    method: 'get',
    params: query
  })
}

/**
 * App端查询我的报名记录
 */
export function listMySignup(userId, query) {
  return request({
    url: '/system/signup/app/list/' + userId,
    method: 'get',
    params: query
  })
}