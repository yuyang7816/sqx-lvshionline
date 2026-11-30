<script setup>
import { computed, ref, watch } from 'vue'
import { Picture, Plus, Delete } from '@element-plus/icons-vue'
import { uploadFileApi } from '@/api/modules/system-config'
import { showError } from '@/utils/modal'
import { getApiBaseUrl } from '@/utils/tool'

const props = defineProps({
  modelValue: { type: String, default: '' },
  label: { type: String, default: '图片' },
  accept: { type: String, default: 'image/*' },
  tip: { type: String, default: '' },
})

const emit = defineEmits(['update:modelValue'])

const uploading = ref(false)
const loadFailed = ref(false)

const rawValue = computed(() => {
  const v = String(props.modelValue || '').trim()
  if (!v || v === 'null' || v === 'undefined') return ''
  return v
})

const previewUrl = computed(() => resolveMediaUrl(rawValue.value))

watch(
  () => props.modelValue,
  () => {
    loadFailed.value = false
  },
)

function resolveMediaUrl(url) {
  if (!url) return ''
  if (/^(https?:)?\/\//i.test(url) || url.startsWith('data:') || url.startsWith('blob:')) {
    return url
  }
  const base = getApiBaseUrl()
  if (url.startsWith('/')) {
    try {
      const origin = new URL(base).origin
      return `${origin}${url}`
    } catch {
      return url
    }
  }
  return `${base}${url}`
}

async function handleUpload(options) {
  uploading.value = true
  loadFailed.value = false
  try {
    const result = await uploadFileApi(options.file)
    const url = result?.url || result?.fileUrl || result?.path || result
    if (!url || typeof url !== 'string') {
      throw new Error('上传返回地址无效')
    }
    emit('update:modelValue', url)
  } catch (error) {
    showError(error?.msg || error?.message || '图片上传失败')
  } finally {
    uploading.value = false
  }
}

function handleRemove() {
  loadFailed.value = false
  emit('update:modelValue', '')
}

function onImageError() {
  loadFailed.value = true
}

function onImageLoad() {
  loadFailed.value = false
}
</script>

<template>
  <div class="file-upload-field">
    <el-upload
      class="upload-trigger"
      :show-file-list="false"
      :accept="accept"
      :http-request="handleUpload"
      :disabled="uploading"
    >
      <div
        class="upload-card"
        :class="{
          'is-filled': !!rawValue && !loadFailed,
          'is-broken': !!rawValue && loadFailed,
          'is-loading': uploading,
        }"
      >
        <template v-if="uploading">
          <span class="upload-card__hint">上传中…</span>
        </template>
        <template v-else-if="rawValue">
          <el-image
            :src="previewUrl"
            fit="cover"
            class="upload-card__image"
            @load="onImageLoad"
            @error="onImageError"
          >
            <template #error>
              <div class="upload-card__fallback">
                <el-icon :size="28" class="upload-card__icon"><Picture /></el-icon>
                <span class="upload-card__hint">预览不可用</span>
                <span class="upload-card__sub">点击重新上传</span>
              </div>
            </template>
          </el-image>
          <div v-if="!loadFailed" class="upload-card__mask" @click.stop.prevent>
            <el-button circle :icon="Delete" type="danger" plain @click.stop.prevent="handleRemove" />
          </div>
        </template>
        <template v-else>
          <el-icon :size="28" class="upload-card__icon"><Plus /></el-icon>
          <span class="upload-card__hint">上传{{ label }}</span>
        </template>
      </div>
    </el-upload>

    <div v-if="rawValue" class="upload-actions">
      <el-button link type="info" @click="handleRemove">清除</el-button>
    </div>
    <p v-if="tip" class="upload-tip">{{ tip }}</p>
  </div>
</template>

<style scoped>
.file-upload-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.upload-trigger {
  display: inline-block;
}

.upload-card {
  position: relative;
  width: 120px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border: 1px dashed var(--el-border-color);
  border-radius: 10px;
  background: var(--el-fill-color-blank);
  color: var(--el-text-color-secondary);
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.2s ease, background-color 0.2s ease, box-shadow 0.2s ease;
}

.upload-card:hover {
  border-color: var(--el-color-primary-light-5);
  background: var(--el-color-primary-light-9);
}

.upload-card.is-filled {
  border-style: solid;
  border-color: var(--el-border-color-lighter);
  background: #fff;
}

.upload-card.is-filled:hover {
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.06);
}

.upload-card.is-loading {
  pointer-events: none;
  opacity: 0.85;
}

.upload-card__image {
  width: 100%;
  height: 100%;
}

.upload-card__image :deep(.el-image__wrapper),
.upload-card__image :deep(.el-image__inner),
.upload-card__image :deep(.el-image__error),
.upload-card__image :deep(.el-image__placeholder) {
  width: 100%;
  height: 100%;
}

.upload-card__fallback {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  background: var(--el-fill-color-light);
}

.upload-card.is-broken {
  border-style: dashed;
  background: var(--el-fill-color-light);
}

.upload-card__mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.45);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.upload-card.is-filled:hover .upload-card__mask {
  opacity: 1;
}

.upload-card__icon {
  color: var(--el-text-color-placeholder);
}

.upload-card__hint {
  font-size: 12px;
  line-height: 1.2;
  color: var(--el-text-color-secondary);
}

.upload-card__sub {
  font-size: 11px;
  color: var(--el-text-color-placeholder);
}

.upload-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.upload-tip {
  margin: 0;
  font-size: 12px;
  line-height: 1.4;
  color: var(--el-text-color-placeholder);
}
</style>
