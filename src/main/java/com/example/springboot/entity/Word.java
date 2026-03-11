package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;



/**
 * 敏感词实体类
 * 用于表示系统中的敏感词汇
 * 用于内容审核，过滤博客、评论等用户输入内容中的敏感词
 * 对应数据库表：word
 * @Data Lombok注解，自动生成getter、setter等方法
 * @TableName 指定对应的数据库表名
 */
@Data
@TableName(value = "word")
public class Word {

    /**
     * 敏感词ID
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 敏感词内容
     * 需要过滤的敏感词汇
     */
    private String name;

    /**
     * 敏感词说明
     * 敏感词的说明或替换内容
     */
    private String info;

}
