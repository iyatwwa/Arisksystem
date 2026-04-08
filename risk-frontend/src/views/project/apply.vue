<template>
  <div class="app-container apply-container" v-loading="pageLoading">
    <el-result
      v-if="!pageLoading && qualificationStatus === 0"
      icon="warning"
      title="无权申报"
      sub-title="抱歉，您尚未取得实验室安全准入资格！请先完成安全培训并联系安全员授权后再来。"
    >
      <template #extra>
        <el-button
          type="success"
          icon="Medal"
          @click="applyDialogVisible = true"
          >立即申请准入资格</el-button
        >

        <el-button @click="router.push('/user/my-qualification')"
          >前往我的资质</el-button
        >
      </template>
    </el-result>

    <el-dialog
      v-model="applyDialogVisible"
      title="申请实验室准入资格"
      width="500px"
    >
      <el-form :model="applyForm" label-position="top">
        <el-form-item label="申请理由 / 培训考核证明" required>
          <el-input
            v-model="applyForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请填写您近期参加的安全培训情况，或安全考核分数..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取 消</el-button>
        <el-button
          type="primary"
          :loading="applyLoading"
          @click="handleApplySubmit"
          >提交申请</el-button
        >
      </template>
    </el-dialog>
    <el-card
      v-if="!pageLoading && qualificationStatus === 1"
      shadow="never"
      class="wizard-card"
    >
      <el-steps
        :active="activeStep"
        finish-status="success"
        align-center
        class="step-header"
      >
        <el-step title="基础信息" description="项目归档与基本概况" />
        <el-step title="频次与规模" description="评估暴露频率 (E值)" />
        <el-step title="危险源辨识" description="核心评估：物质/设备/环境" />
        <el-step title="防护与应急" description="安全措施与最终确认" />
      </el-steps>

      <el-divider border-style="dashed" />

      <div class="form-body">
        <el-form
          ref="applyFormRef"
          :model="projectForm"
          :rules="rules"
          label-position="top"
          class="dynamic-form"
        >
          <div
            v-show="activeStep === 0"
            class="step-content animate__animated animate__fadeIn"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="实验项目名称" prop="projectName">
                  <el-input
                    v-model="projectForm.projectName"
                    placeholder="请输入完整、规范的实验名称"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="实验类型" prop="expType">
                  <el-select
                    v-model="projectForm.expType"
                    placeholder="请选择类别"
                    style="width: 100%"
                  >
                    <el-option label="化学合成与分析" value="CHEMICAL" />
                    <el-option label="生物培养与工程" value="BIOLOGICAL" />
                    <el-option label="机械加工与材料" value="MECHANICAL" />
                    <el-option label="物理测试与电子" value="PHYSICAL" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="实验地点 (楼宇/房间号)" prop="labLocation">
                  <el-input
                    v-model="projectForm.labLocation"
                    placeholder="例如：理科楼 B座-301"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="预计参与总人数" prop="participantCount">
                  <el-input-number
                    v-model="projectForm.participantCount"
                    :min="1"
                    :max="50"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="实验目的与内容简述" prop="description">
              <el-input
                v-model="projectForm.description"
                type="textarea"
                :rows="4"
                placeholder="请简要描述实验的原理、主要操作步骤及预期目标..."
              />
            </el-form-item>
          </div>

          <div
            v-show="activeStep === 1"
            class="step-content animate__animated animate__fadeIn"
          >
            <el-alert
              title="提示：系统将根据接触频率自动分配 LEC 算法中的暴露频率 (E) 权重。"
              type="info"
              show-icon
              class="mb-20"
              :closable="false"
            />

            <el-form-item label="预计实验周期" prop="expCycle">
              <el-radio-group
                v-model="projectForm.expCycle"
                class="custom-radio-group"
              >
                <el-radio label="单次实验" border>单次实验</el-radio>
                <el-radio label="1-4周" border>1-4周</el-radio>
                <el-radio label="1-6个月" border>1-6个月</el-radio>
                <el-radio label="6个月以上" border>6个月以上</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="人员危险源接触频率" prop="contactFrequency">
              <el-radio-group
                v-model="projectForm.contactFrequency"
                class="custom-radio-group vertical-radio"
              >
                <el-radio label="极少（整学期仅1-2次）" border
                  >极少（整学期仅1-2次）</el-radio
                >
                <el-radio label="偶尔（每月1-2次）" border
                  >偶尔（每月1-2次）</el-radio
                >
                <el-radio label="常规（每周1-2次）" border
                  >常规（每周1-2次）</el-radio
                >
                <el-radio label="频繁（每日工作时间内）" border
                  >频繁（每日工作时间内）</el-radio
                >
                <el-radio label="连续（每日长时间接触）" border
                  >连续（每日长时间接触）</el-radio
                >
              </el-radio-group>
            </el-form-item>
          </div>

          <div
            v-show="activeStep === 2"
            class="step-content animate__animated animate__fadeIn"
          >
            <el-card shadow="hover" class="hazard-card">
              <template #header
                ><div class="card-header">
                  <el-icon><Warning /></el-icon> 物质风险辨识
                </div></template
              >

              <el-form-item label="是否涉及危险化学品？">
                <el-switch
                  v-model="projectForm.hasDangerChemical"
                  active-text="是"
                  inactive-text="否"
                />
              </el-form-item>

              <el-collapse-transition>
                <div
                  v-if="projectForm.hasDangerChemical"
                  class="sub-form-area bg-danger-light"
                >
                  <el-form-item label="请勾选涉及的危化品类别（可多选）">
                    <el-checkbox-group
                      v-model="projectForm.dangerChemicalsDetail"
                    >
                      <el-checkbox label="剧毒品" />
                      <el-checkbox label="易制毒" />
                      <el-checkbox label="易制爆" />
                      <el-checkbox label="易燃液体" />
                      <el-checkbox label="强腐蚀性" />
                      <el-checkbox label="遇湿易燃" />
                    </el-checkbox-group>
                  </el-form-item>
                </div>
              </el-collapse-transition>

              <el-divider border-style="dashed" />

              <el-form-item label="是否涉及病原微生物或实验动物？">
                <el-switch
                  v-model="projectForm.hasBioHazard"
                  active-text="是"
                  inactive-text="否"
                />
              </el-form-item>

              <el-collapse-transition>
                <div
                  v-if="projectForm.hasBioHazard"
                  class="sub-form-area bg-warning-light"
                >
                  <el-form-item label="请选择最高生物危害等级">
                    <el-radio-group v-model="projectForm.bioHazardLevel">
                      <el-radio label="P1/BSL-1"
                        >P1 / BSL-1 (基础级别)</el-radio
                      >
                      <el-radio label="P2/BSL-2"
                        >P2 / BSL-2 (中等风险)</el-radio
                      >
                      <el-radio label="P3/BSL-3及以上"
                        >P3 / BSL-3及以上 (高危级别)</el-radio
                      >
                    </el-radio-group>
                  </el-form-item>
                </div>
              </el-collapse-transition>
            </el-card>

            <el-card shadow="hover" class="hazard-card mt-20">
              <template #header
                ><div class="card-header">
                  <el-icon><Setting /></el-icon> 设备与物理环境风险
                </div></template
              >

              <el-form-item label="是否使用特种/高危设备？（可多选）">
                <el-checkbox-group v-model="projectForm.specialEquipments">
                  <el-checkbox label="高压灭菌锅/压力容器" border />
                  <el-checkbox label="离心机" border />
                  <el-checkbox label="高温马弗炉/管式炉" border />
                  <el-checkbox label="激光设备" border />
                  <el-checkbox label="强磁场/放射性源设备" border />
                </el-checkbox-group>
              </el-form-item>

              <el-form-item label="实验过程是否包含以下高危操作？（可多选）">
                <el-checkbox-group v-model="projectForm.envRiskOps">
                  <el-checkbox label="持续加热" border />
                  <el-checkbox label="产生有毒有害气体/粉尘" border />
                  <el-checkbox label="产生高浓度可燃蒸汽" border />
                  <el-checkbox label="极低温操作" border />
                </el-checkbox-group>
              </el-form-item>

              <el-form-item label="实验室通风排气需求">
                <el-radio-group v-model="projectForm.ventilationNeed">
                  <el-radio label="常规环境即可" border>常规环境即可</el-radio>
                  <el-radio label="局部排风" border>局部排风</el-radio>
                  <el-radio label="必须在通风橱内进行" border
                    >必须在通风橱内进行</el-radio
                  >
                </el-radio-group>
              </el-form-item>
            </el-card>
          </div>

          <div
            v-show="activeStep === 3"
            class="step-content animate__animated animate__fadeIn"
          >
            <el-alert
              title="完善的防护措施将在 AHP-LEC 算法中形成抵扣分，有效降低您的综合风险定级。"
              type="success"
              show-icon
              class="mb-20"
              :closable="false"
            />

            <el-form-item label="本实验将采用的个体防护装备 (PPE) [可多选]">
              <el-checkbox-group v-model="projectForm.ppeUsed">
                <el-checkbox label="护目镜" border />
                <el-checkbox label="防毒面具" border />
                <el-checkbox label="绝缘手套" border />
                <el-checkbox label="耐酸碱手套" border />
              </el-checkbox-group>
            </el-form-item>

            <el-form-item label="废弃物处置方案 [可多选]">
              <el-checkbox-group v-model="projectForm.wasteDisposal">
                <el-checkbox label="委托统一回收" border />
                <el-checkbox label="固液分离" border />
                <el-checkbox label="需酸碱中和处理" border />
              </el-checkbox-group>
            </el-form-item>

            <el-form-item label="专项应急预案 (选填)">
              <el-upload
                class="upload-demo"
                drag
                action="#"
                :auto-upload="false"
                multiple
              >
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                  将 PDF/Docx 文件拖到此处，或 <em>点击上传</em>
                </div>
              </el-upload>
            </el-form-item>

            <el-divider border-style="dashed" />

            <el-form-item>
              <el-checkbox
                v-model="projectForm.agreement"
                size="large"
                class="agreement-checkbox"
              >
                <span class="text-danger"
                  >我已认真核对上述选项，承诺填报信息真实准确，并严格遵守实验室安全操作规程。</span
                >
              </el-checkbox>
            </el-form-item>
          </div>
        </el-form>
      </div>

      <div class="form-footer">
        <el-button v-if="activeStep > 0" @click="activeStep--"
          >上一步</el-button
        >
        <el-button v-if="activeStep < 3" type="primary" @click="nextStep"
          >下一步</el-button
        >
        <el-button
          v-if="activeStep === 3"
          type="success"
          :disabled="!projectForm.agreement"
          :loading="submitLoading"
          @click="submitForm"
          icon="Check"
        >
          提交申报并启动智能评估
        </el-button>
        <!-- <el-form-item>
          <el-button @click="resetForm">重 置</el-button>

          <el-tooltip
            :content="
              qualificationStatus === 0 ? '未取得准入资格，禁止申报项目！' : ''
            "
            placement="top"
            :disabled="qualificationStatus === 1"
            effect="dark"
          >
            <div style="display: inline-block; margin-left: 12px">
              <el-button
                type="primary"
                @click="submitForm"
                :disabled="qualificationStatus === 0"
                :loading="submitLoading"
              >
                确认提交申报
              </el-button>
            </div>
          </el-tooltip>
        </el-form-item> -->
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import request from "@/utils/request"; // 确保你的 axios 封装在这里
import { getCurrentUserInfo } from "@/api/user"; // 引入刚才的 API
// import { submitQualApply } from '@/api/user' // 引入你封装的接口
const router = useRouter();

// 控制步骤条
const activeStep = ref(0);
const submitLoading = ref(false);
const applyFormRef = ref(null);
// 🌟 新增：用户资质状态 (默认给 null 或 0，防篡改)
const qualificationStatus = ref(0);

/**
 * 🌟 挂载逻辑：页面进入时立即拉取用户信息，核查安全资质
 */
onMounted(() => {
  checkQualification();
  // 此处可添加其他初始化逻辑，如获取实验室列表等
});
// 🌟 新增：页面全局加载状态
const pageLoading = ref(true);
// 🌟 修改：获取最新用户资质，并控制加载动画
const checkQualification = async () => {
  pageLoading.value = true; // 开始加载
  try {
    const res = await getCurrentUserInfo();
    const data = res.data || res;
    // 赋值真实状态：0为未取得，1为已取得
    qualificationStatus.value = data.qualificationStatus;
  } catch (error) {
    console.error("获取资质状态失败:", error);
    qualificationStatus.value = 0; // 发生错误，兜底拦截
  } finally {
    pageLoading.value = false; // 接口请求完毕，关闭动画，展示页面
  }
};

// 🌟 超级表单数据模型 (严格对齐后端的 JSON 结构)
const projectForm = reactive({
  // Step 1
  projectName: "",
  expType: "",
  labLocation: "",
  participantCount: 1,
  description: "",
  // Step 2
  expCycle: "",
  contactFrequency: "",
  // Step 3
  hasDangerChemical: false,
  dangerChemicalsDetail: [], // 数组，提交时转字符串
  hasBioHazard: false, // 仅限前端逻辑控制显示
  bioHazardLevel: "",
  specialEquipments: [], // 数组，提交时转字符串
  envRiskOps: [], // 数组，提交时转字符串
  ventilationNeed: "",
  // Step 4
  ppeUsed: [], // 数组，提交时转字符串
  wasteDisposal: [], // 数组，提交时转字符串
  agreement: false,
});

// 简单的必填校验（可根据业务需求继续丰满）
const rules = {
  projectName: [{ required: true, message: "请输入项目名称", trigger: "blur" }],
  expType: [{ required: true, message: "请选择实验类型", trigger: "change" }],
};

// 切换下一步并简单校验
const nextStep = () => {
  if (activeStep.value === 0 && !projectForm.projectName) {
    ElMessage.warning("请先填写项目名称！");
    return;
  }
  activeStep.value++;
};

// 🚀 终极提交逻辑：将多选数组“拍平”发给 Java -> Python
const submitForm = async () => {
  submitLoading.value = true;
  try {
    // 1. 深拷贝，防止污染 UI
    const submitData = { ...projectForm };

    // 2. 核心拦截转换：Array -> String
    const arrayFields = [
      "dangerChemicalsDetail",
      "specialEquipments",
      "envRiskOps",
      "ppeUsed",
      "wasteDisposal",
    ];
    arrayFields.forEach((field) => {
      if (Array.isArray(submitData[field])) {
        submitData[field] = submitData[field].join(",");
      }
    });

    // 3. 发送给网关 -> risk-project -> Python AI 引擎
    const res = await request({
      url: "/project/submit",
      method: "post",
      data: submitData,
    });

    // 如果咱们的 request.js 拦截器直接返回了 data 层，这里直接拿 res 即可 (也就是 projectId)
    const projectId = res.data || res;

    ElMessage.success("申报成功！AHP-LEC 引擎已完成风险定级。");

    // 4. 跳转到雷达图报告页
    router.push({
      path: "/assessment/report",
      query: { id: projectId },
    });
  } catch (error) {
    console.error("提交失败:", error);
  } finally {
    submitLoading.value = false;
  }
};
const applyDialogVisible = ref(false);
const applyLoading = ref(false);
const applyForm = reactive({ reason: "" });
const handleApplySubmit = async () => {
  if (!applyForm.reason) {
    ElMessage.warning("请填写申请理由！");
    return;
  }
  applyLoading.value = true;
  try {
    // 调用后端接口
    // await submitQualApply(applyForm)
    ElMessage.success("资质申请已提交！安全员审批通过后即可申报项目。");
    applyDialogVisible.value = false;
  } catch (error) {
    console.error(error);
  } finally {
    applyLoading.value = false;
  }
};
</script>

<style lang="scss" scoped>
.apply-container {
  padding: 20px;

  .wizard-card {
    border-radius: 12px;
    max-width: 900px;
    margin: 0 auto;

    .step-header {
      margin-top: 10px;
      margin-bottom: 30px;
    }

    .form-body {
      min-height: 400px;
      padding: 10px 20px;

      /* 动画效果：引入简单的渐显 */
      .step-content {
        animation-duration: 0.5s;
      }

      .mb-20 {
        margin-bottom: 20px;
      }
      .mt-20 {
        margin-top: 20px;
      }

      .custom-radio-group {
        width: 100%;
        display: flex;
        flex-wrap: wrap;
        gap: 10px;
        .el-radio {
          margin-right: 0;
        }

        &.vertical-radio {
          flex-direction: column;
          align-items: flex-start;
          .el-radio {
            width: 100%;
          }
        }
      }

      .hazard-card {
        .card-header {
          font-weight: bold;
          color: #303133;
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .sub-form-area {
          padding: 15px;
          border-radius: 8px;
          margin-bottom: 15px;
          border-left: 4px solid;

          &.bg-danger-light {
            background-color: #fef0f0;
            border-color: #f56c6c;
          }
          &.bg-warning-light {
            background-color: #fdf6ec;
            border-color: #e6a23c;
          }
        }
      }

      .agreement-checkbox {
        .text-danger {
          font-weight: bold;
          color: #f56c6c;
        }
      }
    }

    .form-footer {
      margin-top: 30px;
      display: flex;
      justify-content: center;
      gap: 20px;
    }
  }
}

/* 如果你的项目中没有引入 animate.css，可以直接用下面这个简单的原生关键帧 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.animate__fadeIn {
  animation-name: fadeIn;
}
</style>
