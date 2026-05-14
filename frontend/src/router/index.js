import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import DocumentList from '../views/DocumentList.vue'
import DocumentDetail from '../views/DocumentDetail.vue'
import DocumentEdit from '../views/DocumentEdit.vue'
import CategoryManage from '../views/CategoryManage.vue'
import Approval from '../views/Approval.vue'
import Statistics from '../views/Statistics.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/documents',
    name: 'DocumentList',
    component: DocumentList
  },
  {
    path: '/documents/:id',
    name: 'DocumentDetail',
    component: DocumentDetail
  },
  {
    path: '/edit/:id',
    name: 'DocumentEdit',
    component: DocumentEdit
  },
  {
    path: '/create',
    name: 'DocumentCreate',
    component: DocumentEdit
  },
  {
    path: '/categories',
    name: 'CategoryManage',
    component: CategoryManage
  },
  {
    path: '/approval',
    name: 'Approval',
    component: Approval
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: Statistics
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
