import { createRouter, createWebHistory } from 'vue-router'

// 1. 引入 NProgress JS 和 CSS
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

// 2. 简单配置 (可选)：关闭右上角的转圈 loading，只保留顶部进度条
NProgress.configure({ showSpinner: false })

import Home from '../views/Home.vue'
import ProductDetail from '../views/ProductDetail.vue'
import Cart from '../views/Cart.vue'
import ProductList from '../views/ProductList.vue'
import Login from '../views/Login.vue'
import Checkout from '../views/Checkout.vue'
import OrderConfirm from '../views/order/OrderConfirm.vue'
import Pay from '../views/order/Pay.vue'
import UserLayout from '../views/user/UserLayout.vue'
import UserIndex from '../views/user/UserIndex.vue'
import MyOrders from '../views/user/MyOrders.vue'
import MyAddress from '../views/user/MyAddress.vue'
import UserProfile from '../views/user/UserProfile.vue'
import OrderDetail from '../views/user/OrderDetail.vue'
import MyCollect from '../views/user/MyCollect.vue'
import SearchResult from '../views/SearchResult.vue'
import AiChat from '../views/AiChat.vue'
import NotFound from '../views/404.vue'

const routes = [
  { path: '/', name: 'home', component: Home },
  { path: '/product/:id', name: 'product', component: ProductDetail },
  { path: '/products', name: 'products', component: ProductList },
  { path: '/search', name: 'search', component: SearchResult },
  { path: '/login', name: 'login', component: Login, meta: { hideHeader: true } },
  { path: '/cart', name: 'cart', component: Cart, meta: { requireAuth: true } },
  { path: '/checkout', name: 'checkout', component: Checkout, meta: { requireAuth: true } },
  { path: '/order/confirm', name: 'orderConfirm', component: OrderConfirm, meta: { requireAuth: true } },
  { path: '/pay', name: 'pay', component: Pay, meta: { requireAuth: true } },
  { path: '/pay/success', component: () => import('../views/order/PaySuccess.vue'), meta: { title: '支付成功' } },
  {
    path: '/user',
    component: UserLayout,
    meta: { requireAuth: true },
    redirect: '/user/index',
    children: [
      { path: 'index', component: UserIndex, meta: { title: '个人中心' } },
      { path: 'orders', component: MyOrders, meta: { title: '我的订单' } },
      { path: 'address', component: MyAddress, meta: { title: '收货地址' } },
      { path: 'collect', component: MyCollect, meta: { title: '我的收藏' } },
      { path: 'profile', component: UserProfile, meta: { title: '个人资料' } },
      { path: 'order-detail/:id', component: OrderDetail, meta: { title: '订单详情' } }
    ]
  },
  { path: '/ai-chat', name: 'aiChat', component: AiChat, meta: { title: '智能导购' } },
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: NotFound }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  // 切换路由时滚动到顶部，这是电商标配体验
  scrollBehavior() {
    return { top: 0 }
  }
})

// --- 3. 添加全局前置守卫 ---
router.beforeEach((to, from, next) => {
  // 开启进度条
  NProgress.start()
  
  const token = localStorage.getItem('token') // 假设登录后存储了 token
  
  if (to.meta.requireAuth) {
    if (token) {
      next() // 有 Token，放行
    } else {
      next('/login') // 无 Token，强制跳去登录
    }
  } else {
    next() // 不需要登录的页面（如首页），直接放行
  }
})

// --- 4. 添加全局后置守卫 ---
router.afterEach(() => {
  // 结束进度条
  NProgress.done()
})

export default router