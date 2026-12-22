import { createRouter, createWebHistory } from 'vue-router'

import Layout from '@/layout/index.vue'
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  scrollBehavior: (_to, _from, savedPosition) => {
    if (savedPosition) {
      return savedPosition
    }
    return { left: 0, top: 0 }
  },
  routes: [
    {
      path: '/',
      redirect: '/login',
    },
    {
      path: '/login',
      component: () => import('@/views/login/login.vue'),
      meta: { title: '苍穹外卖', hidden: true, notNeedAuth: true },
    },
    {
      path: '/regist',
      component: () => import('@/views/regist/regist.vue'),
      meta: { title: '苍穹外卖', hidden: true, notNeedAuth: true },
    },
    {
      path: '/404',
      component: () => import('@/views/404.vue'),
      meta: { title: '苍穹外卖', hidden: true, notNeedAuth: true },
    },
    {
      path: '/hello',
      component: () => import('@/layout/index.vue'),
      meta: { title: '苍穹外卖', hidden: true, notNeedAuth: false },
      redirect: '/hello/dashboard',
      children: [
        {
          path: 'dashboard',
          component: () => import('@/views/dashboard/index.vue'),
          name: 'Dashboard',
          meta: {
            title: '工作台',
            icon: 'dashboard',
            affix: true,
          },
        },
        {
          path: 'employee',
          component: () => import('@/views/employee/index.vue'),
        },
        {
          path: 'dish',
          component: () => import('@/views/dish/index.vue'),
        },
        {
          path: 'ai',
          component: () => import('@/views/AI/index.vue'),
        },
        {
          path: 'order',
          component: () => import('@/views/orders/index.vue'),
        },

        {
          path: 'category',
          component: () => import('@/views/category/index.vue'),
        },

        {
          path: 'setmeal',
          component: () => import('@/views/setmeal/setmeal.vue'),
        },
      ],
    },
    // vue‑router4 捕获全部404，不能写 *
    {
      path: '/:pathMatch(.*)*',
      redirect: '/404',
      meta: { hidden: true },
    },
  ],
})

export default router
