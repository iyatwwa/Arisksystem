<template>
  <div class="app-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="项目名称">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索项目名/申请人"
            clearable
          />
        </el-form-item>
        <el-form-item label="系统预警风险">
          <el-select
            v-model="queryParams.riskLevel"
            placeholder="全部"
            clearable
            style="width: 160px"
          >
            <el-option label="高风险 (优先处理)" value="HIGH" />
            <el-option label="极高风险 (重点拦截)" value="EXTREME" />
            <el-option label="中风险" value="MID" />
            <el-option label="低风险" value="LOW" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery"
            >过滤查询</el-button
          >
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <div class="table-header">
        <span class="header-title">
          <el-icon color="#F56C6C" style="margin-right: 8px"
            ><BellFilled
          /></el-icon>
          待我审批的实验项目
        </span>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        border
        stripe
      >
        <el-table-column label="项目编号" prop="id" width="100" align="center">
          <template #default="scope"
            ><span>EXP-{{ scope.row.id }}</span></template
          >
        </el-table-column>
        <el-table-column
          label="项目名称"
          prop="projectName"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column
          label="申报人"
          prop="applicantName"
          width="100"
          align="center"
        />
        <el-table-column
          label="实验类型"
          prop="expType"
          width="120"
          align="center"
        />

        <el-table-column
          label="AI 智能风险等级"
          prop="riskLevel"
          width="150"
          align="center"
        >
          <template #default="scope">
            <el-tag
              :type="getRiskTagType(scope.row.riskLevel)"
              effect="dark"
              round
            >
              {{ getRiskLevelText(scope.row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          label="提交时间"
          prop="createTime"
          width="180"
          align="center"
        />

        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="scope">
            <el-button
              type="primary"
              :plain="
                scope.row.riskLevel !== 'HIGH' &&
                scope.row.riskLevel !== 'EXTREME'
              "
              size="small"
              icon="EditPen"
              @click="openAuditDrawer(scope.row)"
            >
              去审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          @size-change="handleQuery"
          @current-change="getList"
        />
      </div>
    </el-card>

    <el-drawer
      v-model="drawerVisible"
      title="实验项目安全准入审核"
      size="600px"
      destroy-on-close
    >
      <div v-if="currentProject" class="drawer-content">
        <div class="ai-report-section">
          <h3 class="section-title">智能评估报告</h3>
          <el-alert
            :type="getRiskTagType(currentProject.riskLevel)"
            :closable="false"
            show-icon
            class="risk-alert"
          >
            <template #title>
              <span style="font-size: 16px; font-weight: bold">
                系统判定：{{ getRiskLevelText(currentProject.riskLevel) }}
              </span>
            </template>
            <p v-if="currentProject.hasDangerChemical">
              ⚠️
              警告：该项目涉及危险化学品使用，已触发专项规则拦截。建议重点审核其应急预案及操作人员资质。
            </p>
            <p v-else>
              ℹ️ 提示：常规实验项目，未检测到重大危险源，建议正常放行。
            </p>
          </el-alert>
          <el-button
            type="primary"
            link
            icon="DataAnalysis"
            @click="goToFullReport(currentProject.id)"
          >
            查看完整 AHP-LEC 多维度雷达图报告 &gt;&gt;
          </el-button>
        </div>

        <el-divider border-style="dashed" />

        <div class="detail-section">
          <h3 class="section-title">申报详情核对</h3>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="项目名称">{{
              currentProject.projectName
            }}</el-descriptions-item>
            <el-descriptions-item label="实验类型">{{
              currentProject.expType
            }}</el-descriptions-item>
            <el-descriptions-item label="实验地点">{{
              currentProject.labLocation
            }}</el-descriptions-item>
            <el-descriptions-item label="参与人数"
              >{{ currentProject.participantCount }} 人</el-descriptions-item
            >
            <el-descriptions-item label="实验目的与内容">
              {{ currentProject.description || "无详细描述" }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <el-divider border-style="dashed" />

        <div class="audit-action-section">
          <h3 class="section-title">审核决策</h3>
          <el-form
            ref="auditFormRef"
            :model="auditForm"
            :rules="auditRules"
            label-position="top"
          >
            <el-form-item label="审批结果" prop="isPass">
              <el-radio-group v-model="auditForm.isPass">
                <el-radio :label="true" border class="radio-pass"
                  >同意准入 (生成准入证)</el-radio
                >
                <el-radio :label="false" border class="radio-reject"
                  >予以驳回 (打回修改)</el-radio
                >
              </el-radio-group>
            </el-form-item>

            <el-form-item label="审核意见" prop="auditComment">
              <el-input
                v-model="auditForm.auditComment"
                type="textarea"
                :rows="4"
                placeholder="请输入审核意见（驳回时必填，告知申请人修改方向）..."
              />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <template #footer>
        <div style="flex: auto">
          <el-button @click="drawerVisible = false">取消关闭</el-button>
          <el-button
            type="primary"
            :loading="submitLoading"
            @click="submitAudit"
            >确认提交审批</el-button
          >
        </div>
      </template>
    </el-drawer>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from "vue";
import { getPendingProjects, submitAuditResult } from "@/api/project";
import { ElMessage, ElMessageBox } from "element-plus";

// ================= 1. 表格与查询核心数据 =================
const tableData = ref([]);
const total = ref(0);
const loading = ref(false);

const queryParams = reactive({
  current: 1,
  size: 10,
  auditStatus: "PENDING",
});

// 获取列表数据 (已经验证极其成功的绝杀逻辑)
const getList = async () => {
  loading.value = true;
  try {
    const res = await getPendingProjects(queryParams);
    let realData = res.records
      ? res
      : res.data?.records
        ? res.data
        : res.data?.data?.records
          ? res.data.data
          : {};
    tableData.value = realData.records || [];
    total.value = realData.total || 0;
  } catch (error) {
    console.error("获取待审批列表失败:", error);
  } finally {
    loading.value = false;
  }
};

// 供搜索按钮调用的查询方法
const handleQuery = () => {
  queryParams.current = 1;
  getList();
};

// ================= 2. UI 渲染辅助函数 =================
// 动态计算风险等级对应的 Element Plus 标签颜色
const getRiskTagType = (level) => {
  const typeMap = {
    LOW: "success", // 绿色
    MID: "warning", // 黄色
    HIGH: "danger", // 红色
    EXTREME: "danger", // 红色
  };
  return typeMap[level] || "info";
};
// 👇 🌟 补上这个缺失的函数：将英文枚举翻译为中文文案
const getRiskLevelText = (level) => {
  const textMap = {
    LOW: "低风险",
    MID: "中风险",
    HIGH: "高风险",
    EXTREME: "极大风险",
  };
  return textMap[level] || "未知风险";
};
// ================= 3. 审批抽屉与提交逻辑 =================
const drawerVisible = ref(false);
const submitLoading = ref(false);
const auditFormRef = ref(null);

const auditForm = reactive({
  projectId: null, // 后端 DTO 需要的字段
  auditStatus: "PASSED", // 默认通过
  auditComment: "",
});

const currentProject = ref({}); // 保存当前正在审批的项目详情，供抽屉内展示用

// 点击列表里的“去审核”按钮，打开抽屉
const openAuditDrawer = (row) => {
  currentProject.value = row;
  auditForm.projectId = row.id; // 绑定当前操作的项目ID
  auditForm.auditStatus = "PASSED";
  auditForm.auditComment = "";
  drawerVisible.value = true;
};

// 终极动作：提交审批结果给后端
const submitAudit = async () => {
  if (!auditForm.auditComment && auditForm.auditStatus === "REJECTED") {
    ElMessage.warning("驳回时必须填写审批意见！");
    return;
  }

  submitLoading.value = true;
  try {
    await submitAuditResult(auditForm);
    ElMessage.success("审批处理成功！");
    drawerVisible.value = false; // 关闭抽屉
    getList(); // 重新拉取最新的待审批列表（刚才那条会消失）
  } catch (error) {
    console.error("审批提交失败:", error);
  } finally {
    submitLoading.value = false;
  }
};

onMounted(() => {
  getList();
});
</script>
<!-- <script setup>
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { getPendingProjects, submitAuditResult } from "@/api/project"; // 🌟 引入真接口

const router = useRouter();

const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
// 定义查询参数（专门查待审批的）
const queryParams = reactive({
  current: 1,
  size: 10,
  auditStatus: "PENDING", // 只查待审批的项目
});

// --- 抽屉相关状态 ---
const drawerVisible = ref(false);
const submitLoading = ref(false);
const currentProject = ref(null);
const auditFormRef = ref(null);

const auditForm = reactive({
  projectId: null,
  isPass: null,
  auditComment: "",
});

// 动态表单校验规则：如果选择了驳回，则意见必填
const auditRules = reactive({
  isPass: [{ required: true, message: "请选择审批结果", trigger: "change" }],
  auditComment: [
    {
      validator: (rule, value, callback) => {
        if (auditForm.isPass === false && !value.trim()) {
          callback(new Error("驳回操作必须填写审核意见！"));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
});

// 获取待办列表 (这里同样先用 Mock 数据演示界面效果)
const handleQuery = () => {
  loading.value = true;
  setTimeout(() => {
    // ✅ 改成干净的空数组，等待后端投喂
    const tableData = ref([]);
    const total = ref(0); // 顺便加个总数用于分页
    const loading = ref(false);
    total.value = 2;
    loading.value = false;
  }, 500);
};
// 打开审核抽屉
const openAuditDrawer = (row) => {
  currentProject.value = row;
  auditForm.projectId = row.id;
  auditForm.isPass = null;
  auditForm.auditComment = "";
  drawerVisible.value = true;
};

// 提交审核
const submitAudit = () => {
  if (!auditFormRef.value) return;
  auditFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true;
      try {
        // 🌟 解除真实 API 调用注释
        await submitAuditResult(auditForm);

        ElMessage.success(
          auditForm.isPass
            ? "审批通过！已为其生成准入证。"
            : "已驳回，并通知申请人。",
        );
        drawerVisible.value = false;
        handleQuery(); // 重新刷新列表
      } catch (error) {
        console.error(error);
      } finally {
        submitLoading.value = false;
      }
    }
  });
};

// 跳转完整报告
const goToFullReport = (id) => {
  drawerVisible.value = false; // 先关抽屉
  router.push({ path: "/assessment/report", query: { id } });
};

// 字典工具
const getRiskLevelText = (level) => {
  const map = {
    LOW: "低风险",
    MID: "中风险",
    HIGH: "高风险",
    EXTREME: "极高风险",
  };
  return map[level] || "未知";
};
const getRiskTagType = (level) => {
  const map = {
    LOW: "success",
    MID: "warning",
    HIGH: "danger",
    EXTREME: "danger",
  };
  return map[level] || "info";
};

// 🌟 带有全链路追踪的终极获取数据方法
const getList = async () => {
  loading.value = true;
  console.log("📍 [节点 1] 开启 Loading，准备发送 API 请求...");

  try {
    const res = await getPendingProjects(queryParams);
    console.log("📍 [节点 2] 请求成功！接收到后端原始返回:", res);

    // 🌟 核心数据解构修复 (专治各种 Axios 拦截器包装)
    // 根据你看到的 JSON，真实的分页数据在 data 字段里
    let realData = {};
    if (res.records) {
      realData = res; // 拦截器已经把 data 剥离了
    } else if (res.data && res.data.records) {
      realData = res.data; // 标准的 { code, data, msg } 结构
    } else if (res.data && res.data.data && res.data.data.records) {
      realData = res.data.data; // 被 Axios 和拦截器包了两层的结构
    }

    // 赋值给响应式变量
    tableData.value = realData.records || [];
    total.value = realData.total || 0;

    console.log(
      "📍 [节点 3] 数据赋值成功！tableData 长度:",
      tableData.value.length,
    );
  } catch (error) {
    console.error("❌ [异常捕捉] 获取待审批列表失败:", error);
  } finally {
    loading.value = false;
    console.log("📍 [节点 4] 强制关闭 Loading 状态");
  }
};

// 🌟 页面一加载，就立刻去后端拿真数据

onMounted(() => {
  handleQuery();
});
</script> -->

<style lang="scss" scoped>
.app-container {
  padding: 10px;

  .search-card {
    margin-bottom: 20px;
    border: none;
    .el-form-item {
      margin-bottom: 0;
    }
  }

  .table-card {
    border: none;
    .table-header {
      margin-bottom: 20px;
      .header-title {
        font-size: 16px;
        font-weight: bold;
        display: flex;
        align-items: center;
      }
    }
    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }

  /* 抽屉内部样式 */
  .drawer-content {
    padding: 0 10px;

    .section-title {
      font-size: 16px;
      color: #303133;
      border-left: 4px solid #409eff;
      padding-left: 10px;
      margin-top: 0;
      margin-bottom: 15px;
    }

    .risk-alert {
      margin-bottom: 15px;
      :deep(.el-alert__title) {
        font-size: 15px;
      }
      p {
        margin: 8px 0 0 0;
        line-height: 1.5;
      }
    }

    .audit-action-section {
      background: #f8f9fa;
      padding: 20px;
      border-radius: 8px;

      .radio-pass.is-checked {
        border-color: #67c23a;
        color: #67c23a;
      }
      .radio-reject.is-checked {
        border-color: #f56c6c;
        color: #f56c6c;
      }
    }
  }
}
</style>
