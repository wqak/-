package com.example.campusnotice.mapper;

import com.example.campusnotice.entity.User;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface UserMapper {
    User selectByStuNo(String stuNo);
    User selectById(Integer id);
    int insert(User user);
    int update(User user);
    List<User> selectAll();
    int deleteById(Integer id);
}
