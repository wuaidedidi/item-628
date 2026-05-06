import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'warehouse',
        name: 'Warehouse',
        component: () => import('@/views/warehouse/Index.vue'),
        meta: { title: '仓库管理', icon: 'House' }
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/Index.vue'),
        meta: { title: '分类管理', icon: 'Menu' }
      },
      {
        path: 'product',
        name: 'Product',
        component: () => import('@/views/product/Index.vue'),
        meta: { title: '商品管理', icon: 'Goods' }
      },
      {
        path: 'stock-in',
        name: 'StockIn',
        component: () => import('@/views/stock/StockIn.vue'),
        meta: { title: '入库管理', icon: 'Download' }
      },
      {
        path: 'stock-out',
        name: 'StockOut',
        component: () => import('@/views/stock/StockOut.vue'),
        meta: { title: '出库管理', icon: 'Upload' }
      },
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('@/views/stock/Inventory.vue'),
        meta: { title: '库存查询', icon: 'List' }
      },
      {
        path: 'stock-check',
        name: 'StockCheck',
        component: () => import('@/views/stock/StockCheck.vue'),
        meta: { title: '库存盘点', icon: 'Checked' }
      },
      {
        path: 'report',
        name: 'Report',
        component: () => import('@/views/report/Index.vue'),
        meta: { title: '统计报表', icon: 'DataAnalysis' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/Index.vue'),
        meta: { title: '用户管理', icon: 'User', adminOnly: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', icon: 'UserFilled' }
      },
      {
        path: 'log',
        name: 'Log',
        component: () => import('@/views/log/Index.vue'),
        meta: { title: '操作日志', icon: 'Document', adminOnly: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth !== false && !userStore.token) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && userStore.token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
