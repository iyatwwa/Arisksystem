package com.lab.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.api.dto.RegisterDTO;
import com.lab.project.mapper.SysUserMapper;
import com.lab.auth.service.SysUserService;
import com.lab.common.exception.BusinessException;
import com.lab.project.entity.SysUser;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    // 验证账号密码并返回真实用户
    public SysUser verifyAndGetUser(String username, String password) {
        // 使用 MyBatis-Plus 从数据库查询该用户名
        SysUser user = this.getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));

        if (user == null) {
            throw new BusinessException("该用户不存在！");
        }
        // 为了快速跑通，我们这里暂时用明文比对。后续可以换成 BCryptPasswordEncoder
        if (!user.getPassword().equals(password)) {
            throw new BusinessException("账号或密码错误！");
        }
        return user;
    }

    /**
     *  新增：修改密码逻辑
     */
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        // 1. 获取当前用户
        SysUser user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 2. 校验旧密码是否正确 (实际开发用 BCrypt 校验，这里演示用明文比对)
        if (!user.getPassword().equals(oldPassword)) {
            throw new BusinessException("原密码错误，修改失败！");
        }

        // 3. 更新新密码
        user.setPassword(newPassword);
        this.updateById(user);
    }
    /**
     * 🌟 新增：用户注册逻辑
     */
    public void register(RegisterDTO dto) {
        // 1. 检查账号是否已被占用
        long count = this.count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("该账号已被注册，请更换！");
        }

        // 2. 创建新用户实体
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword()); // 实际企业开发中这里要用 BCrypt 加密
        user.setRealName(dto.getRealName());

        // 赋予角色（没传默认给学生）
        user.setRoleCode(dto.getRoleCode() != null ? dto.getRoleCode() : "STUDENT");

        // 🌟 核心业务规则：新注册的用户，默认未取得实验室安全准入资格 (0)
        user.setQualificationStatus(0);
        // 🌟 核心新增：如果注册的是安全员，把负责的类型存进去
        if ("ADMIN".equals(user.getRoleCode())) {
            user.setManagedExpType(dto.getManagedExpType());
        }

        // 3. 落库保存
        this.save(user);
    }
}
