<template>
  <div class="app-container">
    <el-card shadow="never" class="box-card">
      <template #header>
        <div class="card-header">
          <span
            style="
              font-size: 18px;
              font-weight: bold;
              display: flex;
              align-items: center;
              gap: 8px;
            "
          >
            <el-icon><Avatar /></el-icon> 实验室安全准入管理
          </span>
        </div>
      </template>

      <el-tabs
        v-model="activeTab"
        class="custom-tabs"
        @tab-change="handleTabChange"
      >
        <el-tab-pane label="人员资质清单" name="list">
          <div
            class="filter-container"
            style="margin-bottom: 20px; margin-top: 10px"
          >
            <el-input
              v-model="queryParams.keyword"
              placeholder="输入学号或真实姓名搜索"
              style="width: 300px"
              clearable
              @keyup.enter="getUserList"
            >
              <template #prefix
                ><el-icon><Search /></el-icon
              ></template>
            </el-input>
            <el-button
              type="primary"
              icon="Search"
              style="margin-left: 10px"
              @click="getUserList"
              >查询</el-button
            >
          </div>

          <el-table
            v-loading="loading"
            :data="userList"
            border
            style="width: 100%"
            stripe
          >
            <el-table-column
              prop="id"
              label="用户ID"
              width="80"
              align="center"
            />
            <el-table-column
              prop="username"
              label="学号/工号"
              width="150"
              align="center"
            />
            <el-table-column
              prop="realName"
              label="真实姓名"
              width="150"
              align="center"
            />
            <el-table-column
              prop="roleCode"
              label="角色身份"
              width="120"
              align="center"
            >
              <template #default="scope">
                <el-tag v-if="scope.row.roleCode === 'STUDENT'" type="info"
                  >学生</el-tag
                >
                <el-tag v-else-if="scope.row.roleCode === 'TEACHER'"
                  >教师</el-tag
                >
              </template>
            </el-table-column>

            <el-table-column
              label="安全准入资质状态"
              align="center"
              min-width="200"
            >
              <template #default="scope">
                <el-switch
                  v-model="scope.row.qualificationStatus"
                  :active-value="1"
                  :inactive-value="0"
                  active-text="已授权"
                  inactive-text="未取得"
                  inline-prompt
                  style="
                    --el-switch-on-color: #13ce66;
                    --el-switch-off-color: #ff4949;
                  "
                  @change="(val) => handleStatusChange(scope.row, val)"
                />
              </template>
            </el-table-column>

            <el-table-column
              prop="createTime"
              label="注册时间"
              width="180"
              align="center"
            />
          </el-table>

          <div
            style="margin-top: 20px; display: flex; justify-content: flex-end"
          >
            <el-pagination
              v-model:current-page="queryParams.current"
              v-model:page-size="queryParams.size"
              :total="total"
              background
              layout="total, prev, pager, next"
              @current-change="getUserList"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="资质审批待办" name="audit">
          <el-table
            v-loading="applyLoading"
            :data="applyList"
            border
            style="width: 100%; margin-top: 10px"
            stripe
          >
            <el-table-column
              prop="id"
              label="申请单号"
              width="90"
              align="center"
            />
            <el-table-column
              prop="userId"
              label="申请人ID"
              width="120"
              align="center"
            />

            <el-table-column
              prop="reason"
              label="申请理由 / 培训证明"
              min-width="300"
              show-overflow-tooltip
            >
              <template #default="scope">
                <span style="color: #606266">{{ scope.row.reason }}</span>
              </template>
            </el-table-column>

            <el-table-column label="状态" width="100" align="center">
              <template #default>
                <el-tag type="warning">待审批</el-tag>
              </template>
            </el-table-column>

            <el-table-column
              prop="createTime"
              label="申请时间"
              width="180"
              align="center"
            />

            <el-table-column
              label="审批操作"
              width="200"
              align="center"
              fixed="right"
            >
              <template #default="scope">
                <el-button
                  type="success"
                  size="small"
                  icon="Check"
                  @click="handleAudit(scope.row, 'PASSED')"
                >
                  通过
                </el-button>
                <el-button
                  type="danger"
                  size="small"
                  icon="Close"
                  @click="handleAudit(scope.row, 'REJECTED')"
                >
                  驳回
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div
            style="margin-top: 20px; display: flex; justify-content: flex-end"
          >
            <el-pagination
              v-model:current-page="applyParams.current"
              v-model:page-size="applyParams.size"
              :total="applyTotal"
              background
              layout="total, prev, pager, next"
              @current-change="getApplyList"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import request from "@/utils/request";
import { auditQualApply } from "@/api/user"; // 引入你之前封装的 API

// ================= 全局状态 =================
const activeTab = ref("list");

// ================= Tab 1: 人员列表逻辑 =================
const loading = ref(false);
const userList = ref([]);
const total = ref(0);
const queryParams = reactive({ current: 1, size: 10, keyword: "" });

const getUserList = async () => {
  loading.value = true;
  try {
    const res = await request({
      url: "/auth/user/page",
      method: "post",
      data: queryParams,
    });
    const data = res.data || res;
    userList.value = data.records || [];
    total.value = data.total || 0;
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const handleStatusChange = async (row, newStatus) => {
  try {
    await request({
      url: `/auth/user/qualification/${row.id}/${newStatus}`,
      method: "put",
    });
    ElMessage.success(`操作成功！已将用户 [${row.realName}] 状态更新`);
  } catch (error) {
    row.qualificationStatus = newStatus === 1 ? 0 : 1; // 失败回滚开关状态
    ElMessage.error("更新状态失败");
  }
};

// ================= Tab 2: 审批待办逻辑 =================
const applyLoading = ref(false);
const applyList = ref([]);
const applyTotal = ref(0);
const applyParams = reactive({ current: 1, size: 10 });

const getApplyList = async () => {
  applyLoading.value = true;
  try {
    const res = await request({
      url: "/auth/user/qualification/apply/page",
      method: "post",
      data: applyParams,
    });
    const data = res.data || res;
    applyList.value = data.records || [];
    applyTotal.value = data.total || 0;
  } catch (error) {
    console.error(error);
  } finally {
    applyLoading.value = false;
  }
};

// 🌟 核心：处理审批动作 (带 UX 弹窗提示)
const handleAudit = (row, status) => {
  if (status === "REJECTED") {
    ElMessageBox.prompt("请输入驳回理由 (必填)", "驳回申请", {
      confirmButtonText: "确认驳回",
      cancelButtonText: "取消",
      type: "warning",
      inputPattern: /\S+/,
      inputErrorMessage: "驳回理由不能为空",
    })
      .then(async ({ value }) => {
        await submitAuditResult(row.id, status, value);
      })
      .catch(() => {});
  } else {
    ElMessageBox.confirm(
      `确认通过该用户的准入申请吗？系统将自动点亮其申报资质。`,
      "审批通过",
      {
        confirmButtonText: "确认通过",
        cancelButtonText: "取消",
        type: "success",
      },
    )
      .then(async () => {
        await submitAuditResult(row.id, status, "");
      })
      .catch(() => {});
  }
};

// 提交审批结果给后端
const submitAuditResult = async (id, status, comment) => {
  try {
    await auditQualApply({
      id: id,
      auditStatus: status,
      auditComment: comment,
    });
    ElMessage.success(
      status === "PASSED" ? "已通过申请，资质已下发！" : "已成功驳回申请。",
    );
    getApplyList(); // 刷新待办列表
  } catch (error) {
    console.error(error);
  }
};

// ================= Tab 切换联动 =================
const handleTabChange = (tabName) => {
  if (tabName === "list") {
    getUserList();
  } else if (tabName === "audit") {
    getApplyList();
  }
};

// ================= 初始化 =================
onMounted(() => {
  getUserList();
});
</script>

<style scoped>
.custom-tabs {
  margin-top: 10px;
}
</style>
