package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.Blog;
import com.example.springboot.entity.Message;
import com.example.springboot.service.IMessageService;
import com.example.springboot.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息控制器
 * 处理消息相关的HTTP请求
 * 提供消息的增删改查接口，包括评论通知、收藏通知、关注通知等
 * @RestController 注解标识该类为REST风格的控制器，返回JSON格式数据
 * @RequestMapping("/message") 设置该控制器所有接口的基础路径为/message
 */
@RestController
@RequestMapping("/message")
public class MessageController {

    /**
     * 注入消息服务
     * @Resource 注解用于依赖注入，Spring会自动注入IMessageService的实现类
     */
    @Resource
    private IMessageService messageService;

    /**
     * 新增或更新消息
     * @PostMapping 注解处理POST请求，用于提交数据
     * @param message 消息对象，包含消息的所有属性
     * @return Result 返回操作结果
     */
    @PostMapping
    public Result save(@RequestBody Message message) {
        return Result.success(messageService.saveOrUpdate(message));
    }

    /**
     * 删除消息
     * @DeleteMapping("/{id}") 注解处理DELETE请求，{id}是路径变量
     * @param id 消息ID
     * @return Result 返回操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(messageService.removeById(id));
    }

    /**
     * 批量删除消息
     * @PostMapping("/del/batch") 处理批量删除的POST请求
     * @param ids 消息ID列表
     * @return Result 返回操作结果
     */
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(messageService.removeByIds(ids));
    }

    /**
     * 查询所有消息
     * @GetMapping 注解处理GET请求，用于查询数据
     * @return Result 返回消息列表
     */
    @GetMapping
    public Result findAll() {
        /**
         * 获取当前登录用户
         */
        Account account = TokenUtils.getCurrentUser();
        /**
         * 创建Lambda查询条件构造器
         */
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        /**
         * 按时间降序排列
         */
        wrapper.orderByDesc(Message::getTime);
        /**
         * 如果不是管理员，只查询当前用户接收的消息
         */
        if (!StrUtil.equals(account.getRole(),"ROLE_ADMIN")){
            wrapper.eq(Message::getToUserId,account.getId());
        }
        return Result.success(messageService.list(wrapper));
    }

    /**
     * 根据ID查询单个消息
     * @GetMapping("/{id}") 注解处理GET请求，{id}是路径变量
     * @param id 消息ID
     * @return Result 返回消息信息
     */
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(messageService.getById(id));
    }

    /**
     * 分页查询消息
     * @GetMapping("/page") 注解处理GET请求
     * @param pageNum 页码，从1开始
     * @param pageSize 每页显示数量
     * @param keyword 搜索关键字，用于模糊查询消息内容
     * @return Result 返回分页结果
     */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        /**
         * 创建Lambda查询条件构造器
         */
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
        /**
         * 按ID降序排列
         */
        queryWrapper.orderByDesc(Message::getId);

        /**
         * 如果关键字不为空，进行模糊查询
         */
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Message::getText, keyword);
        }

        /**
         * 执行分页查询并返回结果
         */
        return Result.success(messageService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}

