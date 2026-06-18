<template>
  <div class="register-container" style="background: url('/images/lo1.jpg') center/cover no-repeat;">
    <div class="register-box">
      <h2 class="register-title">用户注册</h2>
      <el-form
        :model="registerForm"
        :rules="rules"
        ref="registerForm"
        class="register-form"
      >
        <el-form-item prop="studentNo">
          <el-input
            v-model="registerForm.studentNo"
            placeholder="请输入账号"
            prefix-icon="el-icon-user"
            clearable
            id="regStudentNo"
            name="studentNo"
          ></el-input>
        </el-form-item>
        <el-form-item prop="name">
          <el-input
            v-model="registerForm.name"
            placeholder="请输入姓名"
             prefix-icon="el-icon-user"
            clearable
            id="regName"
            name="name"
          ></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（至少6位）"
            prefix-icon="el-icon-lock"
            show-password
            id="regPassword"
            name="password"
          ></el-input>
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请确认密码"
            prefix-icon="el-icon-lock"
            show-password
            id="regConfirmPassword"
            name="confirmPassword"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            @click="handleRegister"
            class="register-btn"
          >
            注 册
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="info" plain @click="browseAsGuest" class="guest-btn">
            <i class="el-icon-user"></i> 游客登录
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="login-link">
            已有账号？<router-link to="/login">立即登录</router-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { register } from '@/api/user'

export default {
  name: "Register",
  data() {
    const validatePass = (rule, value, callback) => {
      if (value === "") {
        callback(new Error("请再次输入密码"));
      } else if (value !== this.registerForm.password) {
        callback(new Error("两次输入密码不一致!"));
      } else {
        callback();
      }
    };
    return {
      registerForm: {
        studentNo: "",
        name: "",
        password: "",
        confirmPassword: "",
      },
      rules: {
        studentNo: [
          { required: true, message: "请输入账号", trigger: "blur" },
          { min: 6, max: 14, message: "账号长度应在6-14个字符之间", trigger: "blur" },
        ],
        name: [
          { required: true, message: "请输入姓名", trigger: "blur" },
          { max: 20, message: "姓名不超过20位", trigger: "blur" },
        ],
        password: [
          { required: true, message: "请输入密码", trigger: "blur" },
          { min: 6, max: 20, message: "密码长度应在6-20个字符之间", trigger: "blur" },
        ],
        confirmPassword: [
          { required: true, validator: validatePass, trigger: "blur" },
        ],
      },
      loading: false,
    };
  },
  methods: {
    async handleRegister() {
      this.$refs.registerForm.validate(async (valid) => {
        if (valid) {
          this.loading = true;

          try {
            // 调用后端注册接口
            await register({
              stuNo: this.registerForm.studentNo,
              name: this.registerForm.name,
              password: this.registerForm.password
            });

            this.$message.success("注册成功！请登录");
            this.loading = false;

            // 跳转到登录页
            this.$router.push("/login");
          } catch (error) {
            this.$message.error(error.message || "注册失败，请稍后重试");
            this.loading = false;
          }
        }
      });
    },
    browseAsGuest() {
      // 游客模式：不保存任何用户信息，直接跳转
      
      // 避免重复导航到当前页面
      if (this.$route.path !== '/home/index') {
        this.$message.success('欢迎使用校园公告资讯管理系统')
        
        // 跳转到前台首页（与未登录状态相同）
        this.$router.push('/home/index')
      } else {
        // 如果已经在首页，只显示提示
        this.$message.success('欢迎使用校园公告资讯管理系统')
      }
    },

  },
};
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  position: relative;
}
.register-box {
  z-index: 1;
  width: 500px;
  padding: 40px;
  background: #fff;
  backdrop-filter: none;
  -webkit-backdrop-filter: none;
  border-radius: 16px;
  box-shadow: var(--at-shadow-lg);
  position: relative;
  overflow: hidden;
  border: 1px solid var(--at-glass-border);
}
.register-box::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--at-gradient-primary);
}
.register-title {
  text-align: center;
  color: var(--at-text-primary);
  margin-bottom: 30px;
  font-size: 26px;
  font-weight: 600;
  letter-spacing: 1px;
}
.register-form {
  padding: 0 20px;
}
.register-btn,
.guest-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 2px;
}
@media (max-width: 576px) {
  .register-box {
    width: 100%;
    max-width: 400px;
    padding: 30px 20px;
  }
  .register-form {
    padding: 0;
  }
  .register-title {
    font-size: 20px;
  }
}
</style>
