package com.example.qqlogin.repository;

import com.example.qqlogin.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // 通过用户名查找用户
    Optional<User> findByUsername(String username);

    // 通过邮箱查找用户
    Optional<User> findByEmail(String email);

    // 检查用户名是否存在
    boolean existsByUsername(String username);

    // 检查邮箱是否存在
    boolean existsByEmail(String email);
}