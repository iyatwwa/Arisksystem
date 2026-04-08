<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="panel-group">
      <el-col :span="6" class="card-panel-col">
        <el-card shadow="hover" class="data-card bg-blue">
          <div class="card-icon">
            <el-icon><DocumentCopy /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">累计申报总数</div>
            <div class="card-num">
              {{ statData.totalProjects || 0 }} <span class="unit">项</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6" class="card-panel-col">
        <el-card shadow="hover" class="data-card bg-green">
          <div class="card-icon">
            <el-icon><DataLine /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">综合项目通过率</div>
            <div class="card-num">{{ statData.passRate || "0%" }}</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6" class="card-panel-col">
        <el-card shadow="hover" class="data-card bg-red">
          <div class="card-icon">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">高危风险预警数</div>
            <div class="card-num">
              {{ statData.highRiskCount || 0 }} <span class="unit">项</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6" class="card-panel-col">
        <el-card shadow="hover" class="data-card bg-purple">
          <div class="card-icon">
            <el-icon><Stamp /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">人员准入授权率</div>
            <div class="card-num">{{ statData.qualifiedRate || "0%" }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-group">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <el-icon><PieChart /></el-icon> 实验室风险等级分布
            </div>
          </template>
          <div ref="riskPieChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <el-icon><Histogram /></el-icon> 申报实验类型统计
            </div>
          </template>
          <div ref="typeBarChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from "vue";
import * as echarts from "echarts";
import { getDashboardStat } from "@/api/project"; // 确保路径正确

const statData = reactive({});
const riskPieChartRef = ref(null);
const typeBarChartRef = ref(null);

// 风险等级映射字典
const riskMap = {
  LOW: "低风险",
  MID: "中风险",
  HIGH: "高风险",
  EXTREME: "极大风险",
};
const typeMap = {
  CHEMICAL: "化学类",
  BIOLOGICAL: "生物类",
  MECHANICAL: "机电类",
  PHYSICAL: "物理类",
};

const initData = async () => {
  try {
    const res = await getDashboardStat();
    const data = res.data || res;
    Object.assign(statData, data);

    // 等待 DOM 渲染完毕后初始化图表
    nextTick(() => {
      initRiskPieChart(data.riskDist);
      initTypeBarChart(data.typeDist);
    });
  } catch (error) {
    console.error("获取大屏数据失败", error);
  }
};

const initRiskPieChart = (riskDist) => {
  if (!riskDist || !riskPieChartRef.value) return;
  const myChart = echarts.init(riskPieChartRef.value);

  // 将后端 Map 转换为 ECharts 需要的数组结构
  const chartData = Object.keys(riskDist).map((key) => ({
    name: riskMap[key] || key,
    value: riskDist[key],
  }));

  const option = {
    tooltip: { trigger: "item" },
    legend: { top: "5%", left: "center" },
    color: ["#67C23A", "#E6A23C", "#F56C6C", "#8B0000"], // 绿 黄 红 深红
    series: [
      {
        name: "风险等级",
        type: "pie",
        radius: ["40%", "70%"],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: "#fff", borderWidth: 2 },
        label: { show: false, position: "center" },
        emphasis: {
          label: { show: true, fontSize: "20", fontWeight: "bold" },
        },
        labelLine: { show: false },
        data: chartData,
      },
    ],
  };
  myChart.setOption(option);
  window.addEventListener("resize", () => myChart.resize()); // 监听窗口缩放自适应
};

const initTypeBarChart = (typeDist) => {
  if (!typeDist || !typeBarChartRef.value) return;
  const myChart = echarts.init(typeBarChartRef.value);

  const categories = Object.keys(typeDist).map((k) => typeMap[k] || k);
  const values = Object.values(typeDist);

  const option = {
    tooltip: { trigger: "axis", axisPointer: { type: "shadow" } },
    grid: { left: "3%", right: "4%", bottom: "3%", containLabel: true },
    xAxis: {
      type: "category",
      data: categories,
      axisTick: { alignWithLabel: true },
    },
    yAxis: { type: "value", minInterval: 1 }, // 最小间隔为1，防止出现半个项目
    series: [
      {
        name: "项目数",
        type: "bar",
        barWidth: "40%",
        data: values,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "#83bff6" },
            { offset: 0.5, color: "#188df0" },
            { offset: 1, color: "#188df0" },
          ]),
          borderRadius: [4, 4, 0, 0],
        },
      },
    ],
  };
  myChart.setOption(option);
  window.addEventListener("resize", () => myChart.resize());
};

onMounted(() => {
  initData();
});
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 20px;

  .card-panel-col {
    margin-bottom: 20px;
  }

  .data-card {
    border: none;
    color: #fff;
    border-radius: 12px;

    // 渐变色卡片UI
    &.bg-blue {
      background: linear-gradient(135deg, #409eff, #3a8ee6);
    }
    &.bg-green {
      background: linear-gradient(135deg, #67c23a, #5daf34);
    }
    &.bg-red {
      background: linear-gradient(135deg, #f56c6c, #dd6161);
    }
    &.bg-purple {
      background: linear-gradient(135deg, #9c27b0, #7b1fa2);
    }

    :deep(.el-card__body) {
      display: flex;
      align-items: center;
      padding: 25px;
    }

    .card-icon {
      font-size: 48px;
      margin-right: 20px;
      opacity: 0.8;
      transition: all 0.3s;
    }

    &:hover .card-icon {
      transform: scale(1.1); // 悬浮放大动画
      opacity: 1;
    }

    .card-info {
      flex: 1;
      text-align: right;

      .card-title {
        font-size: 16px;
        margin-bottom: 12px;
        opacity: 0.9;
      }
      .card-num {
        font-size: 32px;
        font-weight: bold;
        .unit {
          font-size: 14px;
          font-weight: normal;
          opacity: 0.8;
        }
      }
    }
  }

  .chart-group {
    margin-top: 10px;

    .chart-card {
      border-radius: 12px;
      .card-header {
        font-weight: bold;
        font-size: 16px;
        display: flex;
        align-items: center;
        gap: 8px;
        color: #303133;
      }
    }
  }
}
</style>
