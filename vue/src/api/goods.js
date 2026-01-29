import request from '@/utils/request'

export function getProductList(params) {
  return request({
    url: '/product/list',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/product/${id}`,
    method: 'get'
  })
}

// 获取首页轮播图
export function getHomeBanners() {
  return request({
    url: '/home/advertise/list',
    method: 'get'
  })
}