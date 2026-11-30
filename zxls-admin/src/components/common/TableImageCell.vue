<script setup>
/**
 * 表格内图片缩略图：支持预览，失败时不展示刺眼文案
 */
defineProps({
  src: { type: String, default: '' },
  width: { type: [Number, String], default: 56 },
  height: { type: [Number, String], default: 56 },
  fit: { type: String, default: 'cover' },
  preview: { type: Boolean, default: true },
})
</script>

<template>
  <el-image
    v-if="src"
    :src="src"
    :fit="fit"
    :style="{ width: typeof width === 'number' ? `${width}px` : width, height: typeof height === 'number' ? `${height}px` : height }"
    class="table-image-cell"
    :preview-src-list="preview ? [src] : undefined"
    preview-teleported
  >
    <template #error>
      <div class="table-image-cell__fallback">无图</div>
    </template>
  </el-image>
  <span v-else class="table-image-cell__empty">-</span>
</template>

<style scoped>
.table-image-cell {
  display: block;
  border-radius: 6px;
  border: 1px solid var(--el-border-color-lighter);
  background: var(--el-fill-color-blank);
  overflow: hidden;
}

.table-image-cell__fallback,
.table-image-cell__empty {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  min-height: 32px;
  font-size: 12px;
  color: var(--el-text-color-placeholder);
  background: var(--el-fill-color-light);
}

.table-image-cell__empty {
  min-width: 24px;
}
</style>
