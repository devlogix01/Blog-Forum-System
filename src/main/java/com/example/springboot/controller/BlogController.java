package com.example.springboot.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.*;
import com.example.springboot.service.IBlogService;
import com.example.springboot.service.ICollectService;
import com.example.springboot.service.ITypeService;
import com.example.springboot.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 博客管理控制器
 * 处理博客的增删改查、分类统计、前台展示、用户博客、收藏博客等业务
 */
@RestController
@RequestMapping("/blog")
public class BlogController {

    @Resource
    private IBlogService blogService;
    @Resource
    private ICollectService collectService;
    @Resource
    private ITypeService typeService;


    /**
     * 获取各分类下的博客数量统计
     * 用于前台展示各分类博客数量，便于数据可视化
     *
     * @return Result 返回包含分类名称和对应数量的JSON数组
     */
    @GetMapping("/count")
    public Result count(){

        List<Type> list = typeService.list();

        Map<Integer, Long> map = blogService.list().stream().collect(Collectors.groupingBy(Blog::getTypeId,Collectors.counting()));

        JSONArray array = new JSONArray();

        for (Type type : list) {
            JSONObject object = new JSONObject();
            object.set("name",type.getName());
            object.set("value",map.getOrDefault(type.getId(),0L));
            array.add(object);
        }

        return Result.success(array);
    }

    /**
     * 新增或更新博客
     * 新增博客时自动设置当前登录用户ID和创建时间
     *
     * @param blog 博客对象，包含标题、内容、分类等信息
     * @return Result 返回操作结果
     */
    @PostMapping
    public Result save(@RequestBody Blog blog) {
        if (blog.getId()==null){
            blog.setUserId(TokenUtils.getCurrentUser().getId());
            blog.setTime(DateUtil.now());
        }
        return Result.success(blogService.saveOrUpdate(blog));
    }

    /**
     * 根据ID删除博客
     *
     * @param id 博客ID
     * @return Result 返回操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(blogService.removeById(id));
    }

    /**
     * 批量删除博客
     *
     * @param ids 博客ID列表
     * @return Result 返回操作结果
     */
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(blogService.removeByIds(ids));
    }

    /**
     * 获取所有博客列表
     * 管理员可以查看所有博客，普通用户只能查看自己的博客
     *
     * @return Result 返回博客列表
     */
    @GetMapping
    public Result findAll() {
        Account account = TokenUtils.getCurrentUser();
        LambdaQueryWrapper<Blog> wrapper = new LambdaQueryWrapper<>();
        if (!StrUtil.equals(account.getRole(),"ROLE_ADMIN")){
            wrapper.eq(Blog::getUserId,account.getId());
        }
        return Result.success(blogService.list(wrapper));
    }

    /**
     * 根据ID获取单个博客详情
     *
     * @param id 博客ID
     * @return Result 返回博客详情
     */
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(blogService.getById(id));
    }

    /**
     * 获取前台分页博客列表
     * 支持按分类筛选和关键词搜索，同时设置博客的收藏状态和收藏数量
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param typeId 分类ID，0表示不筛选分类
     * @param keyword 搜索关键词，搜索博客标题
     * @return Result 返回分页博客列表，包含收藏状态和收藏数量
     */
    @GetMapping("/front/page")
    public Result findFrontPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam Integer typeId,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Blog::getId);

        if (typeId!=0){
            queryWrapper.eq(Blog::getTypeId,typeId);
        }

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Blog::getName, keyword);
        }

        Page<Blog> page = blogService.page(new Page<>(pageNum, pageSize), queryWrapper);

        Map<Integer, Long> map = collectService.list().stream().collect(Collectors.groupingBy(Collect::getItemId, Collectors.counting()));
        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, TokenUtils.getCurrentUser().getId());
        List<Integer> collectList = collectService.list(wrapper).stream().map(Collect::getItemId).collect(Collectors.toList());

        for (Blog blog : page.getRecords()) {
            blog.setIsCollected(collectList.contains(blog.getId()));
            blog.setCount(Math.toIntExact(map.getOrDefault(blog.getId(), 0L)));
        }

        return Result.success(page);
    }

    /**
     * 获取指定用户的博客分页列表
     * 用于查看某个用户发布的所有博客，同时设置博客的收藏状态和收藏数量
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param userId 用户ID
     * @param keyword 搜索关键词，搜索博客标题
     * @return Result 返回分页博客列表，包含收藏状态和收藏数量
     */
    @GetMapping("/user/page")
    public Result findUserPage(@RequestParam Integer pageNum,
                                @RequestParam Integer pageSize,
                                @RequestParam Integer userId,
                                @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Blog::getId);

        queryWrapper.eq(Blog::getUserId,userId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Blog::getName, keyword);
        }

        Page<Blog> page = blogService.page(new Page<>(pageNum, pageSize), queryWrapper);

        Map<Integer, Long> map = collectService.list().stream().collect(Collectors.groupingBy(Collect::getItemId, Collectors.counting()));
        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, TokenUtils.getCurrentUser().getId());
        List<Integer> collectList = collectService.list(wrapper).stream().map(Collect::getItemId).collect(Collectors.toList());

        for (Blog blog : page.getRecords()) {
            blog.setIsCollected(collectList.contains(blog.getId()));
            blog.setCount(Math.toIntExact(map.getOrDefault(blog.getId(), 0L)));
        }

        return Result.success(page);
    }

    /**
     * 获取用户收藏的博客分页列表
     * 根据用户ID查询收藏记录，然后获取对应的博客列表，同时设置收藏状态和收藏数量
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param userId 用户ID
     * @param keyword 搜索关键词，搜索博客标题
     * @return Result 返回分页博客列表，包含收藏状态和收藏数量
     */
    @GetMapping("/collect/page")
    public Result findCollectPage(@RequestParam Integer pageNum,
                               @RequestParam Integer pageSize,
                               @RequestParam Integer userId,
                               @RequestParam(defaultValue = "") String keyword) {


        LambdaQueryWrapper<Collect> collectWrapper = new LambdaQueryWrapper<>();
        collectWrapper.eq(Collect::getUserId, userId);
        List<Integer> ids = collectService.list(collectWrapper).stream().map(Collect::getItemId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(ids)) return Result.success(collectService.page(new Page<>(),collectWrapper));

        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Blog::getId);

        queryWrapper.in(Blog::getId,ids);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Blog::getName, keyword);
        }

        Page<Blog> page = blogService.page(new Page<>(pageNum, pageSize), queryWrapper);

        Map<Integer, Long> map = collectService.list().stream().collect(Collectors.groupingBy(Collect::getItemId, Collectors.counting()));
        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, TokenUtils.getCurrentUser().getId());
        List<Integer> collectList = collectService.list(wrapper).stream().map(Collect::getItemId).collect(Collectors.toList());

        for (Blog blog : page.getRecords()) {
            blog.setIsCollected(collectList.contains(blog.getId()));
            blog.setCount(Math.toIntExact(map.getOrDefault(blog.getId(), 0L)));
        }

        return Result.success(page);
    }


    /**
     * 获取博客分页列表
     * 管理员可以查看所有博客的分页列表，普通用户只能查看自己的博客分页列表
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param keyword 搜索关键词，搜索博客标题
     * @return Result 返回分页博客列表
     */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Blog::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Blog::getName, keyword);
        }

        Account account = TokenUtils.getCurrentUser();
        if (!StrUtil.equals(account.getRole(),"ROLE_ADMIN")){
            queryWrapper.eq(Blog::getUserId,account.getId());
        }

        return Result.success(blogService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}

