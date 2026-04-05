package com.lab.project.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.api.dto.AuditSubmitDTO;
import com.lab.api.dto.ExpProjectQueryDTO;
import com.lab.api.dto.ProjectQueryDTO;
import com.lab.project.entity.ExpProject;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 实验项目管理服务接口
 */
public interface ExpProjectService extends IService<ExpProject> {

    /**
     * 提交实验项目申报，并同步触发智能风险评估
     * * 业务流程：
     * 1. 保存申报信息并初始化状态
     * 2. 通过 Feign 调用 risk-assessment 服务进行评估
     * 3. 接收评估结果并更新数据库风险等级
     *
     * @param project 前端传入的实验项目实体信息
     * @return 申报成功落库的项目主键 ID
     */
    Long submitAndAssess(ExpProject project);
    // 🌟 新增分页查询接口
    Page<ExpProject> getProjectPageList(ProjectQueryDTO queryDTO);
    // 🌟 新增审批接口
    void auditProject(AuditSubmitDTO auditSubmitDTO);

    // 🌟 新增：安全员分页查询待审批项目列表（包含数据隔离逻辑）
    Page<ExpProject> getPendingList(Page<ExpProject> page, ExpProjectQueryDTO queryDTO, HttpServletRequest request);
    // 🌟 新增：安全员分页查询所有项目列表（包含数据隔离逻辑）
    Page<ExpProject> queryAllList(Page<ExpProject> page, ExpProjectQueryDTO queryDTO, HttpServletRequest request);
}
