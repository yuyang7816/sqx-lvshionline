<script setup>
import { computed, ref, useSlots } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableImageCell from '@/components/common/TableImageCell.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { useCrudPage } from '@/composables/useCrudPage'
import { validateForm } from '@/utils/form'

const HIDDEN_ID_LABELS = new Set([
  'ID', '用户ID', '律师ID', '订单ID', '券ID', '会话ID', '目标ID', '操作人ID', '发送者ID', '模板ID',
])

/** 常见图片字段：列表里一律缩略图展示，避免露出长链接 */
const IMAGE_PROP_SET = new Set([
  'imageUrls',
  'img',
  'image',
  'imageUrl',
  'avatar',
  'icon',
  'bannerImage',
  'cover',
  'coverUrl',
  'logo',
  'logoUrl',
  'photo',
  'photoUrl',
  'poster',
  'posterUrl',
  'qrcode',
  'qrCode',
  'qrCodeUrl',
  'wxQrcodeUrl',
  'wecomQrcodeUrl',
  'idCardFrontUrl',
  'idCardBackUrl',
])

const IMAGE_LABEL_SET = new Set(['图片', '图标', '头像', '头图', '封面', '海报', '二维码', '证件照'])

function isHiddenIdColumn(column) {
  if (!column?.prop) return false
  if (column.prop === 'id' && (!column.label || column.label === 'ID')) return true
  return HIDDEN_ID_LABELS.has(column.label)
}

function isImageColumn(column) {
  if (!column) return false
  if (column.type === 'image' || column.valueType === 'image') return true
  if (column.prop && IMAGE_PROP_SET.has(column.prop)) return true
  if (column.label && IMAGE_LABEL_SET.has(column.label)) return true
  return false
}

function columnBind(column) {
  const bind = { ...column }
  delete bind.type
  delete bind.valueType
  delete bind.dict
  delete bind.formatter
  delete bind.tag
  delete bind.imageFit
  delete bind.imageWidth
  delete bind.imageHeight
  if (isImageColumn(column) || hasCustomCell(column)) {
    delete bind.prop
    if (isImageColumn(column) && !bind.width && !bind.minWidth && !bind['min-width']) {
      bind.width = isWideImageColumn(column) ? 136 : 96
    }
  }
  return bind
}

function hasCustomCell(column) {
  return !!(column?.dict || typeof column?.formatter === 'function')
}

function formatCell(column, row) {
  const raw = row?.[column.prop]
  if (typeof column.formatter === 'function') {
    return column.formatter(row, raw)
  }
  if (column.dict && (raw === 0 || raw)) {
    return column.dict[raw] ?? column.dict[String(raw)] ?? raw
  }
  return raw ?? '-'
}

function cellTagType(column, row) {
  const raw = row?.[column.prop]
  if (typeof column.tag === 'function') return column.tag(row, raw)
  if (column.tag && typeof column.tag === 'object') {
    return column.tag[raw] ?? column.tag[String(raw)] ?? 'info'
  }
  return 'info'
}

function isWideImageColumn(column) {
  const label = column?.label || ''
  return (
    label.includes('头图')
    || label.includes('封面')
    || label.includes('海报')
    || label.includes('图片')
    || column?.prop === 'imageUrl'
    || column?.prop === 'bannerImage'
  )
}

function imageSize(column) {
  if (column?.imageWidth || column?.imageHeight) {
    return {
      width: column.imageWidth || 96,
      height: column.imageHeight || 54,
    }
  }
  if (isWideImageColumn(column)) {
    return { width: 120, height: 68 }
  }
  if (column?.label?.includes('头像') || column?.prop === 'avatar') {
    return { width: 40, height: 40 }
  }
  return { width: 48, height: 48 }
}

/** 横幅/封面用 contain 避免裁切；头像等仍用 cover */
function imageFit(column) {
  if (column?.imageFit) return column.imageFit
  if (isWideImageColumn(column)) return 'contain'
  return 'cover'
}

/** 兼容单 URL / 逗号分隔 / JSON 数组 */
function resolveImageSrc(value) {
  if (!value) return ''
  if (Array.isArray(value)) {
    const first = value.find((item) => typeof item === 'string' && item.trim())
    return first ? first.trim() : ''
  }
  const text = String(value).trim()
  if (!text) return ''
  if (text.startsWith('[')) {
    try {
      const parsed = JSON.parse(text)
      if (Array.isArray(parsed)) {
        const first = parsed.find((item) => typeof item === 'string' && item.trim())
        return first ? first.trim() : ''
      }
    } catch {
      // fallthrough
    }
  }
  return text.split(',')[0].trim()
}

const props = defineProps({
  title: { type: String, required: true },
  api: { type: Object, required: true },
  columns: { type: Array, required: true },
  idKey: { type: String, default: 'id' },
  createDefaults: { type: Object, default: () => ({}) },
  defaultQuery: { type: Object, default: () => ({}) },
  showCreate: { type: Boolean, default: true },
  showEdit: { type: Boolean, default: true },
  showDelete: { type: Boolean, default: true },
  showIndex: { type: Boolean, default: true },
})

const displayColumns = computed(() => props.columns.filter((column) => !isHiddenIdColumn(column)))

const slots = useSlots()
const showActionsColumn = computed(() => props.showEdit || props.showDelete || !!slots.actions)

const formRef = ref()
const {
  loading,
  dialogVisible,
  dialogLoading,
  tableData,
  total,
  pageNum,
  pageSize,
  editingId,
  form,
  loadData,
  openCreate,
  openEdit,
  submitForm,
  removeRow,
} = useCrudPage(props.api, { idKey: props.idKey, defaultQuery: props.defaultQuery })

function handleCreate() {
  openCreate({ ...props.createDefaults })
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  await submitForm()
}

defineExpose({ loadData })
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>{{ title }}</strong>
        <el-button v-if="showCreate" type="primary" @click="handleCreate">新增</el-button>
      </div>
    </template>
    <slot name="toolbar" :load-data="loadData" />
    <el-table v-loading="loading" :data="tableData" border>
      <TableIndexColumn v-if="showIndex" :page-num="pageNum" :page-size="pageSize" />
      <el-table-column
        v-for="column in displayColumns"
        :key="column.prop || column.label"
        v-bind="columnBind(column)"
      >
        <template v-if="isImageColumn(column)" #default="{ row }">
          <TableImageCell
            :src="resolveImageSrc(row[column.prop])"
            :width="imageSize(column).width"
            :height="imageSize(column).height"
            :fit="imageFit(column)"
          />
        </template>
        <template v-else-if="hasCustomCell(column)" #default="{ row }">
          <el-tag v-if="column.tag" size="small" :type="cellTagType(column, row)">
            {{ formatCell(column, row) }}
          </el-tag>
          <span v-else>{{ formatCell(column, row) }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="showActionsColumn" label="操作" min-width="150" fixed="right">
        <template #default="{ row }">
          <el-space>
            <slot name="actions" :row="row" :open-edit="() => openEdit(row)" :remove-row="() => removeRow(row)" />
            <el-button v-if="showEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="showDelete" link type="danger" @click="removeRow(row)">删除</el-button>
          </el-space>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
    <AppDialog v-model="dialogVisible" :title="editingId ? `编辑${title}` : `新增${title}`" :loading="dialogLoading" @confirm="handleSubmit">
      <el-form ref="formRef" :model="form" label-width="110px">
        <slot name="form" :form="form" :editing-id="editingId" />
      </el-form>
    </AppDialog>
  </el-card>
</template>
