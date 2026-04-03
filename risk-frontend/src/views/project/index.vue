<template>
  <div class="app-container">
    <el-card shadow="never" class="search-card">
      <el-form
        :inline="true"
        :model="queryParams"
        ref="queryFormRef"
        class="demo-form-inline"
      >
        <el-form-item label="项目名称" prop="keyword">
          <el-input
            v-model="queryParams.keyword"
            placeholder="请输入项目名称关键字"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="风险等级" prop="riskLevel">
          <el-select
            v-model="queryParams.riskLevel"
            placeholder="全部"
            clearable
            style="width: 160px"
          >
            <el-option label="低风险" value="LOW" />
            <el-option label="中风险" value="MID" />
            <el-option label="高风险" value="HIGH" />
            <el-option label="极高风险" value="EXTREME" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批状态" prop="auditStatus">
          <el-select
            v-model="queryParams.auditStatus"
            placeholder="全部"
            clearable
            style="width: 160px"
          >
            <el-option label="草稿" value="DRAFT" />
            <el-option label="待审批" value="PENDING" />
            <el-option label="已通过" value="PASSED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery"
            >查询</el-button
          >
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <div class="table-header-ops">
        <el-button
          type="primary"
          icon="Plus"
          @click="router.push('/project/apply')"
          >新建申报</el-button
        >
        <el-button
          type="success"
          icon="Download"
          plain
          :disabled="multipleSelection.length === 0"
          >批量下载准入证</el-button
        >
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="项目编号" prop="id" width="100" align="center">
          <template #default="scope">
            <span>EXP-{{ scope.row.id }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="项目名称"
          prop="projectName"
          min-width="180"
          show-overflow-tooltip
        />
        <el-table-column
          label="实验类型"
          prop="expType"
          width="120"
          align="center"
        />

        <el-table-column
          label="系统评估风险"
          prop="riskLevel"
          width="120"
          align="center"
        >
          <template #default="scope">
            <el-tag :type="getRiskTagType(scope.row.riskLevel)" effect="dark">
              {{ getRiskLevelText(scope.row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          label="当前状态"
          prop="auditStatus"
          width="100"
          align="center"
        >
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.auditStatus)">
              {{ getStatusText(scope.row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          label="申报时间"
          prop="createTime"
          width="180"
          align="center"
        />

        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button
              link
              type="primary"
              icon="View"
              @click="handleViewReport(scope.row)"
              >评估报告</el-button
            >
            <el-button
              v-if="scope.row.auditStatus === 'PASSED'"
              link
              type="success"
              icon="Postcard"
            >
              准入证
            </el-button>
            <el-button
              v-if="
                scope.row.auditStatus === 'PENDING' ||
                scope.row.auditStatus === 'DRAFT'
              "
              link
              type="danger"
              icon="Delete"
              @click="handleDelete(scope.row)"
            >
              撤销
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :background="true"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleQuery"
          @current-change="handleQuery"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { getProjectPageList } from "@/api/project";
import { useUserStore } from "@/store/user";
const router = useRouter();

// 状态控制
const loading = ref(false);
const queryFormRef = ref(null);
const multipleSelection = ref([]);
const userStore = useUserStore();

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: "",
  riskLevel: "",
  auditStatus: "",
});

// 表格总数据量
const total = ref(0);
// 表格数据流
const tableData = ref([]);

// // 获取表格数据 (这里为了直接看到效果，我们先使用前端 Mock 数据。等后端写了分页查询接口，直接替换为 Axios 调用即可)
// const handleQuery = () => {
//   loading.value = true;
//   // 模拟网络请求延迟
//   //只需要把 setTimeout 里的代码换成 await getProjectPageList(queryParams)
//   setTimeout(() => {
//     tableData.value = [
//       {
//         id: 10,
//         projectName: "高分子材料合成与性能测试实验",
//         expType: "化学合成",
//         riskLevel: "HIGH",
//         auditStatus: "PENDING",
//         createTime: "2026-03-02 10:30:00",
//       },
//       {
//         id: 9,
//         projectName: "基础电路原理实验",
//         expType: "物理测试",
//         riskLevel: "LOW",
//         auditStatus: "PASSED",
//         createTime: "2026-02-28 14:15:22",
//       },
//       {
//         id: 8,
//         projectName: "大肠杆菌基因重组实验",
//         expType: "生物培养",
//         riskLevel: "MID",
//         auditStatus: "REJECTED",
//         createTime: "2026-02-25 09:10:05",
//       },
//       {
//         id: 7,
//         projectName: "放射性同位素示踪实验",
//         expType: "物理测试",
//         riskLevel: "EXTREME",
//         auditStatus: "DRAFT",
//         createTime: "2026-02-20 16:40:11",
//       },
//     ];
//     total.value = 4;
//     loading.value = false;
//   }, 500);
// };
const handleQuery = async () => {
  loading.value = true;
  try {
    // 把当前登录用户的 ID 塞进查询条件里，只查“我的”项目
    queryParams.applicantId = userStore.userInfo?.id;

    // 发起真实的 Axios 请求打向 Java 后端
    const res = await getProjectPageList(queryParams);

    // MyBatis-Plus 返回的 Page 对象里，records 是数据数组，total 是总条数
    tableData.value = res.records;
    total.value = res.total;
  } catch (error) {
    console.error("查询列表失败", error);
  } finally {
    loading.value = false;
  }
};
// 重置查询条件
const resetQuery = () => {
  if (queryFormRef.value) {
    queryFormRef.value.resetFields();
  }
  handleQuery();
};

// 多选框选中事件
const handleSelectionChange = (val) => {
  multipleSelection.value = val;
};

// 跳转到评估报告页
const handleViewReport = (row) => {
  router.push({
    path: "/assessment/report",
    query: { id: row.id },
  });
};

// 模拟删除/撤销操作
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要撤销项目 "${row.projectName}" 的申报吗？`,
    "警告",
    {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    },
  )
    .then(() => {
      ElMessage.success("撤销成功");
      handleQuery(); // 重新刷新表格
    })
    .catch(() => {});
};

// --- 字典转化工具函数 ---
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
  }; // Element没有黑底，极高风险用danger
  return map[level] || "info";
};

const getStatusText = (status) => {
  const map = {
    DRAFT: "草稿",
    PENDING: "待审批",
    PASSED: "已通过",
    REJECTED: "已驳回",
  };
  return map[status] || "未知";
};

const getStatusTagType = (status) => {
  const map = {
    DRAFT: "info",
    PENDING: "primary",
    PASSED: "success",
    REJECTED: "danger",
  };
  return map[status] || "info";
};

// 页面加载时自动请求数据
onMounted(() => {
  handleQuery();
});
</script>

<style lang="scss" scoped>
.app-container {
  padding: 10px;

  .search-card {
    margin-bottom: 20px;
    border: none;

    /* 调整搜索表单的底部间距 */
    .el-form-item {
      margin-bottom: 0;
    }
  }

  .table-card {
    border: none;

    .table-header-ops {
      margin-bottom: 15px;
      display: flex;
      justify-content: flex-start;
    }

    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
