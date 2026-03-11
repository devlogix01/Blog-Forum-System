package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Type;
import com.example.springboot.service.ITypeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 博客类型控制器
 * 处理博客类型相关的HTTP请求
 * 提供博客类型的增删改查接口
 * @RestController 注解标识该类为REST风格的控制器，返回JSON格式数据
 * @RequestMapping("/type") 设置该控制器所有接口的基础路径为/type
 */
@RestController
@RequestMapping("/type")
public class TypeController {

    /**
     * 注入博客类型服务
     * @Resource 注解用于依赖注入，Spring会自动注入ITypeService的实现类
     */
    @Resource
    private ITypeService typeService;

    /**
     * 新增或更新博客类型
     * @PostMapping 注解处理POST请求，用于提交数据
     * @param type 博客类型对象，包含类型的所有属性
     * @return Result 返回操作结果
     */
    @PostMapping
    public Result save(@RequestBody Type type) {
        return Result.success(typeService.saveOrUpdate(type));
    }

    /**
     * 删除博客类型
     * @DeleteMapping("/{id}") 注解处理DELETE请求，{id}是路径变量
     * @param id 类型ID
     * @return Result 返回操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(typeService.removeById(id));
    }

    /**
     * 批量删除博客类型
     * @PostMapping("/del/batch") 处理批量删除的POST请求
     * @param ids 类型ID列表
     * @return Result 返回操作结果
     */
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(typeService.removeByIds(ids));
    }

    /**
     * 查询所有博客类型
     * @GetMapping 注解处理GET请求，用于查询数据
     * @return Result 返回所有类型列表
     */
    @GetMapping
    public Result findAll() {
        return Result.success(typeService.list());
    }

    /**
     * 根据ID查询单个博客类型
     * @GetMapping("/{id}") 注解处理GET请求，{id}是路径变量
     * @param id 类型ID
     * @return Result 返回类型信息
     */
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(typeService.getById(id));
    }

    /**
     * 分页查询博客类型
     * @GetMapping("/page") 注解处理GET请求
     * @param pageNum 页码，从1开始
     * @param pageSize 每页显示数量
     * @param keyword 搜索关键字，用于模糊查询类型名称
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
        LambdaQueryWrapper<Type> queryWrapper = new LambdaQueryWrapper<>();
        /**
         * 按ID降序排列
         */
        queryWrapper.orderByDesc(Type::getId);

        /**
         * 如果关键字不为空，进行模糊查询
         * StrUtil.isNotBlank()：判断字符串是否不为空且不为空白
         */
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Type::getName, keyword);
        }

        /**
         * 执行分页查询并返回结果
         * Page<>(pageNum, pageSize)：创建分页对象
         */
        return Result.success(typeService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}

