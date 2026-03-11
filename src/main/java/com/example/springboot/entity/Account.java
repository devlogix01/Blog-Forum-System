package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

/**
 * 账户实体类
 * 作为用户（User）和管理员（Admin）的父类
 * 定义了账户共有的基本属性，如用户名、密码、昵称等
 * 使用Lombok的@Data注解自动生成getter、setter、toString等方法
 * @Data Lombok注解，自动生成getter、setter、toString、equals、hashCode等方法
 */
@Data
public class Account {

    /**
     * 账户ID
     * 主键，唯一标识一个账户
     */
    private Integer id;

    /**
     * 用户名
     * 用于登录的唯一标识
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
     * 角色
     * 表示用户的角色类型，如"ROLE_USER"（普通用户）、"ROLE_ADMIN"（管理员）
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     * 用于在业务逻辑中判断用户权限
     */
    @TableField(exist = false)
    private String role;

    /**
     * 新密码
     * 用于修改密码时暂存新密码
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     */
    @TableField(exist = false)
    private String newPassword;

    /**
     * token
     * 用于存储JWT令牌
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     */
    @TableField(exist = false)
    private String token;

}
