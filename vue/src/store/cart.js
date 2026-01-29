import { defineStore } from 'pinia'

export const useCartStore = defineStore('cart', {
  state: () => ({
    items: [] // 存放 { id, title, price, qty, img }
  }),
  getters: {
    // 计算购物车总数量
    totalCount: (state) => state.items.reduce((sum, item) => sum + item.qty, 0)
  },
  actions: {
    addToCart(product) {
      const existing = this.items.find(item => item.id === product.id)
      if (existing) {
        existing.qty += product.count || 1
      } else {
        this.items.push({ ...product, qty: product.count || 1 })
      }
    }
  }
})