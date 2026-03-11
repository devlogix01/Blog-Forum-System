package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 管理员实体类
 * 继承自Account类，拥有账户的所有属性
 * 用于表示系统管理员，可以管理用户、博客等内容
 * 对应数据库表：sys_admin
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "sys_admin")
public class Admin extends Account {

    /**
     * 管理员ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户名
     * 管理员的登录用户名
     */
    private String username;

    /**
     * 密码
     * 加密后的登录密码
     */
    private String password;

    /**
     * 昵称
     * 管理员显示的名称
     */
    private String nickname;

    /**
     * 头像URL
     * 管理员头像图片的访问路径
     */
    private String avatarUrl;

    /**
     * 邮箱
     * 管理员的联系邮箱
     */
    private String email;

    /**
     * 手机号
     * 管理员的联系电话
     */
    private String phone;

}
