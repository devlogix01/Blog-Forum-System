package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;



/**
 * 博客类型实体类
 * 用于表示博客的分类类型
 * 如技术、生活、娱乐、旅行等分类
 * 对应数据库表：type
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "type")
public class Type {

    /**
     * 类型ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 类型名称
     * 博客分类的名称，如"技术"、"生活"等
     */
    private String name;

    /**
     * 类型描述
     * 博客分类的描述信息
     */
    private String info;

}
