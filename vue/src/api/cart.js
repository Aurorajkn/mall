import request from '@/utils/request'

/**
 * 获取购物车列表
 * @returns {Promise<Array>} 购物车列表
 */
export const getCartList = () => {
  return request.get('/cart/list')
}

/**
 * 添加商品到购物车
 * @param {Object} cartItem 购物车商品信息
 * @returns {Promise<Object>} 响应结果
 */
export const addToCart = (cartItem) => {
  return request.post('/cart/add', cartItem)
}

/**
 * 更新购物车商品数量
 * @param {number} id 购物车商品ID
 * @param {number} quantity 商品数量
 * @returns {Promise<Object>} 响应结果
 */
export const updateCartItemQuantity = (id, quantity) => {
  return request.post(`/cart/update/${id}?quantity=${quantity}`)
}

/**
 * 删除购物车商品
 * @param {number} id 购物车商品ID
 * @returns {Promise<Object>} 响应结果
 */
export const deleteCartItem = (id) => {
  return request.post(`/cart/delete/${id}`)
}
