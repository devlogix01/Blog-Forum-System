package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Blog;
import com.example.springboot.entity.Collect;
import com.example.springboot.entity.Follow;
import com.example.springboot.entity.User;
import com.example.springboot.service.IBlogService;
import com.example.springboot.service.ICollectService;
import com.example.springboot.service.IFollowService;
import com.example.springboot.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 * 处理用户的增删改查、用户信息统计等业务
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;
    @Resource
    private IFollowService followService;
    @Resource
    private ICollectService collectService;
    @Resource
    private IBlogService blogService;

    /**
     * 新增或更新用户信息
     *
     * @param user 用户对象
     * @return Result 返回操作结果
     */
    @PostMapping
    public Result save(@RequestBody User user) {
        return Result.success(userService.saveOrUpdate(user));
    }

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return Result 返回操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(userService.removeById(id));
    }

    /**
     * 批量删除用户
     *
     * @param ids 用户ID列表
     * @return Result 返回操作结果
     */
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(userService.removeByIds(ids));
    }

    /**
     * 获取所有用户列表
     *
     * @return Result 返回用户列表
     */
    @GetMapping
    public Result findAll() {
        return Result.success(userService.list());
    }

    /**
     * 根据ID获取单个用户详情
     *
     * @param id 用户ID
     * @return Result 返回用户详情
     */
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(userService.getById(id));
    }

    /**
     * 获取用户统计信息
     * 统计指定用户的关注数、粉丝数和获收藏总数
     *
     * @param userId 用户ID
     * @return Result 返回包含关注数、粉丝数、获收藏数的JSON对象
     */
    @GetMapping("/info/{userId}")
    public Result info(@PathVariable Integer userId) {
        JSONObject object = new JSONObject();

        LambdaQueryWrapper<Follow> followWrapper = new LambdaQueryWrapper<>();
        followWrapper.eq(Follow::getUserId, userId);
        long followCount = followService.count(followWrapper);

        LambdaQueryWrapper<Follow> followerWrapper = new LambdaQueryWrapper<>();
        followerWrapper.eq(Follow::getItemId, userId);
        long followerCount = followService.count(followerWrapper);

        LambdaQueryWrapper<Blog> blogWrapper = new LambdaQueryWrapper<>();
        blogWrapper.eq(Blog::getUserId, userId);
        List<Blog> blogs = blogService.list(blogWrapper);

        long collectCount = 0;

        for (Blog blog : blogs) {
            LambdaQueryWrapper<Collect> collectWrapper = new LambdaQueryWrapper<>();
            collectWrapper.eq(Collect::getItemId, blog.getId());
            collectCount += collectService.count(collectWrapper);
        }

        object.put("followCount", followCount);
        object.put("followerCount", followerCount);
        object.put("collectCount", collectCount);

        return Result.success(object);
    }



    /**
     * 获取用户分页列表
     * 支持按昵称关键词搜索
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param keyword 搜索关键词，搜索用户昵称
     * @return Result 返回分页用户列表
     */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(User::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(User::getNickname, keyword);
        }

        return Result.success(userService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}

