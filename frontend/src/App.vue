<template>
  <el-container style="height: 100vh">
    <el-header style="background: #409EFF; color: white; display: flex; align-items: center; justify-content: space-between; padding: 0 20px">
      <div style="display: flex; align-items: center; gap: 15px">
        <el-icon :size="30"><Reading /></el-icon>
        <h2 style="margin: 0">内部知识库审批发布系统</h2>
      </div>
      <div style="display: flex; align-items: center; gap: 20px">
        <el-dropdown>
          <span class="el-dropdown-link" style="color: white; cursor: pointer">
            {{ currentUser.name }} <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="switchUser(user)" v-for="user in users" :key="user.id">
                {{ user.name }} ({{ userRoleMap[user.role] }})
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px" style="background: #f5f5f5">
        <el-menu
          :default-active="activeMenu"
          router
          style="border-right: none"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/documents">
            <el-icon><Document /></el-icon>
            <span>文档列表</span>
          </el-menu-item>
          <el-menu-item index="/create">
            <el-icon><Edit /></el-icon>
            <span>新建文档</span>
          </el-menu-item>
          <el-menu-item index="/approval" v-if="currentUser.role !== 'EMPLOYEE'">
            <el-icon><Check /></el-icon>
            <span>审核管理</span>
          </el-menu-item>
          <el-menu-item index="/categories" v-if="currentUser.role === 'ADMIN'">
            <el-icon><Folder /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          <el-menu-item index="/statistics">
            <el-icon><DataAnalysis /></el-icon>
            <span>统计报表</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main style="background: #fff; padding: 20px">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, provide } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const users = ref([])
const currentUser = ref({})

provide('currentUser', currentUser)

const userRoleMap = {
  'EMPLOYEE': '员工',
  'REVIEWER': '审核员',
  'ADMIN': '管理员'
}

const activeMenu = computed(() => route.path)

const loadUsers = async () => {
  try {
    const res = await axios.get('/api/users')
    users.value = res.data
    if (users.value.length > 0) {
      currentUser.value = users.value[0]
    }
  } catch (e) {
    console.error(e)
  }
}

const switchUser = (user) => {
  currentUser.value = user
}

onMounted(() => {
  loadUsers()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.el-dropdown-link {
  display: flex;
  align-items: center;
  gap: 5px;
}
</style>
