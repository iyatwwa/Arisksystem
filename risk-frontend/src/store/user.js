import { defineStore } from "pinia";
import { login, getUserInfo, logout } from "@/api/auth";

export const useUserStore = defineStore("user", {
  // 1. State: 定义存放在全局的数据
  state: () => ({
    // 优先从 localStorage 读取 token
    token: localStorage.getItem("risk_token") || "",
    // 修复1 & 修复2：去掉 ref()，并且统一使用 "risk_user_info" 这个 key 读取！
    userInfo: JSON.parse(localStorage.getItem("risk_user_info")) || null,
  }),

  // 2. Actions: 定义修改 state 的业务动作
  actions: {
    async userLogin(loginForm) {
      try {
        const res = await login(loginForm);
        const tokenValue = res.token || res;
        this.token = tokenValue;
        localStorage.setItem("risk_token", tokenValue);
        await this.fetchUserInfo(); // 登录成功后立即获取用户信息
        return Promise.resolve();
      } catch (error) {
        return Promise.reject(error);
      }
    },

    async fetchUserInfo() {
      try {
        const res = await getUserInfo();

        // 提取后端返回的用户数据 (根据你后端的实际结构，如果是 res.data 包含所有信息则调整这里)
        const userData = res.data?.user || res.data || res;

        // 修复3：在 actions 中必须使用 this.xxx 来修改 state，千万不能用 userInfo.value
        this.userInfo = userData;

        // 统一确保存入硬盘的 key 是 "risk_user_info"
        localStorage.setItem("risk_user_info", JSON.stringify(userData));

        return Promise.resolve(res);
      } catch (error) {
        return Promise.reject(error);
      }
    },

    async userLogout() {
      try {
        await logout();
      } catch (error) {
        console.error("调用后端登出接口失败，将强制在前端清除状态", error);
      } finally {
        this.token = "";
        this.userInfo = null; // 登出时最好置为 null
        localStorage.removeItem("risk_token");
        localStorage.removeItem("risk_user_info"); // 清除正确的 key
      }
    },
  },
});
