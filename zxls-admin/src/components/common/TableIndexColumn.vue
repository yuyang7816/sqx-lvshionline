<script setup>
const props = defineProps({
  pageNum: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  label: { type: String, default: '序号' },
  width: { type: [Number, String], default: 70 },
})

function indexMethod(index) {
  return (Number(props.pageNum) - 1) * Number(props.pageSize) + index + 1
}
</script>

<template>
  <el-table-column type="index" :label="label" :width="width" align="center" :index="indexMethod" />
</template>
