<template>
  <div>
    <el-page-header content="首页" />
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>文档总数</span>
              <el-icon class="header-icon"><Document /></el-icon>
            </div>
          </template>
          <div style="font-size: 36px; text-align: center; color: #409EFF">{{ statistics.totalDocuments || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>已发布</span>
              <el-icon class="header-icon"><CircleCheck /></el-icon>
            </div>
          </template>
          <div style="font-size: 36px; text-align: center; color: #67C23A">{{ statistics.publishedDocuments || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>待审核</span>
              <el-icon class="header-icon"><Clock /></el-icon>
            </div>
          </template>
          <div style="font-size: 36px; text-align: center; color: #E6A23C">{{ statistics.pendingApproval || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>即将过期</span>
              <el-icon class="header-icon"><Warning /></el-icon>
            </div>
          </template>
          <div style="font-size: 36px; text-align: center; color: #F56C6C">{{ statistics.expiredDocuments || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近文档</span>
          </template>
          <el-table :data="recentDocuments" style="width: 100%">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="authorName" label="作者" width="100" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusTypeMap[row.status]">{{ statusMap[row.status] }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" link @click="goDetail(row.id)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>过期提醒</span>
          </template>
          <el-list v-if="reminders.length > 0">
            <el-list-item v-for="(item, index) in reminders" :key="index">
              <el-icon style="color: #F56C6C; margin-right: 8px"><Bell /></el-icon>
              {{ item }}
            </el-list-item>
          </el-list>
          <el-empty v-else description="暂无过期提醒" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const currentUser = inject('currentUser')

const statistics = ref({})
const recentDocuments = ref([])
const reminders = ref([])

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

const loadStatistics = async () => {
  try {
    const res = await axios.get('/api/statistics')
    statistics.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadDocuments = async () => {
  try {
    const res = await axios.get('/api/documents')
    recentDocuments.value = res.data.slice(0, 5)
  } catch (e) {
    console.error(e)
  }
}

const loadReminders = async () => {
  if (currentUser && currentUser.value && currentUser.value.id) {
    try {
      const res = await axios.get(`/api/documents/reminders/${currentUser.value.id}`)
      reminders.value = res.data
    } catch (e) {
      console.error(e)
    }
  }
}

const goDetail = (id) => {
  router.push(`/documents/${id}`)
}

onMounted(() => {
  loadStatistics()
  loadDocuments()
  setTimeout(loadReminders, 500)
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-icon {
  font-size: 20px;
  color: #909399;
}
</style>
