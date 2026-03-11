package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;



/**
 * 消息实体类
 * 用于表示系统消息
 * 包括评论通知、收藏通知、关注通知等用户互动消息
 * 对应数据库表：message
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "message")
public class Message {

    /**
     * 消息ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 消息内容
     * 消息的具体文本内容
     */
    private String text;

    /**
     * 消息类型
     * 标识消息的类型，如"comment"（评论）、"collect"（收藏）、"follow"（关注）等
     */
    private String type;

    /**
     * 消息时间
     * 消息产生的时间
     */
    private String time;

    /**
     * 发送者ID
     * 关联sys_user表，表示触发该消息的用户
     */
    private Integer fromUserId;

    /**
     * 接收者ID
     * 关联sys_user表，表示接收该消息的用户
     */
    private Integer toUserId;

    /**
     * 关联项目ID
     * 关联的博客ID或其他资源的ID，用于跳转到具体内容
     */
    private Integer itemId;

}
