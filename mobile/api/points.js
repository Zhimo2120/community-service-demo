import request from '@/utils/request'

export function exchangeGoods(data) {
  return request({
    url: '/system/points/exchange',
    method: 'post',
    data: data
  })
}