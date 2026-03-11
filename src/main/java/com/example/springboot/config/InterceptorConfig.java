package com.example.springboot.config;

import com.example.springboot.config.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

/**
 * 拦截器配置类
 * 用于配置Spring MVC的拦截器，对所有请求进行统一的预处理和后处理
 * 主要用于JWT token验证，实现用户身份认证
 * @Configuration 标识该类为配置类
 * @WebMvcConfigurationSupport Spring MVC配置支持类，用于自定义MVC配置
 */
@Configuration
public class InterceptorConfig extends WebMvcConfigurationSupport {

    /**
     * 配置拦截器
     * 该方法在应用启动时被调用，用于注册拦截器并设置拦截规则
     * @param registry 拦截器注册器，用于添加和管理拦截器
     */
    @Override
    protected void addInterceptors(InterceptorRegistry registry) {
        /**
         * 注册JWT拦截器并配置拦截路径
         */
        registry.addInterceptor(jwtInterceptor())
                /**
                 * 1. 设置需要拦截的路径
                 * "/**" 表示拦截所有路径，包括子路径
                 * 拦截器会对所有请求进行JWT token验证
                 */
                .addPathPatterns("/**")
                /**
                 * 2. 设置需要排除的路径（不进行拦截）
                 * 以下路径无需登录即可访问：
                 * - /web/login：用户登录接口
                 * - /web/register：用户注册接口
                 */
                .excludePathPatterns("/web/login","/web/register")
                /**
                 * 3. 设置更多排除路径
                 * - /web/upload：文件上传接口
                 * - /web/download/**：文件下载接口及其子路径
                 */
                .excludePathPatterns("/web/upload","/web/download/**");

        /**
         * 调用父类方法，确保默认的拦截器配置正常生效
         */
        super.addInterceptors(registry);
    }

    /**
     * 创建JWT拦截器Bean
     * @Bean 注解将方法的返回值注册为Spring容器中的Bean
     * @return JwtInterceptor JWT拦截器实例
     */
    @Bean
    public JwtInterceptor jwtInterceptor() {
        return new JwtInterceptor();
    }

}
