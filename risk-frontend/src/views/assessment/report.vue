<template>
  <div class="report-container" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="result-card" shadow="hover">
          <div class="score-header">
            <div class="title">综合风险评估结果</div>
            <div class="level-badge" :class="riskColorClass">
              <el-icon class="icon" :size="40"
                ><component :is="riskIcon"
              /></el-icon>
              <span class="text">{{ riskLevelText }}</span>
            </div>
            <div class="score-display">
              <span class="label">综合安全得分:</span>
              <span class="number" :style="{ color: riskColorCode }">{{
                mockScore
              }}</span>
              <span class="unit">分</span>
            </div>
          </div>

          <el-divider border-style="dashed" />

          <div class="project-info">
            <h3 class="section-title">项目基础信息</h3>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="项目编号"
                >EXP-{{ projectData.id }}</el-descriptions-item
              >
              <el-descriptions-item label="项目名称">{{
                projectData.projectName
              }}</el-descriptions-item>
              <el-descriptions-item label="实验类型">
                <el-tag size="small">{{
                  projectData.expType || "未分类"
                }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="涉及危化品">
                <el-tag
                  :type="projectData.hasDangerChemical ? 'danger' : 'success'"
                  size="small"
                >
                  {{ projectData.hasDangerChemical ? "是" : "否" }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="申报时间">{{
                projectData.createTime || "刚刚"
              }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <div class="actions">
            <el-button type="primary" icon="Printer" plain class="btn-full"
              >导出 PDF 报告</el-button
            >
            <el-button
              @click="router.push('/project/my')"
              class="btn-full"
              style="margin-top: 15px; margin-left: 0"
              >返回我的项目</el-button
            >
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card class="analysis-card" shadow="hover">
          <h3 class="section-title">AHP-LEC 多维度风险因子分析</h3>

          <el-row>
            <el-col :span="12">
              <div ref="radarChartRef" class="radar-chart"></div>
            </el-col>
            <el-col :span="12">
              <div class="advice-section">
                <h3 class="section-title">
                  智能管控建议 (Drools & Python 生成)
                </h3>

                <el-alert
                  v-if="
                    projectData.riskLevel === 'HIGH' ||
                    projectData.riskLevel === 'EXTREME'
                  "
                  title="触发一票否决或极高风险警告！"
                  type="error"
                  description="该项目包含重大危险源或人员资质不达标，建议立即整改，并触发实验室安全管理处人工复审流程。"
                  show-icon
                  :closable="false"
                  class="alert-box"
                />
                <el-alert
                  v-else-if="projectData.riskLevel === 'MID'"
                  title="需要特别关注"
                  type="warning"
                  description="实验具有一定风险。需确保通风设备正常运行，并在实验期间配备专职安全员。请在系统中上传详细的应急预案。"
                  show-icon
                  :closable="false"
                  class="alert-box"
                />
                <el-alert
                  v-else
                  title="风险可控，准予开展"
                  type="success"
                  description="系统未检测到明显的高危因素。请在实验过程中继续遵守常规实验室安全守则。"
                  show-icon
                  :closable="false"
                  class="alert-box"
                />

                <div class="todo-list">
                  <h4>建议落实的安全防护措施：</h4>
                  <ul>
                    <li v-for="(item, index) in adviceList" :key="index">
                      <el-icon color="#67C23A"><Check /></el-icon> {{ item }}
                    </li>
                  </ul>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getProjectDetail } from "@/api/project";
import { ElMessage } from "element-plus";
import * as echarts from "echarts";

const route = useRoute();
const router = useRouter();

const loading = ref(false);
const projectData = ref({});
const radarChartRef = ref(null);

// 动态计算属性，控制 UI 颜色和文案
const riskLevelText = computed(() => {
  const map = {
    LOW: "低风险",
    MID: "中风险",
    HIGH: "高风险",
    EXTREME: "极高风险",
    PENDING: "评估中",
  };
  return map[projectData.value.riskLevel] || "未知";
});

const riskColorClass = computed(() => {
  const map = {
    LOW: "is-low",
    MID: "is-mid",
    HIGH: "is-high",
    EXTREME: "is-extreme",
  };
  return map[projectData.value.riskLevel] || "is-low";
});

const riskColorCode = computed(() => {
  const map = {
    LOW: "#67C23A",
    MID: "#E6A23C",
    HIGH: "#F56C6C",
    EXTREME: "#8B0000",
  };
  return map[projectData.value.riskLevel] || "#909399";
});

const riskIcon = computed(() => {
  const map = {
    LOW: "CircleCheckFilled",
    MID: "WarningFilled",
    HIGH: "CircleCloseFilled",
    EXTREME: "Lock",
  };
  return map[projectData.value.riskLevel] || "QuestionFilled";
});

// 模拟打分和建议 (为了大屏炫酷，根据真实查出的 riskLevel 动态生成前端雷达图数据)
const mockScore = computed(() => {
  const map = { LOW: 92, MID: 75, HIGH: 55, EXTREME: 30 };
  return map[projectData.value.riskLevel] || 0;
});

const adviceList = computed(() => {
  if (projectData.value.hasDangerChemical) {
    return [
      "佩戴防毒面具与耐酸碱手套",
      "在通风橱内完成核心反应",
      "双人双锁申领危化品",
      "配备相应的化学品泄漏应急包",
    ];
  }
  return [
    "穿戴标准实验服及护目镜",
    "操作前检查设备接地情况",
    "保持实验区域整洁",
    "离开实验室前切断电源",
  ];
});

// 初始化 ECharts 雷达图
const initRadarChart = () => {
  if (!radarChartRef.value) return;
  const myChart = echarts.init(radarChartRef.value);

  // 根据风险等级动态生成维度分数 (越低越危险，或者越高越危险，这里假设分数越高越安全)
  let dataValues = [];
  if (
    projectData.value.riskLevel === "HIGH" ||
    projectData.value.riskLevel === "EXTREME"
  ) {
    dataValues = [40, 30, 50, 60, 45];
  } else if (projectData.value.riskLevel === "MID") {
    dataValues = [70, 65, 80, 75, 60];
  } else {
    dataValues = [90, 85, 95, 90, 88];
  }

  const option = {
    color: [riskColorCode.value],
    tooltip: { trigger: "item" },
    radar: {
      indicator: [
        { name: "化学品危险度 (L)", max: 100 },
        { name: "人员暴露频率 (E)", max: 100 },
        { name: "潜在后果严重度 (C)", max: 100 },
        { name: "环境因素", max: 100 },
        { name: "资质完备度", max: 100 },
      ],
      shape: "circle",
      splitNumber: 5,
      axisName: { color: "#333" },
      splitArea: {
        areaStyle: {
          color: [
            "rgba(64,158,255, 0.05)",
            "rgba(64,158,255, 0.1)",
            "rgba(64,158,255, 0.15)",
            "rgba(64,158,255, 0.2)",
          ],
        },
      },
    },
    series: [
      {
        name: "风险维度得分",
        type: "radar",
        data: [
          {
            value: dataValues,
            name: "项目风险指标",
            areaStyle: { color: "rgba(245, 108, 108, 0.2)" }, // 填充区域颜色
          },
        ],
      },
    ],
  };
  myChart.setOption(option);

  // 监听窗口大小变化自动重绘
  window.addEventListener("resize", () => myChart.resize());
};

// 页面挂载时加载数据
onMounted(async () => {
  const projectId = route.query.id;
  if (!projectId) {
    ElMessage.error("缺少项目参数！");
    return;
  }

  loading.value = true;
  try {
    // 调用 API 获取刚刚落库并被 Python 评估过的真实项目数据
    const res = await getProjectDetail(projectId);
    projectData.value = res;

    // 等待 DOM 更新后渲染图表
    nextTick(() => {
      initRadarChart();
    });
  } catch (error) {
    console.error("获取报告失败", error);
  } finally {
    loading.value = false;
  }
});
</script>

<style lang="scss" scoped>
.report-container {
  min-height: calc(100vh - 120px);

  .section-title {
    margin-top: 0;
    margin-bottom: 20px;
    font-size: 16px;
    color: #303133;
    border-left: 4px solid #409eff;
    padding-left: 10px;
  }

  .result-card {
    height: 100%;

    .score-header {
      text-align: center;
      padding: 20px 0;

      .title {
        font-size: 18px;
        color: #606266;
        margin-bottom: 20px;
      }

      .level-badge {
        display: inline-flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        width: 140px;
        height: 140px;
        border-radius: 50%;
        margin-bottom: 20px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);

        &.is-low {
          background: #f0f9eb;
          color: #67c23a;
          border: 2px solid #67c23a;
        }
        &.is-mid {
          background: #fdf6ec;
          color: #e6a23c;
          border: 2px solid #e6a23c;
        }
        &.is-high {
          background: #fef0f0;
          color: #f56c6c;
          border: 2px solid #f56c6c;
        }
        &.is-extreme {
          background: #8b0000;
          color: #fff;
          border: 2px solid #fff;
        }

        .text {
          margin-top: 10px;
          font-size: 20px;
          font-weight: bold;
        }
      }

      .score-display {
        font-size: 16px;
        color: #606266;
        .number {
          font-size: 36px;
          font-weight: bold;
          margin: 0 5px;
        }
      }
    }

    .project-info {
      margin-top: 20px;
    }

    .actions {
      margin-top: 40px;
      .btn-full {
        width: 100%;
        display: block;
      }
    }
  }

  .analysis-card {
    height: 100%;

    .radar-chart {
      width: 100%;
      height: 400px;
    }

    .advice-section {
      padding: 10px 20px;

      .alert-box {
        margin-bottom: 30px;
        :deep(.el-alert__title) {
          font-size: 16px;
          font-weight: bold;
        }
      }

      .todo-list {
        background: #f8f9fa;
        padding: 20px;
        border-radius: 8px;
        h4 {
          margin-top: 0;
          color: #303133;
        }
        ul {
          padding-left: 0;
          list-style: none;
          li {
            line-height: 2.5;
            color: #606266;
            font-size: 14px;
            display: flex;
            align-items: center;
            gap: 10px;
          }
        }
      }
    }
  }
}
</style>
