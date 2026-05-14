<template>
  <div>
    <el-page-header content="分类管理" />
    
    <el-card style="margin-top: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>分类列表</span>
          <el-button type="primary" @click="showAddDialog">新增分类</el-button>
        </div>
      </template>

      <el-table :data="categories" style="width: 100%">
        <el-table-column prop="name" label="分类名称" width="200" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="可见部门" width="300">
          <template #default="{ row }">
            <el-tag v-for="dept in row.visibleDepartments" :key="dept" size="small" type="info" style="margin-right: 5px">{{ dept }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="editCategory(row)">编辑</el-button>
            <el-button type="danger" link @click="deleteCategory(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="500px">
      <el-form :model="categoryForm" label-width="100px">
        <el-form-item label="分类名称" required>
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="categoryForm.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="可见部门">
          <el-select v-model="categoryForm.visibleDepartments" multiple placeholder="请选择可见部门" style="width: 100%">
            <el-option label="所有部门" value="所有部门" />
            <el-option label="技术部" value="技术部" />
            <el-option label="产品部" value="产品部" />
            <el-option label="运营部" value="运营部" />
            <el-option label="人力资源部" value="人力资源部" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const categories = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)

const categoryForm = ref({
  name: '',
  description: '',
  visibleDepartments: []
})

const loadCategories = async () => {
  try {
    const res = await axios.get('/api/categories')
    categories.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const showAddDialog = () => {
  isEdit.value = false
  editingId.value = null
  categoryForm.value = {
    name: '',
    description: '',
    visibleDepartments: []
  }
  dialogVisible.value = true
}

const editCategory = (row) => {
  isEdit.value = true
  editingId.value = row.id
  categoryForm.value = {
    name: row.name,
    description: row.description,
    visibleDepartments: [...row.visibleDepartments]
  }
  dialogVisible.value = true
}

const saveCategory = async () => {
  if (!categoryForm.value.name) {
    ElMessage.warning('请输入分类名称')
    return
  }
  try {
    if (isEdit.value) {
      await axios.put(`/api/categories/${editingId.value}`, categoryForm.value)
      ElMessage.success('编辑成功')
    } else {
      await axios.post('/api/categories', categoryForm.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadCategories()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const deleteCategory = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/api/categories/${id}`)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadCategories()
})
</script>
