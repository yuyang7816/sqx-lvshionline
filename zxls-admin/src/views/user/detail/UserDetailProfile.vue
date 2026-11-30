<script setup>
import { computed, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import { getAppUserInfo, updateAppUserApi } from '@/api/modules/app-user'
import { updateUserWalletAmountApi } from '@/api/modules/user-wallet'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const props = defineProps({
  overview: { type: Object, required: true },
})

const emit = defineEmits(['refresh'])

const AUDIT_STATUS_MAP = {
  0: '未申请',
  1: '审核中',
  2: '已通过',
  3: '已拒绝',
}

const isPractitioner = computed(() => props.overview?.practitionerId != null)

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const editField = ref('')

const walletDialogVisible = ref(false)
const walletDialogLoading = ref(false)
const walletFormRef = ref()
const walletAdjustTarget = ref('wallet')

const form = reactive({
  userId: null,
  userName: '',
  phone: '',
  status: 1,
  zhiRate: null,
  feiRate: null,
  inviteMoney: null,
  superiorInvitationCode: '',
})

const walletForm = reactive({
  userId: null,
  operator: 'incr',
  amount: null,
  accountType: 1,
  title: '管理员调账',
  remark: '',
})

const rules = {
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
}

const walletRules = {
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  remark: [{ required: true, message: '请填写调账原因', trigger: 'blur' }],
}

function sexLabel(sex) {
  if (sex === 1) return '男'
  if (sex === 2) return '女'
  return '未设置'
}

function money(value) {
  if (value == null || value === '') return '-'
  return `¥${Number(value).toFixed(2)}`
}

function rateLabel(value) {
  if (value == null || value === '') return '-'
  return Number(value).toFixed(2)
}

const userCells = computed(() => [
  { label: '邀请人邀请码', value: props.overview.superiorInvitationCode || '无', editable: 'superiorInvitationCode' },
  { label: '邀请码', value: props.overview.invitationCode || '无' },
  { label: '二级邀请码', value: props.overview.secondInvitationCode || '无' },
  { label: '创建时间', value: props.overview.createTime || '-' },
  { label: '昵称', value: props.overview.userName || '-', editable: 'userName' },
  { label: '手机号', value: props.overview.phone || '-', editable: 'phone' },
  { label: 'openId', value: props.overview.openId || '未绑定' },
  { label: '性别', value: sexLabel(props.overview.sex) },
  { label: '年龄', value: props.overview.age != null ? props.overview.age : '未设置' },
  {
    label: '用户状态',
    value: props.overview.status === 1 ? '正常' : '禁用',
    editable: 'status',
  },
  { label: '零钱余额', value: money(props.overview.walletBalance), editable: 'walletBalance' },
  { label: '一级分佣比例', value: rateLabel(props.overview.zhiRate), editable: 'zhiRate' },
  { label: '二级分佣比例', value: rateLabel(props.overview.feiRate), editable: 'feiRate' },
  { label: '分销收益', value: money(props.overview.inviteMoney), editable: 'inviteMoney' },
  { label: '我的订单数', value: props.overview.orderCount ?? 0 },
  {
    label: '用户会员',
    value: props.overview.isVip === 1
      ? `是（到期 ${props.overview.vipExpireTime || '-' }）`
      : '否',
  },
  {
    label: '头像',
    value: props.overview.avatar ? '已上传' : '暂无',
    avatar: props.overview.avatar,
  },
])

const practitionerCells = computed(() => {
  if (!isPractitioner.value) return []
  return [
    {
      label: '入驻状态',
      value: AUDIT_STATUS_MAP[props.overview.auditStatus] || props.overview.auditStatus || '-',
    },
    { label: '接单数', value: props.overview.practitionerOrderCount ?? 0 },
    { label: '收益余额', value: money(props.overview.incomeBalance), editable: 'incomeBalance' },
    {
      label: '律师会员',
      value: props.overview.practitionerIsVip === 1
        ? `是（到期 ${props.overview.practitionerVipExpireTime || '-' }）`
        : '否',
    },
  ]
})

const walletDialogTitle = computed(() => (
  walletAdjustTarget.value === 'income' ? '调整收益余额' : '调整零钱余额'
))

async function openEdit(field) {
  if (field === 'walletBalance') {
    openWalletAdjust('wallet')
    return
  }
  if (field === 'incomeBalance') {
    openWalletAdjust('income')
    return
  }

  editField.value = field
  dialogLoading.value = true
  dialogVisible.value = true
  try {
    const data = await getAppUserInfo(props.overview.userId)
    Object.assign(form, {
      userId: data.userId,
      userName: data.userName,
      phone: data.phone,
      status: data.status,
      zhiRate: data.zhiRate ?? null,
      feiRate: data.feiRate ?? null,
      inviteMoney: data.inviteMoney ?? null,
      superiorInvitationCode: data.superiorInvitationCode || '',
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载用户失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

function openWalletAdjust(target) {
  walletAdjustTarget.value = target
  Object.assign(walletForm, {
    userId: props.overview.userId,
    operator: 'incr',
    amount: null,
    accountType: target === 'income' ? 2 : 1,
    title: '管理员调账',
    remark: '',
  })
  walletDialogVisible.value = true
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    await updateAppUserApi({
      userId: form.userId,
      userName: form.userName,
      phone: form.phone,
      status: form.status,
      zhiRate: form.zhiRate,
      feiRate: form.feiRate,
      inviteMoney: form.inviteMoney,
      superiorInvitationCode: form.superiorInvitationCode?.trim() || undefined,
    })
    showSuccess('已保存')
    dialogVisible.value = false
    emit('refresh')
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function submitWalletAdjust() {
  const valid = await validateForm(walletFormRef)
  if (!valid) return
  if (!walletForm.amount || Number(walletForm.amount) <= 0) {
    showError('金额必须大于 0')
    return
  }
  walletDialogLoading.value = true
  try {
    await updateUserWalletAmountApi({
      userId: walletForm.userId,
      operator: walletForm.operator,
      amount: walletForm.amount,
      accountType: walletForm.accountType,
      title: walletForm.title,
      remark: walletForm.remark.trim(),
    })
    showSuccess('余额已调整，流水明细已记录')
    walletDialogVisible.value = false
    emit('refresh')
  } catch (error) {
    showError(error?.msg || error?.message || '调账失败')
  } finally {
    walletDialogLoading.value = false
  }
}
</script>

<template>
  <div v-loading="!overview">
    <div class="user-detail-profile-grid">
      <div v-for="cell in userCells" :key="cell.label" class="user-detail-profile-grid__cell">
        <span class="user-detail-profile-grid__label">{{ cell.label }}</span>
        <span class="user-detail-profile-grid__value">
          <el-avatar v-if="cell.avatar" :src="cell.avatar" :size="36" />
          <template v-else>{{ cell.value }}</template>
        </span>
        <button
          v-if="cell.editable"
          type="button"
          class="user-detail-profile-grid__action"
          @click="openEdit(cell.editable)"
        >
          {{ cell.editable === 'walletBalance' ? '调账' : '修改' }}
        </button>
      </div>
    </div>

    <template v-if="isPractitioner">
      <h3 class="user-detail-section-title">律师身份</h3>
      <div class="user-detail-profile-grid">
        <div v-for="cell in practitionerCells" :key="cell.label" class="user-detail-profile-grid__cell">
          <span class="user-detail-profile-grid__label">{{ cell.label }}</span>
          <span class="user-detail-profile-grid__value">{{ cell.value }}</span>
          <button
            v-if="cell.editable"
            type="button"
            class="user-detail-profile-grid__action"
            @click="openEdit(cell.editable)"
          >
            调账
          </button>
        </div>
      </div>
    </template>

    <AppDialog v-model="dialogVisible" title="修改用户信息" :loading="dialogLoading" @confirm="handleSubmit">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="108px">
        <el-form-item label="用户名" prop="userName">
          <el-input v-model="form.userName" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="一级分佣">
          <el-input-number v-model="form.zhiRate" :min="0" :max="1" :step="0.01" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="二级分佣">
          <el-input-number v-model="form.feiRate" :min="0" :max="1" :step="0.01" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分销收益">
          <el-input-number v-model="form.inviteMoney" :min="0" :step="0.01" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="邀请人邀请码">
          <el-input v-model="form.superiorInvitationCode" placeholder="留空表示解除绑定" clearable />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="walletDialogVisible"
      :title="walletDialogTitle"
      :loading="walletDialogLoading"
      @confirm="submitWalletAdjust"
    >
      <el-form ref="walletFormRef" :model="walletForm" :rules="walletRules" label-width="108px">
        <el-form-item label="当前余额">
          <span>
            {{
              walletAdjustTarget === 'income'
                ? money(overview.incomeBalance)
                : money(overview.walletBalance)
            }}
          </span>
        </el-form-item>
        <el-form-item label="操作方向">
          <el-radio-group v-model="walletForm.operator">
            <el-radio label="incr">增加</el-radio>
            <el-radio label="decr">减少</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number
            v-model="walletForm.amount"
            :min="0.01"
            :step="0.01"
            :precision="2"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="调账原因" prop="remark">
          <el-input
            v-model="walletForm.remark"
            type="textarea"
            :rows="3"
            placeholder="必填，将写入钱包流水明细"
          />
        </el-form-item>
      </el-form>
    </AppDialog>
  </div>
</template>
