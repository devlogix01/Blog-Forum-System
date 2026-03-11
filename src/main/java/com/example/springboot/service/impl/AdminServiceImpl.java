package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.springboot.common.Constants;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.Admin;
import com.example.springboot.mapper.AdminMapper;
import com.example.springboot.service.IAdminService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;


 /**
 * 管理员服务实现类
 * 实现管理员相关的业务逻辑
 * 继承自MyBatis Plus的ServiceImpl，自动获得通用的CRUD方法实现
 * @Service 注解将该类注册为Spring容器中的Bean，用于依赖注入
 */
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements IAdminService {

    /**
     * 注入管理员Mapper
     * 用于直接执行数据库操作
     */
    @Resource
    private AdminMapper adminMapper;

    /**
     * 管理员登录
     * 验证用户名和密码，生成token返回
     * @param account 账户对象，包含用户名和密码
     * @return Account 登录成功的账户信息，包含token
     * @throws ServiceException 当用户名或密码错误时抛出异常
     */
    @Override
    public Account login(Account account) {
        /**
         * 根据用户名和密码查询管理员
         * Wrappers.lambdaQuery()：创建Lambda查询条件
         * .eq()：设置等于条件
         */
        Admin one = getOne(Wrappers.<Admin>lambdaQuery().eq(Admin::getUsername, account.getUsername()).eq(Admin::getPassword, account.getPassword()));
        if (one != null) {
            /**
             * 设置角色为管理员
             */
            String role = "ROLE_ADMIN";
            /**
             * 将数据库查询到的管理员信息复制到account对象
             * BeanUtils.copyProperties：对象属性拷贝工具
             */
            BeanUtils.copyProperties(one,account);
            /**
             * 生成JWT token
             * token格式为："id-role"，如 "1-ROLE_ADMIN"
             * 使用密码作为密钥进行签名
             */
            String token = TokenUtils.createToken( one.getId() + "-" + role, account.getPassword());
            /**
             * 设置token到账户对象
             */
            account.setToken(token);
            /**
             * 设置角色到账户对象
             */
            account.setRole(role);
            /**
             * 清空密码，不在返回结果中显示
             */
            account.setPassword(null);
            return account;
        } else {
            /**
             * 登录失败，抛出业务异常
             */
            throw new ServiceException(Constants.CODE_605, "用户名或密码错误");
        }
    }

    /**
     * 管理员注册
     * 创建新的管理员账户
     * @param account 账户对象，包含用户名、密码、昵称等信息
     * @throws ServiceException 当用户名已存在时抛出异常
     */
    @Override
    public void register(Account account) {
        /**
         * 检查用户名是否已存在
         */
        Admin one = getOne(Wrappers.<Admin>lambdaQuery().eq(Admin::getUsername, account.getUsername()));
        if (one == null) {
            /**
             * 用户名不存在，创建新的管理员对象
             */
            one = new Admin();
            /**
             * 将account对象的属性复制到admin对象
             */
            BeanUtils.copyProperties(account, one);
            /**
             * 保存到数据库
             */
            save(one);
        } else {
            /**
             * 用户名已存在，抛出业务异常
             */
            throw new ServiceException(Constants.CODE_605, "用户已存在");
        }
    }

    /**
     * 修改密码
     * 验证原密码后更新为新密码
     * @param account 账户对象，包含用户名、原密码、新密码
     * @throws ServiceException 当原密码错误时抛出异常
     */
    @Override
    public void updatePassword(Account account) {
        /**
         * 创建Lambda更新条件构造器
         * LambdaUpdateWrapper：类型安全的更新条件构造器
         */
        LambdaUpdateWrapper<Admin> wrapper = new LambdaUpdateWrapper<>();
        /**
         * 设置更新条件：用户名匹配
         */
        wrapper.eq(Admin::getUsername, account.getUsername());
        /**
         * 设置更新条件：原密码匹配
         */
        wrapper.eq(Admin::getPassword, account.getPassword());
        /**
         * 设置更新内容：将密码设置为新密码
         */
        wrapper.set(Admin::getPassword, account.getNewPassword());
        /**
         * 执行更新操作
         * 返回受影响的行数，如果为0表示原密码错误
         */
        int updateCount = adminMapper.update(null, wrapper);
        /**
         * 检查更新结果
         */
        if (updateCount == 0) {
            /**
             * 原密码错误，抛出业务异常
             */
            throw new ServiceException(Constants.CODE_605, "原密码输入错误，请检查后再试！");
        }
    }

}
