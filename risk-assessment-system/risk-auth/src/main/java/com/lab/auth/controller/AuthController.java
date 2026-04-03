package com.lab.auth.controller;

import com.lab.api.dto.LoginDTO;
import com.lab.api.dto.RegisterDTO;
import com.lab.api.dto.UserDTO;
import com.lab.auth.service.SysUserService;
import com.lab.auth.service.impl.SysUserServiceImpl;
import com.lab.auth.util.JwtUtil;
import com.lab.common.response.Result;
import com.lab.project.entity.SysUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;

    /**
     * 1. 登录接口：签发真实 JWT Token
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginDTO loginDTO) {
        log.info("收到登录请求，账号：{}", loginDTO.getUsername());
        // 去数据库核对账号密码
        SysUser user = sysUserService.verifyAndGetUser(loginDTO.getUsername(), loginDTO.getPassword());

        // 账号密码正确，使用 JwtUtil 签发真实的 Token
        String token = JwtUtil.generateToken(user.getId(), user.getUsername());
        log.info("登录成功，签发Token：{}", token);

        return Result.success(token, "登录成功");
    }

    /**
     * 2. 获取当前用户信息接口：前端登录成功后调用的接口
     */
    @GetMapping("/user/info")
    public Result<UserDTO> getUserInfo(HttpServletRequest request) {
        // 从请求头获取网关放行过来的 Token
        String token = request.getHeader("Authorization");

        // 从 Token 里解析出真实的 userId
        Long userId = JwtUtil.getUserIdFromToken(token);

        // 查数据库拿到全部信息
        SysUser user = sysUserService.getById(userId);

        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(user, userDTO);

        return Result.success(userDTO, "获取用户信息成功");
    }

    /**
     * 3. 退出登录接口
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // JWT 是无状态的，后端登出其实啥也不用干，前端删掉 LocalStorage 即可
        return Result.success(null, "退出成功");
    }
    /**
     * 🌟 新增：用户注册接口
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDTO registerDTO) {
        sysUserService.register(registerDTO);
        return Result.success(null, "注册成功，请登录！");
    }
}