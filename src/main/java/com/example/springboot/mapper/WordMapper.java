package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.Word;

/**
 * 敏感词Mapper接口
 * 用于操作word表，提供对敏感词数据的增删改查功能
 * 继承自MyBatis Plus的BaseMapper，自动获得通用的CRUD方法
 * BaseMapper提供了常用的数据库操作方法，如insert、deleteById、updateById、selectById等
 */
public interface WordMapper extends BaseMapper<Word> {

}
