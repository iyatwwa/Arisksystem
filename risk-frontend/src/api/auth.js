import request from "@/utils/request";

/**
 * @description: 用户登录接口
 * @param {Object} data - 包含 username 和 password 的表单对象
 * @returns {Promise} 包含后端返回的 Token 字符串
 */
export function login(data) {
  return request({
    // 这里的 /auth 前缀对应了后端网关(Gateway)路由到 risk-auth 服务的路径配置
    url: "/auth/login",
    method: "post",
    data: data,
  });
}

/**
 * @description: 获取当前登录用户信息
 * @returns {Promise} 包含用户基本信息、角色(roleCode)、资质状态等
 */
export function getUserInfo() {
  return request({
    url: "/auth/user/info", // 假设后端提供了一个根据 Token 解析用户信息的接口
    method: "get",
  });
}

/**
 * @description: 退出登录接口
 * @returns {Promise}
 */
export function logout() {
  return request({
    url: "/auth/logout",
    method: "post",
  });
}
/**
 * @description: 更新用户密码接口
 * @param {Object} data - 包含 oldPassword 和 newPassword 的对象
 * @returns {Promise}
 */
export function updatePassword(data) {
  return request({
    url: "/user/password", // 走 risk-auth
    method: "put",
    data: data,
  });
}
// 🌟 新增注册接口
export function userRegister(data) {
  return request({ url: "/auth/register", method: "post", data });
}
