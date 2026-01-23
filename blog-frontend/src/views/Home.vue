<template>
  <div class="home">
    <el-row :gutter="20">
      <el-col :span="17">
        <div class="content">
          <div class="section-title">Latest Articles</div>
          <el-card v-for="article in articles" :key="article.aid" class="article-item" shadow="hover" @click="goDetail(article.aid)">
            <div class="article-header">
              <el-tag v-if="article.is_top" type="danger" size="small" style="margin-right:8px">TOP</el-tag>
              <h3>{{ article.title }}</h3>
            </div>
            <div class="article-meta">
              <span><el-icon><User /></el-icon> {{ article.author_name }}</span>
              <span><el-icon><Folder /></el-icon> {{ article.category_name }}</span>
              <span><el-icon><Clock /></el-icon> {{ formatDate(article.create_time) }}</span>
            </div>
            <p class="article-summary">{{ article.summary }}</p>
            <div class="article-footer">
              <div class="tags">
                <el-tag v-for="tag in article.tags" :key="tag.tid" size="small" :color="tag.tagColor" effect="dark">{{ tag.tagName }}</el-tag>
              </div>
              <div class="stats">
                <span><el-icon><View /></el-icon> {{ article.view_count }}</span>
                <span><el-icon><Star /></el-icon> {{ article.like_count }}</span>
                <span><el-icon><ChatDotRound /></el-icon> {{ article.comment_count }}</span>
              </div>
            </div>
          </el-card>
          <el-empty v-if="articles.length === 0" description="No articles yet" />
          <el-pagination v-if="total > 0" @current-change="changePage" :current-page="page" :page-size="10" :total="total" layout="prev, pager, next" class="pagination" />
        </div>
      </el-col>
      <el-col :span="7">
        <div class="sidebar">
          <!-- Categories -->
          <el-card class="sidebar-card">
            <template #header><span class="card-title">Categories</span></template>
            <div v-for="cat in categories" :key="cat.cid" class="cat-item" @click="$router.push(`/articles?categoryId=${cat.cid}`)">
              <span>{{ cat.categoryName }}</span>
              <el-tag size="small" type="info">{{ cat.articleCount || 0 }}</el-tag>
            </div>
            <el-empty v-if="categories.length === 0" description="No categories" :image-size="50" />
          </el-card>
          <!-- Tag Cloud -->
          <el-card class="sidebar-card">
            <template #header><span class="card-title">Tag Cloud</span></template>
            <div class="tag-cloud">
              <el-tag v-for="tag in tagCloud" :key="tag.tid" :color="tag.tag_color" effect="dark" class="cloud-tag" @click="$router.push(`/articles?tagId=${tag.tid}`)">
                {{ tag.tag_name }} ({{ tag.use_count }})
              </el-tag>
            </div>
            <el-empty v-if="tagCloud.length === 0" description="No tags" :image-size="50" />
          </el-card>
          <!-- Hot Articles -->
          <el-card class="sidebar-card">
            <template #header><span class="card-title">Hot Articles</span></template>
            <div v-for="(item, idx) in hotArticles" :key="item.aid" class="hot-item" @click="goDetail(item.aid)">
              <span class="rank" :class="{top: idx < 3}">{{ idx + 1 }}</span>
              <span class="hot-title">{{ item.title }}</span>
            </div>
            <el-empty v-if="hotArticles.length === 0" description="No hot articles" :image-size="50" />
          </el-card>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { articleApi, categoryApi, tagApi } from '../utils/api'
import { User, Folder, Clock, View, Star, ChatDotRound } from '@element-plus/icons-vue'

export default {
  name: 'Home',
  components: { User, Folder, Clock, View, Star, ChatDotRound },
  setup() {
    const router = useRouter()
    const articles = ref([])
    const categories = ref([])
    const tagCloud = ref([])
    const hotArticles = ref([])
    const page = ref(1)
    const total = ref(0)
    
    const fetchArticles = async (p = 1) => {
      try {
        const res = await articleApi.getList({ pageNum: p, pageSize: 10 })
        if (res.code === 200) {
          articles.value = res.data.list || []
          total.value = res.data.total || 0
        }
      } catch (e) { console.error(e) }
    }
    
    const fetchCategories = async () => {
      try {
        const res = await categoryApi.getStatistics()
        if (res.code === 200) categories.value = res.data || []
      } catch (e) { console.error(e) }
    }
    
    const fetchTagCloud = async () => {
      try {
        const res = await tagApi.getCloud()
        if (res.code === 200) tagCloud.value = res.data || []
      } catch (e) { console.error(e) }
    }
    
    const fetchHot = async () => {
      try {
        const res = await articleApi.getHot(8)
        if (res.code === 200) hotArticles.value = res.data || []
      } catch (e) { console.error(e) }
    }
    
    const changePage = (p) => { page.value = p; fetchArticles(p) }
    const goDetail = (aid) => router.push(`/article/${aid}`)
    const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''
    
    onMounted(() => {
      fetchArticles()
      fetchCategories()
      fetchTagCloud()
      fetchHot()
    })
    
    return { articles, categories, tagCloud, hotArticles, page, total, changePage, goDetail, formatDate }
  }
}
</script>

<style scoped>
.home { max-width: 1200px; margin: 0 auto; }
.section-title { font-size: 18px; font-weight: 600; margin-bottom: 15px; color: #333; }
.article-item { margin-bottom: 15px; cursor: pointer; transition: transform .2s; }
.article-item:hover { transform: translateY(-2px); }
.article-header { display: flex; align-items: center; margin-bottom: 10px; }
.article-header h3 { margin: 0; font-size: 18px; color: #333; }
.article-meta { display: flex; gap: 20px; font-size: 13px; color: #888; margin-bottom: 10px; }
.article-meta span { display: flex; align-items: center; gap: 4px; }
.article-summary { color: #666; line-height: 1.6; margin-bottom: 12px; font-size: 14px; }
.article-footer { display: flex; justify-content: space-between; align-items: center; }
.tags { display: flex; gap: 6px; flex-wrap: wrap; }
.tags .el-tag { border: none; }
.stats { display: flex; gap: 15px; font-size: 13px; color: #888; }
.stats span { display: flex; align-items: center; gap: 4px; }
.pagination { margin-top: 20px; justify-content: center; }
.sidebar { display: flex; flex-direction: column; gap: 15px; }
.sidebar-card { }
.card-title { font-weight: 600; }
.cat-item { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px dashed #eee; cursor: pointer; font-size: 14px; }
.cat-item:hover { color: #409eff; }
.cat-item:last-child { border-bottom: none; }
.tag-cloud { display: flex; flex-wrap: wrap; gap: 8px; }
.cloud-tag { cursor: pointer; border: none; }
.hot-item { display: flex; align-items: center; gap: 10px; padding: 8px 0; border-bottom: 1px dashed #eee; cursor: pointer; }
.hot-item:last-child { border-bottom: none; }
.rank { width: 20px; height: 20px; line-height: 20px; text-align: center; background: #eee; border-radius: 4px; font-size: 12px; }
.rank.top { background: #409eff; color: white; }
.hot-title { font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; }
.hot-item:hover .hot-title { color: #409eff; }
</style>