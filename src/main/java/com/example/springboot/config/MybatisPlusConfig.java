package com.example.springboot.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus配置类
 * 用于配置MyBatis Plus的功能，如分页插件等
 * MyBatis Plus是基于MyBatis的增强工具，提供了CRUD、分页、代码生成等功能
 * @Configuration 标识该类为配置类
 * @MapperScan 指定Mapper接口的扫描路径，Spring会自动扫描并注册这些接口
 */
@Configuration
@MapperScan("com.example.springboot.mapper")
public class MybatisPlusConfig {

    /**
     * 配置MyBatis Plus拦截器
     * 拦截器用于在SQL执行前后进行拦截和处理
     * 这里主要用于配置分页插件
     * @Bean 注解将方法的返回值注册为Spring容器中的Bean
     * @return MybatisPlusInterceptor MyBatis Plus拦截器实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        /**
         * 创建MyBatis Plus拦截器对象
         * 该对象可以添加多个内部拦截器，实现不同的功能
         */
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        /**
         * 添加分页内部拦截器
         * PaginationInnerInterceptor：分页插件，用于实现物理分页
         * DbType.MYSQL：指定数据库类型为MySQL，不同的数据库分页SQL语法不同
         * 分页插件会自动在SQL语句末尾添加LIMIT语句，实现分页查询
         */
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));

        /**
         * 返回配置好的拦截器
         * Spring会自动将该拦截器应用到所有的SQL查询中
         */
        return interceptor;
    }

}
