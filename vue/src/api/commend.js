import request from '@/utils/request'

export function getCommendList(id) {
  return request({
    url: `/commend/${id}`,
    method: 'get'
  })
}

export function getCommendPage(id, params) {
  return request({
    url: `/commend/page/${id}`,
    method: 'get',
    params
  })
}

export function addCommend(commendData) {
  return request({
    url: '/commend/add',
    method: 'post',
    data: commendData
  })
}

// 添加调试函数，用于查看API返回的数据
export function debugCommendData(data) {
  console.log('商品评论数据:', data);
  return data;
}

// 分类相关API
export function getCategories() {
  return request({
    url: '/category',
    method: 'get'
  })
}

export function getLevelOneCategories() {
  return request({
    url: '/category/level1',
    method: 'get'
  })
}

export function getLevelTwoCategories(parentId) {
  return request({
    url: `/category/level2/${parentId}`,
    method: 'get'
  })
}