// src/api/category.js
import request from '@/utils/request' // 假设你封装了 axios

/**
 * 获取商品分类树形结构
 * 后端接口地址：/product/category/list/tree
 */
export function getCategoryTree() {
  return request({
    url: '/product/category/list/tree',
    method: 'get'
  })
}