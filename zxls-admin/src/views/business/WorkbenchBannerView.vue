<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import FileUploadField from '@/components/common/FileUploadField.vue'
import { bannerApi, updateBannerStateApi } from '@/api/modules/banner'
import { showSuccess } from '@/utils/modal'

const STATE_MAP = {
  1: '展示中',
  2: '已隐藏',
}

const columns = [
  { prop: 'name', label: '名称', minWidth: 140 },
  { prop: 'imageUrl', label: '图片', type: 'image', width: 120 },
  { prop: 'url', label: '跳转地址', minWidth: 180 },
  { prop: 'description', label: '描述', minWidth: 200 },
  { prop: 'sort', label: '排序', width: 80 },
  {
    prop: 'state',
    label: '状态',
    width: 100,
    dict: STATE_MAP,
    tag: { 1: 'success', 2: 'info' },
  },
]

async function toggleState(row) {
  const state = row.state === 1 ? 2 : 1
  await updateBannerStateApi({ id: row.id, state })
  showSuccess(state === 1 ? '已恢复展示' : '已隐藏')
  row.state = state
}
</script>

<template>
  <CrudPage
    title="律师工作台轮播图"
    :api="bannerApi"
    :columns="columns"
    :default-query="{ classify: 3 }"
    :create-defaults="{ classify: 3, sort: 1, state: 1 }"
  >
    <template #actions="{ row }">
      <el-button link type="warning" @click="toggleState(row)">{{ row.state === 1 ? '隐藏' : '启用' }}</el-button>
    </template>
    <template #form="{ form }">
      <el-form-item label="名称"><el-input v-model="form.name" placeholder="如：律师工作台" /></el-form-item>
      <el-form-item label="图片">
        <FileUploadField
          v-model="form.imageUrl"
          label="轮播图"
          tip="建议横向大图，上传后启用「展示中」即可在律师工作台底部展示"
        />
      </el-form-item>
      <el-form-item label="跳转地址">
        <el-input v-model="form.url" placeholder="可选，如 /package/appointment/list" />
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.state" style="width: 100%">
          <el-option label="展示中" :value="1" />
          <el-option label="已隐藏" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="3" placeholder="可选说明" />
      </el-form-item>
    </template>
  </CrudPage>
</template>
