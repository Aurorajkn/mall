import request from '@/utils/request'

// 获取首页数据
export function getDashboardData() {
  return request({
    url: '/monitor/server/dashboard',
    method: 'get'
  })
}