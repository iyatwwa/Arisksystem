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

        // 3. 如果没带 Token 或者格式不对 (为了方便测试，我们这里做个简单的非空校验)
        if (token == null || token.isEmpty()) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED); // 返回 401 状态码
            // 这一步会直接把请求打回前端，触发前端 request.js 里的 401 拦截弹窗
            return response.setComplete();
        }

//        // 4. Token 存在，验证通过，放行请求到后面的微服务
//        return chain.filter(exchange);
//        // ... (保留你前面的白名单放行和 Token 解析逻辑)
        // 4. 提取 Token 信息并传递给下游服务
        try {
            // 使用 JwtUtil 解析 token (与顶部的 import 保持一致)
            Claims claims = JwtUtil.parseToken(token);

            // 🌟 1. 从 Token 中提取出用户 ID (注意你的 Token 生成时用的是什么 key，这里就填什么)
            String userId = claims.get("userId").toString();

            // 🌟 2. 篡改请求，硬塞一个 X-User-Id 的请求头进去
            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                    .header("X-User-Id", userId)
                    .build();

            // 3. 带着被塞了 ID 的新请求，继续放行给下游的 risk-project 服务
            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            // Token 无效或过期
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }

    }

    /**
     * 设置过滤器的优先级，数字越小，优先级越高，越早被执行
     */
    @Override
    public int getOrder() {
        return 0;
    }


}