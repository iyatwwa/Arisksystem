import axios from "axios";
import { ElMessage, ElMessageBox } from "element-plus";

// 1. 创建 axios 实例
const service = axios.create({
  // baseURL 将自动拼接在 url 前面。这里我们统一使用 /api 前缀，方便配置代理
  baseURL: "/api",
  // 请求超时时间：15秒 (考虑到 Python 算法矩阵计算可能需要时间)
  timeout: 15000,
});

// 2. 请求拦截器 (Request Interceptor)
service.interceptors.request.use(
  (config) => {
    // 每次发送请求之前，检查本地是否存有 Token
    const token = localStorage.getItem("risk_token");
    if (token) {
      // 按照我们后端 Gateway 过滤器的约定，将 Token 放入 Authorization 头中
      config.headers["Authorization"] = "Bearer " + token;
    }
    return config;
  },
  (error) => {
    // 请求发生错误时的处理
    console.error("Request Error:", error);
    return Promise.reject(error);
  },
);

// 3. 响应拦截器 (Response Interceptor)
service.interceptors.response.use(
  (response) => {
    // 这里的 res 就是我们 Java 后端统一返回的 Result<T> 对象
    const res = response.data;

    // 如果 HTTP 状态码是 200，但业务 code 不是 200，说明业务逻辑报错
    if (res.code !== 200) {
      // 401: Token 过期或未登录
      if (res.code === 401) {
        ElMessageBox.confirm(
          "登录状态已过期或令牌无效，请重新登录。",
          "系统提示",
          {
            confirmButtonText: "重新登录",
            cancelButtonText: "取消",
            type: "warning",
          },
        ).then(() => {
          // 清除失效的 Token 并跳转到登录页
          localStorage.removeItem("risk_token");
          localStorage.removeItem("risk_user_info");
          window.location.href = "/login"; // 强制刷新跳转
        });
      } else {
        // 其他业务级错误（如：账号密码错误、项目不存在等），直接弹出后端的 message
        ElMessage({
          message: res.message || "系统业务异常",
          type: "error",
          duration: 5 * 1000,
        });
      }
      // 抛出异常，阻断代码继续向下执行
      return Promise.reject(new Error(res.message || "Error"));
    } else {
      // 业务 code 为 200，剥离最外层 Result，直接返回里面的 data 数据给前端组件
      return res.data;
    }
  },
  (error) => {
    // 处理 HTTP 级别的网络错误 (如 404, 500, 网关宕机等)
    console.error("Response Error:", error);
    let errorMsg = error.message;
    if (error.response && error.response.status === 401) {
      errorMsg = "认证失败，请重新登录";
      localStorage.removeItem("risk_token");
      window.location.href = "/login";
    } else if (error.message.includes("timeout")) {
      errorMsg = "网络请求超时，请重试";
    }

    ElMessage({
      message: errorMsg,
      type: "error",
      duration: 5 * 1000,
    });
    return Promise.reject(error);
  },
);

export default service;
