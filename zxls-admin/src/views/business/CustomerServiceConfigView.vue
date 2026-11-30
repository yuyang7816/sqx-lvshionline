<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import FileUploadField from '@/components/common/FileUploadField.vue'
import { getCustomerServiceConfigApi, updateCustomerServiceConfigApi } from '@/api/modules/customer-service'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const saving = ref(false)
const formRef = ref()

const form = reactive({
  type: 1,
  phone: '',
  wxQrcodeUrl: '',
  wecomQrcodeUrl: '',
})

const formRules = {
  type: [{ required: true, message: '请选择展示类型', trigger: 'change' }],
  phone: [
    {
      validator: (_rule, value, callback) => {
        if (form.type === 1 && !String(value || '').trim()) {
          callback(new Error('请填写客服电话'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
  wxQrcodeUrl: [
    {
      validator: (_rule, value, callback) => {
        if (form.type === 2 && !String(value || '').trim()) {
          callback(new Error('请上传客服微信码'))
          return
        }
        callback()
      },
      trigger: 'change',
    },
  ],
  wecomQrcodeUrl: [
    {
      validator: (_rule, value, callback) => {
        if (form.type === 3 && !String(value || '').trim()) {
          callback(new Error('请上传企业微信码'))
          return
        }
        callback()
      },
      trigger: 'change',
    },
  ],
}

const activeHint = computed(() => {
  if (form.type === 1) return '用户端将展示客服电话，可同时预存微信码以便随时切换。'
  if (form.type === 2) return '用户端将展示客服微信码。'
  return '用户端将展示企业微信码。'
})

async function loadData() {
  loading.value = true
  try {
    const data = await getCustomerServiceConfigApi()
    Object.assign(form, {
      type: data.type ?? 1,
      phone: data.phone || '',
      wxQrcodeUrl: data.wxQrcodeUrl || '',
      wecomQrcodeUrl: data.wecomQrcodeUrl || '',
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载客服配置失败')
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  saving.value = true
  try {
    await updateCustomerServiceConfigApi({ ...form })
    showSuccess('客服配置已保存')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card v-loading="loading" shadow="never" class="page-card">
    <template #header>
      <div class="page-header">
        <strong>客服配置</strong>
        <span class="page-header__tip">{{ activeHint }}</span>
      </div>
    </template>

    <el-form ref="formRef" :model="form" :rules="formRules" label-width="140px" class="config-form">
      <el-form-item label="展示类型" prop="type">
        <el-radio-group v-model="form.type">
          <el-radio :value="1">电话</el-radio>
          <el-radio :value="2">客服微信码</el-radio>
          <el-radio :value="3">企业微信码</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item v-show="form.type === 1" label="客服电话" prop="phone">
        <el-input v-model="form.phone" placeholder="如 400-000-0000" maxlength="32" clearable />
      </el-form-item>

      <el-form-item v-show="form.type === 2" label="客服微信码" prop="wxQrcodeUrl">
        <FileUploadField
          v-model="form.wxQrcodeUrl"
          label="客服微信码"
          tip="建议正方形清晰二维码，用户扫码即可联系客服"
        />
      </el-form-item>

      <el-form-item v-show="form.type === 3" label="企业微信码" prop="wecomQrcodeUrl">
        <FileUploadField
          v-model="form.wecomQrcodeUrl"
          label="企业微信码"
          tip="建议正方形清晰二维码，用户扫码即可添加企业微信"
        />
      </el-form-item>

      <el-collapse class="backup-collapse">
        <el-collapse-item title="其他渠道素材（可选）" name="backup">
          <el-form-item v-if="form.type !== 1" label="客服电话">
            <el-input v-model="form.phone" placeholder="可选，切换为电话时使用" maxlength="32" clearable />
          </el-form-item>
          <el-form-item v-if="form.type !== 2" label="客服微信码">
            <FileUploadField v-model="form.wxQrcodeUrl" label="客服微信码" tip="切换展示类型时可直接启用" />
          </el-form-item>
          <el-form-item v-if="form.type !== 3" label="企业微信码">
            <FileUploadField v-model="form.wecomQrcodeUrl" label="企业微信码" tip="切换展示类型时可直接启用" />
          </el-form-item>
        </el-collapse-item>
      </el-collapse>

      <el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存配置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<style scoped>
.page-header {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 12px;
}

.page-header__tip {
  font-size: 13px;
  font-weight: 400;
  color: var(--el-text-color-secondary);
}

.config-form {
  max-width: 720px;
}

.backup-collapse {
  margin: 0 0 18px;
  border: none;
}

.backup-collapse :deep(.el-collapse-item__header) {
  height: 40px;
  line-height: 40px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  border-bottom: none;
  background: transparent;
}

.backup-collapse :deep(.el-collapse-item__wrap) {
  border-bottom: none;
  background: var(--el-fill-color-lighter);
  border-radius: 8px;
}

.backup-collapse :deep(.el-collapse-item__content) {
  padding: 16px 16px 4px;
}
</style>
