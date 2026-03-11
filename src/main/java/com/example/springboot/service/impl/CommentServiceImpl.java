package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Comment;
import com.example.springboot.mapper.CommentMapper;
import com.example.springboot.service.ICommentService;
import org.springframework.stereotype.Service;

/**
 * 评论服务实现类
 * 实现评论相关的业务逻辑
 * 继承自MyBatis Plus的ServiceImpl，自动获得通用的CRUD方法实现
 * @Service 注解将该类注册为Spring容器中的Bean，用于依赖注入
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

}
