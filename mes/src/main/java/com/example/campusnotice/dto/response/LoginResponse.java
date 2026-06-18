package com.example.campusnotice.dto.response;

/**
 * 登录响应 DTO
 */
public class LoginResponse {

    private String token;
    private UserInfo user;

    public LoginResponse() {}

    public LoginResponse(String token, UserInfo user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    /**
     * 用户基本信息（登录时返回）
     */
    public static class UserInfo {
        private Integer id;
        private String stuNo;
        private String name;
        private Integer role;
        private String avatar;

        public UserInfo() {}

        public UserInfo(Integer id, String stuNo, String name, Integer role, String avatar) {
            this.id = id;
            this.stuNo = stuNo;
            this.name = name;
            this.role = role;
            this.avatar = avatar;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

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

        public Integer getRole() {
            return role;
        }

        public void setRole(Integer role) {
            this.role = role;
        }

        public String getAvatar() {
            return avatar;
        }

        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }
    }
}
