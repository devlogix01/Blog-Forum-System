package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Blog;
import com.example.springboot.mapper.BlogMapper;
import com.example.springboot.service.IBlogService;
import org.springframework.stereotype.Service;

/**
 * 博客服务实现类
 * 实现博客相关的业务逻辑
 * 继承自MyBatis Plus的ServiceImpl，自动获得通用的CRUD方法实现
 * @Service 注解将该类注册为Spring容器中的Bean，用于依赖注入
 */
@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements IBlogService {

}
