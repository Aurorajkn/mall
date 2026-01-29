import request from '@/utils/request'

/**
 * 获取用户信息
 * @returns {Promise<Object>} 用户信息
 */
export const getUserInfo = () => {
  return request.get('/auth/info')
}

/**
 * 更新用户信息
 * @param {Object} userInfo 用户信息
 * @returns {Promise<Object>} 响应结果
 */
export const updateUserInfo = (userInfo) => {
  return request.put('/auth/info', userInfo)
}

/**
 * 更新密码
 * @param {Object} params 密码参数
 * @returns {Promise<Object>} 响应结果
 */
export const updatePassword = (params) => {
  return request.put('/auth/password', params)
}

/**
 * 上传头像
 * @param {File} file 头像文件
 * @returns {Promise<string>} 头像URL
 */
export const uploadAvatar = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/auth/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
