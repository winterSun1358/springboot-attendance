import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/Login.vue';
import Register from '../views/Register.vue';
import Layout from '../views/Layout.vue';
import CheckIn from '../views/CheckIn.vue';
import AttendanceReport from '../views/AttendanceReport.vue';
import LeaveApply from '../views/LeaveApply.vue';
import Profile from '../views/Profile.vue';
import AdminLayout from '../views/AdminLayout.vue';
import EmployeeList from '../views/EmployeeList.vue';
import AttendanceStats from '../views/AttendanceStats.vue';
import ReportExport from '../views/ReportExport.vue';
import AdminApproval from '../views/AdminApproval.vue';

const routes = [
  { path: '/login', name: 'Login', component: Login, meta: { requiresAuth: false } },
  { path: '/register', name: 'Register', component: Register, meta: { requiresAuth: false } },

  // 员工页面
  {
    path: '/',
    component: Layout,
    meta: { requiresAuth: true, role: 'USER' },
    children: [
      { path: '', redirect: '/checkin' },
      { path: '/checkin', name: 'CheckIn', component: CheckIn },
      { path: '/profile', name: 'Profile', component: Profile },
      { path: '/report', name: 'AttendanceReport', component: AttendanceReport },
      { path: '/leave', name: 'LeaveApply', component: LeaveApply },
    ]
  },

  // 管理员页面
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, role: 'ADMIN' },
    children: [
      { path: '', redirect: '/admin/employees' },
      { path: '/admin/employees', name: 'EmployeeList', component: EmployeeList },
      { path: '/admin/stats', name: 'AttendanceStats', component: AttendanceStats },
      { path: '/admin/export', name: 'ReportExport', component: ReportExport },
      { path: '/admin/approval', name: 'AdminApproval', component: AdminApproval },
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');

  // 不需要登录的页面直接放行
  if (to.meta.requiresAuth === false) {
    next();
    return;
  }

  // 没有 token 跳登录
  if (!token) {
    next('/login');
    return;
  }

  // 检查角色权限
  const requiredRole = to.matched.find(r => r.meta.role)?.meta.role;
  if (requiredRole) {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      if (payload.role !== requiredRole) {
        next(payload.role === 'ADMIN' ? '/admin' : '/checkin');
        return;
      }
    } catch {
      next('/login');
      return;
    }
  }

  next();
});

export default router;
