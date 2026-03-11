package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.Type;

/**
 * 博客类型Mapper接口
 * 用于操作type表，提供对博客类型数据的增删改查功能
 * 继承自MyBatis Plus的BaseMapper，自动获得通用的CRUD方法
 * BaseMapper提供了常用的数据库操作方法，如insert、deleteById、updateById、selectById等
 */
public interface TypeMapper extends BaseMapper<Type> {

}
