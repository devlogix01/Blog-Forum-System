package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Type;
import com.example.springboot.mapper.TypeMapper;
import com.example.springboot.service.ITypeService;
import org.springframework.stereotype.Service;

/**
 * 博客类型服务实现类
 * 实现博客类型相关的业务逻辑
 * 继承自MyBatis Plus的ServiceImpl，自动获得通用的CRUD方法实现
 * @Service 注解将该类注册为Spring容器中的Bean，用于依赖注入
 */
@Service
public class TypeServiceImpl extends ServiceImpl<TypeMapper, Type> implements ITypeService {

}
