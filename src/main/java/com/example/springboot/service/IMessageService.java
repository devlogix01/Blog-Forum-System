package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Message;

/**
 * 消息服务接口
 * 提供消息相关的业务逻辑处理方法
 * 继承自MyBatis Plus的IService，自动获得通用的CRUD方法
 * IService提供了常用的业务方法，如save、saveOrUpdate、removeById、getById、list等
 */
public interface IMessageService extends IService<Message> {

}
