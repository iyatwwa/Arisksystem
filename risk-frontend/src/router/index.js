import { createRouter, createWebHistory } from "vue-router";
import pinia from "@/store"; // 引入我们刚才建好的 pinia
import { useUserStore } from "@/store/user";
import { ElMessage } from "element-plus";

// 1. 定义路由表
const routes = [
  {
    path: "/login",
    name: "Login",
    // 路由懒加载：只有访问到这个路径时，才会去下载对应的 Vue 组件代码
    component: () => import("@/views/login/index.vue"),
    meta: { title: "系统登录 - 实验项目智能风险评估" },
  },
  {
    path: "/",
    name: "Layout",
    // 整体布局骨架：包含左侧导航栏、顶部 Header 和主体 Main 区域
    component: () => import("@/layout/index.vue"),
    redirect: "/dashboard", // 访问根目录直接重定向到数据大屏看板
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("@/views/dashboard/index.vue"),
        meta: { title: "综合数据看板", icon: "Odometer" },
      },
      // --- 核心业务模块 ---
      {
        path: "project/apply",
        name: "ProjectApply",
        component: () => import("@/views/project/apply.vue"),
        meta: { title: "实验项目申报", icon: "DocumentAdd" },
      },
      {
        path: "project/my",
        name: "MyProjects",
        component: () => import("@/views/project/index.vue"),
        meta: { title: "我的项目与追踪", icon: "Files" },
      },
      // 🌟 新增：我的资质页面路由
      {
        path: "/user/my-qualification",
        name: "MyQualification",
        component: () => import("@/views/user/my-qualification.vue"),
        meta: { title: "我的资质" },
      },
      {
        path: "workflow/todo",
        name: "WorkflowTodo",
        component: () => import("@/views/workflow/todo.vue"),
        meta: { title: "审批工作台", icon: "Stamp" },
      },
      {
        path: "assessment/report",
        name: "AssessmentReport",
        component: () => import("@/views/assessment/report.vue"),
        meta: { title: "智能风险评估报告", icon: "DataAnalysis" },
      },
      // --- 系统与配置模块 ---
      {
        path: "knowledge/index",
        name: "KnowledgeBase",
        component: () => import("@/views/knowledge/index.vue"),
        meta: { title: "安全知识库", icon: "Reading" },
      },
      {
        path: "system/config",
        name: "SystemConfig",
        component: () => import("@/views/system/config.vue"),
        meta: { title: "系统配置管理", icon: "Setting" },
      },
      {
        path: "profile/index",
        name: "UserProfile",
        component: () => import("@/views/profile/index.vue"),
        meta: { title: "个人中心", icon: "User" },
      },
      {
        path: "/user/qualification",
        name: "Qualification",
        component: () => import("@/views/user/qualification.vue"),
        meta: { title: "资质管理" },
      },
      {
        path: "/project/query",
        name: "ProjectQuery",
        component: () => import("@/views/project/query.vue"),
        meta: { title: "项目查询" },
      },
    ],
  },
  // 捕获所有未匹配的路由，跳转到 404 (这里暂时重定向到首页)
  {
    path: "/:pathMatch(.*)*",
    redirect: "/",
  },
];

// 2. 创建路由实例
const router = createRouter({
  // 使用 HTML5 History 模式，URL 中没有丑陋的 '#' 号
  history: createWebHistory(),
  routes,
});

// 🌟 全局前置路由守卫
router.beforeEach((to, from, next) => {
  // 注意：useUserStore 必须在守卫内部调用，否则 Pinia 还没挂载会报错
  const userStore = useUserStore();

  // 🌟 核心修复：兼容多种获取 Token 的方式
  // 有的代码库保存在 store 里，有的存在 localStorage 的 'token' 或 'Token' 里，我们全都要查一遍
  const token =
    userStore.token ||
    localStorage.getItem("token") ||
    localStorage.getItem("Token");

  // 1. 如果没有 Token，且访问的不是登录页/注册相关，踢回登录
  if (!token && to.path !== "/login") {
    return next("/login");
  }

  // 2. 已经登录的状态下，如果还往 /login 跑，直接送他去首页
  if (token && to.path === "/login") {
    return next("/");
  }

  // 3. 角色越权拦截逻辑 (防君子也防小人)
  if (to.path === "/workflow/todo") {
    if (userStore.userInfo?.roleCode !== "ADMIN") {
      import("element-plus").then(({ ElMessage }) => {
        ElMessage.error(
          "越权访问拦截：您不是实验室安全员，无权进入审批工作台！",
        );
      });
      return next("/"); // 踢回首页
    }
  }

  // 4. 一切正常，予以放行
  next();
});
export default router;
