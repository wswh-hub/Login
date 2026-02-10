package com.example.qqlogin.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class MailUtil {

    @Autowired
    private JavaMailSender mailSender;

    // 存储验证码：邮箱 -> 验证码
    private Map<String, String> codeMap = new HashMap<>();

    /**
     * 发送验证码到邮箱
     * @param toEmail 接收邮箱
     * @param code 验证码
     * @return 是否发送成功
     */
    public boolean sendCode(String toEmail, String code) {
        try {
            // 1. 清理邮箱地址
            toEmail = toEmail.trim();
            System.out.println("📧 原始邮箱参数：" + toEmail);

            // 2. 处理多个邮箱的情况
            if (toEmail.contains(",")) {
                String[] emails = toEmail.split(",");
                toEmail = emails[0].trim();  // 只取第一个
                System.out.println("⚠️ 检测到多个邮箱，只使用第一个：" + toEmail);
            }

            // 3. 再次清理（移除空格等）
            toEmail = toEmail.replaceAll("\\s+", "");  // 移除所有空白字符

            // 4. 验证邮箱格式
            if (!isValidEmail(toEmail)) {
                System.out.println("❌ 邮箱格式无效：" + toEmail);
                return false;
            }

            System.out.println("📤 准备发送邮件到：" + toEmail);
            System.out.println("🔑 验证码是：" + code);

            // 5. 创建邮件
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("2433685230@qq.com");  // 必须和配置的username一致
            message.setTo(toEmail);                // 收件人
            message.setSubject("注册验证码");        // 邮件主题
            message.setText("您的注册验证码是：" + code + "\n验证码5分钟内有效"); // 邮件内容

            // 6. 发送邮件
            mailSender.send(message);

            // 7. 保存验证码到内存
            codeMap.put(toEmail, code);
            System.out.println("✅ 邮件发送成功！验证码已保存");
            System.out.println("📝 验证码映射：" + toEmail + " -> " + code);
            return true;

        } catch (Exception e) {
            System.out.println("❌ 邮件发送失败：" + e.getClass().getSimpleName());
            System.out.println("错误详情：" + e.getMessage());

            // 打印更多调试信息
            if (e.getMessage().contains("parse")) {
                System.out.println("⚠️ 可能是邮箱地址解析问题");
                System.out.println("请检查邮箱参数格式是否正确");
            }
            return false;
        }
    }

    /**
     * 验证验证码是否正确
     */
    public boolean verifyCode(String email, String code) {
        // 清理邮箱地址（和发送时保持一致）
        email = email.trim();
        if (email.contains(",")) {
            String[] emails = email.split(",");
            email = emails[0].trim();
        }
        email = email.replaceAll("\\s+", "");

        System.out.println("🔍 开始验证验证码");
        System.out.println("📧 验证邮箱：" + email);
        System.out.println("🔢 输入验证码：" + code);

        String savedCode = codeMap.get(email);
        if (savedCode == null) {
            System.out.println("❌ 验证码不存在，邮箱：" + email);
            System.out.println("📊 当前存储的验证码：");
            codeMap.forEach((k, v) -> System.out.println("  " + k + " -> " + v));
            return false;
        }

        boolean result = savedCode.equals(code);
        System.out.println("✅ 验证结果：" + result);
        System.out.println("📋 存储的验证码：" + savedCode);
        return result;
    }

    /**
     * 删除验证码（使用后删除）
     */
    public void removeCode(String email) {
        // 清理邮箱地址
        email = email.trim();
        if (email.contains(",")) {
            String[] emails = email.split(",");
            email = emails[0].trim();
        }
        email = email.replaceAll("\\s+", "");

        codeMap.remove(email);
        System.out.println("🗑️ 验证码已删除：" + email);
        System.out.println("📊 删除后剩余验证码数量：" + codeMap.size());
    }

    /**
     * 简单的邮箱格式验证
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        // 简单的邮箱格式检查
        return email.contains("@") && email.contains(".") && email.length() > 5;
    }

    /**
     * 调试方法：查看当前存储的所有验证码
     */
    public void debugCodeMap() {
        System.out.println("=== 当前验证码存储状态 ===");
        if (codeMap.isEmpty()) {
            System.out.println("验证码存储为空");
        } else {
            codeMap.forEach((email, code) -> {
                System.out.println("邮箱: " + email + " -> 验证码: " + code);
            });
        }
        System.out.println("======================");
    }
}