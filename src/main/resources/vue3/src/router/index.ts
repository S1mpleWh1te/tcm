import { createRouter, createWebHashHistory } from "vue-router";

import Login from '../views/login.vue'
import Index from '../views/index.vue'
import Member from '../views/member.vue'
import ConsumeRecord from '../views/memberConsumeRecord.vue'
import RechargeRecord from '../views/memberRechargeRecord.vue'
import ProgramInfo from "../views/programInfo.vue";
import RevokeRecord from "../views/revokeRecord.vue";
import User from "../views/user.vue";
import changRecord from "../views/changRecord.vue";

const routes = [
    {
        path:'/',
        name:'login',
        component:Login
    },{
        path:'/index',
        name:'index',
        redirect:'/member',
        component:Index,
        children:[{
            name:'member',
            path:'/member',
            component:Member
        },
        {
            name:'consumeRecord',
            path:'/consumeRecord',
            component:ConsumeRecord
        },
        {
            name:'rechargeRecord',
            path:'/rechargeRecord',
            component:RechargeRecord
        },
        {
            name:'user',
            path:'/user',
            component:User
        },
        {
            name:'programInfo',
            path:'/programInfo',
            component:ProgramInfo
        },
        {
            name:'revokeRecord',
            path:'/revokeRecord',
            component:RevokeRecord
        },
        {
            name:'changeRecord',
            path:'/changeRecord',
            component:changRecord
        }]
    }
]

const router = createRouter({
    history:createWebHashHistory(),
    routes
})

// 未登录（或 token 已被清空）不允许直接进入业务页面；已登录访问登录页则回首页
router.beforeEach((to) => {
    let token = ''
    try {
        token = JSON.parse(localStorage.getItem('user') || '{}')?.token || ''
    } catch {
        token = ''
    }

    if (to.path !== '/' && !token) {
        return { path: '/' }
    }
    if (to.path === '/' && token) {
        return { path: '/index' }
    }
    return true
})

export default router