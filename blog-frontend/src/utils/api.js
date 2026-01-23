import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器 - 添加token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers['token'] = token
  return config
})

// 响应拦截器
api.interceptors.response.use(
  res => res.data,
  err => {
    if (err.response?.status === 401 || err.response?.data?.code === 504) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

// 用户API
export const userApi = {
  login: data => api.post('/user/login', data),
  checkUserName: username => api.post('/user/checkUserName', null, { params: { username } }),
  regist: data => api.post('/user/regist', data),
  checkLogin: () => api.get('/user/checkLogin'),
  getUserInfo: () => api.get('/user/getUserInfo'),
  updateUserInfo: data => api.put('/user/update', data),
  changePassword: (oldPassword, newPassword) => api.put('/user/changePassword', null, { params: { oldPassword, newPassword } }),
  getUserProfile: uid => api.get(`/user/profile/${uid}`),
  getUserStatistics: () => api.get('/user/statistics')
}

// 文章API
export const articleApi = {
  getList: params => api.get('/article/list', { params }),
  getDetail: aid => api.get(`/article/detail/${aid}`),
  search: params => api.get('/article/search', { params }),
  getByTag: (tid, params) => api.get(`/article/tag/${tid}`, { params }),
  getHot: (limit = 10) => api.get('/article/hot', { params: { limit } }),
  getRecommend: (limit = 5) => api.get('/article/recommend', { params: { limit } }),
  like: aid => api.post(`/article/like/${aid}`),
  toggleLike: aid => api.post(`/article/toggleLike/${aid}`),
  checkLike: aid => api.get(`/article/checkLike/${aid}`),
  publish: data => api.post('/article/publish', data),
  saveDraft: data => api.post('/article/draft', data),
  update: data => api.put('/article/update', data),
  delete: aid => api.delete(`/article/delete/${aid}`),
  getMy: params => api.get('/article/myArticles', { params }),
  toggleTop: aid => api.put(`/article/top/${aid}`)
}

// 分类API
export const categoryApi = {
  getAll: () => api.get('/category/list'),
  getDetail: cid => api.get(`/category/detail/${cid}`),
  getStatistics: () => api.get('/category/statistics'),
  add: data => api.post('/category/add', data),
  update: data => api.put('/category/update', data),
  delete: cid => api.delete(`/category/delete/${cid}`)
}

// 标签API
export const tagApi = {
  getAll: () => api.get('/tag/list'),
  getHot: (limit = 20) => api.get('/tag/hot', { params: { limit } }),
  getCloud: () => api.get('/tag/cloud'),
  add: data => api.post('/tag/add', data),
  update: data => api.put('/tag/update', data),
  delete: tid => api.delete(`/tag/delete/${tid}`)
}

// 评论API
export const commentApi = {
  getList: (articleId, params) => api.get(`/comment/list/${articleId}`, { params }),
  add: data => api.post('/comment/add', data),
  delete: coid => api.delete(`/comment/delete/${coid}`),
  like: coid => api.post(`/comment/like/${coid}`),
  toggleLike: coid => api.post(`/comment/toggleLike/${coid}`),
  checkLike: coid => api.get(`/comment/checkLike/${coid}`),
  getMy: params => api.get('/comment/myComments', { params }),
  getRecent: (limit = 10) => api.get('/comment/recent', { params: { limit } })
}

// 上传API
export const uploadApi = {
  avatar: file => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/upload/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  cover: file => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/upload/cover', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export default api