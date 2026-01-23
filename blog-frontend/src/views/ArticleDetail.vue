<template>
  <div class="article-detail" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="17">
        <el-card v-if="article">
          <h1 class="title">{{ article.title }}</h1>
          <div class="meta">
            <span><el-icon><User /></el-icon> {{ article.author_name }}</span>
            <span><el-icon><Folder /></el-icon> {{ article.category_name }}</span>
            <span><el-icon><Clock /></el-icon> {{ formatDate(article.create_time) }}</span>
            <span><el-icon><View /></el-icon> {{ article.view_count }}</span>
          </div>
          <div class="tags" v-if="article.tags && article.tags.length">
            <el-tag v-for="tag in article.tags" :key="tag.tid" :color="tag.tagColor" effect="dark" size="small">{{ tag.tagName }}</el-tag>
          </div>
          <el-divider />
          <div class="content" v-html="renderContent(article.content)"></div>
          <el-divider />
          <div class="actions">
            <el-button :type="liked ? 'warning' : 'primary'" :icon="Star" @click="handleLike">
              {{ liked ? 'Liked' : 'Like' }} ({{ article.like_count }})
            </el-button>
            <el-button v-if="isAuthor" type="warning" @click="$router.push(`/article/edit/${article.aid}`)">Edit</el-button>
            <el-button v-if="isAuthor" type="danger" @click="handleDelete">Delete</el-button>
          </div>
        </el-card>
        
        <!-- Comments -->
        <el-card class="comment-section" v-if="article">
          <template #header><span>Comments ({{ comments.length }})</span></template>
          <div class="comment-form" v-if="userInfo">
            <div v-if="replyTo" class="reply-hint">
              Replying to <span class="reply-user">{{ replyTo.userName }}</span>
              <el-button link type="primary" @click="cancelReply">Cancel</el-button>
            </div>
            <el-input v-model="newComment" type="textarea" :rows="3" :placeholder="replyTo ? 'Write your reply...' : 'Write your comment...'" />
            <el-button type="primary" @click="submitComment" :loading="submitting" style="margin-top:10px">{{ replyTo ? 'Reply' : 'Submit' }}</el-button>
          </div>
          <div v-else class="login-hint"><router-link to="/login">Login</router-link> to comment</div>
          <el-divider />
          <div class="comment-list">
            <div v-for="c in comments" :key="c.coid" class="comment-item">
              <div class="comment-header">
                <el-avatar :size="36" :src="c.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                <div class="comment-info">
                  <span class="author">{{ c.userName }}</span>
                  <span class="time">{{ formatDate(c.createTime) }}</span>
                </div>
              </div>
              <div class="comment-content">{{ c.content }}</div>
              <div class="comment-actions">
                <el-button link :type="isCommentLiked(c.coid) ? 'warning' : ''" @click="likeComment(c)"><el-icon><Star /></el-icon> {{ c.likeCount || 0 }}</el-button>
                <el-button link type="primary" @click="replyToComment(c)" v-if="userInfo"><el-icon><ChatDotRound /></el-icon> Reply</el-button>
                <el-button link type="danger" @click="deleteComment(c.coid)" v-if="canDelete(c)"><el-icon><Delete /></el-icon> Delete</el-button>
              </div>
              <!-- 子评论/回复列表 -->
              <div v-if="c.replies && c.replies.length" class="replies-list">
                <div v-for="reply in c.replies" :key="reply.coid" class="reply-item">
                  <div class="comment-header">
                    <el-avatar :size="28" :src="reply.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                    <div class="comment-info">
                      <span class="author">{{ reply.userName }}</span>
                      <span class="time">{{ formatDate(reply.createTime) }}</span>
                    </div>
                  </div>
                  <div class="comment-content">{{ reply.content }}</div>
                  <div class="comment-actions">
                    <el-button link size="small" :type="isCommentLiked(reply.coid) ? 'warning' : ''" @click="likeComment(reply)"><el-icon><Star /></el-icon> {{ reply.likeCount || 0 }}</el-button>
                    <el-button link size="small" type="danger" @click="deleteComment(reply.coid)" v-if="canDelete(reply)"><el-icon><Delete /></el-icon></el-button>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-if="comments.length === 0" description="No comments yet" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="7">
        <el-card>
          <template #header><span>Related Articles</span></template>
          <div v-for="item in relatedArticles" :key="item.aid" class="related-item" @click="$router.push(`/article/${item.aid}`)">{{ item.title }}</div>
          <el-empty v-if="relatedArticles.length === 0" description="No related" :image-size="50" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, computed, onMounted, inject } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { articleApi, commentApi } from '../utils/api'
import { User, Folder, Clock, View, Star, Delete, ChatDotRound } from '@element-plus/icons-vue'

export default {
  name: 'ArticleDetail',
  components: { User, Folder, Clock, View, Star, Delete, ChatDotRound },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const userInfo = inject('userInfo')
    
    const loading = ref(true)
    const article = ref(null)
    const comments = ref([])
    const relatedArticles = ref([])
    const newComment = ref('')
    const submitting = ref(false)
    const liked = ref(false)
    const replyTo = ref(null)
    const likedComments = ref(new Set()) // 跟踪已点赞的评论
    
    const isAuthor = computed(() => userInfo.value && article.value && userInfo.value.uid === article.value.author_id)
    
    const fetchArticle = async () => {
      try {
        loading.value = true
        const res = await articleApi.getDetail(route.params.id)
        if (res.code === 200) {
          article.value = res.data.article
          relatedArticles.value = res.data.relatedArticles || []
          // 检查点赞状态
          checkLikeStatus()
        } else {
          ElMessage.error('Article not found')
          router.push('/')
        }
      } catch (e) {
        ElMessage.error('Failed to load article')
      } finally {
        loading.value = false
      }
    }
    
    const checkLikeStatus = async () => {
      if (!userInfo.value) {
        liked.value = false
        return
      }
      try {
        const res = await articleApi.checkLike(route.params.id)
        if (res.code === 200) {
          liked.value = res.data.liked
        }
      } catch (e) { console.error(e) }
    }
    
    const fetchComments = async () => {
      try {
        const res = await commentApi.getList(route.params.id, { pageNum: 1, pageSize: 100 })
        if (res.code === 200) {
          comments.value = res.data?.list || []
          // 检查每个评论的点赞状态
          if (userInfo.value) {
            checkCommentLikeStatus()
          }
        }
      } catch (e) { console.error(e) }
    }
    
    const checkCommentLikeStatus = async () => {
      // 收集所有评论 ID（包括子评论）
      const allCommentIds = []
      comments.value.forEach(c => {
        allCommentIds.push(c.coid)
        if (c.replies) {
          c.replies.forEach(r => allCommentIds.push(r.coid))
        }
      })
      // 检查每个评论的点赞状态
      for (const coid of allCommentIds) {
        try {
          const res = await commentApi.checkLike(coid)
          if (res.code === 200 && res.data.liked) {
            likedComments.value.add(coid)
          }
        } catch (e) { /* ignore */ }
      }
    }
    
    const isCommentLiked = (coid) => likedComments.value.has(coid)
    
    const handleLike = async () => {
      if (!userInfo.value) {
        // 未登录，使用普通点赞（不持久化）
        try {
          const res = await articleApi.like(article.value.aid)
          if (res.code === 200) {
            article.value.like_count++
            ElMessage.success('Liked!')
          }
        } catch (e) { ElMessage.error('Failed') }
      } else {
        // 已登录，使用持久化点赞
        try {
          const res = await articleApi.toggleLike(article.value.aid)
          if (res.code === 200) {
            liked.value = res.data.liked
            article.value.like_count = res.data.likeCount
            ElMessage.success(liked.value ? 'Liked!' : 'Unliked!')
          }
        } catch (e) { ElMessage.error('Failed') }
      }
    }
    
    const handleDelete = async () => {
      try {
        await ElMessageBox.confirm('Delete this article?', 'Confirm')
        const res = await articleApi.delete(article.value.aid)
        if (res.code === 200) {
          ElMessage.success('Deleted')
          router.push('/')
        }
      } catch (e) { if (e !== 'cancel') ElMessage.error('Failed') }
    }
    
    const submitComment = async () => {
      if (!newComment.value.trim()) return ElMessage.warning('Please enter comment')
      try {
        submitting.value = true
        const commentData = { 
          articleId: article.value.aid, 
          content: newComment.value,
          parentId: replyTo.value ? replyTo.value.coid : 0
        }
        const res = await commentApi.add(commentData)
        if (res.code === 200) {
          ElMessage.success(replyTo.value ? 'Reply added' : 'Comment added')
          newComment.value = ''
          replyTo.value = null
          fetchComments()
        } else {
          ElMessage.error(res.message || 'Failed')
        }
      } catch (e) { ElMessage.error('Failed') }
      finally { submitting.value = false }
    }
    
    const replyToComment = (comment) => {
      replyTo.value = comment
      newComment.value = ''
    }
    
    const cancelReply = () => {
      replyTo.value = null
      newComment.value = ''
    }
    
    const likeComment = async (comment) => {
      const coid = comment.coid
      if (!userInfo.value) {
        // 未登录，简单累加
        try {
          const res = await commentApi.like(coid)
          if (res.code === 200) {
            comment.likeCount = (comment.likeCount || 0) + 1
            ElMessage.success('Liked!')
          }
        } catch (e) { console.error(e) }
      } else {
        // 已登录，切换点赞
        try {
          const res = await commentApi.toggleLike(coid)
          if (res.code === 200) {
            comment.likeCount = res.data.likeCount
            if (res.data.liked) {
              likedComments.value.add(coid)
              ElMessage.success('Liked!')
            } else {
              likedComments.value.delete(coid)
              ElMessage.success('Unliked!')
            }
          }
        } catch (e) { console.error(e) }
      }
    }
    
    const canDelete = (c) => userInfo.value && (userInfo.value.uid === c.userId || isAuthor.value)
    
    const deleteComment = async (coid) => {
      try {
        await ElMessageBox.confirm('Delete this comment?', 'Confirm')
        const res = await commentApi.delete(coid)
        if (res.code === 200) {
          ElMessage.success('Deleted')
          fetchComments()
        } else {
          ElMessage.error(res.message || 'Failed')
        }
      } catch (e) { if (e !== 'cancel') ElMessage.error('Failed') }
    }
    
    const formatDate = (d) => d ? new Date(d).toLocaleString('zh-CN') : ''
    const renderContent = (content) => content ? content.replace(/\n/g, '<br>') : ''
    
    onMounted(() => { fetchArticle(); fetchComments() })
    
    return {
      loading, article, comments, relatedArticles, newComment, submitting, userInfo, isAuthor, liked, replyTo,
      handleLike, handleDelete, submitComment, likeComment, canDelete, deleteComment, formatDate, renderContent, Star,
      replyToComment, cancelReply, isCommentLiked
    }
  }
}
</script>

<style scoped>
.article-detail { max-width: 1200px; margin: 0 auto; }
.title { margin: 0 0 15px; font-size: 28px; color: #333; }
.meta { display: flex; gap: 20px; font-size: 14px; color: #888; margin-bottom: 15px; }
.meta span { display: flex; align-items: center; gap: 4px; }
.tags { margin-bottom: 15px; display: flex; gap: 8px; }
.tags .el-tag { border: none; }
.content { line-height: 1.8; font-size: 16px; color: #333; }
.actions { display: flex; gap: 10px; }
.comment-section { margin-top: 20px; }
.login-hint { text-align: center; padding: 20px; color: #999; }
.login-hint a { color: #409eff; }
.comment-item { padding: 15px 0; border-bottom: 1px solid #f0f0f0; }
.comment-item:last-child { border-bottom: none; }
.comment-header { display: flex; align-items: center; gap: 12px; margin-bottom: 10px; }
.comment-info { display: flex; flex-direction: column; }
.comment-info .author { font-weight: 600; color: #333; }
.comment-info .time { font-size: 12px; color: #999; }
.comment-content { color: #555; line-height: 1.6; margin-bottom: 10px; padding-left: 48px; }
.comment-actions { padding-left: 48px; }
.related-item { padding: 10px 0; border-bottom: 1px dashed #eee; cursor: pointer; font-size: 14px; }
.related-item:hover { color: #409eff; }
.related-item:last-child { border-bottom: none; }
.reply-hint { margin-bottom: 10px; padding: 8px 12px; background: #f0f9eb; border-radius: 4px; display: flex; align-items: center; gap: 8px; }
.reply-hint .reply-user { color: #409eff; font-weight: 600; }
.replies-list { margin-left: 48px; margin-top: 10px; padding-left: 15px; border-left: 2px solid #e4e7ed; }
.reply-item { padding: 10px 0; }
.reply-item:not(:last-child) { border-bottom: 1px dashed #f0f0f0; }
.reply-item .comment-content { padding-left: 40px; }
.reply-item .comment-actions { padding-left: 40px; }
</style>
