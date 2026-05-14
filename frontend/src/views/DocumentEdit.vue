<template>
  <div>
    <el-page-header @back="goBack" :content="isEdit ? '编辑文档' : '新建文档'" />
    
    <el-card style="margin-top: 20px">
      <el-form :model="form" label-width="100px" style="max-width: 800px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="请输入文档标题" />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入文档内容" />
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="form.tags" multiple placeholder="请选择或输入标签" style="width: 100%">
            <el-option label="技术" value="技术" />
            <el-option label="管理" value="管理" />
            <el-option label="培训" value="培训" />
            <el-option label="规范" value="规范" />
            <el-option label="流程" value="流程" />
          </el-select>
        </el-form-item>
        <el-form-item label="可见部门">
          <el-select v-model="form.visibleDepartments" multiple placeholder="请选择可见部门" style="width: 100%">
            <el-option label="所有部门" value="所有部门" />
            <el-option label="技术部" value="技术部" />
            <el-option label="产品部" value="产品部" />
            <el-option label="运营部" value="运营部" />
            <el-option label="人力资源部" value="人力资源部" />
            <el-option label="财务部" value="财务部" />
          </el-select>
        </el-form-item>
        <el-form-item label="有效期">
          <el-date-picker v-model="form.expiryDate" type="datetime" placeholder="选择有效期" style="width: 100%" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveDraft">保存草稿</el-button>
          <el-button type="success" @click="submitForApproval" v-if="isEdit">提交审核</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, inject } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const currentUser = inject('currentUser')

const isEdit = computed(() => !!route.params.id)
const categories = ref([])

const form = ref({
  title: '',
  categoryId: '',
  content: '',
  tags: [],
  visibleDepartments: [],
  expiryDate: null
})

const loadCategories = async () => {
  try {
    const res = await axios.get('/api/categories')
    categories.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadDocument = async () => {
  if (!isEdit.value) return
  try {
    const res = await axios.get(`/api/documents/${route.params.id}`)
    const doc = res.data
    if (doc.status === 'APPROVED') {
      await axios.post(`/api/documents/${route.params.id}/new-version`, {
        changeLog: '编辑更新'
      })
      ElMessage.info('已创建新版本，您可以继续编辑')
    }
    form.value = {
      title: doc.title,
      categoryId: doc.categoryId,
      content: doc.content,
      tags: doc.tags || [],
      visibleDepartments: doc.visibleDepartments || [],
      expiryDate: doc.expiryDate
    }
  } catch (e) {
    console.error(e)
  }
}

const saveDraft = async () => {
  if (!form.value.title || !form.value.categoryId || !form.value.content) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    const data = {
      ...form.value,
      authorId: currentUser?.value?.id || '1',
      authorName: currentUser?.value?.name || '管理员'
    }
    if (isEdit.value) {
      await axios.put(`/api/documents/${route.params.id}`, data)
      ElMessage.success('保存成功')
    } else {
      await axios.post('/api/documents', data)
      ElMessage.success('创建成功')
    }
    router.push('/documents')
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const submitForApproval = async () => {
  try {
    await axios.post(`/api/documents/${route.params.id}/submit`)
    ElMessage.success('提交审核成功')
    router.push('/documents')
  } catch (e) {
    ElMessage.error('提交审核失败')
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadCategories()
  loadDocument()
})
</script>
