<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="panel-group">
      <el-col :span="8" class="card-panel-col">
        <el-card shadow="hover" class="data-card">
          <div class="card-icon-wrapper icon-blue">
            <el-icon :size="48"><Document /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">本月申请项目</div>
            <div class="card-num">128</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8" class="card-panel-col">
        <el-card shadow="hover" class="data-card">
          <div class="card-icon-wrapper icon-yellow">
            <el-icon :size="48"><Clock /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">待审批项目</div>
            <div class="card-num">15</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8" class="card-panel-col">
        <el-card shadow="hover" class="data-card">
          <div class="card-icon-wrapper icon-red">
            <el-icon :size="48"><Warning /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">高风险预警项目</div>
            <div class="card-num">23</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row class="chart-row">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="chart-header">
              <span>近期实验项目申报趋势 (近6个月)</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="chart-header">
              <span>实验类型分布</span>
            </div>
          </template>
          <div ref="typeChartRef" class="chart-box-small"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="chart-header">
              <span>风险等级评估分布</span>
            </div>
          </template>
          <div ref="riskChartRef" class="chart-box-small"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from "vue";
import * as echarts from "echarts";

// DOM 引用
const trendChartRef = ref(null);
const typeChartRef = ref(null);
const riskChartRef = ref(null);

// ECharts 实例引用，方便在窗口调整时重绘
let trendChart = null;
let typeChart = null;
let riskChart = null;

// 初始化趋势折线图
const initTrendChart = () => {
  trendChart = echarts.init(trendChartRef.value);
  const option = {
    tooltip: { trigger: "axis" },
    grid: { left: "3%", right: "4%", bottom: "3%", containLabel: true },
    xAxis: {
      type: "category",
      boundaryGap: false,
      data: ["10月", "11月", "12月", "1月", "2月", "3月"],
    },
    yAxis: { type: "value" },
    series: [
      {
        name: "申报数量",
        type: "line",
        smooth: true,
        itemStyle: { color: "#409EFF" },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(64,158,255,0.5)" },
            { offset: 1, color: "rgba(64,158,255,0.0)" },
          ]),
        },
        data: [45, 62, 58, 89, 105, 128],
      },
    ],
  };
  trendChart.setOption(option);
};

// 初始化类型饼图
const initTypeChart = () => {
  typeChart = echarts.init(typeChartRef.value);
  const option = {
    tooltip: { trigger: "item" },
    legend: { bottom: "0%", left: "center" },
    color: ["#409EFF", "#67C23A", "#E6A23C", "#F56C6C", "#909399"],
    series: [
      {
        name: "实验类型",
        type: "pie",
        radius: "60%",
        data: [
          { value: 35, name: "化学合成" },
          { value: 25, name: "生物培养" },
          { value: 20, name: "物理测试" },
          { value: 15, name: "机械加工" },
          { value: 5, name: "其他" },
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: "rgba(0, 0, 0, 0.5)",
          },
        },
      },
    ],
  };
  typeChart.setOption(option);
};

// 初始化风险等级环形图
const initRiskChart = () => {
  riskChart = echarts.init(riskChartRef.value);
  const option = {
    tooltip: { trigger: "item" },
    legend: { bottom: "0%", left: "center" },
    color: ["#67C23A", "#E6A23C", "#F56C6C", "#8B0000"],
    series: [
      {
        name: "风险等级",
        type: "pie",
        radius: ["40%", "70%"], // 数组形式就是环形图
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 5, borderColor: "#fff", borderWidth: 2 },
        label: { show: false, position: "center" },
        emphasis: {
          label: { show: true, fontSize: 20, fontWeight: "bold" },
        },
        labelLine: { show: false },
        data: [
          { value: 180, name: "低风险 (LOW)" },
          { value: 65, name: "中风险 (MID)" },
          { value: 23, name: "高风险 (HIGH)" },
          { value: 5, name: "极高风险 (EXT)" },
        ],
      },
    ],
  };
  riskChart.setOption(option);
};

// 响应式重绘逻辑
const handleResize = () => {
  if (trendChart) trendChart.resize();
  if (typeChart) typeChart.resize();
  if (riskChart) riskChart.resize();
};

onMounted(() => {
  // 确保 DOM 渲染完毕后再初始化图表
  nextTick(() => {
    initTrendChart();
    initTypeChart();
    initRiskChart();
    // 监听窗口大小变化，自适应图表
    window.addEventListener("resize", handleResize);
  });
});

onUnmounted(() => {
  // 组件销毁时移除监听器，防止内存泄漏
  window.removeEventListener("resize", handleResize);
  if (trendChart) trendChart.dispose();
  if (typeChart) typeChart.dispose();
  if (riskChart) riskChart.dispose();
});
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 10px;

  /* 顶部统计卡片样式 */
  .panel-group {
    margin-bottom: 20px;

    .data-card {
      :deep(.el-card__body) {
        display: flex;
        align-items: center;
        padding: 20px;
      }

      .card-icon-wrapper {
        padding: 16px;
        border-radius: 8px;
        margin-right: 20px;
        transition: all 0.3s;

        &.icon-blue {
          background: rgba(64, 158, 255, 0.1);
          color: #409eff;
        }
        &.icon-yellow {
          background: rgba(230, 162, 60, 0.1);
          color: #e6a23c;
        }
        &.icon-red {
          background: rgba(245, 108, 108, 0.1);
          color: #f56c6c;
        }
      }

      .card-info {
        flex: 1;
        .card-title {
          font-size: 14px;
          color: #909399;
          margin-bottom: 8px;
        }
        .card-num {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
        }
      }

      &:hover .card-icon-wrapper {
        color: #fff;
        &.icon-blue {
          background: #409eff;
        }
        &.icon-yellow {
          background: #e6a23c;
        }
        &.icon-red {
          background: #f56c6c;
        }
      }
    }
  }

  /* 图表区域样式 */
  .chart-row {
    margin-bottom: 20px;

    .chart-header {
      font-size: 16px;
      font-weight: bold;
      color: #303133;
    }

    .chart-box {
      height: 350px;
      width: 100%;
    }

    .chart-box-small {
      height: 300px;
      width: 100%;
    }
  }
}
</style>
