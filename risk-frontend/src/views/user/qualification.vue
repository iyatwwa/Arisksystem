<template>
  <div class="app-container">
    <el-card shadow="never" class="box-card">
      <template #header>
        <div class="card-header">
          <span class="title"
            ><el-icon><Medal /></el-icon> 实验室安全准入资质管理</span
          >
        </div>
      </template>

      <div class="filter-container" style="margin-bottom: 20px">
        <el-input
          v-model="queryParams.keyword"
          placeholder="搜索账号或真实姓名"
          style="width: 300px; margin-right: 15px"
          clearable
          @keyup.enter="handleFilter"
        >
          <template #prefix
            ><el-icon><Search /></el-icon
          ></template>
        </el-input>
        <el-button type="primary" icon="Search" @click="handleFilter"
          >搜索</el-button
        >
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="userList"
        border
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="用户ID" width="80" align="center" />
        <el-table-column
          prop="username"
          label="账号 (学号/工号)"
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
          label="系统角色"
          width="120"
          align="center"
        >
          <template #default="scope">
            <el-tag v-if="scope.row.roleCode === 'STUDENT'" type="info"
              >学生</el-tag
            >
            <el-tag v-else-if="scope.row.roleCode === 'TEACHER'" type="warning"
              >教师</el-tag
            >
            <el-tag v-else-if="scope.row.roleCode === 'ADMIN'" type="danger"
              >安全员</el-tag
            >
            <el-tag v-else>{{ scope.row.roleCode }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="注册时间" align="center" />

        <el-table-column
          label="实验室准入资格"
          align="center"
          width="200"
          fixed="right"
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
      </el-table>

      <div
        class="pagination-container"
        style="margin-top: 20px; display: flex; justify-content: flex-end"
      >
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          background
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { getUserPageList, updateQualification } from "@/api/user";

const loading = ref(false);
const userList = ref([]);
const total = ref(0);

const queryParams = reactive({
  current: 1,
  size: 10,
  keyword: "",
});

// 加载列表数据
const getList = async () => {
  loading.value = true;
  try {
    const res = await getUserPageList(queryParams);
    // 根据后端 mybatis-plus 分页插件的返回结构，通常是 res.data.records 和 res.data.total
    const data = res.data || res;
    userList.value = data.records || [];
    total.value = data.total || 0;
  } catch (error) {
    console.error("获取用户列表失败", error);
  } finally {
    loading.value = false;
  }
};

const handleFilter = () => {
  queryParams.current = 1;
  getList();
};

const resetQuery = () => {
  queryParams.keyword = "";
  handleFilter();
};

// 🌟 修改资质状态的终极操作
const handleStatusChange = async (row, newStatus) => {
  const statusText = newStatus === 1 ? "授予" : "撤销";
  try {
    await ElMessageBox.confirm(
      `确认要 ${statusText} 用户 [${row.realName}] 的实验室准入资格吗？`,
      "系统提示",
      { confirmButtonText: "确定", cancelButtonText: "取消", type: "warning" },
    );

    // 调后端接口
    await updateQualification(row.id, newStatus);
    ElMessage.success(`成功${statusText}了准入资格！`);
  } catch (error) {
    // 如果用户点了取消，或者网络请求失败，把 Switch 开关的状态拨回去
    row.qualificationStatus = newStatus === 1 ? 0 : 1;
    if (error !== "cancel") {
      console.error("修改状态失败", error);
    }
  }
};

onMounted(() => {
  getList();
});
</script>

<style scoped>
.title {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
