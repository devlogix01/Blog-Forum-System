package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;



/**
 * 收藏实体类
 * 用于表示用户收藏的博客
 * 用户可以收藏自己喜欢的博客，方便后续查看
 * 对应数据库表：collect
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "collect")
public class Collect {

    /**
     * 收藏记录ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 收藏者ID
     * 关联sys_user表，表示收藏该博客的用户
     */
    private Integer userId;

    /**
     * 被收藏的博客ID
     * 关联blog表，表示被收藏的博客
     */
    private Integer itemId;

}
