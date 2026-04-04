<template>
  <div class="login-container">
    <el-card class="login-card" shadow="hover">
      <div class="logo-wrapper">
        <el-icon :size="40" color="#409EFF"><Monitor /></el-icon>
        <h2 class="title">高校实验项目智能准入系统</h2>
      </div>

      <el-form
        v-if="isLoginMode"
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="form-box animate__animated animate__fadeIn"
      >
        <h3 class="form-title">账号登录</h3>
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            prefix-icon="User"
            placeholder="请输入学号/工号/账号"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            prefix-icon="Lock"
            type="password"
            show-password
            placeholder="请输入密码"
            size="large"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-button
          type="primary"
          :loading="loading"
          class="submit-btn"
          size="large"
          @click="handleLogin"
        >
          登 录
        </el-button>
        <div class="toggle-text">
          还没有账号？
          <el-button link type="primary" @click="toggleMode"
            >立即注册</el-button
          >
        </div>
      </el-form>

      <el-form
        v-else
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="form-box animate__animated animate__fadeIn"
      >
        <h3 class="form-title">新用户注册</h3>
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            prefix-icon="User"
            placeholder="设置登录账号 (如学号)"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="realName">
          <el-input
            v-model="registerForm.realName"
            prefix-icon="Postcard"
            placeholder="请输入您的真实姓名"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            prefix-icon="Lock"
            type="password"
            show-password
            placeholder="设置密码 (至少6位)"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="roleCode">
          <el-radio-group v-model="registerForm.roleCode">
            <el-radio label="STUDENT" border>我是学生</el-radio>
            <el-radio label="TEACHER" border>我是教师</el-radio>
            <el-radio label="ADMIN" border>我是安全员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-collapse-transition>
          <div v-if="registerForm.roleCode === 'ADMIN'">
            <el-form-item
              prop="managedExpType"
              :rules="[
                {
                  required: true,
                  message: '请选择您负责的安全领域',
                  trigger: 'change',
                },
              ]"
            >
              <el-select
                v-model="registerForm.managedExpType"
                placeholder="请选择您负责审批的实验类型"
                size="large"
                style="width: 100%"
              >
                <el-option
                  label="化学合成与分析 (化院/材院)"
                  value="CHEMICAL"
                />
                <el-option
                  label="生物培养与工程 (生科/医学院)"
                  value="BIOLOGICAL"
                />
                <el-option
                  label="机械加工与材料 (机电/土木)"
                  value="MECHANICAL"
                />
                <el-option
                  label="物理测试与电子 (物理/信工)"
                  value="PHYSICAL"
                />
                <el-option label="全领域 (校级超级安全员)" value="ALL" />
              </el-select>
            </el-form-item>
          </div>
        </el-collapse-transition>
        <el-button
          type="success"
          :loading="loading"
          class="submit-btn"
          size="large"
          @click="handleRegister"
        >
          确 认 注 册
        </el-button>
        <div class="toggle-text">
          已有账号？
          <el-button link type="primary" @click="toggleMode"
            >返回登录</el-button
          >
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { useUserStore } from "@/store/user";
import { userRegister } from "@/api/auth";

const router = useRouter();
const userStore = useUserStore();

// 状态控制
const isLoginMode = ref(true); // true: 登录模式, false: 注册模式
const loading = ref(false);

// 切换模式
const toggleMode = () => {
  isLoginMode.value = !isLoginMode.value;
};

// ================= 登录逻辑 =================
const loginFormRef = ref(null);
const loginForm = reactive({ username: "", password: "" });
const loginRules = {
  username: [{ required: true, message: "请输入账号", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
};

const handleLogin = () => {
  loginFormRef.value?.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        await userStore.userLogin(loginForm);
        ElMessage.success("登录成功，欢迎回来！");
        router.push("/"); // 跳回首页大屏
      } catch (error) {
        console.error("登录失败", error);
      } finally {
        loading.value = false;
      }
    }
  });
};

// ================= 注册逻辑 =================
const registerFormRef = ref(null);
const registerForm = reactive({
  username: "",
  password: "",
  realName: "",
  roleCode: "STUDENT",
  managedExpType: "", // 默认空
});
const registerRules = {
  username: [{ required: true, message: "请设置账号", trigger: "blur" }],
  realName: [{ required: true, message: "请输入真实姓名", trigger: "blur" }],
  password: [
    { required: true, message: "请设置密码", trigger: "blur" },
    { min: 6, message: "密码长度不能少于 6 位", trigger: "blur" },
  ],
};

const handleRegister = () => {
  registerFormRef.value?.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        // 调用注册 API
        await userRegister(registerForm);
        ElMessage.success("注册成功！请使用新账号登录。");
        // 注册成功后自动切回登录页，并清空密码
        loginForm.username = registerForm.username;
        loginForm.password = "";
        toggleMode();
      } catch (error) {
        console.error("注册失败", error);
      } finally {
        loading.value = false;
      }
    }
  });
};
</script>

<style lang="scss" scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);

  .login-card {
    width: 420px;
    border-radius: 12px;
    padding: 20px;

    .logo-wrapper {
      text-align: center;
      margin-bottom: 30px;
      .title {
        font-size: 22px;
        color: #303133;
        margin-top: 10px;
        font-weight: bold;
      }
    }

    .form-box {
      .form-title {
        text-align: center;
        margin-bottom: 25px;
        color: #606266;
        font-weight: 500;
      }

      .submit-btn {
        width: 100%;
        margin-top: 10px;
        font-weight: bold;
      }

      .toggle-text {
        text-align: center;
        margin-top: 20px;
        font-size: 14px;
        color: #909399;
      }
    }
  }
}

/* 简单的淡入动画，让切换不突兀 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(5px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.animate__fadeIn {
  animation: fadeIn 0.4s ease-out forwards;
}
</style>
