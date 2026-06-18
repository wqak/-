package com.example.campusnotice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 用户注册请求 DTO
 */
public class UserRegisterRequest {

    @NotBlank(message = "账号不能为空")
    @Size(min = 6, max = 14, message = "账号长度应在6-14个字符之间")
    private String stuNo;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 20, message = "姓名不超过20位")
    private String name;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度应在6-20个字符之间")
    private String password;

    public String getStuNo() {
        return stuNo;
    }

    public void setStuNo(String stuNo) {
        this.stuNo = stuNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
