package com.example.campusnotice.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 用户实体类 - 对应user表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Integer id;
    
    @NotBlank(message = "账号不能为空")
    @Size(min = 6, max = 14, message = "账号长度应在6-14个字符之间")
    private String stuNo;
    
    @NotBlank(message = "姓名不能为空")
    @Size(min = 1, max = 20, message = "姓名长度1-20位")
    private String name;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度6-20位")
    private String password;
    
    private Integer status;
    private Integer role;
    private String avatar;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
