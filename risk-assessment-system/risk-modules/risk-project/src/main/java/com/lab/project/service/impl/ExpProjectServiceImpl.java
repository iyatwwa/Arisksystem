package com.lab.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.api.client.AssessmentFeignClient;
import com.lab.api.dto.AuditSubmitDTO;
import com.lab.api.dto.ProjectQueryDTO;
import com.lab.common.response.Result;
import com.lab.common.exception.BusinessException;
import com.lab.project.entity.ExpProject;
import com.lab.project.mapper.ExpProjectMapper;
import com.lab.project.service.ExpProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor // Lombok注解，自动注入带有 final 的依赖
public class ExpProjectServiceImpl extends ServiceImpl<ExpProjectMapper, ExpProject> implements ExpProjectService {

    private final AssessmentFeignClient assessmentFeignClient;

    @Override

    public Long submitAndAssess(ExpProject project) {
        // 1. 初始化项目状态
        project.setRiskLevel("PENDING");
        project.setAuditStatus("DRAFT");

        // 2. 数据落库 (MyBatis-Plus 的 save 方法)
        this.save(project);
        log.info("项目申报成功，入库ID: {}", project.getId());

        // 3. 同步调用智能评估服务
        log.info("开始调用 risk-assessment 服务进行智能评估...");
        Result<String> assessResult = assessmentFeignClient.doAssess(project.getId());

        if (assessResult.getCode() != 200) {
            throw new BusinessException("智能评估服务调用失败：" + assessResult.getMessage());
        }

        // 4. 获取评估出的风险等级，并更新项目表
        String riskLevel = assessResult.getData();
        project.setRiskLevel(riskLevel);
        this.updateById(project);

        log.info("项目 {} 评估完成，最终风险等级为: {}", project.getId(), riskLevel);
        return project.getId();
    }

    @Override
    public Page<ExpProject> getProjectPageList(ProjectQueryDTO queryDTO) {
        // 1. 构造分页对象
        Page<ExpProject> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2. 构造动态查询条件 (如果前端传了值，才拼接到 SQL 里)
        LambdaQueryWrapper<ExpProject> wrapper = new LambdaQueryWrapper<>();

        wrapper.like(queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty(),
                        ExpProject::getProjectName, queryDTO.getKeyword())
                .eq(queryDTO.getRiskLevel() != null && !queryDTO.getRiskLevel().isEmpty(),
                        ExpProject::getRiskLevel, queryDTO.getRiskLevel())
                .eq(queryDTO.getAuditStatus() != null && !queryDTO.getAuditStatus().isEmpty(),
                        ExpProject::getAuditStatus, queryDTO.getAuditStatus())
                .eq(queryDTO.getApplicantId() != null,
                        ExpProject::getApplicantId, queryDTO.getApplicantId())
                .orderByDesc(ExpProject::getCreateTime); // 按最新创建时间倒序排

        // 3. 执行分页查询并返回
        return this.page(page, wrapper);
    }

    /**
     * 🌟 新增：处理管理员的审批请求
     */
    public void auditProject(AuditSubmitDTO dto) {
        ExpProject project = this.getById(dto.getProjectId());
        if (project == null) {
            throw new BusinessException("项目不存在，审批失败！");
        }

        // 只有待审批状态的项目才能被审批
        if (!"PENDING".equals(project.getAuditStatus())) {
            throw new BusinessException("该项目当前状态无法进行审批操作！");
        }

        // 根据前端传来的 isPass 决定最终状态
        if (dto.getIsPass()) {
            project.setAuditStatus("PASSED"); // 审批通过
        } else {
            project.setAuditStatus("REJECTED"); // 予以驳回
        }

        // 记录审核意见
        project.setAuditComment(dto.getAuditComment());

        // 执行数据库更新
        this.updateById(project);

        log.info("项目 {} 审批完成，最终状态: {}", project.getId(), project.getAuditStatus());
    }
}