<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="profile-card">
          <div class="avatar-wrapper">
            <el-avatar
              :size="100"
              src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
            />
          </div>
          <div class="user-info-main">
            <div class="username">
              {{ userInfo.realName || userInfo.username || "未知用户" }}
            </div>
            <div class="role-tag">
              <el-tag effect="plain" type="info" round>{{
                getRoleText(userInfo.roleCode)
              }}</el-tag>
            </div>
          </div>

          <el-divider border-style="dashed" />

          <div class="qualification-section">
            <div class="section-title">实验室安全准入资质</div>
            <div
              v-if="userInfo.qualificationStatus === 1"
              class="status-box is-qualified"
            >
              <el-icon :size="30"><CircleCheckFilled /></el-icon>
              <span>已取得准入资格</span>
            </div>
            <div v-else class="status-box is-unqualified">
              <el-icon :size="30"><WarningFilled /></el-icon>
              <span>未取得准入资格</span>
            </div>
            <p class="status-tip" v-if="userInfo.qualificationStatus === 1">
              您的资质在有效期内，可正常申报高风险及含危化品的实验项目。
            </p>
            <p class="status-tip text-danger" v-else>
              ⚠️
              您尚未通过实验室安全培训考试。在此状态下，系统将自动拦截您涉及高风险或特种设备的实验申报。请尽快前往知识库进行学习并参加考试。
            </p>
          </div>

          <el-divider border-style="dashed" />

          <div class="user-details">
            <div class="detail-item">
              <span
                ><el-icon><User /></el-icon> 登录账号</span
              >
              <span>{{ userInfo.username }}</span>
            </div>
            <div class="detail-item">
              <span
                ><el-icon><Calendar /></el-icon> 注册时间</span
              >
              <span>{{ userInfo.createTime || "2026-02-01" }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="hover" class="settings-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本资料" name="basic">
              <el-form label-width="100px" class="setting-form">
                <el-form-item label="真实姓名">
                  <el-input
                    v-model="basicForm.realName"
                    placeholder="请输入真实姓名"
                  />
                </el-form-item>
                <el-form-item label="手机号码">
                  <el-input
                    v-model="basicForm.phone"
                    placeholder="请输入联系方式"
                  />
                </el-form-item>
                <el-form-item label="所属院系">
                  <el-input value="化学与材料工程学院" disabled />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateBasic"
                    >保存修改</el-button
                  >
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="修改密码" name="password">
              <el-form
                ref="pwdFormRef"
                :model="pwdForm"
                :rules="pwdRules"
                label-width="100px"
                class="setting-form"
              >
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input
                    v-model="pwdForm.oldPassword"
                    type="password"
                    show-password
                    placeholder="请输入当前使用的密码"
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="pwdForm.newPassword"
                    type="password"
                    show-password
                    placeholder="请输入新密码（至少6位）"
                  />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input
                    v-model="pwdForm.confirmPassword"
                    type="password"
                    show-password
                    placeholder="请再次输入新密码"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button
                    type="danger"
                    :loading="pwdLoading"
                    @click="handleUpdatePassword"
                    >确认修改密码</el-button
                  >
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { useUserStore } from "@/store/user";
import { updatePassword } from "@/api/auth";

const router = useRouter();
const userStore = useUserStore();

// 🌟 直接从 Pinia 中读取当前登录用户的信息
const userInfo = computed(() => userStore.userInfo);

const activeTab = ref("basic");

// --- 基本资料逻辑 ---
const basicForm = reactive({
  realName: userInfo.value.realName || "",
  phone: "",
});

const handleUpdateBasic = () => {
  ElMessage.success("基本资料已更新（模拟）");
  // 实际开发中这里要调后端接口更新 sys_user 表，然后重新拉取 userInfo
};

// --- 修改密码逻辑 ---
const pwdFormRef = ref(null);
const pwdLoading = ref(false);

const pwdForm = reactive({
  oldPassword: "",
  newPassword: "",
  confirmPassword: "",
});

// 自定义验证规则：确认密码必须和新密码一致
const validateConfirmPwd = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("请再次输入新密码"));
  } else if (value !== pwdForm.newPassword) {
    callback(new Error("两次输入的新密码不一致！"));
  } else {
    callback();
  }
};

const pwdRules = reactive({
  oldPassword: [{ required: true, message: "请输入原密码", trigger: "blur" }],
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { min: 6, message: "密码长度不能少于 6 个字符", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPwd, trigger: "blur" },
  ],
});

const handleUpdatePassword = () => {
  if (!pwdFormRef.value) return;
  pwdFormRef.value.validate(async (valid) => {
    if (valid) {
      pwdLoading.value = true;

      // 模拟请求后端修改密码接口
      try {
        await updatePassword(pwdForm);
        ElMessage.success("密码修改成功！请使用新密码重新登录。");
        await userStore.userLogout();
        router.push("/login");
      } finally {
        pwdLoading.value = false;
      }
    }
  });
};

// 字典转化工具
const getRoleText = (code) => {
  const map = {
    STUDENT: "学生 (申请人)",
    TEACHER: "指导教师",
    ADMIN: "实验室管理员",
  };
  return map[code] || code || "普通用户";
};
</script>

<style lang="scss" scoped>
.app-container {
  padding: 10px;

  .profile-card {
    height: 100%;

    .avatar-wrapper {
      text-align: center;
      margin-top: 20px;
    }

    .user-info-main {
      text-align: center;
      margin-top: 15px;
      margin-bottom: 20px;

      .username {
        font-size: 20px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 10px;
      }
    }

    .qualification-section {
      padding: 10px 0;

      .section-title {
        font-size: 14px;
        color: #909399;
        margin-bottom: 15px;
      }

      .status-box {
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 15px;
        border-radius: 8px;
        font-size: 18px;
        font-weight: bold;
        gap: 10px;

        &.is-qualified {
          background-color: #f0f9eb;
          color: #67c23a;
          border: 1px solid #e1f3d8;
        }

        &.is-unqualified {
          background-color: #fef0f0;
          color: #f56c6c;
          border: 1px solid #fde2e2;
        }
      }

      .status-tip {
        margin-top: 15px;
        font-size: 13px;
        color: #606266;
        line-height: 1.5;

        &.text-danger {
          color: #f56c6c;
        }
      }
    }

    .user-details {
      .detail-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 0;
        font-size: 14px;
        color: #606266;
        border-bottom: 1px solid #f0f2f5;

        &:last-child {
          border-bottom: none;
        }
      }
    }
  }

  .settings-card {
    height: 100%;

    .setting-form {
      max-width: 500px;
      margin-top: 30px;
      margin-left: 20px;
    }
  }
}
</style>
