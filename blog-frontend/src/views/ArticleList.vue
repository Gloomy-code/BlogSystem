<template>
  <div class="article-list">
    <el-row :gutter="20">
      <el-col :span="17">
        <el-card class="filter-card">
          <el-row :gutter="15">
            <el-col :span="8">
              <el-input v-model="keyword" placeholder="Search articles" clearable @keyup.enter="doSearch">
                <template #append><el-button :icon="Search" @click="doSearch" /></template>
              </el-input>
            </el-col>
            <el-col :span="5">
              <el-select v-model="categoryId" placeholder="Category" clearable @change="doFilter">
                <el-option v-for="c in categories" :key="c.cid" :label="c.categoryName" :value="c.cid" />
              </el-select>
            </el-col>
            <el-col :span="5">
              <el-select v-model="tagId" placeholder="Tag" clearable @change="doFilter">
                <el-option v-for="t in tags" :key="t.tid" :label="t.tagName" :value="t.tid" />
              </el-select>
            </el-col>
            <el-col :span="3"><el-button @click="resetFilter">Reset</el-button></el-col>
          </el-row>
        </el-card>
        
        <div class="articles">
          <el-card v-for="a in articles" :key="a.aid" class="article-item" shadow="hover" @click="$router.push(`/article/${a.aid}`)">
            <div class="article-header">
              <el-tag v-if="a.is_top" type="danger" size="small">TOP</el-tag>
              <h3>{{ a.title }}</h3>
            </div>
            <div class="meta">
              <span>{{ a.author_name }}</span>
              <span>{{ a.category_name }}</span>
              <span>{{ formatDate(a.create_time) }}</span>
            </div>
            <p class="summary">{{ a.summary }}</p>
            <div class="footer">
              <div class="tags">
                <el-tag v-for="t in a.tags" :key="t.tid" size="small" :color="t.tagColor" effect="dark">{{ t.tagName }}</el-tag>
              </div>
              <div class="stats">
                <span><el-icon><View /></el-icon> {{ a.view_count }}</span>
                <span><el-icon><Star /></el-icon> {{ a.like_count }}</span>
              </div>
            </div>
          </el-card>
          <el-empty v-if="articles.length === 0" description="No articles found" />
          <el-pagination v-if="total > 0" @current-change="changePage" :current-page="page" :page-size="10" :total="total" layout="prev, pager, next, total" class="pagination" />
        </div>
      </el-col>
      <el-col :span="7">
        <el-card>
          <template #header><span>Hot Articles</span></template>
          <div v-for="(h, i) in hotArticles" :key="h.aid" class="hot-item" @click="$router.push(`/article/${h.aid}`)">
            <span class="rank" :class="{top: i < 3}">{{ i + 1 }}</span>
            <span class="title">{{ h.title }}</span>
          </div>
        </el-card>
        <el-card style="margin-top:15px">
          <template #header><span>Tag Cloud</span></template>
          <div class="tag-cloud">
            <el-tag v-for="t in tagCloud" :key="t.tid" :color="t.tag_color" effect="dark" class="cloud-tag" @click="filterByTag(t.tid)">{{ t.tag_name }} ({{ t.use_count }})</el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { articleApi, categoryApi, tagApi } from '../utils/api'
import { Search, View, Star } from '@element-plus/icons-vue'

export default {
  name: 'ArticleList',
  components: { View, Star },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const articles = ref([])
    const categories = ref([])
    const tags = ref([])
    const hotArticles = ref([])
    const tagCloud = ref([])
    const keyword = ref('')
    const categoryId = ref(null)
    const tagId = ref(null)
    const page = ref(1)
    const total = ref(0)
    
    const fetchArticles = async () => {
      try {
        let res
        if (keyword.value) {
          res = await articleApi.search({ keyword: keyword.value, pageNum: page.value, pageSize: 10 })
        } else if (tagId.value) {
          res = await articleApi.getByTag(tagId.value, { pageNum: page.value, pageSize: 10 })
        } else {
          res = await articleApi.getList({ pageNum: page.value, pageSize: 10, categoryId: categoryId.value })
        }
        if (res.code === 200) { articles.value = res.data?.list || []; total.value = res.data?.total || 0 }
      } catch (e) { console.error(e) }
    }
    
    const fetchMeta = async () => {
      try {
        const [catRes, tagRes, hotRes, cloudRes] = await Promise.all([
          categoryApi.getStatistics(), tagApi.getAll(), articleApi.getHot(10), tagApi.getCloud()
        ])
        if (catRes.code === 200) categories.value = catRes.data || []
        if (tagRes.code === 200) tags.value = tagRes.data || []
        if (hotRes.code === 200) hotArticles.value = hotRes.data || []
        if (cloudRes.code === 200) tagCloud.value = cloudRes.data || []
      } catch (e) { console.error(e) }
    }
    
    const doSearch = () => { page.value = 1; tagId.value = null; categoryId.value = null; fetchArticles() }
    const doFilter = () => { page.value = 1; keyword.value = ''; fetchArticles() }
    const resetFilter = () => { keyword.value = ''; categoryId.value = null; tagId.value = null; page.value = 1; fetchArticles() }
    const filterByTag = (tid) => { tagId.value = tid; categoryId.value = null; keyword.value = ''; page.value = 1; fetchArticles() }
    const changePage = (p) => { page.value = p; fetchArticles() }
    const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''
    
    watch(() => route.query, (q) => {
      if (q.categoryId) categoryId.value = parseInt(q.categoryId)
      if (q.tagId) tagId.value = parseInt(q.tagId)
      fetchArticles()
    }, { immediate: true })
    
    onMounted(fetchMeta)
    
    return { articles, categories, tags, hotArticles, tagCloud, keyword, categoryId, tagId, page, total, Search, doSearch, doFilter, resetFilter, filterByTag, changePage, formatDate }
  }
}
</script>

<style scoped>
.article-list { max-width: 1200px; margin: 0 auto; }
.filter-card { margin-bottom: 15px; }
.article-item { margin-bottom: 15px; cursor: pointer; }
.article-item:hover { box-shadow: 0 4px 12px rgba(0,0,0,.12); }
.article-header { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.article-header h3 { margin: 0; font-size: 17px; }
.meta { font-size: 13px; color: #888; margin-bottom: 8px; }
.meta span { margin-right: 15px; }
.summary { color: #666; line-height: 1.6; margin-bottom: 10px; font-size: 14px; }
.footer { display: flex; justify-content: space-between; align-items: center; }
.tags { display: flex; gap: 5px; }
.tags .el-tag { border: none; }
.stats { display: flex; gap: 12px; font-size: 13px; color: #888; }
.stats span { display: flex; align-items: center; gap: 4px; }
.pagination { margin-top: 20px; justify-content: center; }
.hot-item { display: flex; align-items: center; gap: 10px; padding: 8px 0; border-bottom: 1px dashed #eee; cursor: pointer; }
.hot-item:last-child { border-bottom: none; }
.rank { width: 20px; height: 20px; line-height: 20px; text-align: center; background: #eee; border-radius: 4px; font-size: 12px; }
.rank.top { background: #409eff; color: white; }
.hot-item .title { font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; }
.hot-item:hover .title { color: #409eff; }
.tag-cloud { display: flex; flex-wrap: wrap; gap: 8px; }
.cloud-tag { cursor: pointer; border: none; }
</style>
