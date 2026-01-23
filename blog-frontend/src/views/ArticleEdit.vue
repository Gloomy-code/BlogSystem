<template>
  <div class="article-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑文章' : '发布文章' }}</span>
        </div>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入文章标题"></el-input>
        </el-form-item>
        
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option 
              v-for="category in categories" 
              :key="category.cid" 
              :label="category.category_name" 
              :value="category.cid"
            ></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="标签">
          <el-select 
            v-model="selectedTagIds" 
            multiple 
            placeholder="请选择标签" 
            style="width: 100%"
          >
            <el-option 
              v-for="tag in tags" 
              :key="tag.tid" 
              :label="tag.tagName" 
              :value="tag.tid"
              :style="{ color: 'white', backgroundColor: tag.tagColor }"
            ></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="摘要" prop="summary">
          <el-input 
            v-model="form.summary" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入文章摘要"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="封面图片">
          <el-input v-model="form.coverImage" placeholder="请输入封面图片URL"></el-input>
        </el-form-item>
        
        <el-form-item label="内容" prop="content">
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="10" 
            placeholder="请输入文章内容"
          ></el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handlePublish" 
            :loading="publishing"
          >
            发布
          </el-button>
          <el-button 
            @click="handleSaveDraft" 
            :loading="savingDraft"
          >
            保存草稿
          </el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { articleApi, categoryApi, tagApi } from '../utils/api'

export default {
  name: 'ArticleEdit',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const formRef = ref()
    const isEdit = ref(false)
    const publishing = ref(false)
    const savingDraft = ref(false)
    
    const form = ref({
      aid: null,
      title: '',
      categoryId: null,
      summary: '',
      content: '',
      coverImage: '',
      status: 1 // 1-发布，0-草稿
    })
    
    const selectedTagIds = ref([])
    const categories = ref([])
    const tags = ref([])
    
    const rules = {
      title: [
        { required: true, message: '请输入文章标题', trigger: 'blur' }
      ],
      categoryId: [
        { required: true, message: '请选择分类', trigger: 'change' }
      ],
      summary: [
        { required: true, message: '请输入文章摘要', trigger: 'blur' }
      ],
      content: [
        { required: true, message: '请输入文章内容', trigger: 'blur' }
      ]
    }
    
    const fetchCategories = async () => {
      try {
        const response = await categoryApi.getAll()
        categories.value = response.data || []
      } catch (error) {
        console.error('获取分类失败:', error)
      }
    }
    
    const fetchTags = async () => {
      try {
        const response = await tagApi.getAll()
        tags.value = response.data || []
      } catch (error) {
        console.error('获取标签失败:', error)
      }
    }
    
    const fetchArticleDetail = async (aid) => {
      try {
        const response = await articleApi.getDetail(aid)
        const article = response.data.article
        form.value = {
          aid: article.aid,
          title: article.title,
          categoryId: article.categoryId,
          summary: article.summary,
          content: article.content,
          coverImage: article.coverImage,
          status: article.status
        }
        
        // 获取文章标签
        if (article.tags && article.tags.length > 0) {
          selectedTagIds.value = article.tags.map(tag => tag.tid)
        }
      } catch (error) {
        console.error('获取文章详情失败:', error)
        ElMessage.error('获取文章详情失败')
      }
    }
    
    const handlePublish = async () => {
      try {
        await formRef.value.validate()
        publishing.value = true
        
        const articleData = {
          ...form.value,
          status: 1, // 确保发布时status为1
          tagIds: selectedTagIds.value
        }
        
        let response
        if (isEdit.value) {
          response = await articleApi.update(articleData)
        } else {
          response = await articleApi.publish(articleData)
        }
        
        if (response.code === 200) {
          ElMessage.success(isEdit.value ? '文章更新成功' : '文章发布成功')
          router.push('/')
        } else {
          ElMessage.error(response.message || '操作失败')
        }
      } catch (error) {
        console.error('发布文章失败:', error)
        ElMessage.error(error.response?.data?.message || '发布文章失败')
      } finally {
        publishing.value = false
      }
    }
    
    const handleSaveDraft = async () => {
      try {
        await formRef.value.validate()
        savingDraft.value = true
        
        const articleData = {
          ...form.value,
          status: 0, // 草稿状态
          tagIds: selectedTagIds.value
        }
        
        let response
        if (isEdit.value) {
          response = await articleApi.update(articleData)
        } else {
          response = await articleApi.saveDraft(articleData)
        }
        
        if (response.code === 200) {
          ElMessage.success(isEdit.value ? '文章更新成功' : '草稿保存成功')
          router.push('/')
        } else {
          ElMessage.error(response.message || '操作失败')
        }
      } catch (error) {
        console.error('保存草稿失败:', error)
        ElMessage.error(error.response?.data?.message || '保存草稿失败')
      } finally {
        savingDraft.value = false
      }
    }
    
    const goBack = () => {
      router.go(-1)
    }
    
    onMounted(async () => {
      await fetchCategories()
      await fetchTags()
      
      // 检查是否为编辑模式
      const aid = route.params.id
      if (aid) {
        isEdit.value = true
        await fetchArticleDetail(aid)
      }
    })
    
    return {
      formRef,
      isEdit,
      publishing,
      savingDraft,
      form,
      selectedTagIds,
      categories,
      tags,
      rules,
      handlePublish,
      handleSaveDraft,
      goBack
    }
  }
}
</script>

<style scoped>
.article-edit {
  padding: 20px;
}

.card-header {
  font-weight: bold;
}
</style>