package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Admin;
import com.example.springboot.service.IAdminService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员控制器
 * 处理管理员相关的HTTP请求
 * 提供管理员的增删改查接口
 * @RestController 注解标识该类为REST风格的控制器，返回JSON格式数据
 * @RequestMapping("/admin") 设置该控制器所有接口的基础路径为/admin
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    /**
     * 注入管理员服务
     * @Resource 注解用于依赖注入，Spring会自动注入IAdminService的实现类
     */
    @Resource
    private IAdminService adminService;

    /**
     * 新增或更新管理员
     * @PostMapping 注解处理POST请求，用于提交数据
     * @param admin 管理员对象，包含管理员的所有属性
     * @return Result 返回操作结果
     */
    @PostMapping
    public Result save(@RequestBody Admin admin) {
        return Result.success(adminService.saveOrUpdate(admin));
    }

    /**
     * 删除管理员
     * @DeleteMapping("/{id}") 注解处理DELETE请求，{id}是路径变量
     * @param id 管理员ID
     * @return Result 返回操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(adminService.removeById(id));
    }

    /**
     * 批量删除管理员
     * @PostMapping("/del/batch") 处理批量删除的POST请求
     * @param ids 管理员ID列表
     * @return Result 返回操作结果
     */
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(adminService.removeByIds(ids));
    }

    /**
     * 查询所有管理员
     * @GetMapping 注解处理GET请求，用于查询数据
     * @return Result 返回所有管理员列表
     */
    @GetMapping
    public Result findAll() {
        return Result.success(adminService.list());
    }

    /**
     * 根据ID查询单个管理员
     * @GetMapping("/{id}") 注解处理GET请求，{id}是路径变量
     * @param id 管理员ID
     * @return Result 返回管理员信息
     */
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(adminService.getById(id));
    }

    /**
     * 分页查询管理员
     * @GetMapping("/page") 注解处理GET请求
     * @param pageNum 页码，从1开始
     * @param pageSize 每页显示数量
     * @param keyword 搜索关键字，用于模糊查询昵称
     * @return Result 返回分页结果
     */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        /**
         * 创建Lambda查询条件构造器
         * LambdaQueryWrapper：类型安全的查询条件构造器
         */
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        /**
         * 按ID降序排列
         */
        queryWrapper.orderByDesc(Admin::getId);

        /**
         * 如果关键字不为空，进行模糊查询
         * StrUtil.isNotBlank()：判断字符串是否不为空且不为空白
         */
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Admin::getNickname, keyword);
        }

        /**
         * 执行分页查询并返回结果
         * Page<>(pageNum, pageSize)：创建分页对象
         */
        return Result.success(adminService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}

