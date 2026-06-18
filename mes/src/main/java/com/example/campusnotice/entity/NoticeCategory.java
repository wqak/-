package com.example.campusnotice.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeCategory {
    private Integer id;
    
    @NotBlank(message = "分类名称不能为空")
    @Size(min = 1, max = 30, message = "分类名称长度1-30位")
    private String categoryName;
    
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
