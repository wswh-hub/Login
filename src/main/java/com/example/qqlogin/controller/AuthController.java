package com.example.qqlogin.controller;

import com.example.qqlogin.entity.User;
import com.example.qqlogin.service.UserService;
import com.example.qqlogin.util.MailUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Random;
import java.util.HashMap;
import java.util.Map;

@RestController  // 这个注解表示这是控制器
@RequestMapping("/api")  // 所有接口都以/api开头
@CrossOrigin(origins = "*")  // 添加CORS支持
public class AuthController {

    @Autowired  // 自动注入用户服务
    private UserService userService;

    @Autowired  // 自动注入邮件工具
    private MailUtil mailUtil;

    /**
     * 首页测试
     */
    @GetMapping("/hello")
    public Map<String, Object> hello() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "欢迎使用QQ邮箱登录注册系统！");
        response.put("data", "服务正常运行");
        return response;
    }

    @PostMapping("/sendCode")
    public Map<String, Object> sendCode(@RequestParam String email) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("=== 收到发送验证码请求 ===");
        System.out.println("原始参数：" + email);

        // 清理邮箱地址
        email = email.trim();

        // 处理多个邮箱的情况
        if (email.contains(",")) {
            String[] emails = email.split(",");
            email = emails[0].trim();
            System.out.println("多个邮箱检测到，使用第一个：" + email);
        }

        // 移除空格
        email = email.replaceAll("\\s+", "");

        // 1. 检查邮箱格式
        if (!email.contains("@") || !email.contains(".")) {
            response.put("code", 400);
            response.put("message", "邮箱格式不正确");
            return response;
        }

        // 2. 检查是否已注册（使用数据库版本）
        if (userService.isEmailRegistered(email)) {
            response.put("code", 400);
            response.put("message", "该邮箱已被注册");
            return response;
        }

        // 3. 生成6位验证码
        String code = String.format("%06d", new Random().nextInt(999999));
        System.out.println("生成的验证码：" + code);

        // 4. 发送邮件
        if (mailUtil.sendCode(email, code)) {
            response.put("code", 200);
            response.put("message", "验证码已发送到 " + email);
            response.put("data", code); // 开发阶段返回验证码便于测试
        } else {
            response.put("code", 500);
            response.put("message", "验证码发送失败，请稍后重试");
        }

        return response;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestParam String username,
                                        @RequestParam String password,
                                        @RequestParam String email,
                                        @RequestParam String code) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("📝 收到注册请求：" + username + "，" + email);

        // 1. 验证验证码
        if (!mailUtil.verifyCode(email, code)) {
            response.put("code", 400);
            response.put("message", "验证码错误或已过期");
            return response;
        }

        // 2. 检查用户名是否已存在（数据库版本）
        User existingUser = userService.findByUsername(username);
        if (existingUser != null) {
            response.put("code", 400);
            response.put("message", "用户名已存在");
            return response;
        }

        // 3. 创建用户对象
        User user = new User(username, password, email);

        // 4. 注册用户（数据库版本）
        String result = userService.register(user);

        // 5. 处理响应
        if ("注册成功".equals(result)) {
            mailUtil.removeCode(email);
            response.put("code", 200);
            response.put("message", "注册成功");
            response.put("data", Map.of(
                    "username", username,
                    "email", email
            ));
        } else {
            response.put("code", 400);
            response.put("message", result);
        }

        return response;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username,
                                     @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("🔐 收到登录请求：" + username);

        String result = userService.login(username, password);

        if ("登录成功".equals(result)) {
            response.put("code", 200);
            response.put("message", "登录成功");
            response.put("data", Map.of(
                    "username", username,
                    "token", generateToken(username) // 可以生成简单token
            ));

            System.out.println("✅ 登录成功：" + username);
        } else {
            response.put("code", 400);
            response.put("message", result);
            System.out.println("❌ 登录失败：" + username + " - " + result);
        }

        return response;
    }

    /**
     * 查看所有用户（调试用）
     */
    @GetMapping("/users")
    public Map<String, Object> getAllUsers() {
        Map<String, Object> response = new HashMap<>();

        try {
            response.put("code", 200);
            response.put("message", "获取用户列表成功");
            response.put("data", userService.getAllUsers());
            response.put("count", userService.countUsers());
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取用户列表失败：" + e.getMessage());
        }

        return response;
    }

    /**
     * 检查用户名是否存在
     */
    @GetMapping("/checkUsername")
    public Map<String, Object> checkUsername(@RequestParam String username) {
        Map<String, Object> response = new HashMap<>();

        boolean exists = userService.findByUsername(username) != null;
        response.put("code", 200);
        response.put("message", exists ? "用户名已存在" : "用户名可用");
        response.put("data", exists);

        return response;
    }

    /**
     * 检查邮箱是否存在
     */
    @GetMapping("/checkEmail")
    public Map<String, Object> checkEmail(@RequestParam String email) {
        Map<String, Object> response = new HashMap<>();

        boolean exists = userService.isEmailRegistered(email);00
        response.put("code", 200);
        response.put("message", exists ? "邮箱已注册" : "邮箱可用");
        response.put("data", exists);

        return response;
    }

    /**
     * 生成简单token（实际项目应使用JWT）
     */
    private String generateToken(String username) {
        return "token_" + username + "_" + System.currentTimeMillis();
    }
}