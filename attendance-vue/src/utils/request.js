import axios from 'axios';
import { ElMessage } from 'element-plus'; // 关键：引入ElMessage

// 创建axios实例
const request = axios.create({
  baseURL: '/api',                 // 使用相对路径（Vite dev proxy / Docker Nginx 会自动转发）
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
});

// 请求拦截器：添加JWT token到请求头
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    ElMessage.error('请求发送失败：' + error.message);
    return Promise.reject(error);
  }
);

// 响应拦截器：统一处理错误（修复提示不显示问题）
request.interceptors.response.use(
  (response) => {
    // 成功响应直接返回数据
    return response.data;
  },
  (error) => {
    // 统一处理所有错误提示
    let errorMsg = '请求失败';
    if (error.response) {
      // 有后端响应的情况
      const { status, data } = error.response;
      if (status === 401) {
        errorMsg = data.message || '用户名或密码错误';
        // 清除无效token
        localStorage.removeItem('token');
      } else {
        errorMsg = data.message || `请求错误：${status}`;
      }
    } else if (error.request) {
      // 无响应（后端没接收到请求）
      errorMsg = '网络异常，请检查后端服务是否启动';
    }
    // 强制显示错误提示
    ElMessage.error(errorMsg);
    return Promise.reject(error);
  }
);


export default request;