package com.example.springboot.config.interceptor;

import java.lang.annotation.*;

/**
 * 授权访问注解
 * 用于标记不需要JWT token验证的接口方法
 * 当方法上添加该注解时，拦截器会跳过token验证，直接放行请求
 * 使用场景：登录、注册、文件上传、文件下载等公开接口
 *
 * 注解元注解说明：
 * @Target：指定注解的使用位置
 * @Retention：指定注解的生命周期
 * @Documented：表示该注解会被包含在javadoc中
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuthAccess {
}
