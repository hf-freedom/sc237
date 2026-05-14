<template>
  <div>
    <el-page-header content="审核管理" />
    
    <el-card style="margin-top: 20px">
      <el-table :data="pendingDocs" style="width: 100%">
        <el-table-column prop="title" label="文档标题" min-width="200" />
        <el-table-column prop="authorName" label="提交人" width="100" />
        <el-table-column label="标签" width="150">
          <template #default="{ row }">
            <el-tag v-for="tag in row.tags" :key="tag" size="small" style="margin-right: 5px">{{ tag }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDoc(row.id)">查看</el-button>
            <el-button type="success" @click="approve(row.id)">通过</el-button>
            <el-button type="danger" @click="reject(row.id)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="pendingDocs.length === 0" description="暂无待审核文档" style="padding: 50px 0" />
    </el-card>

    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="400px">
      <el-input v-model="rejectComment" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const currentUser = inject('currentUser')

const pendingDocs = ref([])
const rejectDialogVisible = ref(false)
const rejectComment = ref('')
const currentDocId = ref(null)

const loadPendingDocs = async () => {
  try {
    const res = await axios.get('/api/documents/search', {
      params: { status: 'PENDING_APPROVAL' }
    })
    pendingDocs.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const viewDoc = (id) => {
  router.push(`/documents/${id}`)
}

const approve = async (id) => {
  try {
    await ElMessageBox.confirm('确定要通过这个文档吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await axios.post('/api/documents/approve', {
      documentId: id,
      reviewerId: currentUser?.value?.id || '1',
      reviewerName: currentUser?.value?.name || '管理员',
      approved: true,
      comment: '审核通过'
    })
    ElMessage.success('审核通过')
    loadPendingDocs()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const reject = (id) => {
  currentDocId.value = id
  rejectComment.value = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  try {
    await axios.post('/api/documents/approve', {
      documentId: currentDocId.value,
      reviewerId: currentUser?.value?.id || '1',
      reviewerName: currentUser?.value?.name || '管理员',
      approved: false,
      comment: rejectComment.value || '审核未通过'
    })
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    loadPendingDocs()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadPendingDocs()
})
</script>
