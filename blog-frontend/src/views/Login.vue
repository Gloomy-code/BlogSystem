<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2>Login</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="Username" prop="username">
          <el-input v-model="form.username" placeholder="Enter username" />
        </el-form-item>
        <el-form-item label="Password" prop="userPwd">
          <el-input v-model="form.userPwd" type="password" placeholder="Enter password" @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading" style="width:100%">Login</el-button>
        </el-form-item>
        <div class="register-link">Don't have an account? <router-link to="/register">Register</router-link></div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, inject } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '../utils/api'

export default {
  name: 'Login',
  setup() {
    const router = useRouter()
    const refreshUser = inject('refreshUser')
    const formRef = ref()
    const loading = ref(false)
    const form = ref({ username: '', userPwd: '' })
    const rules = {
      username: [{ required: true, message: 'Please enter username', trigger: 'blur' }],
      userPwd: [{ required: true, message: 'Please enter password', trigger: 'blur' }]
    }
    
    const handleLogin = async () => {
      try {
        await formRef.value.validate()
        loading.value = true
        const res = await userApi.login(form.value)
        if (res.code === 200) {
          localStorage.setItem('token', res.data.token)
          // Get user info and store
          const userRes = await userApi.getUserInfo()
          if (userRes.code === 200 && userRes.data?.loginUser) {
            localStorage.setItem('userInfo', JSON.stringify(userRes.data.loginUser))
          }
          if (refreshUser) refreshUser()
          ElMessage.success('Login successful')
          router.push('/')
        } else {
          ElMessage.error(res.message || 'Login failed')
        }
      } catch (e) {
        console.error(e)
        ElMessage.error('Login failed')
      } finally {
        loading.value = false
      }
    }
    
    return { formRef, loading, form, rules, handleLogin }
  }
}
</script>

<style scoped>
.login-container { display: flex; justify-content: center; align-items: center; min-height: 80vh; }
.login-card { width: 400px; padding: 20px; }
.login-card h2 { text-align: center; margin-bottom: 30px; color: #333; }
.register-link { text-align: center; margin-top: 15px; color: #666; }
.register-link a { color: #409eff; }
</style>