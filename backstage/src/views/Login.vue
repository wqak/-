<template>
  <div class="login-container" style="background: url('/images/lo1.jpg') center/cover no-repeat;">
    <div class="login-box">
      <h2 class="login-title">校园公告资讯管理系统</h2>
      <el-form
        :model="loginForm"
        :rules="rules"
        ref="loginForm"
        class="login-form"
      >
        <el-form-item prop="studentNo">
          <el-input
            v-model="loginForm.studentNo"
            placeholder="请输入账号"
            prefix-icon="el-icon-user"
            clearable
            id="studentNo"
            name="studentNo"
          ></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            show-password
            id="password"
            name="password"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            @click="handleLogin"
            class="login-btn"
          >
            登 录
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="info" @click="browseAsGuest" class="guest-btn">
            <i class="el-icon-user"></i> 游客登录
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="register-link">
            没有账号？<router-link to="/register">立即注册</router-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/user'
import { useAuthStore } from '@/stores/auth'


export default {
  name: "Login",
  data() {
    return {
      loginForm: {
        studentNo: "",
        password: "",
      },
      rules: {
        studentNo: [
          { required: true, message: "请输入账号", trigger: "blur" },
        ],
        password: [
          { required: true, message: "请输入密码", trigger: "blur" },
          { min: 6, message: "密码长度不能少于6位", trigger: "blur" },
        ],
      },
      loading: false,
    };
  },

  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(async (valid) => {
        if (valid) {
          this.loading = true;

          try {
            // 调用后端登录接口
            const res = await login({
              stuNo: this.loginForm.studentNo,
              password: this.loginForm.password
            });

            // 登录成功，通过 Pinia store 保存用户信息
            const { token, user } = res.data;
            const authStore = useAuthStore()
            authStore.login(token, user)

            this.$message.success(`登录成功！欢迎，${user.name}`);
            this.loading = false;

            // 根据角色跳转页面
            if (user.role === 1) {
              // 管理员跳转到后台管理
              const redirectPath =
                this.$route.query.redirect || "/admin/dashboard";
              this.$router.push(redirectPath);
            } else {
              // 学生跳转到前台首页
              const redirectPath =
                this.$route.query.redirect || "/home/index";
              this.$router.push(redirectPath);
            }
          } catch (error) {
            this.$message.error(error.message || "登录失败，请检查账号密码");
            this.loading = false;
          }
        }
      });
    },

    // 跳转到注册页
    goToRegister() {
      this.$router.push("/register");
    },

    // 以游客身份浏览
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
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  position: relative;
}
.login-box {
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
.login-box::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--at-gradient-primary);
}
.login-title {
  text-align: center;
  color: var(--at-text-primary);
  margin-bottom: 30px;
  font-size: 26px;
  font-weight: 600;
  letter-spacing: 1px;
}
.login-form {
  padding: 0 20px;
}
.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 2px;
}
.guest-btn {
  width: 100%;
}
.register-link {
  text-align: center;
}
.register-link a {
  color: var(--at-violet);
}
.register-link a:hover {
  text-decoration: underline;
}
@media (max-width: 576px) {
  .login-box {
    width: 100%;
    max-width: 400px;
    padding: 30px 20px;
  }
  .login-form {
    padding: 0;
  }
  .login-title {
    font-size: 20px;
  }
}
</style>
