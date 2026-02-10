package com.example.qqlogin.service;

import com.example.qqlogin.entity.User;
import com.example.qqlogin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional  // 添加事务管理
public class UserService {

    // 注入UserRepository，使用数据库而不是内存List
    @Autowired
    private UserRepository userRepository;

    /**
     * 注册新用户
     */
    public String register(User user) {
        try {
            // 1. 检查用户名是否已存在（使用数据库查询）
            if (userRepository.existsByUsername(user.getUsername())) {
                return "用户名已存在";
            }

            // 2. 检查邮箱是否已注册（使用数据库查询）
            if (userRepository.existsByEmail(user.getEmail())) {
                return "邮箱已被注册";
            }

            // 3. 保存用户到数据库
            userRepository.save(user);
            System.out.println("✅ 注册成功！用户名：" + user.getUsername());
            System.out.println("📊 用户ID：" + user.getId());
            return "注册成功";

        } catch (Exception e) {
            e.printStackTrace();
            return "注册失败：" + e.getMessage();
        }
    }

    /**
     * 用户登录
     */
    public String login(String username, String password) {
        try {
            // 1. 从数据库查找用户
            Optional<User> userOptional = userRepository.findByUsername(username);

            // 2. 检查用户是否存在
            if (userOptional.isEmpty()) {
                return "用户不存在";
            }

            User user = userOptional.get();

            // 3. 验证密码（这里是明文比较，实际应该用加密）
            if (user.getPassword().equals(password)) {
                System.out.println("✅ 登录成功！用户名：" + username);
                return "登录成功";
            } else {
                return "密码错误";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "登录失败：" + e.getMessage();
        }
    }

    /**
     * 检查邮箱是否已注册
     */
    public boolean isEmailRegistered(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * 通过用户名查找用户
     */
    public User findByUsername(String username) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        return userOptional.orElse(null);
    }

    /**
     * 通过邮箱查找用户
     */
    public User findByEmail(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        return userOptional.orElse(null);
    }

    /**
     * 获取所有用户（调试用）
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();  // 使用数据库查询
    }

    /**
     * 统计用户数量
     */
    public long countUsers() {
        return userRepository.count();
    }

    /**
     * 更新用户信息（可选）
     */
    public String updateUser(User user) {
        try {
            if (user.getId() == null || !userRepository.existsById(user.getId())) {
                return "用户不存在";
            }
            userRepository.save(user);
            return "更新成功";
        } catch (Exception e) {
            e.printStackTrace();
            return "更新失败：" + e.getMessage();
        }
    }

    /**
     * 删除用户（可选）
     */
    public String deleteUser(Long id) {
        try {
            if (!userRepository.existsById(id)) {
                return "用户不存在";
            }
            userRepository.deleteById(id);
            return "删除成功";
        } catch (Exception e) {
            e.printStackTrace();
            return "删除失败：" + e.getMessage();
        }
    }
}