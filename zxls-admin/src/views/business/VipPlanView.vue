<script setup>
import { computed } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import { vipPlanApi } from '@/api/modules/vip-plan'

const props = defineProps({
  targetRole: { type: Number, default: 1 },
})

const title = computed(() => (props.targetRole === 2 ? '律师VIP套餐' : '用户VIP套餐'))
const isUserPlan = computed(() => props.targetRole !== 2)

const columns = computed(() => {
  const base = [
    { prop: 'id', label: 'ID', width: 80 },
    { prop: 'name', label: '套餐名称', minWidth: 140 },
    { prop: 'month', label: '月数', width: 80 },
    { prop: 'days', label: '天数', width: 80 },
    { prop: 'amount', label: '价格', width: 100 },
    { prop: 'originalAmount', label: '原价', width: 100 },
    { prop: 'description', label: '角标', minWidth: 120 },
  ]
  if (isUserPlan.value) {
    base.push(
      { prop: 'graphicDiscountRate', label: '图文折扣', width: 100 },
      { prop: 'phoneDiscountRate', label: '电话折扣', width: 100 },
    )
  }
  base.push({ prop: 'sort', label: '排序', width: 80 })
  return base
})

const createDefaults = computed(() => ({
  month: 1,
  days: null,
  amount: 0,
  originalAmount: 0,
  graphicDiscountRate: 0.88,
  phoneDiscountRate: 0.88,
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
    :api="vipPlanApi"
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
      <el-form-item label="套餐名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="月数"><el-input-number v-model="form.month" :min="0" /></el-form-item>
      <el-form-item label="天数"><el-input-number v-model="form.days" :min="0" placeholder="有值优先于月数" /></el-form-item>
      <el-form-item label="价格"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="原价"><el-input-number v-model="form.originalAmount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="角标"><el-input v-model="form.description" placeholder="如：限时65折" /></el-form-item>
      <template v-if="isUserPlan">
        <el-form-item label="图文折扣率">
          <el-input-number
            v-model="form.graphicDiscountRate"
            :min="0.01"
            :max="1"
            :step="0.01"
            :precision="4"
          />
          <span style="margin-left: 8px; color: var(--el-text-color-secondary)">0.88 = 8.8折</span>
        </el-form-item>
        <el-form-item label="电话折扣率">
          <el-input-number
            v-model="form.phoneDiscountRate"
            :min="0.01"
            :max="1"
            :step="0.01"
            :precision="4"
          />
          <span style="margin-left: 8px; color: var(--el-text-color-secondary)">0.88 = 8.8折</span>
        </el-form-item>
      </template>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>
