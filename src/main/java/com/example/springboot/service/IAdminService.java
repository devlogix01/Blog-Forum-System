package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.Admin;

/**
 * 管理员服务接口
 * 提供管理员相关的业务逻辑处理方法
 * 继承自MyBatis Plus的IService，自动获得通用的CRUD方法
 * IService提供了常用的业务方法，如save、saveOrUpdate、removeById、getById、list等
 */
public interface IAdminService extends IService<Admin> {

    /**
     * 管理员登录
     * 验证用户名和密码，验证成功后返回账户信息
     * @param account 账户对象，包含用户名和密码
     * @return Account 登录成功的账户信息，包含token等
     */
    Account login(Account account);

    /**
     * 管理员注册
     * 创建新的管理员账户
     * @param account 账户对象，包含用户名、密码、昵称等信息
     */
    void register(Account account);

    /**
     * 修改密码
     * 更新管理员的登录密码
     * @param account 账户对象，包含用户ID和新密码
     */
    void updatePassword(Account account);

}
