<template>
  <div>
    <el-page-header @back="goBack" :content="document?.title || '文档详情'" />
    
    <el-card style="margin-top: 20px" v-if="document">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <div style="display: flex; align-items: center; gap: 10px">
            <span>{{ document.title }}</span>
            <el-tag v-if="document.status === 'ARCHIVED'" type="info" effect="dark">
              <el-icon style="margin-right: 5px"><Lock /></el-icon>
              已归档 - 只读历史版本
            </el-tag>
          </div>
          <div>
            <el-button type="primary" @click="toggleFavorite">
              <el-icon><Star /></el-icon>
              {{ isFavorited ? '取消收藏' : '收藏' }}
            </el-button>
            <el-button type="success" @click="createNewVersion" v-if="document.status === 'APPROVED'">
              <el-icon><Refresh /></el-icon>
              创建新版本
            </el-button>
            <el-button type="primary" @click="goEdit" v-if="document.status !== 'ARCHIVED'">编辑</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="作者">{{ document.authorName }}</el-descriptions-item>
        <el-descriptions-item label="版本">v{{ document.version }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTypeMap[document.status]">{{ statusMap[document.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="分类">{{ getCategoryName(document.categoryId) }}</el-descriptions-item>
        <el-descriptions-item label="标签" :span="2">
          <el-tag v-for="tag in document.tags" :key="tag" style="margin-right: 5px">{{ tag }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="可见部门" :span="2">
          <el-tag v-for="dept in document.visibleDepartments" :key="dept" type="info" style="margin-right: 5px">{{ dept }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="浏览量">{{ document.viewCount }}</el-descriptions-item>
        <el-descriptions-item label="收藏数">{{ document.favoriteCount }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content="文档内容" />
      <div style="position: relative">
        <div 
          style="padding: 20px; background: #f5f7fa; border-radius: 4px; min-height: 200px; white-space: pre-wrap"
          :style="{ background: document.status === 'ARCHIVED' ? '#f0f9ff' : '#f5f7fa' }"
        >
          {{ document.content }}
        </div>
        <div 
          v-if="document.status === 'ARCHIVED'" 
          style="position: absolute; top: 10px; right: 10px; display: flex; align-items: center; gap: 5px; color: #409EFF; font-size: 12px"
        >
          <el-icon><Lock /></el-icon>
          只读
        </div>
      </div>

      <el-divider content="版本历史" />
      <el-alert 
        v-if="document.status === 'ARCHIVED'"
        title="此文档已归档，所有历史版本均可查看但无法修改" 
        type="info" 
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #icon>
          <el-icon><History /></el-icon>
        </template>
      </el-alert>
      <el-timeline>
        <el-timeline-item
          v-for="(version, index) in versions"
          :key="index"
          :timestamp="formatDate(version.createdAt)"
          placement="top"
        >
          <el-card class="version-card">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center">
                <span style="font-weight: bold; font-size: 16px">版本 v{{ version.version }}</span>
                <el-button type="primary" link @click="viewVersionDetail(version)">
                  <el-icon><View /></el-icon>
                  查看内容
                </el-button>
              </div>
            </template>
            <div style="margin-bottom: 10px">
              <el-tag type="info" size="small">{{ version.authorName }}</el-tag>
            </div>
            <p style="color: #606266">{{ version.changeLog || '版本发布' }}</p>
          </el-card>
        </el-timeline-item>
        <el-timeline-item v-if="versions.length === 0">暂无历史版本</el-timeline-item>
      </el-timeline>
    </el-card>

    <el-dialog 
      v-model="versionDialogVisible" 
      :title="`版本 v${selectedVersion.version} 详情`" 
      width="800px"
    >
      <el-descriptions :column="2" border style="margin-bottom: 20px">
        <el-descriptions-item label="版本号">v{{ selectedVersion.version }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ selectedVersion.authorName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(selectedVersion.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="更新说明" :span="2">{{ selectedVersion.changeLog || '版本发布' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content="文档内容" />
      <div style="padding: 20px; background: #f5f7fa; border-radius: 4px; min-height: 200px; white-space: pre-wrap; max-height: 400px; overflow-y: auto">
        {{ selectedVersion.content }}
      </div>
      <template #footer>
        <el-button type="primary" @click="versionDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const currentUser = inject('currentUser')

const document = ref(null)
const versions = ref([])
const categories = ref([])
const isFavorited = ref(false)
const versionDialogVisible = ref(false)
const selectedVersion = ref({})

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

const loadDocument = async () => {
  try {
    const res = await axios.get(`/api/documents/${route.params.id}`)
    document.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadVersions = async () => {
  try {
    const res = await axios.get(`/api/documents/${route.params.id}/versions`)
    versions.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadCategories = async () => {
  try {
    const res = await axios.get('/api/categories')
    categories.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const getCategoryName = (id) => {
  const cat = categories.value.find(c => c.id === id)
  return cat ? cat.name : '-'
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

const toggleFavorite = async () => {
  if (!currentUser || !currentUser.value) return
  try {
    await axios.post(`/api/documents/${route.params.id}/favorite`, {
      userId: currentUser.value.id
    })
    isFavorited.value = !isFavorited.value
    ElMessage.success(isFavorited.value ? '收藏成功' : '取消收藏成功')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const goBack = () => {
  router.back()
}

const goEdit = () => {
  router.push(`/edit/${route.params.id}`)
}

const createNewVersion = async () => {
  try {
    await ElMessageBox.prompt('请输入版本更新说明', '创建新版本', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S/,
      inputErrorMessage: '更新说明不能为空'
    }).then(async ({ value }) => {
      await axios.post(`/api/documents/${route.params.id}/new-version`, {
        changeLog: value
      })
      ElMessage.success('创建新版本成功')
      loadDocument()
      loadVersions()
    })
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('创建新版本失败')
    }
  }
}

const viewVersionDetail = (version) => {
  selectedVersion.value = version
  versionDialogVisible.value = true
}

onMounted(() => {
  loadCategories()
  loadDocument()
  loadVersions()
})
</script>

<style scoped>
.version-card {
  transition: all 0.3s;
}

.version-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}
</style>
