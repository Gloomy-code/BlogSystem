<template>
  <div class="register-container">
    <el-card class="register-card">
      <h2>Register</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="Username" prop="username">
          <el-input v-model="form.username" placeholder="Enter username" @blur="checkUsername" />
          <span v-if="usernameMsg" :class="['msg', usernameOk ? 'ok' : 'err']">{{ usernameMsg }}</span>
        </el-form-item>
        <el-form-item label="Password" prop="userPwd">
          <el-input v-model="form.userPwd" type="password" placeholder="Enter password" />
        </el-form-item>
        <el-form-item label="Confirm" prop="confirmPwd">
          <el-input v-model="form.confirmPwd" type="password" placeholder="Confirm password" />
        </el-form-item>
        <el-form-item label="Nickname" prop="nickName">
          <el-input v-model="form.nickName" placeholder="Enter nickname" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister" :loading="loading" style="width:100%">Register</el-button>
        </el-form-item>
        <div class="login-link">Already have an account? <router-link to="/login">Login</router-link></div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '../utils/api'

export default {
  name: 'Register',
  setup() {
    const router = useRouter()
    const formRef = ref()
    const loading = ref(false)
    const usernameMsg = ref('')
    const usernameOk = ref(false)
    const form = ref({ username: '', userPwd: '', confirmPwd: '', nickName: '' })
    
    const rules = {
      username: [{ required: true, message: 'Required', trigger: 'blur' }, { min: 3, max: 20, message: '3-20 chars', trigger: 'blur' }],
      userPwd: [{ required: true, message: 'Required', trigger: 'blur' }, { min: 6, message: 'At least 6 chars', trigger: 'blur' }],
      confirmPwd: [{ required: true, message: 'Required', trigger: 'blur' }, { validator: (r, v, cb) => v !== form.value.userPwd ? cb(new Error('Passwords not match')) : cb(), trigger: 'blur' }],
      nickName: [{ required: true, message: 'Required', trigger: 'blur' }]
    }
    
    const checkUsername = async () => {
      if (!form.value.username || form.value.username.length < 3) { usernameMsg.value = ''; return }
      try {
        const res = await userApi.checkUserName(form.value.username)
        if (res.code === 200) { usernameMsg.value = 'Available'; usernameOk.value = true }
        else { usernameMsg.value = 'Already taken'; usernameOk.value = false }
      } catch { usernameMsg.value = 'Check failed'; usernameOk.value = false }
    }
    
    const handleRegister = async () => {
      try {
        await formRef.value.validate()
        if (usernameMsg.value && !usernameOk.value) return ElMessage.error('Username not available')
        loading.value = true
        const res = await userApi.regist({ username: form.value.username, userPwd: form.value.userPwd, nickName: form.value.nickName })
        if (res.code === 200) { ElMessage.success('Register success, please login'); router.push('/login') }
        else ElMessage.error(res.message || 'Register failed')
      } catch (e) { ElMessage.error('Register failed') }
      finally { loading.value = false }
    }
    
    return { formRef, loading, form, rules, usernameMsg, usernameOk, checkUsername, handleRegister }
  }
}
</script>

<style scoped>
.register-container { display: flex; justify-content: center; align-items: center; min-height: 80vh; }
.register-card { width: 450px; padding: 20px; }
.register-card h2 { text-align: center; margin-bottom: 30px; color: #333; }
.login-link { text-align: center; margin-top: 15px; color: #666; }
.login-link a { color: #409eff; }
.msg { font-size: 12px; margin-top: 5px; display: block; }
.msg.ok { color: #67c23a; }
.msg.err { color: #f56c6c; }
</style>
