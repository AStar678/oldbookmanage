import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  // ======== 买家端（无需登录）========
  {
    path: '/shop',
    component: () => import('../views/shop/ShopLayout.vue'),
    redirect: '/shop/home',
    children: [
      { path: 'home', component: () => import('../views/shop/ShopHome.vue') },
      { path: 'book/:id', component: () => import('../views/shop/ShopBookDetail.vue') },
      { path: 'cart', component: () => import('../views/shop/ShopCart.vue') },
      { path: 'orders', component: () => import('../views/shop/ShopOrderQuery.vue') },
      { path: 'return', component: () => import('../views/shop/ShopReturn.vue') }
    ]
  },
  // ======== 卖家端（无需登录）========
  {
    path: '/seller',
    component: () => import('../views/seller/SellerLayout.vue'),
    redirect: '/seller/submit',
    children: [
      { path: 'submit', component: () => import('../views/seller/SellerSubmit.vue') },
      { path: 'requests', component: () => import('../views/seller/SellerRequests.vue') }
    ]
  },
  // ======== 管理端（需登录）========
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
      },
      {
        path: '/recycle',
        name: 'Recycle',
        component: () => import('../views/recycle/RecycleReview.vue'),
        meta: { title: '回收审核' }
      },
      {
        path: '/course-manage',
        name: 'CourseManage',
        component: () => import('../views/course/CourseManage.vue'),
        meta: { title: '课程教材' }
      }
    ]
  },
  // ======== 仓库端（无需登录）========
  {
    path: '/warehouse',
    component: () => import('../views/warehouse/WarehouseLayout.vue'),
    redirect: '/warehouse/inbound',
    children: [
      { path: 'inbound', component: () => import('../views/warehouse/WarehouseInbound.vue') },
      { path: 'outbound', component: () => import('../views/warehouse/WarehouseOutbound.vue') },
      { path: 'returns', component: () => import('../views/warehouse/WarehouseReturns.vue') },
      { path: 'history', component: () => import('../views/warehouse/WarehouseHistory.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  // 买家端、卖家端、仓库端不需要登录
  if (to.path.startsWith('/shop') || to.path.startsWith('/seller') || to.path.startsWith('/warehouse')) {
    next()
  } else if (to.path !== '/login' && !userStore.isLoggedIn()) {
    next('/login')
  } else {
    next()
  }
})

export default router
