package com.example.qqlogin.dto;

public class RegisterRequest {
    private String username;
    private String password;
    private String email;
    private String code;  // 验证码

    // 构造方法
    public RegisterRequest() {}

    public RegisterRequest(String username, String password, String email, String code) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.code = code;
    }

    // Getter和Setter
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}