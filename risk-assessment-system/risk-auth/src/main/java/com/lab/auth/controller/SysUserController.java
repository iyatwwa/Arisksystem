package com.lab.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.api.dto.UpdatePwdDTO;
import com.lab.api.dto.UserDTO;
import com.lab.auth.service.SysUserService;
import com.lab.common.response.Result;
import com.lab.common.utils.JwtUtil;
import com.lab.project.entity.SysQualificationApply;
import com.lab.project.entity.SysUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import com.lab.project.service.SysQualificationApplyService;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/auth/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;
    // 🌟 核心修复：声明 applyService，Lombok 会自动帮你注入它！
    private final SysQualificationApplyService applyService;

    /**
     * 供 risk-assessment 和前端查询用户详情的接口
     * 路径需与 UserFeignClient 中的 @GetMapping("/user/detail/{id}") 保持一致
     */
    @GetMapping("/info/{id}")
    public Result<UserDTO> getUserById(@PathVariable("id") Long id) {
        log.info("接收到查询用户信息请求，用户ID: {}", id);

        SysUser sysUser = sysUserService.getById(id);
        if (sysUser == null) {
            return Result.fail("用户不存在");
        }

        // 将数据库实体转换为 DTO 传输对象
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(sysUser, userDTO);

        return Result.success(userDTO, "获取用户详情成功");
    }
    /**
     * 🌟 新增：修改密码接口
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody UpdatePwdDTO dto, HttpServletRequest request) {
        // 从请求头获取 Token 并解析出当前操作人的 userId
        String token = request.getHeader("Authorization");
        Long userId = JwtUtil.getUserIdFromToken(token);

        // 调用 Service 层执行更新
        sysUserService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());

        return Result.success(null, "密码修改成功");
    }
    /**
     * 🌟 分页查询用户列表（供安全员使用）
     */
    @PostMapping("/page")
    public Result<Page<SysUser>> getUserPage(@RequestBody Map<String, Object> params) {
        long current = params.get("current") != null ? Long.parseLong(params.get("current").toString()) : 1;
        long size = params.get("size") != null ? Long.parseLong(params.get("size").toString()) : 10;
        String keyword = (String) params.get("keyword");

        Page<SysUser> page = new Page<>(current, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        // 🌟 核心修复：业务隔离，绝对不查询（不显示）系统安全员自己！
        wrapper.ne(SysUser::getRoleCode, "ADMIN");

        // 支持根据学号或真实姓名模糊搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getRealName, keyword);
        }
        // 按照创建时间倒序排
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> result = sysUserService.page(page, wrapper);
        // 擦除密码，防止泄露给前端
        result.getRecords().forEach(user -> user.setPassword(null));

        return Result.success(result, "查询成功");
    }

    /**
     * 🌟 修改用户准入资质状态
     */
    @PutMapping("/qualification/{userId}/{status}")
    public Result<Void> updateQualification(@PathVariable("userId") Long userId, @PathVariable("status") Integer status) {
        SysUser user = new SysUser();
        user.setId(userId);
        // 0: 未取得, 1: 已取得准入资格
        user.setQualificationStatus(status);

        boolean success = sysUserService.updateById(user);
        if (success) {
            return Result.success(null, "状态更新成功");
        } else {
            return Result.fail("状态更新失败");
        }
    }
    // ==========================================
    // 🌟 1. 学生端：提交资质申请
    // ==========================================
    @PostMapping("/qualification/apply")
    public Result<Void> submitQualificationApply(@RequestBody SysQualificationApply apply, HttpServletRequest request) {
        // 从网关获取当前登录用户ID
        Long userId = JwtUtil.getUserIdFromToken(request.getHeader("Authorization"));

        // 防重复提交校验：如果已经有 PENDING 状态的申请，则拒绝
        long count = applyService.count(new LambdaQueryWrapper<SysQualificationApply>()
                .eq(SysQualificationApply::getUserId, userId)
                .eq(SysQualificationApply::getAuditStatus, "PENDING"));
        if (count > 0) {
            return Result.fail("您有一条正在审批中的申请，请勿重复提交！");
        }

        apply.setUserId(userId);
        apply.setAuditStatus("PENDING");
        applyService.save(apply);

        return Result.success(null, "申请已提交，请等待安全员审核");
    }

    // ==========================================
    // 🌟 2. 安全员端：审批资质申请
    // ==========================================
    @PutMapping("/qualification/audit")
    public Result<Void> auditQualificationApply(@RequestBody SysQualificationApply applyDTO) {
        // 1. 更新申请单状态
        SysQualificationApply apply = applyService.getById(applyDTO.getId());
        apply.setAuditStatus(applyDTO.getAuditStatus());
        apply.setAuditComment(applyDTO.getAuditComment());
        applyService.updateById(apply);

        // 2. 🌟 核心联动：如果审批通过，立刻去修改 sys_user 表，给该学生打上“已授权”的勾！
        if ("PASSED".equals(applyDTO.getAuditStatus())) {
            SysUser user = new SysUser();
            user.setId(apply.getUserId());
            user.setQualificationStatus(1); // 1表示取得资质
            sysUserService.updateById(user);
        }

        return Result.success(null, "审批处理成功");
    }
    // ==========================================
    // 🌟 3. 安全员端：分页查询待审批的资质申请
    // ==========================================
    @PostMapping("/qualification/apply/page")
    public Result<Page<SysQualificationApply>> getApplyPage(@RequestBody Map<String, Object> params) {
        long current = params.get("current") != null ? Long.parseLong(params.get("current").toString()) : 1;
        long size = params.get("size") != null ? Long.parseLong(params.get("size").toString()) : 10;

        Page<SysQualificationApply> page = new Page<>(current, size);
        LambdaQueryWrapper<SysQualificationApply> wrapper = new LambdaQueryWrapper<>();

        // 只查待审批的
        wrapper.eq(SysQualificationApply::getAuditStatus, "PENDING");
        wrapper.orderByAsc(SysQualificationApply::getCreateTime); // 先申请的先审批

        Page<SysQualificationApply> result = applyService.page(page, wrapper);
        return Result.success(result, "查询待办成功");
    }
    // ==========================================
    // 🌟 供其他微服务(如 risk-project) 调用的统计接口
    // ==========================================
    @GetMapping("/stat")
    public Result<Map<String, Long>> getUserStat() {
        // 1. 获取非安全员的总人数
        long totalUsers = sysUserService.count(new LambdaQueryWrapper<SysUser>()
                .ne(SysUser::getRoleCode, "ADMIN"));

        // 2. 获取已取得资质的人数
        long qualifiedUsers = sysUserService.count(new LambdaQueryWrapper<SysUser>()
                .ne(SysUser::getRoleCode, "ADMIN")
                .eq(SysUser::getQualificationStatus, 1));

        Map<String, Long> statMap = new HashMap<>();
        statMap.put("total", totalUsers);
        statMap.put("qualified", qualifiedUsers);

        return Result.success(statMap, "用户统计数据获取成功");
    }
}