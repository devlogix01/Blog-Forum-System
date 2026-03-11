package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.List;


/**
 * 评论实体类
 * 用于表示用户对博客的评论
 * 支持多级评论（楼中楼），可以对其他评论进行回复
 * 对应数据库表：comment
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "comment")
public class Comment {

    /**
     * 评论ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 评论内容
     * 评论的具体文字内容
     */
    private String content;

    /**
     * 评论者ID
     * 关联sys_user表，表示发布该评论的用户
     */
    private Integer userId;

    /**
     * 评论者昵称
     * 评论者的昵称
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     * 在查询时关联用户表获取
     */
    @TableField(exist = false)
    private String nickname;

    /**
     * 评论者头像URL
     * 评论者的头像图片路径
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     * 在查询时关联用户表获取
     */
    @TableField(exist = false)
    private String avatarUrl;

    /**
     * 评论时间
     * 评论发布的时间
     */
    private String time;

    /**
     * 父评论ID
     * 如果是对其他评论的回复，这里存储父评论的ID
     * 一级评论（直接评论博客）的pid为0或null
     */
    private Integer pid;

    /**
     * 父评论者昵称
     * 父评论发布者的昵称
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     * 在查询时关联用户表获取
     */
    @TableField(exist = false)
    private String pNickname;

    /**
     * 父评论者ID
     * 父评论发布者的ID
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     * 在查询时关联用户表获取
     */
    @TableField(exist = false)
    private Integer pUserId;

    /**
     * 根评论ID
     * 存储评论树的根节点ID，用于快速定位评论所属的评论树
     * 对于一级评论，originId等于自己的ID
     */
    private Integer originId;

    /**
     * 被评论的博客ID
     * 关联blog表，表示该评论所属的博客
     */
    private Integer itemId;

    /**
     * 子评论列表
     * 存储该评论的所有子评论（回复）
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     * 在查询时动态组装，用于构建评论树
     */
    @TableField(exist = false)
    private List<Comment> children;

}
