package com.example.springboot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域配置类
 * 用于解决前后端分离项目中的跨域问题，允许前端跨域访问后端接口
 * @Configuration 标识该类为配置类，Spring容器启动时会加载该配置
 */
@Configuration
public class CorsConfig {

    /**
     * 跨域请求最大有效时长（单位：秒）
     * 这里设置为24小时（86400秒），表示预检请求的有效期
     * 预检请求（OPTIONS请求）会在有效期内缓存，减少请求次数
     */
    private static final long MAX_AGE = 24 * 60 * 60;

    /**
     * 配置CORS过滤器Bean
     * @return CorsFilter 跨域过滤器实例
     */
    @Bean
    public CorsFilter corsFilter() {
        /**
         * 创建基于URL的跨域配置源
         * 用于为不同的URL路径配置不同的跨域规则
         */
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        /**
         * 创建跨域配置对象
         * 用于设置具体的跨域访问规则
         */
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        /**
         * 1. 设置允许访问的源地址
         * "*" 表示允许所有源（域名、IP）访问
         * 生产环境建议指定具体的域名，提高安全性
         */
        corsConfiguration.addAllowedOrigin("*");

        /**
         * 2. 设置允许访问的请求头
         * "*" 表示允许所有请求头
         * 请求头用于携带额外的信息，如token、content-type等
         */
        corsConfiguration.addAllowedHeader("*");

        /**
         * 3. 设置允许访问的HTTP请求方法
         * "*" 表示允许所有HTTP方法（GET、POST、PUT、DELETE等）
         */
        corsConfiguration.addAllowedMethod("*");

        /**
         * 设置预检请求的最大缓存时间
         * 在此时间内，浏览器不会再次发送预检请求
         */
        corsConfiguration.setMaxAge(MAX_AGE);

        /**
         * 4. 对所有接口配置跨域设置
         * "/**" 表示匹配所有URL路径
         */
        source.registerCorsConfiguration("/**", corsConfiguration);

        /**
         * 返回CORS过滤器
         * 该过滤器会在请求处理前生效，处理跨域相关的响应头
         */
        return new CorsFilter(source);
    }
}

