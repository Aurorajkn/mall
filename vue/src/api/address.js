import request from '@/utils/request'

/**
 * 获取地址列表
 * @returns {Promise<Array>} 地址列表
 */
export const getAddressList = () => {
  return request.get('/address/list')
}

/**
 * 保存地址
 * @param {Object} address 地址信息
 * @returns {Promise<Object>} 响应结果
 */
export const saveAddress = (address) => {
  return request.post('/address/save', address)
}

/**
 * 删除地址
 * @param {number} id 地址ID
 * @returns {Promise<Object>} 响应结果
 */
export const deleteAddress = (id) => {
  return request.post(`/address/delete/${id}`)
}

/**
 * 设置默认地址
 * @param {number} id 地址ID
 * @returns {Promise<Object>} 响应结果
 */
export const setDefaultAddress = (id) => {
  return request.post(`/address/setDefault/${id}`)
}
