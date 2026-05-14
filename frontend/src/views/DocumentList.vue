<template>
  <div>
    <el-page-header content="文档列表" />
    
    <el-card style="margin-top: 20px">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索标题或内容" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="选择分类" clearable>
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="searchForm.tag" placeholder="输入标签" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
            <el-option label="草稿" value="DRAFT" />
            <el-option label="待审核" value="PENDING_APPROVAL" />
            <el-option label="已发布" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已下架" value="OFF_SHELF" />
            <el-option label="已归档" value="ARCHIVED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-table :data="documents" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column label="标签" width="150">
          <template #default="{ row }">
            <el-tag v-for="tag in row.tags" :key="tag" size="small" style="margin-right: 5px">{{ tag }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="作者" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTypeMap[row.status]">{{ statusMap[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="viewCount" label="浏览量" width="80" />
        <el-table-column prop="favoriteCount" label="收藏数" width="80" />
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button type="primary" link @click="goDetail(row.id)">查看</el-button>
            <el-button type="primary" link @click="goEdit(row.id)" v-if="row.status !== 'ARCHIVED'">编辑</el-button>
            <el-button type="warning" link @click="submitApproval(row.id)" v-if="row.status === 'DRAFT'">提交审核</el-button>
            <el-button type="danger" link @click="offShelf(row.id)" v-if="row.status === 'APPROVED' && isAdmin">下架</el-button>
            <el-button type="info" link @click="archive(row.id)" v-if="row.status !== 'ARCHIVED' && isAdmin">归档</el-button>
            <el-button type="success" link @click="viewHistory(row.id)" v-if="row.status === 'ARCHIVED'">查看历史</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const currentUser = inject('currentUser')

const documents = ref([])
const categories = ref([])
const searchForm = ref({
  keyword: '',
  categoryId: '',
  tag: '',
  status: ''
})

const isAdmin = ref(false)

const statusMap = {
  'DRAFT': '草稿',
  'PENDING_APPROVAL': '待审核',
  'APPROVED': '已发布',
  'REJECTED': '已拒绝',
  'OFF_SHELF': '已下架',
  'ARCHIVED': '已归档'
}

const statusTypeMap = {
  'DRAFT': 'info',
  'PENDING_APPROVAL': 'warning',
  'APPROVED': 'success',
  'REJECTED': 'danger',
  'OFF_SHELF': 'info',
  'ARCHIVED': 'info'
}

const loadCategories = async () => {
  try {
    const res = await axios.get('/api/categories')
    categories.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const search = async () => {
  try {
    const res = await axios.get('/api/documents/search', { params: searchForm.value })
    documents.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const reset = () => {
  searchForm.value = {
    keyword: '',
    categoryId: '',
    tag: '',
    status: ''
  }
  search()
}

const goDetail = (id) => {
  router.push(`/documents/${id}`)
}

const goEdit = (id) => {
  router.push(`/edit/${id}`)
}

const viewHistory = (id) => {
  router.push(`/documents/${id}`)
}

const submitApproval = async (id) => {
  try {
    await axios.post(`/api/documents/${id}/submit`)
    ElMessage.success('提交审核成功')
    search()
  } catch (e) {
    ElMessage.error('提交审核失败')
  }
}

const offShelf = async (id) => {
  try {
    await axios.post(`/api/documents/${id}/off-shelf`)
    ElMessage.success('下架成功')
    search()
  } catch (e) {
    ElMessage.error('下架失败')
  }
}

const archive = async (id) => {
  try {
    await axios.post(`/api/documents/${id}/archive`)
    ElMessage.success('归档成功')
    search()
  } catch (e) {
    ElMessage.error('归档失败')
  }
}

onMounted(() => {
  loadCategories()
  search()
  if (currentUser && currentUser.value) {
    isAdmin.value = currentUser.value.role === 'ADMIN'
  }
})
</script>
