package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.Blog;
import com.example.springboot.entity.Collect;
import com.example.springboot.entity.Follow;
import com.example.springboot.service.IBlogService;
import com.example.springboot.service.IFollowService;
import com.example.springboot.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 关注管理控制器
 * 处理用户的关注和取消关注等业务
 */
@RestController
@RequestMapping("/follow")
public class FollowController {

    @Resource
    private IFollowService followService;
    @Resource
    private IBlogService blogService;

    /**
     * 关注或取消关注用户
     * 如果已存在关注记录则取消关注，否则新增关注
     *
     * @param follow 关注对象，包含被关注用户ID等信息
     * @return Result 返回操作结果
     */
    @PostMapping
    public Result save(@RequestBody Follow follow) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (follow.getItemId().equals(currentUser.getId())) {
            return Result.error("605","不可以关注自己");
        }
        try {
            follow.setUserId(currentUser.getId());
            followService.saveOrUpdate(follow);
        }catch (Exception e){
            LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Follow::getUserId,currentUser.getId());
            wrapper.eq(Follow::getItemId,follow.getItemId());
            followService.remove(wrapper);
            return Result.error("605","取消关注成功");
        }
        return Result.success();
    }

    /**
     * 根据ID删除关注记录
     *
     * @param id 关注记录ID
     * @return Result 返回操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(followService.removeById(id));
    }

    /**
     * 批量删除关注记录
     *
     * @param ids 关注记录ID列表
     * @return Result 返回操作结果
     */
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(followService.removeByIds(ids));
    }

    /**
     * 获取所有关注记录列表
     *
     * @return Result 返回关注记录列表
     */
    @GetMapping
    public Result findAll() {
        return Result.success(followService.list());
    }

    /**
     * 检查当前用户是否已关注指定用户
     *
     * @param userId 被关注用户ID
     * @return Result 如果已关注返回成功，否则返回未关注提示
     */
    @GetMapping("/check/{userId}")
    public Result check(@PathVariable Integer userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getUserId, TokenUtils.getCurrentUser().getId());
        wrapper.eq(Follow::getItemId, userId);
        return followService.count(wrapper) > 0 ? Result.success() : Result.error("605", "尚未关注");
    }

    /**
     * 根据ID获取单条关注记录详情
     *
     * @param id 关注记录ID
     * @return Result 返回关注记录详情
     */
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(followService.getById(id));
    }

    /**
     * 获取关注记录分页列表
     * 支持按用户ID搜索
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param keyword 搜索关键词，搜索用户ID
     * @return Result 返回分页关注记录列表
     */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Follow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Follow::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Follow::getUserId, keyword);
        }

        return Result.success(followService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}

