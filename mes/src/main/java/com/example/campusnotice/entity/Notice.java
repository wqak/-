package com.example.campusnotice.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notice {
    private Integer id;
    
    @NotBlank(message = "标题不能为空")
    @Size(min = 1, max = 100, message = "标题长度1-100位")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    private String content;
    
    @NotNull(message = "分类ID不能为空")
    private Integer categoryId;
    
    private Integer publisherId;
    private Integer isTop;
    private Integer status;
    private Integer viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 扩展字段：关联查询使用（非数据库字段）
    private String categoryName;
    private String publisherName;
}
