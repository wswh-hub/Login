package com.example.qqlogin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@SpringBootApplication
public class QqloginApplication {

	@Autowired
	private JavaMailSender mailSender;

	public static void main(String[] args) {
		SpringApplication.run(QqloginApplication.class, args);
	}

	@Bean
	public CommandLineRunner testMail() {
		return args -> {
			System.out.println("=== 开始邮件测试 ===");
			try {
				SimpleMailMessage message = new SimpleMailMessage();
				message.setFrom("2433685230@qq.com");
				message.setTo("2433685230@qq.com");
				message.setSubject("测试邮件");
				message.setText("测试内容");

				mailSender.send(message);
				System.out.println("✅ 邮件发送成功！");
			} catch (Exception e) {
				System.out.println("❌ 邮件发送失败！");
				System.out.println("错误：" + e.getMessage());
				e.printStackTrace();
			}
			System.out.println("=== 测试结束 ===");
		};
	}
}