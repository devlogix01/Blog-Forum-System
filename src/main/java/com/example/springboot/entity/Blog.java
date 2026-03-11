package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


/**
 * 博客实体类
 * 用于表示用户发布的博客文章
 * 博客可以包含文字、图片、视频等多种内容形式
 * 对应数据库表：blog
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "blog")
public class Blog {

    /**
     * 博客ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 博客标题
     * 博客文章的标题
     */
    private String name;

    /**
     * 博客类型ID
     * 关联type表，表示博客的分类，如技术、生活、娱乐等
     */
    private Integer typeId;

    /**
     * 发布者ID
     * 关联sys_user表，表示发布该博客的用户
     */
    private Integer userId;

    /**
     * 发布时间
     * 博客发布的时间，格式为字符串
     */
    private String time;

    /**
     * 封面图片URL
     * 博客封面图片的访问路径
     */
    private String img;

    /**
     * 视频URL
     * 博客视频文件的访问路径（可选）
     */
    private String video;

    /**
     * 分类标签
     * 博客的分类标签，用于分类展示
     */
    private String category;

    /**
     * 博客内容
     * 博客的正文内容，可能是HTML或Markdown格式
     */
    private String content;

    /**
     * 收藏数
     * 该博客被收藏的次数
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     * 在查询时动态计算并赋值
     */
    @TableField(exist = false)
    private Integer count;

    /**
     * 是否已收藏
     * 标识当前用户是否已收藏该博客
     * @TableField(exist = false) 表示该字段不对应数据库表中的列
     * 在查询时根据用户收藏记录动态设置
     */
    @TableField(exist = false)
    private Boolean isCollected;

}
