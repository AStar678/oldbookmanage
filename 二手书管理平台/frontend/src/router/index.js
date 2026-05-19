import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/shop',
    component: () => import('../views/shop/ShopLayout.vue'),
    redirect: '/shop/home',
    children: [
      { path: 'home', component: () => import('../views/shop/ShopHome.vue') },
      { path: 'book/:id', component: () => import('../views/shop/ShopBookDetail.vue') },
      { path: 'cart', component: () => import('../views/shop/ShopCart.vue') },
      { path: 'orders', component: () => import('../views/shop/ShopOrderQuery.vue') }
    ]
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/Dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: '/agent',
        name: 'Agent',
        component: () => import('../views/agent/AgentList.vue'),
        meta: { title: '代理管理' }
      },
      {
        path: '/book',
        name: 'Book',
        component: () => import('../views/book/BookList.vue'),
        meta: { title: '书籍价格' }
      },
      {
        path: '/inventory',
        name: 'Inventory',
        component: () => import('../views/inventory/InventoryList.vue'),
        meta: { title: '库存管理' }
      },
      {
        path: '/inbound',
        name: 'Inbound',
        component: () => import('../views/inventory/Inbound.vue'),
        meta: { title: '收书入库' }
      },
      {
        path: '/order',
        name: 'Order',
        component: () => import('../views/order/OrderList.vue'),
        meta: { title: '销售订单' }
      },
      {
        path: '/order/create',
        name: 'OrderCreate',
        component: () => import('../views/order/OrderCreate.vue'),
        meta: { title: '创建订单' }
      },
      {
        path: '/exchange',
        name: 'Exchange',
        component: () => import('../views/exchange/ExchangeList.vue'),
        meta: { title: '换货管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.path.startsWith('/shop')) {
    next()
  } else if (to.path !== '/login' && !userStore.isLoggedIn()) {
    next('/login')
  } else {
    next()
  }
})

export default router
