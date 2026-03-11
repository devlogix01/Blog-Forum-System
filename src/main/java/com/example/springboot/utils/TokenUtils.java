package com.example.springboot.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.example.springboot.entity.Account;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.example.springboot.service.IUserService;
import com.example.springboot.service.IAdminService;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * Token工具类
 * 用于生成和解析JWT token，实现用户身份认证
 * JWT（JSON Web Token）是一种用于在网络应用环境间安全传递信息的声明式令牌
 * @Component 注解将该类注册为Spring容器中的Bean，便于依赖注入
 */
@Component
public class TokenUtils {

    /**
     * 静态用户服务
     * 用于在静态方法中调用用户服务
     */
    private static IUserService staticUserService;

    /**
     * 静态管理员服务
     * 用于在静态方法中调用管理员服务
     */
    private static IAdminService staticAdminService;

    /**
     * 注入用户服务
     * @Resource 注解用于依赖注入
     */
    @Resource
    private IUserService userService;

    /**
     * 注入管理员服务
     * @Resource 注解用于依赖注入
     */
    @Resource
    private IAdminService adminService;

    /**
     * 初始化方法
     * 在类被实例化后自动执行，将实例变量赋值给静态变量
     * 这样就可以在静态方法中使用Spring注入的服务了
     * @PostConstruct 注解标识该方法在依赖注入完成后执行
     */
    @PostConstruct
    public void initService() {

        /**
         * 将实例变量赋值给静态变量
         */
        staticUserService = userService;
        staticAdminService = adminService;

    }

    /**
     * 生成JWT token
     * @param data 要保存在token中的数据，格式为"userId-role"
     * @param sign 用于签名加密的密钥，通常是用户的密码
     * @return 生成的JWT token字符串
     */
    public static String createToken(String data, String sign) {
        /**
         * 创建JWT对象并配置
         * .withAudience(data)：将 userId-role 保存到 token 里面，作为载荷
         * .withExpiresAt()：设置token过期时间，这里设置为2小时后过期
         * .sign()：使用HMAC256算法进行签名，以 password 作为密钥
         */
        return JWT.create().withAudience(data)
                .withExpiresAt(DateUtil.offsetHour(new Date(), 2))
                .sign(Algorithm.HMAC256(sign));
    }

    /**
     * 获取当前登录的用户信息
     * 从请求头中获取token，解析后查询用户信息
     * @return Account 当前登录的用户信息，如果未登录返回空对象
     */
    public static Account getCurrentUser() {
        try {
            /**
             * 获取当前HTTP请求对象
             * RequestContextHolder：Spring提供的请求上下文持有者
             */
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            /**
             * 从请求头中获取token
             */
            String token = request.getHeader("token");
            if (StrUtil.isNotEmpty(token)) {

                /**
                 * 解析token获取保存的数据
                 * JWT.decode()：解析token字符串
                 * .getAudience()：获取token的受众（载荷数据）
                 */
                String accountInfo = JWT.decode(token).getAudience().get(0);
                /**
                 * 解析账户ID和角色
                 * token中的数据格式为 "id-role"，如 "1-ROLE_USER"
                 */
                String accountId = accountInfo.split("-")[0];
                String accountRole = accountInfo.split("-")[1];

                Account account = null;

                /**
                 * 根据角色查询对应的用户信息
                 */
                if (StrUtil.equals(accountRole,"ROLE_USER")) {
                    account = staticUserService.getById(Integer.valueOf(accountId));
                }
                if (StrUtil.equals(accountRole,"ROLE_ADMIN")) {
                    account = staticAdminService.getById(Integer.valueOf(accountId));
                }

                /**
                 * 如果成功获取到用户信息，设置角色
                 */
                if (account != null) {
                    account.setRole(accountRole);
                }
                return account;
            }
        } catch (Exception e) {
            /**
             * 异常时返回 null
             */
            return null;
        }
        /**
         * 返回空的账号对象
         */
        return new Account();
    }
}

