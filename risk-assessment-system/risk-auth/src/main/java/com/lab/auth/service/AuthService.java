package com.lab.auth.service;

public interface AuthService {
    /**
     * 用户登录，返回JWT Token
     * @param username 用户名
     * @param password 密码
     * @return JWT Token
     */
    String login(String username, String password);
}

