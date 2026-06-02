import { defineStore } from 'pinia';
import request from '../utils/request';

export const useUserStore = defineStore('user', {
  state: () => ({
    username: '',
    role: '',
    token: localStorage.getItem('token') || ''
  }),
  actions: {
    // 简化登录逻辑，只做核心操作，异常交给Axios拦截器处理
    async login(loginForm) {
      // 直接调用登录接口，异常会被Axios拦截器捕获并提示
      const res = await request.post('/auth/login', loginForm);
      // 能执行到这里，说明登录成功（后端返回200）
      this.token = res.token;
      localStorage.setItem('token', res.token);
      // 获取用户信息
      await this.getUserInfo(loginForm.username);
      return true;
    },
    async getUserInfo(username) {
      const res = await request.get('/auth/getUserInfo', {
        params: { username }
      });
      this.username = res.username;
      this.role = res.role;
    },
    logout() {
      this.username = '';
      this.role = '';
      this.token = '';
      localStorage.removeItem('token');
    }
  }
});