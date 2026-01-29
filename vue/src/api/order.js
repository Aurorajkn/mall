import request from '@/utils/request'

/**
 * 提交订单
 * @param {Object} orderInfo 订单信息
 * @returns {Promise<Object>} 响应结果
 */
export const submitOrder = (orderInfo) => {
  return request.post('/order/add', orderInfo)
}

/**
 * 获取订单列表
 * @returns {Promise<Array>} 订单列表
 */
export const getOrderList = () => {
  return request.get('/order/list')
}

/**
 * 获取订单详情
 * @param {number} orderId 订单ID
 * @returns {Promise<Object>} 订单详情
 */
export const getOrderDetail = (orderId) => {
  return request.get(`/order/detail/${orderId}`)
}

/**
 * 获取各状态订单数量
 * @returns {Promise<Array>} 各状态订单数量
 */
export const getOrderStatusCount = () => {
  return request.get('/order/num')
}

/**
 * 确认收货
 * @param {number} orderId 订单ID
 * @returns {Promise<Object>} 响应结果
 */
export const confirmReceive = (orderId) => {
  return request.post(`/order/confirm-receive/${orderId}`)
}
