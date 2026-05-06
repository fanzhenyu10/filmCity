import { createRouter, createWebHistory } from 'vue-router'


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
     { path: '/', redirect: '/front/home' },
     {
      path: '/manager',
      component: () => import('@/views/Manager.vue'),
      children: [
        // { path: 'adminHome', meta: { name: '系统首页' }, component: () => import('@/views/manager/AdminHome.vue'),  },
        { path: 'home', meta: { name: '系统首页' }, component: () => import('@/views/manager/Home.vue'),  },
        { path: 'user', meta: { name: '用户信息' }, component: () => import('@/views/manager/User.vue'), },
        { path: 'admin', meta: { name: '管理员信息' }, component: () => import('@/views/manager/Admin.vue'), },
        { path: 'cinema', meta: { name: '影院信息' }, component: () => import('@/views/manager/Cinema.vue'), },
         { path: 'person', meta: { name: '个人资料' }, component: () => import('@/views/manager/Person.vue'), },
         { path: 'certificate', meta: { name: '资质认证' }, component: () => import('@/views/manager/Certificate.vue'), },
         { path: 'password', meta: { name: '修改密码' }, component: () => import('@/views/manager/Password.vue'), },
          { path: 'type', meta: { name: '电影分类' }, component: () => import('@/views/manager/Type.vue'), },
         { path: 'area', meta: { name: '电影区域' }, component: () => import('@/views/manager/Area.vue'), },
         { path: 'film', meta: { name: '电影信息' }, component: () => import('@/views/manager/Film.vue'), },
          { path: 'actor', meta: { name: '演职人员' }, component: () => import('@/views/manager/Actor.vue'), },
           { path: 'video', meta: { name: '预告视频' }, component: () => import('@/views/manager/Video.vue'), },
           { path: 'room', meta: { name: '影厅房间' }, component: () => import('@/views/manager/Room.vue'), },
           { path: 'score', meta: { name: '电影评分' }, component: () => import('@/views/manager/Score.vue'), },
           { path: 'show', meta: { name: '放映记录' }, component: () => import('@/views/manager/Show.vue'), },
             { path: 'orders', meta: { name: '购票订单' }, component: () => import('@/views/manager/Orders.vue'), },
             { path: 'coupon', meta: { name: '优惠卷管理' }, component: () => import('@/views/manager/Coupon.vue'), },
       ]
    },
    {
      path: '/front',
      component: () => import('@/views/Front.vue'),
       children: [
        { path: 'home', component: () => import('@/views/front/Home.vue'),  },
        { path: 'person', component: () => import('@/views/front/Person.vue'),  },
        // { path: 'payzhifu', component: () => import('@/views/front/Payzhifu.vue'),  },
        // { path: 'recharge', component: () => import('@/views/front/Recharge.vue'),  },
        { path: 'password', component: () => import('@/views/front/Password.vue'), },
         { path: 'film', component: () => import('@/views/front/Film.vue'),  },
          { path: 'filmDetail', component: () => import('@/views/front/FilmDetail.vue'),  },
           { path: 'collect', component: () => import('@/views/front/Collect.vue'),  },
            { path: 'cinema', component: () => import('@/views/front/Cinema.vue'),  },
             { path: 'cinemaDetail', component: () => import('@/views/front/CinemaDetail.vue'),  },
             { path: 'filmCinema', component: () => import('@/views/front/FilmCinema.vue'),  },
               { path: 'search', component: () => import('@/views/front/Search.vue'),  },
               { path: 'seat', component: () => import('@/views/front/Seat.vue'),  },
                 { path: 'orders', component: () => import('@/views/front/Orders.vue'),  },
            
                //  { path: 'chatwidget', component: () => import('@/views/front/ChatWidget.vue'),  },
              { path: 'pointsmall', component: () => import('@/views/front/PointsMall.vue'),  },
              // { path: 'pin', component: () => import('@/views/front/Pin.vue'),  },
              { path: 'mycoupon', component: () => import('@/views/front/MyCoupon.vue'),  },
              { path: 'charts', component: () => import('@/views/front/Charts.vue'),  },
       ]
    },

    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/register', component: () => import('@/views/Register.vue') },
  ],
})

export default router
