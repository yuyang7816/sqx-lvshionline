<script setup>
import { reactive, ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import AppDialog from '@/components/common/AppDialog.vue'
import { updateUserWalletAmountApi, userWalletApi } from '@/api/modules/user-wallet'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const crudRef = ref()
const amountDialogVisible = ref(false)
const amountLoading = ref(false)
const amountFormRef = ref()
const amountForm = reactive({
  userId: null,
  amount: null,
  operator: 'incr',
  accountType: 1,
  title: '管理员调账',
  remark: '',
})

const amountRules = {
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  remark: [{ required: true, message: '请填写调账原因', trigger: 'blur' }],
}

const columns = [
  { prop: 'phone', label: '手机号', minWidth: 130 },
  { prop: 'userName', label: '昵称', minWidth: 120 },
  { prop: 'amount', label: '消费零钱', minWidth: 120 },
  { prop: 'incomeAmount', label: '可提现收益', minWidth: 120 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]

function openAmount(row, accountType = 1) {
  Object.assign(amountForm, {
    userId: row.userId,
    amount: null,
    operator: 'incr',
    accountType,
    title: '管理员调账',
    remark: '',
  })
  amountDialogVisible.value = true
}

async function submitAmount() {
  const valid = await validateForm(amountFormRef)
  if (!valid) return
  if (!amountForm.amount || Number(amountForm.amount) <= 0) {
    showError('金额必须大于 0')
    return
  }
  amountLoading.value = true
  try {
    await updateUserWalletAmountApi({
      userId: amountForm.userId,
      operator: amountForm.operator,
      amount: amountForm.amount,
      accountType: amountForm.accountType,
      title: amountForm.title,
      remark: amountForm.remark.trim(),
    })
    showSuccess('余额已调整，流水明细已记录')
    amountDialogVisible.value = false
    crudRef.value?.loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '调账失败')
  } finally {
    amountLoading.value = false
  }
}
</script>

<template>
  <CrudPage
    ref="crudRef"
    title="用户钱包"
    :api="userWalletApi"
    :columns="columns"
    :show-create="false"
    :show-edit="false"
    :show-delete="false"
  >
    <template #actions="{ row }">
      <el-button link type="warning" @click="openAmount(row, 1)">调零钱</el-button>
      <el-button link type="primary" @click="openAmount(row, 2)">调收益</el-button>
    </template>
  </CrudPage>
  <AppDialog v-model="amountDialogVisible" title="调整余额" :loading="amountLoading" @confirm="submitAmount">
    <el-form ref="amountFormRef" :model="amountForm" :rules="amountRules" label-width="110px">
      <el-form-item label="账户类型">
        <el-select v-model="amountForm.accountType">
          <el-option label="消费零钱" :value="1" />
          <el-option label="可提现收益" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="操作方向">
        <el-select v-model="amountForm.operator">
          <el-option label="增加" value="incr" />
          <el-option label="减少" value="decr" />
        </el-select>
      </el-form-item>
      <el-form-item label="金额" prop="amount">
        <el-input-number v-model="amountForm.amount" :min="0.01" :precision="2" controls-position="right" style="width: 100%" />
      </el-form-item>
      <el-form-item label="调账原因" prop="remark">
        <el-input v-model="amountForm.remark" type="textarea" :rows="3" placeholder="必填，将写入钱包流水明细" />
      </el-form-item>
    </el-form>
  </AppDialog>
</template>
