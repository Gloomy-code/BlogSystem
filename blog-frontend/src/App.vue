<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header">
          <h1 class="title" @click="$router.push('/')">Blog System</h1>
          <div class="nav">
            <router-link to="/">Home</router-link>
            <router-link to="/articles">Articles</router-link>
            <template v-if="!userInfo">
              <router-link to="/login">Login</router-link>
              <router-link to="/register">Register</router-link>
            </template>
            <template v-else>
              <router-link to="/article/edit">Write</router-link>
              <router-link to="/user">My Center</router-link>
              <span class="user-info">
                <el-avatar :size="28" :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                <span class="nickname">{{ userInfo.nickName }}</span>
              </span>
              <a href="#" @click.prevent="logout">Logout</a>
            </template>
          </div>
        </div>
      </el-header>
      <el-main><router-view :key="$route.fullPath" /></el-main>
      <el-footer>
        <div class="footer">© 2026 Blog System - Powered by Vue3 + Spring Boot</div>
      </el-footer>
    </el-container>
  </div>
</template>

<script>
import { ref, onMounted, provide } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from './utils/api'

export default {
  name: 'App',
  setup() {
    const router = useRouter()
    const userInfo = ref(null)
    
    const checkLogin = async () => {
      const token = localStorage.getItem('token')
      const cached = localStorage.getItem('userInfo')
      if (token) {
        try {
          await userApi.checkLogin()
          if (cached) {
            userInfo.value = JSON.parse(cached)
          } else {
            const res = await userApi.getUserInfo()
            if (res.code === 200 && res.data?.loginUser) {
              userInfo.value = res.data.loginUser
              localStorage.setItem('userInfo', JSON.stringify(res.data.loginUser))
            }
          }
        } catch {
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          userInfo.value = null
        }
      }
    }
    
    const logout = () => {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      userInfo.value = null
      ElMessage.success('已退出登录')
      router.push('/')
    }
    
    const refreshUser = async () => {
      const res = await userApi.getUserInfo()
      if (res.code === 200 && res.data?.loginUser) {
        userInfo.value = res.data.loginUser
        localStorage.setItem('userInfo', JSON.stringify(res.data.loginUser))
      }
    }
    
    provide('userInfo', userInfo)
    provide('refreshUser', refreshUser)
    
    onMounted(checkLogin)
    
    return { userInfo, logout }
  }
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
#app { min-height: 100vh; background: #f5f7fa; }
.el-header { padding: 0; height: 60px !important; }
.header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 0 30px; height: 60px; background: #667eea; color: white;
}
.title { margin: 0; font-size: 1.4rem; cursor: pointer; }
.nav { display: flex; align-items: center; gap: 8px; }
.nav a { color: white; text-decoration: none; padding: 6px 12px; border-radius: 4px; transition: all .3s; font-size: 14px; }
.nav a:hover { background: rgba(255,255,255,.2); }
.nav a.router-link-active { background: rgba(255,255,255,.3); }
.user-info { display: flex; align-items: center; gap: 8px; margin: 0 8px; }
.nickname { font-size: 14px; }
.el-main { min-height: calc(100vh - 120px); padding: 20px; }
.footer { text-align: center; padding: 15px; color: #666; font-size: 13px; }
</style>