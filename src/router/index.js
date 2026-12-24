import { createRouter, createWebHashHistory } from 'vue-router'
import { pinia } from '../stores/index.js'
import { useUserStore } from '../stores/user.js'
import { matchesLoginRole } from '../data/loginRoles.js'

// Preserve old direct URLs when moving the course project from history to hash routing.
if (!location.hash && location.pathname !== '/' && !/\.html?$/.test(location.pathname)) {
  history.replaceState(null, '', '/#' + location.pathname + location.search)
}

const router = createRouter({
  history: createWebHashHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/products' },
    { path: '/ui-lab', component: () => import('@/views/UiLab.vue') },
    { path: '/db-products', name: 'db-products', component: () => import('@/views/DbProducts.vue') },
    { path: '/products', name: 'products', component: () => import('@/views/ProductList.vue') },
    { path: '/products/:id', name: 'detail', component: () => import('@/views/ProductDetail.vue') },
    { path: '/props/:id', name: 'detail-props', props: true, component: () => import('@/views/ProductDetailProps.vue') },
    { path: '/cart', name: 'cart', component: () => import('@/views/Cart.vue') },
    { path: '/checkout', name: 'checkout', meta: { requiresAuth: true, loginAudience: 'customer' }, component: () => import('@/views/Checkout.vue') },
    { path: '/login', name: 'login', meta: { guest: true }, component: () => import('@/views/Login.vue') },
    { path: '/customer-login', name: 'customer-login', meta: { guest: true }, component: () => import('@/views/Login.vue') },
    {
      path: '/admin', component: () => import('@/views/AdminLayout.vue'),
      meta: { requiresAuth: true, loginAudience: 'admin' },
      children: [
        { path: '', redirect: '/admin/products' },
        { path: 'products', name: 'admin-products', component: () => import('@/views/AdminProducts.vue') },
        { path: 'orders', name: 'admin-orders', component: () => import('@/views/AdminOrders.vue') },
      ],
    },
    {
      path: '/course',
      component: () => import('@/views/CourseCard.vue'),
    },
    {
      path: '/list',
      redirect: '/products',
    },
    {
      path: '/holiday',
      component: () => import('@/views/HolidayProducts.vue'),
    },
    { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('@/views/NotFound.vue') },
  ],
})

router.beforeEach((to) => {
  if (to.name === 'login' && typeof to.query.from === 'string' && to.query.from.split(/[?#]/)[0] === '/checkout') {
    return { name: 'customer-login', query: to.query }
  }
  if (to.meta.guest || !to.meta.requiresAuth) return true
  const user = useUserStore(pinia)
  const audience = to.meta.loginAudience
  if (!user.isLogin || !matchesLoginRole(user.profile?.role, audience)) {
    return {
      name: audience === 'customer' ? 'customer-login' : 'login',
      query: { from: to.fullPath },
    }
  }
  return true
})

export default router
