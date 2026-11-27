import request from '@/utils/request'

export function listItem(query) {
  return request({
    url: '/system/item/app/list',
    method: 'get',
    params: query
  })
}
export function getItem(itemId) {
  return request({
    url: '/system/item/app/' + itemId,
    method: 'get'
  })
}