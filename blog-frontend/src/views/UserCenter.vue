<template>
  <div class="user-center">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="user-card">
          <div class="avatar">
            <el-avatar :size="100" :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
          </div>
          <h3>{{ userInfo.nickName }}</h3>
          <p class="username">@{{ userInfo.username }}</p>
          <div class="stats">
            <div class="stat-item">
              <span class="num">{{ statistics.articleCount || 0 }}</span>
              <span class="label">文章</span>
            </div>
            <div class="stat-item">
              <span class="num">{{ statistics.likeCount || 0 }}</span>
              <span class="label">获赞</span>
            </div>
            <div class="stat-item">
              <span class="num">{{ statistics.viewCount || 0 }}</span>
              <span class="label">浏览</span>
            </div>
          </div>
        </el-card>
        
        <el-card class="menu-card">
          <el-menu :default-active="activeTab" @select="handleMenuSelect">
            <el-menu-item index="articles">我的文章</el-menu-item>
            <el-menu-item index="comments">我的评论</el-menu-item>
            <el-menu-item index="profile">个人资料</el-menu-item>
            <el-menu-item index="password">修改密码</el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      
      <el-col :span="18">
        <!-- 我的文章 -->
        <el-card v-if="activeTab === 'articles'">
          <template #header>
            <div class="card-header">
              <span>我的文章</span>
              <el-button type="primary" size="small" @click="$router.push('/article/edit')">写文章</el-button>
            </div>
          </template>
          <el-table :data="myArticles" style="width: 100%">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="category_name" label="分类" width="100" />
            <el-table-column prop="view_count" label="浏览" width="80" />
            <el-table-column prop="like_count" label="点赞" width="80" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '已发布' : '草稿' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button link type="primary" @click="$router.push(`/article/edit/${row.aid}`)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteArticle(row.aid)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-if="articleTotal > 0"
            @current-change="fetchMyArticles"
            :current-page="articlePage"
            :page-size="10"
            :total="articleTotal"
            layout="prev, pager, next"
            style="margin-top: 20px"
          />
        </el-card>
        
        <!-- 我的评论 -->
        <el-card v-if="activeTab === 'comments'">
          <template #header><span>我的评论</span></template>
          <div v-for="comment in myComments" :key="comment.coid" class="comment-item">
            <div class="comment-article">
              评论于 <a @click="$router.push(`/article/${comment.article_id}`)">{{ comment.article_title }}</a>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            <div class="comment-time">{{ formatDate(comment.create_time) }}</div>
          </div>
          <el-empty v-if="myComments.length === 0" description="暂无评论" />
        </el-card>
        
        <!-- 个人资料 -->
        <el-card v-if="activeTab === 'profile'">
          <template #header><span>个人资料</span></template>
          <el-form :model="profileForm" label-width="80px" style="max-width: 500px">
            <el-form-item label="头像">
              <div class="avatar-upload">
                <el-avatar :size="80" :src="profileForm.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                <el-upload
                  class="avatar-uploader"
                  action=""
                  :show-file-list="false"
                  :before-upload="beforeAvatarUpload"
                  :http-request="uploadAvatar"
                  accept="image/*"
                >
                  <el-button size="small" type="primary" :loading="uploading">上传头像</el-button>
                </el-upload>
              </div>
              <el-input v-model="profileForm.avatar" placeholder="或输入头像URL" style="margin-top: 10px" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="profileForm.nickName" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profileForm.email" />
            </el-form-item>
            <el-form-item label="个人简介">
              <el-input v-model="profileForm.bio" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="updateProfile" :loading="saving">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 修改密码 -->
        <el-card v-if="activeTab === 'password'">
          <template #header><span>修改密码</span></template>
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" style="max-width: 400px">
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changePassword" :loading="changingPwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, inject, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi, articleApi, commentApi, uploadApi } from '../utils/api'

export default {
  name: 'UserCenter',
  setup() {
    const router = useRouter()
    const userInfo = inject('userInfo')
    const refreshUser = inject('refreshUser')
    const activeTab = ref('articles')
    const statistics = ref({})
    const myArticles = ref([])
    const myComments = ref([])
    const articlePage = ref(1)
    const articleTotal = ref(0)
    const saving = ref(false)
    const changingPwd = ref(false)
    const passwordFormRef = ref()
    const uploading = ref(false)
    
    const profileForm = ref({ nickName: '', email: '', introduction: '', avatar: '' })
    const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
    
    const passwordRules = {
      oldPassword: [{ required: true, message: 'Required', trigger: 'blur' }],
      newPassword: [{ required: true, message: 'Required', trigger: 'blur' }, { min: 6, message: 'At least 6 chars', trigger: 'blur' }],
      confirmPassword: [{ required: true, message: 'Required', trigger: 'blur' }, { validator: (r, v, cb) => v !== passwordForm.value.newPassword ? cb(new Error('Not match')) : cb(), trigger: 'blur' }]
    }
    
    const fetchStatistics = async () => { try { const res = await userApi.getUserStatistics(); if (res.code === 200) statistics.value = res.data || {} } catch {} }
    const fetchMyArticles = async (page = 1) => {
      try { articlePage.value = page; const res = await articleApi.getMy({ pageNum: page, pageSize: 10 }); if (res.code === 200) { myArticles.value = res.data?.list || []; articleTotal.value = res.data?.total || 0 } } catch {}
    }
    const fetchMyComments = async () => { try { const res = await commentApi.getMy({ pageNum: 1, pageSize: 50 }); if (res.code === 200) myComments.value = res.data?.list || [] } catch {} }
    
    const handleMenuSelect = (index) => { activeTab.value = index; if (index === 'articles') fetchMyArticles(); if (index === 'comments') fetchMyComments() }
    const handleDeleteArticle = async (aid) => {
      try { await ElMessageBox.confirm('Delete this article?', 'Confirm'); const res = await articleApi.delete(aid); if (res.code === 200) { ElMessage.success('Deleted'); fetchMyArticles(articlePage.value) } } catch (e) { if (e !== 'cancel') ElMessage.error('Failed') }
    }
    const updateProfile = async () => {
      try { saving.value = true; const res = await userApi.updateUserInfo(profileForm.value); if (res.code === 200) { ElMessage.success('Saved'); if (refreshUser) refreshUser() } else ElMessage.error(res.message || 'Failed') } catch { ElMessage.error('Failed') } finally { saving.value = false }
    }
    const changePassword = async () => {
      try { await passwordFormRef.value.validate(); changingPwd.value = true
        const res = await userApi.changePassword(passwordForm.value.oldPassword, passwordForm.value.newPassword)
        if (res.code === 200) { ElMessage.success('Password changed, please re-login'); localStorage.removeItem('token'); localStorage.removeItem('userInfo'); router.push('/login') }
        else ElMessage.error(res.message || 'Failed')
      } catch (e) { if (e !== false) ElMessage.error('Failed') } finally { changingPwd.value = false }
    }
    const formatDate = (d) => d ? new Date(d).toLocaleString('zh-CN') : ''
    
    const beforeAvatarUpload = (file) => {
      const isImage = file.type.startsWith('image/')
      const isLt2M = file.size / 1024 / 1024 < 2
      if (!isImage) {
        ElMessage.error('只能上传图片文件!')
        return false
      }
      if (!isLt2M) {
        ElMessage.error('图片大小不能超过2MB!')
        return false
      }
      return true
    }
    
    const uploadAvatar = async (options) => {
      try {
        uploading.value = true
        const res = await uploadApi.avatar(options.file)
        if (res.code === 200) {
          profileForm.value.avatar = res.data.url
          // 上传成功后自动保存用户信息
          const saveRes = await userApi.updateUserInfo(profileForm.value)
          if (saveRes.code === 200) {
            ElMessage.success('头像上传并保存成功')
            if (refreshUser) refreshUser()
          } else {
            ElMessage.warning('头像上传成功，但保存失败')
          }
        } else {
          ElMessage.error(res.message || '上传失败')
        }
      } catch (e) {
        ElMessage.error('上传失败')
      } finally {
        uploading.value = false
      }
    }
    
    onMounted(() => {
      if (!userInfo.value) { router.push('/login'); return }
      profileForm.value = { ...userInfo.value }
      fetchStatistics(); fetchMyArticles(); fetchMyComments()
    })
    
    return { activeTab, userInfo, statistics, myArticles, myComments, articlePage, articleTotal, profileForm, passwordForm, passwordRules, passwordFormRef, saving, changingPwd, uploading, handleMenuSelect, handleDeleteArticle, updateProfile, changePassword, fetchMyArticles, formatDate, beforeAvatarUpload, uploadAvatar }
  }
}
</script>

<style scoped>
.user-center { padding: 20px; }
.user-card { text-align: center; }
.avatar { margin-bottom: 15px; }
.user-card h3 { margin: 10px 0 5px 0; }
.username { color: #999; font-size: 14px; margin-bottom: 20px; }
.stats { display: flex; justify-content: space-around; border-top: 1px solid #eee; padding-top: 20px; }
.stat-item { text-align: center; }
.stat-item .num { display: block; font-size: 20px; font-weight: bold; color: #409EFF; }
.stat-item .label { font-size: 12px; color: #999; }
.menu-card { margin-top: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.comment-item { padding: 15px 0; border-bottom: 1px solid #eee; }
.comment-article { font-size: 14px; color: #999; margin-bottom: 8px; }
.comment-article a { color: #409EFF; cursor: pointer; }
.comment-content { color: #333; margin-bottom: 8px; }
.comment-time { font-size: 12px; color: #999; }
.avatar-upload { display: flex; align-items: center; gap: 20px; }
.avatar-uploader { display: inline-block; }
</style>
