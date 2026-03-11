package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Word;
import com.example.springboot.mapper.WordMapper;
import com.example.springboot.service.IWordService;
import org.springframework.stereotype.Service;

/**
 * 敏感词服务实现类
 * 实现敏感词相关的业务逻辑
 * 继承自MyBatis Plus的ServiceImpl，自动获得通用的CRUD方法实现
 * @Service 注解将该类注册为Spring容器中的Bean，用于依赖注入
 */
@Service
public class WordServiceImpl extends ServiceImpl<WordMapper, Word> implements IWordService {

}
