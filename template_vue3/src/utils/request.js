import axios from "axios";
import { ElMessage } from "element-plus";
import router from "@/router";

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000,
  withCredentials: true
});

// axios 请求拦截
request.interceptors.request.use(
  config => {
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// axios 响应拦截
request.interceptors.response.use(
  result => {
    if (result.data.code === 0) {
      return result.data;
    }
    ElMessage.error(result.data.message ? result.data.message : '服务异常');
    return Promise.reject(result.data);
  },
  error => {
    if (error.response && error.response.status === 70005) {
      ElMessage.error("请先登录");
      router.push('/login');
    } else {
      ElMessage.error(
        error.response?.data?.message ||
        error.response?.data?.msg ||
        error.message ||
        '服务异常'
      );
    }
    return Promise.reject(error);
  }
);

export default request;