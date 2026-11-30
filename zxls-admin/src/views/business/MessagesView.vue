<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import FileUploadField from '@/components/common/FileUploadField.vue'
import { messagesApi } from '@/api/modules/messages'

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'title', label: '标题', minWidth: 160 },
  { prop: 'type', label: '类型', width: 100 },
  { prop: 'imageUrls', label: '图片', type: 'image', width: 100 },
  { prop: 'userId', label: '用户ID', width: 100 },
  { prop: 'isRead', label: '已读', width: 80 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]

function firstImageUrl(value) {
  if (!value) return ''
  if (Array.isArray(value)) return value[0] || ''
  const text = String(value).trim()
  if (!text) return ''
  if (text.startsWith('[')) {
    try {
      const parsed = JSON.parse(text)
      if (Array.isArray(parsed)) return parsed[0] || ''
    } catch {
      // fallthrough
    }
  }
  return text.split(',')[0].trim()
}

function syncImageUrls(form, url) {
  form.imageUrls = url || ''
}
</script>

<template>
  <CrudPage title="消息管理" :api="messagesApi" :columns="columns" :create-defaults="{ type: 1, isRead: 0 }">
    <template #form="{ form }">
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
      <el-form-item label="配图">
        <FileUploadField
          :model-value="firstImageUrl(form.imageUrls)"
          label="消息配图"
          tip="可选，用于消息卡片展示"
          @update:model-value="(url) => syncImageUrls(form, url)"
        />
      </el-form-item>
      <el-form-item label="跳转链接"><el-input v-model="form.url" /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option label="系统公告" :value="1" />
          <el-option label="用户消息" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="0" /></el-form-item>
      <el-form-item label="关联数据ID"><el-input-number v-model="form.dataId" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>
