package com.lab.assessment.service.impl;

import com.lab.api.client.ProjectFeignClient;
import com.lab.api.client.UserFeignClient;
import com.lab.api.dto.ProjectDTO;
import com.lab.api.dto.UserDTO;
import com.lab.assessment.domain.RiskFact;
import com.lab.assessment.domain.python.FactorLEC;
import com.lab.assessment.domain.python.PythonAssessRequest;
import com.lab.assessment.domain.python.PythonAssessResponse;
import com.lab.assessment.service.AssessmentService;
import com.lab.common.response.Result;
import com.lab.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {

    private final ProjectFeignClient projectFeignClient;
    private final UserFeignClient userFeignClient;
    private final KieContainer kieContainer;
    private final RestTemplate restTemplate; // 注入 RestTemplate

    // Python 算法服务的地址 (实际项目中建议配置在 application.yml 里)
    private static final String PYTHON_ALGORITHM_URL = "http://127.0.0.1:8000/api/calculate_risk";

    @Override
    public String executeAssessment(Long projectId) {
        // 1. 获取项目和用户基础数据 (Feign 调用)
        Result<ProjectDTO> projectResult = projectFeignClient.getProjectById(projectId);
        if (projectResult.getData() == null) throw new BusinessException("项目不存在");
        ProjectDTO project = projectResult.getData();

        Result<UserDTO> userResult = userFeignClient.getUserById(project.getApplicantId());
        UserDTO user = userResult.getData();

        // 2. Drools 规则引擎初筛 (一票否决机制)
        RiskFact fact = new RiskFact();
        fact.setProjectId(projectId);
        fact.setHasDangerChemical(project.getHasDangerChemical());
        fact.setQualificationStatus(user != null ? user.getQualificationStatus() : 0);
        fact.setResultRiskLevel("PENDING");

        KieSession kieSession = kieContainer.newKieSession();
        kieSession.insert(fact);
        kieSession.fireAllRules();
        kieSession.dispose();

        // 3. 判断是否被 Drools 一票否决
        if ("HIGH".equals(fact.getResultRiskLevel()) || "EXTREME".equals(fact.getResultRiskLevel())) {
            log.info("项目 {} 被 Drools 规则引擎拦截，直接评定为: {}", projectId, fact.getResultRiskLevel());
            return fact.getResultRiskLevel();
        }

        // 4. 如果没有被一票否决，调用 Python AHP-LEC 算法服务进行深度评估
        log.info("项目 {} 通过初筛，准备调用 Python 算法服务...", projectId);
        return callPythonAlgorithm(projectId, project);
    }

    /**
     * 调用 Python 算法接口
     */
    private String callPythonAlgorithm(Long projectId, ProjectDTO project) {
        // 组装发给 Python 的请求体
        PythonAssessRequest request = new PythonAssessRequest();
        request.setProjectId(projectId);

        // 此处应根据实际项目的因子表动态查询，这里以 mock 数据为例：
        request.setFactors(Arrays.asList(
                new FactorLEC("危化品使用", project.getHasDangerChemical() ? 3.0 : 0.5, 6.0, 15.0),
                new FactorLEC("高温高压设备", 1.0, 2.0, 7.0),
                new FactorLEC("通风环境", 0.5, 10.0, 3.0)
        ));

        // 传入 AHP 矩阵 (一维化)
        request.setAhpMatrix(Arrays.asList(
                1.0, 3.0, 5.0,
                0.333, 1.0, 2.0,
                0.2, 0.5, 1.0
        ));

        try {
            // 发起 HTTP POST 请求
            ResponseEntity<PythonAssessResponse> responseEntity = restTemplate.postForEntity(
                    PYTHON_ALGORITHM_URL,
                    request,
                    PythonAssessResponse.class
            );

            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                PythonAssessResponse pythonResponse = responseEntity.getBody();
                log.info("Python 算法服务返回结果 - 综合得分: {}, 评定等级: {}, 建议: {}",
                        pythonResponse.getComprehensiveScore(),
                        pythonResponse.getRiskLevel(),
                        pythonResponse.getAdvice());

                // 可以将 pythonResponse 里的综合得分和建议存入 exp_risk_assessment 表中留痕记录...

                return pythonResponse.getRiskLevel();
            } else {
                throw new BusinessException("Python 算法服务响应异常");
            }
        } catch (Exception e) {
            log.error("调用 Python 算法服务失败", e);
            throw new BusinessException("风险评估核心算法服务暂不可用，请联系管理员");
        }
    }
}