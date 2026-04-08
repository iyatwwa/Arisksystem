<template>
  <el-container class="app-wrapper">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar-container">
      <div class="logo-container">
        <el-icon class="logo-icon" color="#409EFF" :size="28"
          ><Monitor
        /></el-icon>
        <transition name="fade">
          <span v-if="!isCollapse" class="logo-title">实验安全准入系统</span>
        </transition>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        background-color="#001529"
        text-color="#a6adb4"
        active-text-color="#ffffff"
        :collapse-transition="false"
        router
        class="el-menu-vertical"
      >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>综合数据看板</template>
        </el-menu-item>

        <el-sub-menu index="/project">
          <template #title>
            <el-icon><Files /></el-icon>
            <span>实验项目管理</span>
          </template>
          <el-menu-item index="/project/apply">
            <el-icon><DocumentAdd /></el-icon>
            <template #title>项目申报</template>
          </el-menu-item>
          <el-menu-item index="/project/my">
            <el-icon><List /></el-icon>
            <template #title>我的项目</template>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item
          index="/user/my-qualification"
          v-if="userRole === 'STUDENT' || userRole === 'TEACHER'"
        >
          <el-icon><Medal /></el-icon>
          <span>我的资质</span>
        </el-menu-item>
        <el-menu-item index="/project/query" v-if="userRole === 'ADMIN'">
          <el-icon><Search /></el-icon>
          <span>项目查询</span>
        </el-menu-item>

        <!-- 审批工作台 - 仅管理员可见 -->
        <el-menu-item index="/workflow/todo" v-if="userRole === 'ADMIN'">
          <el-icon><Stamp /></el-icon>
          <template #title>审批工作台</template>
        </el-menu-item>
        <el-menu-item index="/user/qualification" v-if="userRole === 'ADMIN'">
          <el-icon><Medal /></el-icon>
          <span>资质管理</span>
        </el-menu-item>
        <el-menu-item index="/assessment/report">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>风险评估报告</template>
        </el-menu-item>

        <el-menu-item index="/knowledge/index">
          <el-icon><Reading /></el-icon>
          <template #title>安全知识库</template>
        </el-menu-item>

        <!-- 系统配置管理 - 仅管理员可见 -->
        <el-menu-item index="/system/config" v-if="userRole === 'ADMIN'">
          <el-icon><Setting /></el-icon>
          <template #title>系统配置管理</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container class="main-container">
      <el-header class="navbar">
        <div class="navbar-left">
          <el-icon class="fold-btn" @click="toggleSidebar">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.path !== '/dashboard'">{{
              $route.meta.title
            }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="navbar-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-dropdown">
              <el-avatar
                :size="30"
                src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
              />
              <span class="username">{{
                userStore.userInfo?.username || "测试用户"
              }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout"
                  >退出登录</el-dropdown-item
                >
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "@/store/user";
import { ElMessageBox, ElMessage } from "element-plus";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

// 侧边栏折叠状态
const isCollapse = ref(false);

// 切换侧边栏状态
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value;
};

// 动态计算当前激活的菜单项 (刷新页面也能保持高亮)
const activeMenu = computed(() => {
  return route.path;
});

// 获取当前登录用户的角色码 - 用于权限控制
const userRole = computed(() => userStore.userInfo?.roleCode);
// 🌟 加这一行来查岗：
console.log("当前 Pinia 中的用户信息：", userStore.userInfo);
console.log("当前计算出的角色码：", userRole.value);

// 处理用户下拉菜单点击
const handleCommand = (command) => {
  if (command === "logout") {
    ElMessageBox.confirm("确定注销并退出系统吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(async () => {
        // 调用我们在 Pinia 中写好的登出 action
        await userStore.userLogout();
        ElMessage.success("退出成功");
        router.push("/login");
      })
      .catch(() => {});
  } else if (command === "profile") {
    router.push("/profile/index");
  }
};
</script>

<style lang="scss" scoped>
/* 整体布局撑满全屏 */
.app-wrapper {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

/* 侧边栏样式 (深色科技蓝) */
.sidebar-container {
  background-color: #001529;
  transition: width 0.3s;
  display: flex;
  flex-direction: column;

  .logo-container {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #002140;
    color: #fff;
    overflow: hidden;

    .logo-icon {
      margin-right: 8px;
    }
    .logo-title {
      font-size: 16px;
      font-weight: bold;
      white-space: nowrap;
    }
  }

  /* 消除菜单自带的右侧边框 */
  .el-menu-vertical {
    border-right: none;
    flex: 1;
    overflow-y: auto;
  }

  /* 激活项采用亮蓝色高亮 */
  .el-menu-item.is-active {
    background-color: #1890ff !important;
  }
}

/* 右侧顶部 Header */
.navbar {
  height: 60px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;

  .navbar-left {
    display: flex;
    align-items: center;

    .fold-btn {
      font-size: 20px;
      cursor: pointer;
      margin-right: 20px;
      color: #606266;
      &:hover {
        color: #409eff;
      }
    }
  }

  .navbar-right {
    display: flex;
    align-items: center;

    .user-dropdown {
      display: flex;
      align-items: center;
      cursor: pointer;
      outline: none;

      .username {
        margin: 0 8px;
        font-size: 14px;
        color: #333;
      }
    }
  }
}

/* 核心内容区背景色设为淡灰,衬托出里面卡片的白色 */
.app-main {
  background-color: #f0f2f5;
  padding: 20px;
  box-sizing: border-box;
}

/* 路由切换的淡入淡出动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s ease;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>
