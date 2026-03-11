package com.example.springboot.config.interceptor;

import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.springboot.common.Constants;
import com.example.springboot.entity.Account;
import com.example.springboot.exception.ServiceException;
import jakarta.annotation.Resource;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.springboot.service.IUserService;
import com.example.springboot.service.IAdminService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT拦截器
 * 用于拦截所有请求，验证JWT token的有效性
 * 实现了Spring MVC的HandlerInterceptor接口，在请求处理前进行拦截
 * JWT（JSON Web Token）是一种用于在网络应用环境间安全传递信息的声明式令牌
 */
public class JwtInterceptor implements HandlerInterceptor {

    /**
     * 注入用户服务
     * 用于查询用户信息，验证token中的用户是否存在
     */
    @Resource
    private IUserService userService;

    /**
     * 注入管理员服务
     * 用于查询管理员信息，验证token中的管理员是否存在
     */
    @Resource
    private IAdminService adminService;

    /**
     * 前置处理方法
     * 在控制器方法执行之前被调用，用于token验证
     * 如果验证失败，抛出异常，请求不会继续执行
     * 如果验证成功，返回true，请求继续执行
     *
     * @param request  HTTP请求对象，用于获取请求信息，如header、parameter等
     * @param response HTTP响应对象，用于设置响应信息
     * @param handler  处理器对象，表示当前请求要调用的方法
     * @return true表示验证通过，请求继续执行；false表示验证失败，请求终止
     * @throws ServiceException 当token验证失败时抛出业务异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        /**
         * 1. 获取token
         * 首先从请求头中获取token
         * 如果请求头中没有token，则从请求参数中获取
         * 前端通常将token放在请求头中，部分特殊情况放在参数中
         */
        String token = request.getHeader("token");
        if (StrUtil.isBlank(token)) {
            token = request.getParameter("token");
        }

        /**
         * 2. 检查是否使用了@AuthAccess注解
         * 如果使用了该注解，则表示该接口无需登录即可访问
         * @AuthAccess 是自定义注解，用于标记无需认证的接口
         */
        if(handler instanceof HandlerMethod) {
            /**
             * 获取方法上的@AuthAccess注解
             */
            AuthAccess annotation = ((HandlerMethod) handler).getMethodAnnotation(AuthAccess.class);
            /**
             * 如果注解存在，直接放行，不进行token验证
             */
            if (annotation != null) {
                return true;
            }
        }

        /**
         * 3. 执行认证
         * 检查token是否存在，不存在则抛出异常
         */
        if (StrUtil.isBlank(token)) {
            throw new ServiceException(Constants.CODE_401, "无token，请重新登录");
        }

        /**
         * 声明账户对象，用于存储从数据库查询出的用户或管理员信息
         */
        Account account = null;

        try {
            /**
             * 4. 解析token获取存储的数据
             * token中存储的是用户信息的加密数据
             * getAudience()获取token的受众（即存储的用户信息）
             */
            String accountInfo = JWT.decode(token).getAudience().get(0);

            /**
             * 解析账户ID和角色
             * token中的数据格式为 "id-role"，如 "1-ROLE_USER"
             * split("-")[0] 获取账户ID
             * split("-")[1] 获取账户角色
             */
            String accountId = accountInfo.split("-")[0];
            String accountRole = accountInfo.split("-")[1];

            /**
             * 5. 根据角色查询账户信息
             * 如果角色是用户，则从用户表查询
             * 如果角色是管理员，则从管理员表查询
             */
            if (StrUtil.equals(accountRole, "ROLE_USER")) {
                account = userService.getById(Integer.valueOf(accountId));
            }
            if (StrUtil.equals(accountRole, "ROLE_ADMIN")) {
                account = adminService.getById(Integer.valueOf(accountId));
            }

        } catch (JWTDecodeException j) {
            /**
             * token解析失败，抛出异常
             * 可能是token格式错误或被篡改
             */
            throw new ServiceException(Constants.CODE_401, "token验证失败，请重新登录");
        }

        /**
         * 6. 检查账户是否存在
         * 如果查询到的账户为空，说明用户可能已被删除
         */
        if (account == null) {
            throw new ServiceException(Constants.CODE_401, "用户不存在，请重新登录");
        }

        /**
         * 7. 用户密码加签验证token
         * 使用用户的密码作为密钥，验证token是否被篡改
         * 如果token中的签名与使用密码生成的签名不一致，说明token被篡改过
         * Algorithm.HMAC256：使用HMAC256算法进行签名
         */
        JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(account.getPassword())).build();
        try {
            /**
             * 验证token的有效性
             * 包括签名验证、过期时间验证等
             */
            jwtVerifier.verify(token);
        } catch (JWTVerificationException e) {
            /**
             * token验证失败，抛出异常
             * 可能是token过期或签名不匹配
             */
            throw new ServiceException(Constants.CODE_401, "token验证失败，请重新登录");
        }

        /**
         * 验证通过，返回true，请求继续执行
         */
        return true;
    }
}
