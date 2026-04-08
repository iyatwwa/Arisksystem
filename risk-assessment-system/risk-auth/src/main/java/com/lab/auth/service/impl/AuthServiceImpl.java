package com.lab.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lab.project.mapper.SysUserMapper;
import com.lab.common.exception.BusinessException;
import com.lab.common.utils.JwtUtil;
import com.lab.project.entity.SysUser;
import com.lab.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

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
// ... 查询用户 ...
        System.out.println("====== [Auth服务] 登录用户角色查询结果: " + user.getRoleCode());
       // 3. 将用户的核心身份信息全部打包成 Claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        // 从数据库实体中获取真实的字段并存入 Token
        claims.put("roleCode", user.getRoleCode());
        claims.put("managedExpType", user.getManagedExpType());

        //  4. 生成包含完整身份信息的 JWT Token
        return JwtUtil.generateToken(claims);
    }
}
