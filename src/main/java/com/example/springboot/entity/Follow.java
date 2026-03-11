package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;



/**
 * 关注实体类
 * 用于表示用户之间的关注关系
 * 用户可以关注其他用户，形成社交网络
 * 对应数据库表：follow
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "follow")
public class Follow {

    /**
     * 关注记录ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关注者ID
     * 关联sys_user表，表示发起关注的用户
     */
    private Integer userId;

    /**
     * 被关注者ID
     * 关联sys_user表，表示被关注的用户
     */
    private Integer itemId;

}
