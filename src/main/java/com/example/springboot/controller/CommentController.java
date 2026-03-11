package com.example.springboot.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Comment;
import com.example.springboot.entity.User;
import com.example.springboot.entity.Word;
import com.example.springboot.service.ICommentService;
import com.example.springboot.service.IUserService;
import com.example.springboot.service.IWordService;
import com.example.springboot.utils.DFAUtil;
import com.example.springboot.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 评论管理控制器
 * 处理评论的增删改查、评论树结构展示等业务，支持敏感词过滤
 */
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Resource
    private ICommentService commentService;
    @Resource
    private IUserService userService;
    @Resource
    private IWordService wordService;
    @Resource
    private DFAUtil dfaUtil;

    /**
     * 新增或更新评论
     * 新增评论时自动设置当前用户ID和时间，处理评论的层级结构（父评论和最外层评论），并进行敏感词过滤
     *
     * @param comment 评论对象，包含评论内容、父评论ID等信息
     * @return Result 返回操作结果
     */
    @PostMapping
    public Result save(@RequestBody Comment comment) {
        if (comment.getId() == null) {
            comment.setUserId(TokenUtils.getCurrentUser().getId());
            comment.setTime(DateUtil.now());
            if (comment.getPid() != null) {
                Integer pid = comment.getPid();
                Comment pComment = commentService.getById(pid);
                if (pComment.getOriginId() == null) {
                    comment.setOriginId(pComment.getId());
                    comment.setPid(null);
                }else {
                    comment.setOriginId(pComment.getOriginId());
                }
            }
        }

        String[] words = wordService.list().stream().map(Word::getName).collect(Collectors.toList()).toArray(new String[0]);
        dfaUtil.addSensitiveWords(words);
        comment.setContent(dfaUtil.replace(comment.getContent(), '*'));

        commentService.saveOrUpdate(comment);
        return Result.success();
    }

    /**
     * 根据ID删除评论
     *
     * @param id 评论ID
     * @return Result 返回操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        commentService.removeById(id);
        return Result.success();
    }

    /**
     * 批量删除评论
     *
     * @param ids 评论ID列表
     * @return Result 返回操作结果
     */
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        commentService.removeByIds(ids);
        return Result.success();
    }

    /**
     * 获取所有评论列表
     *
     * @return Result 返回评论列表
     */
    @GetMapping
    public Result findAll() {
        return Result.success(commentService.list());
    }

    /**
     * 获取博客的评论树结构
     * 按照层级结构组织评论，将所有评论组装成树形结构，同时设置评论用户的昵称和头像
     *
     * @param itemId 博客ID
     * @return Result 返回评论树结构列表
     */
    @GetMapping("/tree/{itemId}")
    public Result findTree(@PathVariable Integer itemId) {
        Map<Integer, User> map = userService.list().stream().collect(Collectors.toMap(User::getId, u -> u));
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getItemId, itemId);
        wrapper.orderByDesc(Comment::getId);
        List<Comment> allComments = commentService.list(wrapper).stream()
                .map(c -> {
                    Optional.ofNullable(map.get(c.getUserId())).ifPresent(user -> {
                        c.setNickname(user.getNickname());
                        c.setAvatarUrl(user.getAvatarUrl());
                    });
                    return c;
                })
                .collect(Collectors.toList());
        List<Comment> originList = allComments.stream().filter(comment -> comment.getOriginId() == null).collect(Collectors.toList());
        for (Comment origin : originList) {
            List<Comment> comments = allComments.stream().filter(comment -> origin.getId().equals(comment.getOriginId())).collect(Collectors.toList());
            comments.forEach(comment -> {
                Optional<Comment> pComment = allComments.stream().filter(c1 -> c1.getId().equals(comment.getPid())).findFirst();
                pComment.ifPresent((v -> {
                    comment.setPUserId(v.getUserId());
                    comment.setPNickname(v.getNickname());
                }));
            });
            origin.setChildren(comments);
        }
        return Result.success(originList);
    }

    /**
     * 获取评论分页列表
     * 支持按评论内容关键词搜索
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param keyword 搜索关键词，搜索评论内容
     * @return Result 返回分页评论列表
     */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Comment::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Comment::getContent, keyword);
        }

        return Result.success(commentService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}

