package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Message;
import com.example.springboot.mapper.MessageMapper;
import com.example.springboot.service.IMessageService;
import org.springframework.stereotype.Service;

/**
 * 消息服务实现类
 * 实现消息相关的业务逻辑
 * 继承自MyBatis Plus的ServiceImpl，自动获得通用的CRUD方法实现
 * @Service 注解将该类注册为Spring容器中的Bean，用于依赖注入
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

}
