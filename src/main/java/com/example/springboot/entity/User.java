package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 用户实体类
 * 继承自Account类，拥有账户的所有属性
 * 用于表示系统的普通用户，可以发布博客、评论、收藏等
 * 对应数据库表：sys_user
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "sys_user")
public class User extends Account {

    /**
     * 用户ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户名
     * 用户的登录用户名
     */
    private String username;

    /**
     * 密码
     * 加密后的登录密码
     */
    private String password;

    /**
     * 昵称
     * 用户显示的名称
     */
    private String nickname;

    /**
     * 头像URL
     * 用户头像图片的访问路径
     */
    private String avatarUrl;

    /**
     * 邮箱
     * 用户的联系邮箱
     */
    private String email;

    /**
     * 手机号
     * 用户的联系电话
     */
    private String phone;

    /**
     * 个人简介
     * 用户的个人介绍信息
     */
    private String info;

}
