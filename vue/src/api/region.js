import request from '@/utils/request'

/**
 * 获取省份列表
 * @returns {Promise<Array>} 省份列表
 */
export const getProvinces = () => {
  return request.get('/region/provinces')
}

/**
 * 获取城市列表
 * @param {string} provinceId 省份ID
 * @returns {Promise<Array>} 城市列表
 */
export const getCities = (provinceId) => {
  return request.get(`/region/cities/${provinceId}`)
}

/**
 * 获取区县列表
 * @param {string} cityId 城市ID
 * @returns {Promise<Array>} 区县列表
 */
export const getAreas = (cityId) => {
  return request.get(`/region/areas/${cityId}`)
}