<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import RichTextEditor from '@/components/common/RichTextEditor.vue'
import {
  getSystemConfigListApi,
  saveSystemConfigApi,
  updateSystemConfigApi,
} from '@/api/modules/system-config'
import { getDictPage } from '@/api/modules/dicts'
import { showError, showSuccess } from '@/utils/modal'
import { isRichTextConfig } from '@/utils/rich-text'

const router = useRouter()

/** 运营常用配置 key 分组（改这里即可扩展） */
const GROUPS = [
  {
    title: '分销 / 邀请',
    keys: [
      { key: 'first_commission', label: '一级分佣比例', defaultValue: '0.1000' },
      { key: 'second_commission', label: '二级分佣比例', defaultValue: '0.0500' },
      { key: 'official_invitation_code', label: '官方邀请码', defaultValue: 'OFFICIAL' },
      { key: 'biz_referral_rule_desc', label: '分销规则说明', defaultValue: '' },
      { key: 'invite_friends_cover', label: '邀请海报封面', defaultValue: '' },
      { key: 'sys_h5_domain', label: 'H5 分享域名', defaultValue: '' },
    ],
  },
  {
    title: '协议文案',
    keys: [
      { key: 'app_user_service_agreement', label: '用户服务协议' },
      { key: 'app_privacy_policy', label: '隐私政策' },
      { key: 'app_practitioner_service_agreement', label: '律师服务协议' },
      { key: 'app_user_payment_agreement', label: '支付协议' },
      { key: 'app_member_service_agreement', label: '会员协议' },
      { key: 'app_user_cancel_agreement', label: '用户注销协议' },
      { key: 'app_about_content', label: '关于我们' },
    ],
  },
  {
    title: '报价上下限',
    keys: [
      { key: 'biz_graphic_price_min', label: '图文最低价' },
      { key: 'biz_graphic_price_max', label: '图文最高价' },
      { key: 'biz_phone_price_min', label: '电话最低价' },
      { key: 'biz_phone_price_max', label: '电话最高价' },
    ],
  },
  {
    title: '超时 / 临期',
    keys: [
      { key: 'biz_indent_pay_expire_minutes', label: '咨询订单未支付取消（分钟）', defaultValue: '30' },
      { key: 'biz_vip_pay_expire_minutes', label: '会员订单未支付取消（分钟）', defaultValue: '30' },
      { key: 'biz_vip_expire_soon_days', label: '会员临期提醒提前天数', defaultValue: '3' },
      { key: 'biz_coupon_expire_soon_days', label: '优惠券临期提醒提前天数', defaultValue: '3' },
    ],
  },
  {
    title: 'VIP 素材',
    keys: [
      { key: 'biz_vip_brand_icon', label: 'VIP 品牌图标' },
    ],
  },
]

const loading = ref(false)
const dictLoading = ref(false)
const savingKey = ref('')
const creatingKey = ref('')
const configMap = reactive({})
const idMap = reactive({})

/** 与用户端一致：评价标签 type=「评价标签」；职称走 professional_title 表，此处仅提示 */
const DICT_CHECKS = [
  { type: '评价标签', label: '评价标签' },
]

const dictPreviewMap = reactive({})

async function loadDictPreview() {
  dictLoading.value = true
  try {
    await Promise.all(DICT_CHECKS.map(async (item) => {
      try {
        const data = await getDictPage({ page: 1, limit: 50, type: item.type }, { silentError: true })
        dictPreviewMap[item.type] = data.list || []
      } catch {
        dictPreviewMap[item.type] = []
      }
    }))
  } finally {
    dictLoading.value = false
  }
}

function isImageConfigKey(key) {
  return key === 'invite_friends_cover' || key === 'biz_vip_brand_icon'
}

function isRichTextKey(key) {
  return isRichTextConfig({ paramKey: key })
}

function isImageUrl(value) {
  if (!value || typeof value !== 'string') return false
  const v = value.trim()
  return /^https?:\/\//i.test(v) || v.startsWith('/')
}

async function loadData() {
  loading.value = true
  try {
    const list = await getSystemConfigListApi()
    Object.keys(configMap).forEach((k) => delete configMap[k])
    Object.keys(idMap).forEach((k) => delete idMap[k])
    ;(list || []).forEach((item) => {
      if (!item?.paramKey) return
      configMap[item.paramKey] = item.paramValue ?? ''
      idMap[item.paramKey] = item.id
    })
    // 缺失常用 key 预填默认值（尚未入库）
    GROUPS.forEach((group) => {
      group.keys.forEach((item) => {
        if (idMap[item.key] == null && configMap[item.key] == null) {
          configMap[item.key] = item.defaultValue ?? ''
        }
      })
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载配置失败')
  } finally {
    loading.value = false
  }
}

async function ensureKey(item) {
  if (idMap[item.key]) return idMap[item.key]
  creatingKey.value = item.key
  try {
    await saveSystemConfigApi({
      paramKey: item.key,
      paramValue: configMap[item.key] ?? item.defaultValue ?? '',
      status: '1',
      remark: item.label || item.key,
    })
    await loadData()
    return idMap[item.key]
  } catch (error) {
    showError(error?.msg || error?.message || '自动创建配置失败')
    return null
  } finally {
    creatingKey.value = ''
  }
}

async function saveOne(item) {
  savingKey.value = item.key
  try {
    let id = idMap[item.key]
    if (!id) {
      id = await ensureKey(item)
      if (!id) return
    }
    await updateSystemConfigApi({
      id,
      paramKey: item.key,
      paramValue: configMap[item.key] ?? '',
    })
    showSuccess('已保存')
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    savingKey.value = ''
  }
}

onMounted(() => {
  loadData()
  loadDictPreview()
})
</script>

<template>
  <div v-loading="loading" class="ops-config">
    <el-alert
      type="info"
      :closable="false"
      title="运营配置专页：只展示常用 key，底层仍写入 sys_config。缺失的 key 可在本页直接保存自动入库。"
      style="margin-bottom: 16px"
    />
    <el-card shadow="never" class="page-card dict-check-card" style="margin-bottom: 16px">
      <template #header>
        <div class="card-header">
          <strong>字典核对（评价标签）</strong>
          <el-button type="primary" link @click="router.push('/system/dicts')">前往字典管理</el-button>
        </div>
      </template>
      <el-alert
        type="warning"
        :closable="false"
        show-icon
        title="律师职称不在 sys_dict：入驻页读取 professional_title / professional_title_type 表。"
        style="margin-bottom: 12px"
      />
      <div v-loading="dictLoading">
        <div v-for="item in DICT_CHECKS" :key="item.type" class="dict-check-block">
          <div class="dict-check-head">
            <span>{{ item.label }}</span>
            <span class="config-key">{{ item.type }}</span>
          </div>
          <el-table
            v-if="(dictPreviewMap[item.type] || []).length"
            :data="dictPreviewMap[item.type]"
            border
            size="small"
            style="margin-top: 8px"
          >
            <el-table-column prop="code" label="字典码" width="120" />
            <el-table-column prop="name" label="名称" min-width="140" />
            <el-table-column prop="value" label="值" min-width="120" />
            <el-table-column prop="orderNum" label="排序" width="80" />
          </el-table>
          <el-empty v-else :description="`暂无「${item.label}」字典项，请前往字典管理维护（type=${item.type}）`" :image-size="64" />
        </div>
      </div>
    </el-card>
    <el-card v-for="group in GROUPS" :key="group.title" shadow="never" class="page-card" style="margin-bottom: 16px">
      <template #header>
        <strong>{{ group.title }}</strong>
      </template>
      <div v-for="item in group.keys" :key="item.key" class="config-row">
        <div class="config-label">
          <div>{{ item.label }}</div>
          <div class="config-key">{{ item.key }}</div>
        </div>
        <div class="config-input-wrap">
          <RichTextEditor
            v-if="isRichTextKey(item.key)"
            v-model="configMap[item.key]"
            :placeholder="idMap[item.key] ? '请编辑协议正文' : '（尚未入库，保存时自动创建）'"
            min-height="200px"
          />
          <el-input
            v-else
            v-model="configMap[item.key]"
            type="textarea"
            :rows="item.key.includes('desc') ? 4 : 2"
            :placeholder="idMap[item.key] ? '配置值' : '（尚未入库，保存时自动创建）'"
          />
          <div v-if="isImageConfigKey(item.key) && isImageUrl(configMap[item.key])" class="config-preview">
            <el-image
              :src="configMap[item.key]"
              fit="contain"
              style="width: 120px; height: 120px"
              :preview-src-list="[configMap[item.key]]"
            />
          </div>
        </div>
        <el-button
          type="primary"
          :loading="savingKey === item.key || creatingKey === item.key"
          @click="saveOne(item)"
        >
          保存
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.config-row {
  display: grid;
  grid-template-columns: 200px 1fr 88px;
  gap: 12px;
  align-items: start;
  margin-bottom: 16px;
}
.config-preview {
  margin-top: 8px;
}
.config-label {
  font-size: 14px;
  color: #303133;
}
.config-key {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
  word-break: break-all;
}
.dict-check-block + .dict-check-block {
  margin-top: 20px;
}
.dict-check-head {
  display: flex;
  align-items: baseline;
  gap: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
.dict-check-head .config-key {
  margin-top: 0;
  font-weight: 400;
}
</style>
