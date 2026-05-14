<template>
  <div>
    <el-page-header content="统计报表" />
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>文档总数</span>
              <el-icon class="header-icon"><Document /></el-icon>
            </div>
          </template>
          <div class="stat-number">{{ stats.totalDocuments || 0 }}</div>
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
          <div class="stat-number stat-success">{{ stats.publishedDocuments || 0 }}</div>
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
          <div class="stat-number stat-warning">{{ stats.pendingApproval || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>已归档</span>
              <el-icon class="header-icon"><FolderOpened /></el-icon>
            </div>
          </template>
          <div class="stat-number stat-info">{{ stats.archivedDocuments || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>总浏览量</span>
              <el-icon class="header-icon"><View /></el-icon>
            </div>
          </template>
          <div class="stat-number stat-primary">{{ stats.totalViews || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>总收藏数</span>
              <el-icon class="header-icon"><Star /></el-icon>
            </div>
          </template>
          <div class="stat-number stat-warning">{{ stats.totalFavorites || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>审核通过率</span>
              <el-icon class="header-icon"><TrendCharts /></el-icon>
            </div>
          </template>
          <div class="stat-number stat-success">{{ (stats.approvalRate || 0).toFixed(1) }}%</div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>过期文档</span>
              <el-icon class="header-icon"><Warning /></el-icon>
            </div>
          </template>
          <div class="stat-number stat-danger">{{ stats.expiredDocuments || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const stats = ref({})

const loadStats = async () => {
  try {
    const res = await axios.get('/api/statistics')
    stats.value = res.data
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadStats()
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

.stat-number {
  font-size: 48px;
  text-align: center;
  font-weight: bold;
  color: #409EFF;
}

.stat-success {
  color: #67C23A;
}

.stat-warning {
  color: #E6A23C;
}

.stat-danger {
  color: #F56C6C;
}

.stat-info {
  color: #909399;
}

.stat-primary {
  color: #409EFF;
}
</style>
