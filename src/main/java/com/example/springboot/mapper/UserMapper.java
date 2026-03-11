package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.User;

/**
 * 用户Mapper接口
 * 用于操作sys_user表，提供对用户数据的增删改查功能
 * 继承自MyBatis Plus的BaseMapper，自动获得通用的CRUD方法
 * BaseMapper提供了常用的数据库操作方法，如insert、deleteById、updateById、selectById等
 */
public interface UserMapper extends BaseMapper<User> {

}
