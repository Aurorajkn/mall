import request from '@/utils/request'

// 查询用户信息列表
export function listUms_user(query) {
  return request({
    url: '/manage/ums_user/list',
    method: 'get',
    params: query
  })
}

// 查询用户信息详细
export function getUms_user(id) {
  return request({
    url: '/manage/ums_user/' + id,
    method: 'get'
  })
}

// 新增用户信息
export function addUms_user(data) {
  return request({
    url: '/manage/ums_user',
    method: 'post',
    data: data
  })
}

// 修改用户信息
export function updateUms_user(data) {
  return request({
    url: '/manage/ums_user',
    method: 'put',
    data: data
  })
}

// 删除用户信息
export function delUms_user(id) {
  return request({
    url: '/manage/ums_user/' + id,
    method: 'delete'
  })
}

// 重置用户密码
export function resetUmsUserPwd(id) {
  return request({
    url: '/manage/ums_user/resetPwd/' + id,
    method: 'put'
  })
}
