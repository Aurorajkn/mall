import request from '@/utils/request'

// 添加收藏
export function addCollect(productId) {
  return request({
    url: `/collect/add/${productId}`,
    method: 'post'
  })
}

// 取消收藏
export function cancelCollect(productId) {
  return request({
    url: `/collect/delete/${productId}`,
    method: 'post'
  })
}

// 获取收藏列表
export function getCollectList(params) {
  return request({
    url: '/collect/list',
    method: 'get',
    params
  })
}

// 检查商品是否已收藏
export function checkCollect(productId) {
  return request({
    url: '/collect/check',
    method: 'get',
    params: {
      productId
    }
  })
}