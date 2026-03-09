import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/layout/MainLayout.vue'
import UserLayout from '@/layout/UserLayout.vue'

const routes = [
  // ========== 用户端登录/注册（独立页面，不使用 Layout） ==========
  {
    path: '/shop/login',
    name: 'ShopLogin',
    component: () => import('@/views/shop/ShopLogin.vue'),
    meta: { public: true }
  },
  {
    path: '/shop/register',
    name: 'ShopRegister',
    component: () => import('@/views/shop/ShopRegister.vue'),
    meta: { public: true }
  },

  // ========== 用户端（药品商城） ==========
  {
    path: '/shop',
    component: UserLayout,
    children: [
      {
        path: '',
        name: 'ShopHome',
        component: () => import('@/views/shop/ShopHome.vue'),
        meta: { title: '智慧药店', public: true }
      },
      {
        path: 'search',
        name: 'ShopSearch',
        component: () => import('@/views/shop/ShopSearch.vue'),
        meta: { title: '药品搜索', public: true }
      },
      {
        path: 'drug/:id',
        name: 'DrugDetail',
        component: () => import('@/views/shop/DrugDetail.vue'),
        meta: { title: '药品详情', public: true }
      },
      {
        path: 'cart',
        name: 'ShopCart',
        component: () => import('@/views/shop/ShopCart.vue'),
        meta: { title: '购物车', public: true }
      },
      {
        path: 'orders',
        name: 'ShopOrders',
        component: () => import('@/views/shop/ShopOrders.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/shop/UserProfile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },

  // ========== 管理端（后台管理） ==========
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页概览', icon: 'Odometer' }
      },
      {
        path: 'drug',
        name: 'DrugList',
        component: () => import('@/views/drug/DrugList.vue'),
        meta: { title: '药品管理', icon: 'FirstAidKit' }
      },
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('@/views/inventory/InventoryList.vue'),
        meta: { title: '库存管理', icon: 'Box' }
      },
      {
        path: 'transfer',
        name: 'Transfer',
        component: () => import('@/views/transfer/TransferList.vue'),
        meta: { title: '调拨管理', icon: 'Switch' }
      },
      {
        path: 'cashier',
        name: 'Cashier',
        component: () => import('@/views/cashier/CashierView.vue'),
        meta: { title: '收银结算', icon: 'ShoppingCart' }
      },
      {
        path: 'customer-order',
        name: 'AdminCustomerOrder',
        component: () => import('@/views/order/AdminOrderList.vue'),
        meta: { title: '商城订单管理', icon: 'List' }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  // 公开页面：登录、注册、标记为 public 的页面直接放行
  const publicPaths = ['/login', '/register', '/shop/login', '/shop/register']
  if (publicPaths.includes(to.path) || to.meta.public) {
    next()
    return
  }

  // 未登录：根据访问的是哪个端跳转到对应登录页
  if (!token) {
    if (to.path.startsWith('/shop')) {
      next('/shop/login')
    } else {
      next('/login')
    }
    return
  }

  // 已登录：按角色限制访问
  if (to.path.startsWith('/shop') && role === 'ADMIN') {
    next('/')
  } else if (!to.path.startsWith('/shop') && role === 'CUSTOMER') {
    next('/shop')
  } else {
    next()
  }
})

export default router
