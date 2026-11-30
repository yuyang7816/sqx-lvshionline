<script setup>
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

defineProps({
  modelValue: { type: String, default: '' },
  placeholder: { type: String, default: '请输入内容' },
  minHeight: { type: String, default: '220px' },
})

const emit = defineEmits(['update:modelValue'])

const toolbar = [
  [{ header: [1, 2, 3, false] }],
  ['bold', 'italic', 'underline', 'strike'],
  [{ color: [] }, { background: [] }],
  [{ align: [] }],
  [{ list: 'ordered' }, { list: 'bullet' }],
  ['link'],
  ['clean'],
]

function onUpdate(html) {
  emit('update:modelValue', html ?? '')
}
</script>

<template>
  <div class="rich-text-editor" :style="{ '--rte-min-height': minHeight }">
    <QuillEditor
      theme="snow"
      content-type="html"
      :content="modelValue"
      :placeholder="placeholder"
      :toolbar="toolbar"
      @update:content="onUpdate"
    />
  </div>
</template>

<style scoped>
.rich-text-editor {
  width: 100%;
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  overflow: hidden;
  background: #fff;
}

.rich-text-editor :deep(.ql-toolbar.ql-snow) {
  border: none;
  border-bottom: 1px solid var(--el-border-color);
  background: var(--el-fill-color-light);
}

.rich-text-editor :deep(.ql-container.ql-snow) {
  border: none;
  min-height: var(--rte-min-height);
  font-size: 14px;
}

.rich-text-editor :deep(.ql-editor) {
  min-height: var(--rte-min-height);
}

.rich-text-editor :deep(.ql-editor.ql-blank::before) {
  font-style: normal;
  color: var(--el-text-color-placeholder);
}
</style>
