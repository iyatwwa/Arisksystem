package com.lab.gateway.filter;

import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import com.lab.common.utils.JwtUtil;


/**
 * 全局认证过滤器：前端请求进入微服务集群的第一道防线
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        String path = request.getURI().getPath();
        System.out.println("========== 🚨 网关接收到前端请求：" + path + " ==========");
        // 1. 白名单放行：登录接口不需要检查 Token
        if (path.contains("/auth/login")|| path.contains("/auth/register")) {
            return chain.filter(exchange);
        }

        // 2. 获取请求头中的 Token
        String token = request.getHeaders().getFirst("Authorization");


        // 1. 如果没有 Token，直接拦截
        if (token == null || token.isEmpty()) {
            return unauthorizedResponse(exchange);
        }

        // 🌟 核心修复 1：剔除前端自带的 "Bearer " 前缀（注意 Bearer 后面有一个空格）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            // 解析 Token
            Claims claims = JwtUtil.parseToken(token);

            // 获取用户 ID
            String userId = claims.get("userId").toString();
            // 🌟 提取角色和负责领域 (注意判空，防止引发空指针)
            String userRole = claims.get("roleCode") != null ? claims.get("roleCode").toString() : "";
            String managedType = claims.get("managedExpType") != null ? claims.get("managedExpType").toString() : "";
            // 🚨 探头 2：打印网关从 Token 里解出了什么！
            System.out.println("====== [Gateway网关] Token解析结果 ======");
            System.out.println("解出的 Role: [" + userRole + "]");
            System.out.println("解出的 Type: [" + managedType + "]");

// 重写 Request Header，把身份信息传给下游微服务
            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                    .header("X-User-Id", userId)
                    .header("X-User-Role", userRole)    // 把角色也塞进请求头！
                    .header("X-Managed-Type", managedType)
                    .build();

            // 放行
            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            // 🌟 核心修复 2：把真正的错误原因打印在网关控制台！！！
            System.err.println("网关解析 Token 发生致命错误：" + e.getMessage());
            e.printStackTrace();

            return unauthorizedResponse(exchange); // 返回 401 的辅助方法
        }

    }

    /**
     * 设置过滤器的优先级，数字越小，优先级越高，越早被执行
     */
    @Override
    public int getOrder() {
        return 0;
    }
    /**
     * 辅助方法：返回 401 未授权错误
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        // 设置 HTTP 状态码为 401 (Unauthorized)
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        // 结束请求，直接返回给前端
        return response.setComplete();
    }


}