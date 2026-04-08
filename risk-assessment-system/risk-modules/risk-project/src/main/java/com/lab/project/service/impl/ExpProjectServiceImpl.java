package com.lab.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.api.client.AssessmentFeignClient;
import com.lab.api.dto.AuditSubmitDTO;
import com.lab.api.dto.ExpProjectQueryDTO;
import com.lab.api.dto.ProjectQueryDTO;
import com.lab.common.response.Result;
import com.lab.common.exception.BusinessException;
import com.lab.project.entity.ExpProject;
import com.lab.project.mapper.ExpProjectMapper;
import com.lab.project.service.ExpProjectService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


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
    @Override
    public Page<ExpProject> getPendingList(Page<ExpProject> page, ExpProjectQueryDTO queryDTO, HttpServletRequest request) {
        // 1. 获取网关传来的用户信息
        String userRole = request.getHeader("X-User-Role"); // 假设网关也传了角色
        String userIdStr = request.getHeader("X-User-Id");
        String managedType = request.getHeader("X-Managed-Type");
        // 🚨 探头 1：打印 Project 服务到底收到了什么！
        System.out.println("====== [Project服务] 接收到请求 ======");
        System.out.println("Header中的 Role: [" + userRole + "]");
        System.out.println("Header中的 Type: [" + managedType + "]");

        LambdaQueryWrapper<ExpProject> wrapper = new LambdaQueryWrapper<>();

        // 2. 基础条件：查待审批的项目
        wrapper.eq(ExpProject::getAuditStatus, "PENDING");

        // 3. 实现数据隔离逻辑
        // 如果是安全员，且不是“全领域(ALL)”负责，则强制增加过滤条件
        if ("ADMIN".equalsIgnoreCase(userRole)) {
            // 安全员视角
            if (StringUtils.hasText(managedType) && !"ALL".equals(managedType)) {
                wrapper.eq(ExpProject::getExpType, managedType);
            }
        } else {
            // 🌟 普通用户视角：严格只能看自己的！
            if (StringUtils.hasText(userIdStr)) {
                Long applicantId = Long.valueOf(userIdStr);
                wrapper.eq(ExpProject::getApplicantId, applicantId);
            }
        }

        // 4. 其他前端传来的搜索条件（如项目名模糊搜索）
        if (StringUtils.hasText(queryDTO.getProjectName())) {
            wrapper.like(ExpProject::getProjectName, queryDTO.getProjectName());
        }

        return this.page(page, wrapper);
    }

    @Override
    public Page<ExpProject> queryAllList(Page<ExpProject> page, ExpProjectQueryDTO queryDTO, HttpServletRequest request) {
        String userRole = request.getHeader("X-User-Role");
        String userIdStr = request.getHeader("X-User-Id"); // 改个名字叫 userIdStr
        String managedType = request.getHeader("X-Managed-Type");

        LambdaQueryWrapper<ExpProject> wrapper = new LambdaQueryWrapper<>();

        // 🌟 1. 依然保留高级的数据隔离逻辑
        if ("ADMIN".equals(userRole)) {
            // 安全员视角：根据负责领域进行垂直隔离
            if (StringUtils.hasText(managedType) && !"ALL".equals(managedType)) {
                wrapper.eq(ExpProject::getExpType, managedType);
            }
        } else {
            // 🌟 普通用户视角：将 String 转换为 Long，解决报红问题！
            if (StringUtils.hasText(userIdStr)) {
                Long applicantId = Long.valueOf(userIdStr); // 类型转换
                wrapper.eq(ExpProject::getApplicantId, applicantId);
            }
        }

        // 🌟 2. 动态拼装前端传来的各种查询条件
        if (StringUtils.hasText(queryDTO.getProjectName())) {
            wrapper.like(ExpProject::getProjectName, queryDTO.getProjectName());
        }
        if (StringUtils.hasText(queryDTO.getAuditStatus())) {
            wrapper.eq(ExpProject::getAuditStatus, queryDTO.getAuditStatus()); // 状态筛选
        }
        if (StringUtils.hasText(queryDTO.getExpType())) {
            wrapper.eq(ExpProject::getExpType, queryDTO.getExpType()); // 类型筛选
        }

        // 按创建时间倒序排
        wrapper.orderByDesc(ExpProject::getCreateTime);

        return this.page(page, wrapper);
    }
}