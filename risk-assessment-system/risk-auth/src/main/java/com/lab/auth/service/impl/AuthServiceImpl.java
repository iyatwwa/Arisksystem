package com.lab.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lab.project.mapper.SysUserMapper;
import com.lab.common.exception.BusinessException;
import com.lab.common.utils.JwtUtil;
import com.lab.project.entity.SysUser;
import com.lab.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;

    public String login(String username, String password) {
        // 1. 查询用户
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        SysUser user = sysUserMapper.selectOne(queryWrapper);

        // 2. 校验账号密码 (这里简单比对明文，实际应用应使用 BCrypt 加密)
        if (user == null || !user.getPassword().equals(password)) {
            throw new BusinessException("账号或密码错误");
        }

        // 3. 假设查出用户的 RoleCode (此处简化，实际应联表查询 sys_role)
        String roleCode = "STUDENT";

        // 4. 生成 JWT Token
        return JwtUtil.generateToken(user.getId(), user.getUsername(), roleCode);
    }
}
