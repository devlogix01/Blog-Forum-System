package com.example.springboot.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.example.springboot.common.Constants;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Account;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.springboot.service.IUserService;
import com.example.springboot.service.IAdminService;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * Web通用控制器
 * 处理用户登录、注册、修改密码、获取用户信息、文件上传下载等通用业务
 */
@RestController
@RequestMapping("/web")
public class WebController {

    private static final String FILE_UPLOAD_PATH = System.getProperty("user.dir") + File.separator + "/files/";

    @Value("${ip}")
    String ip;

    @Value("${server.port}")
    String port;

    @Resource
    private IUserService userService;
    @Resource
    private IAdminService adminService;

    /**
     * 用户登录
     * 支持用户和管理员两种角色的登录
     *
     * @param account 账户对象，包含用户名、密码和角色信息
     * @return Result 返回登录结果和用户信息
     */
    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        if (StrUtil.isBlank(account.getUsername()) || StrUtil.isBlank(account.getPassword()) || StrUtil.isBlank(account.getRole())) {
            return Result.error(Constants.CODE_400, "参数错误");
        }

        if (StrUtil.equals(account.getRole(),"ROLE_USER")) {
            account = userService.login(account);
        }
        if (StrUtil.equals(account.getRole(),"ROLE_ADMIN")) {
            account = adminService.login(account);
        }

        return Result.success(account);
    }

    /**
     * 用户注册
     * 支持用户和管理员两种角色的注册
     *
     * @param account 账户对象，包含用户名、密码和角色信息
     * @return Result 返回注册结果
     */
    @PostMapping("/register")
    public Result register(@RequestBody Account account) {
        if (StrUtil.isBlank(account.getUsername()) || StrUtil.isBlank(account.getPassword()) || StrUtil.isBlank(account.getRole())) {
            return Result.error(Constants.CODE_400, "参数错误");
        }

        if (StrUtil.equals(account.getRole(),"ROLE_USER")) {
            userService.register(account);
        }
        if (StrUtil.equals(account.getRole(),"ROLE_ADMIN")) {
            adminService.register(account);
        }

        return Result.success();
    }

    /**
     * 修改密码
     * 当前用户修改自己的登录密码
     *
     * @param account 账户对象，包含旧密码和新密码
     * @return Result 返回修改结果
     */
    @PostMapping("/password")
    public Result updatePassword(@RequestBody Account account) {
        if (StrUtil.isBlank(account.getPassword()) || StrUtil.isBlank(account.getNewPassword())) {
            return Result.error(Constants.CODE_400, "参数错误");
        }
        Account one = TokenUtils.getCurrentUser();
        account.setUsername(one.getUsername());

        if (StrUtil.equals(one.getRole(),"ROLE_USER")) {
            userService.updatePassword(account);
        }
        if (StrUtil.equals(one.getRole(),"ROLE_ADMIN")) {
            adminService.updatePassword(account);
        }

        return Result.success();
    }

    /**
     * 获取当前登录用户的详细信息
     * 根据用户角色返回对应用户的完整信息
     *
     * @return Result 返回用户详细信息
     */
    @GetMapping("/userInfo")
    public Result userInfo() {
        Account account = TokenUtils.getCurrentUser();

        if (StrUtil.equals(account.getRole(),"ROLE_USER")) {
            return Result.success(userService.getById(account.getId()));
        }
        if (StrUtil.equals(account.getRole(),"ROLE_ADMIN")) {
            return Result.success(adminService.getById(account.getId()));
        }

        return Result.error(Constants.CODE_605,"获取用户信息失败");
    }


    /**
     * 文件上传接口
     * 上传文件到服务器，返回文件访问URL
     *
     * @param file 前端传递过来的文件
     * @return 返回文件的访问URL
     * @throws IOException 文件读写异常
     */
    @PostMapping("/upload")
    public String upload(@RequestParam MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String type = FileUtil.extName(originalFilename);

        String fileUUID = IdUtil.fastSimpleUUID() + StrUtil.DOT + type;

        File uploadFile = new File(FILE_UPLOAD_PATH + fileUUID);
        File parentFile = uploadFile.getParentFile();
        if (!parentFile.exists()) {
            parentFile.mkdirs();
        }

        file.transferTo(uploadFile);
        String url = "http://"+ip+":"+port+"/web/download/" + fileUUID;
        return url;
    }

    /**
     * 文件下载接口
     * 根据文件UUID下载文件，支持视频、音频和普通文件的下载
     *
     * @param fileUUID 文件的唯一标识码
     * @param response HTTP响应对象
     * @throws IOException 文件读写异常
     */
    @GetMapping("/download/{fileUUID}")
    public void download(@PathVariable String fileUUID, HttpServletResponse response) throws IOException {
        File uploadFile = new File(FILE_UPLOAD_PATH + fileUUID);
        ServletOutputStream os = response.getOutputStream();

        if (fileUUID.contains(".mp4")){
            response.setContentType("video/mpeg4");
            response.setContentLength((int) uploadFile.length());
            response.setHeader("Accept-Ranges", "bytes");
        }else if (fileUUID.contains(".mp3")){
            response.setContentType("audio/mpeg");
            response.setContentLength((int) uploadFile.length());
            response.setHeader("Accept-Ranges", "bytes");
        }else {
            response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileUUID, "UTF-8"));
            response.setContentType("application/octet-stream");
        }

        try {
            os.write(FileUtil.readBytes(uploadFile));
        } catch (Exception e) {
            System.err.println("文件下载失败，文件不存在");
        }
        os.flush();
        os.close();
    }

}

