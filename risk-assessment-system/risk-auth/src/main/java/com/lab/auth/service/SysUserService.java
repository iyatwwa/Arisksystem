package com.lab.auth.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.project.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    // 验证账号密码并返回真实用户
    SysUser verifyAndGetUser(String username, String password);
    //修改密码逻辑
    void updatePassword(Long userId, String oldPassword, String newPassword);
    //用户注册逻辑
    void register(com.lab.api.dto.RegisterDTO dto);
}