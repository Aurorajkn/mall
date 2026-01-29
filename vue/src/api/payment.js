import request from '@/utils/request'

/**
 * 创建支付订单
 * @param {Object} request 创建支付请求参数
 * @returns {Promise<Object>} 响应结果
 */
export const createPayment = (request) => {
  return request.post('/payment/create', request)
}

/**
 * 查询支付状态
 * @param {string} orderSn 订单编号
 * @returns {Promise<Object>} 支付状态信息
 */
export const queryPaymentStatus = (orderSn) => {
  return request.get(`/payment/status/${orderSn}`)
}

/**
 * 模拟支付成功
 * @param {string} orderSn 订单编号
 * @returns {Promise<Object>} 响应结果
 */
export const mockPaymentSuccess = (orderSn) => {
  return request.post(`/payment/mock-success/${orderSn}`)
}