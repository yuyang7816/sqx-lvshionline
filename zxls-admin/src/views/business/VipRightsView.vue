<script setup>
import { computed } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import FileUploadField from '@/components/common/FileUploadField.vue'
import { vipRightsApi } from '@/api/modules/vip-rights'

const props = defineProps({
  targetRole: { type: Number, default: 1 },
})

const title = computed(() => (props.targetRole === 2 ? '律师VIP权益' : '用户VIP权益'))

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'name', label: '权益名称', minWidth: 140 },
  { prop: 'description', label: '说明', minWidth: 180 },
  { prop: 'img', label: '图标', type: 'image', width: 88 },
  { prop: 'sort', label: '排序', width: 80 },
]

const createDefaults = computed(() => ({
  sort: 1,
  targetRole: props.targetRole,
}))

const defaultQuery = computed(() => ({
  targetRole: props.targetRole,
}))
</script>

<template>
  <CrudPage
    :title="title"
    :api="vipRightsApi"
    :columns="columns"
    :create-defaults="createDefaults"
    :default-query="defaultQuery"
  >
    <template #form="{ form }">
      <el-form-item label="适用端">
        <el-select v-model="form.targetRole" disabled style="width: 100%">
          <el-option label="用户端" :value="1" />
          <el-option label="律师端" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="权益名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="说明"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
      <el-form-item label="图标">
        <FileUploadField v-model="form.img" label="图标" />
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>
