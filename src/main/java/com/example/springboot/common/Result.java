package com.example.springboot.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 接口统一返回包装类
 * 用于统一封装后端返回给前端的数据格式，包含状态码、消息和数据
 * 使用Lombok注解自动生成getter、setter、构造方法等
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    /**
     * 状态码
     * 用于表示请求的处理结果，如200表示成功，500表示系统错误等
     */
    private String code;

    /**
     * 消息
     * 用于返回给前端的提示信息，如"登录成功"、"参数错误"等
     */
    private String msg;

    /**
     * 数据
     * 返回给前端的具体业务数据，可以是任意类型，如实体对象、列表、分页结果等
     */
    private Object data;

    /**
     * 返回成功结果（无数据）
     * 用于不需要返回数据的成功操作，如删除、更新等
     * @return 成功结果对象
     */
    public static Result success() {
        return new Result(Constants.CODE_200, "", null);
    }

    /**
     * 返回成功结果（带数据）
     * 用于需要返回业务数据的成功操作，如查询、添加等
     * @param data 返回的业务数据
     * @return 成功结果对象
     */
    public static Result success(Object data) {
        return new Result(Constants.CODE_200, "", data);
    }

    /**
     * 返回系统错误结果
     * 用于系统级别的错误，如数据库异常、空指针异常等
     * @return 错误结果对象
     */
    public static Result error() {
        return new Result(Constants.CODE_500, "系统错误", null);
    }

    /**
     * 返回自定义错误结果
     * 用于返回自定义的状态码和错误消息
     * @param code 状态码
     * @param msg 错误消息
     * @return 错误结果对象
     */
    public static Result error(String code, String msg) {
        return new Result(code, msg, null);
    }

}
