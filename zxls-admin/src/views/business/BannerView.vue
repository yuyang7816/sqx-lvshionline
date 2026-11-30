<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import FileUploadField from '@/components/common/FileUploadField.vue'
import { bannerApi, updateBannerStateApi } from '@/api/modules/banner'
import { showSuccess } from '@/utils/modal'

const CLASSIFY_MAP = {
  1: '首页轮播',
  2: '金刚区入口',
}

const STATE_MAP = {
  1: '展示中',
  2: '已隐藏',
}

const columns = [
  { prop: 'name', label: '名称', minWidth: 140 },
  { prop: 'imageUrl', label: '图片', type: 'image', width: 120 },
  { prop: 'url', label: '跳转地址', minWidth: 160 },
  { prop: 'description', label: '描述', minWidth: 180 },
  {
    prop: 'classify',
    label: '分类',
    width: 120,
    dict: CLASSIFY_MAP,
  },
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
    title="轮播图"
    :api="bannerApi"
    :columns="columns"
    :default-query="{ excludeClassify: 3 }"
    :create-defaults="{ classify: 1, sort: 1, state: 1 }"
  >
    <template #actions="{ row }">
      <el-button link type="warning" @click="toggleState(row)">{{ row.state === 1 ? '隐藏' : '启用' }}</el-button>
    </template>
    <template #form="{ form }">
      <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="图片">
        <FileUploadField
          v-model="form.imageUrl"
          label="轮播图"
          tip="建议横向清晰大图，用于首页轮播展示"
        />
      </el-form-item>
      <el-form-item label="跳转地址">
        <el-input v-model="form.url" placeholder="可选，点击轮播后跳转" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="form.classify" style="width: 100%">
          <el-option label="首页轮播（大图）" :value="1" />
          <el-option label="金刚区入口（小图标）" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.state" style="width: 100%">
          <el-option label="展示中" :value="1" />
          <el-option label="已隐藏" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
    </template>
  </CrudPage>
</template>
