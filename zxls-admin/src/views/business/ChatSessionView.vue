<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import {
  getChatMessagePage,
  getChatSessionInfo,
  getChatSessionPage,
} from '@/api/modules/chat'
import { showError } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const hasChatBtnPerm = computed(() => isAuth('chat:info') || isAuth('chat:message'))

const MESSAGE_TYPE_MAP = {
  1: '文本',
  2: '图片',
  3: '语音',
  4: '系统',
  5: '处方',
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detailLoading = ref(false)
const sessionDetail = ref(null)

const messageLoading = ref(false)
const messageList = ref([])
const messageTotal = ref(0)
const messagePageNum = ref(1)
const messagePageSize = ref(20)
const activeSessionId = ref(null)
const playingVoiceUrl = ref('')

const filters = reactive({
  keyword: '',
  orderNo: '',
})

function isVideoUrl(url) {
  if (!url) return false
  const lower = String(url).toLowerCase()
  return ['.mp4', '.mov', '.webm', '.m4v'].some((ext) => lower.includes(ext))
}

function isMediaUrl(url) {
  return typeof url === 'string' && /^(https?:)?\/\//i.test(url.trim())
}

function messageTypeLabel(type, content) {
  if (type === 2 && isVideoUrl(content)) return '视频'
  return MESSAGE_TYPE_MAP[type] || `类型${type}`
}

function imagePreviewList() {
  return messageList.value
    .filter((item) => item.messageType === 2 && item.content && !isVideoUrl(item.content))
    .map((item) => item.content)
}

async function loadData() {
  loading.value = true
  try {
    const data = await getChatSessionPage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword || undefined,
      orderNo: filters.orderNo || undefined,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载会话列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { keyword: '', orderNo: '' })
  pageNum.value = 1
  loadData()
}

async function loadMessages() {
  if (!activeSessionId.value) return
  messageLoading.value = true
  playingVoiceUrl.value = ''
  try {
    const data = await getChatMessagePage({
      page: messagePageNum.value,
      limit: messagePageSize.value,
      sessionId: activeSessionId.value,
    })
    messageList.value = data.list
    messageTotal.value = data.total
  } catch (error) {
    messageList.value = []
    messageTotal.value = 0
    showError(error?.msg || error?.message || '加载消息列表失败')
  } finally {
    messageLoading.value = false
  }
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  sessionDetail.value = null
  messageList.value = []
  messageTotal.value = 0
  messagePageNum.value = 1
  playingVoiceUrl.value = ''
  activeSessionId.value = row.sessionId
  try {
    sessionDetail.value = await getChatSessionInfo(row.sessionId)
    await loadMessages()
  } catch (error) {
    showError(error?.msg || error?.message || '加载会话详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function onVoicePlay(url) {
  playingVoiceUrl.value = url || ''
}

function onVoicePause(url) {
  if (playingVoiceUrl.value === url) {
    playingVoiceUrl.value = ''
  }
}

watch(detailVisible, (visible) => {
  if (!visible) {
    playingVoiceUrl.value = ''
  }
})

onBeforeUnmount(() => {
  playingVoiceUrl.value = ''
})

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>会话监管</strong>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" clearable placeholder="最后消息摘要" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="订单号">
        <el-input v-model="filters.orderNo" clearable placeholder="订单号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无会话">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="orderNo" label="最近订单号" min-width="150" />
      <el-table-column prop="lastMsg" label="最后消息" min-width="200" show-overflow-tooltip />
      <el-table-column prop="lastTime" label="最后消息时间" min-width="170" />
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="isAuth('chat:info') || !hasChatBtnPerm" link type="primary" @click="openDetail(row)">详情</el-button>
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

    <el-dialog
      v-model="detailVisible"
      :title="sessionDetail
        ? `会话详情：${sessionDetail.userName || '用户'} ↔ ${sessionDetail.practitionerName || '律师'}`
        : '会话详情'"
      width="960px"
      destroy-on-close
    >
      <div v-loading="detailLoading">
        <el-descriptions v-if="sessionDetail" :column="2" border class="session-info">
          <el-descriptions-item label="最近订单号">{{ sessionDetail.orderNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="用户">{{ sessionDetail.userName || '-' }}（{{ sessionDetail.userPhone || '-' }}）</el-descriptions-item>
          <el-descriptions-item label="律师">{{ sessionDetail.practitionerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="用户未读">{{ sessionDetail.userUnread ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="律师未读">{{ sessionDetail.practitionerUnread ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ sessionDetail.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ sessionDetail.updateTime || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="message-section">
          <strong>消息列表（明文）</strong>
          <el-table v-loading="messageLoading" :data="messageList" border size="small" class="message-table">
            <el-table-column label="发送方" min-width="140">
              <template #default="{ row }">
                <span>{{ row.senderRoleText || '-' }}</span>
                <span v-if="row.senderName">（{{ row.senderName }}）</span>
              </template>
            </el-table-column>
            <el-table-column label="类型" width="80">
              <template #default="{ row }">{{ messageTypeLabel(row.messageType, row.content) }}</template>
            </el-table-column>
            <el-table-column label="内容" min-width="320">
              <template #default="{ row }">
                <template v-if="row.messageType === 2 && isMediaUrl(row.content) && isVideoUrl(row.content)">
                  <video class="msg-video" :src="row.content" controls preload="metadata" />
                </template>
                <template v-else-if="row.messageType === 2 && isMediaUrl(row.content)">
                  <el-image
                    class="msg-image"
                    :src="row.content"
                    fit="cover"
                    :preview-src-list="imagePreviewList()"
                    :initial-index="Math.max(0, imagePreviewList().indexOf(row.content))"
                    preview-teleported
                  />
                </template>
                <template v-else-if="row.messageType === 3 && isMediaUrl(row.content)">
                  <div class="msg-audio-wrap">
                    <audio
                      class="msg-audio"
                      :src="row.content"
                      controls
                      preload="none"
                      @play="onVoicePlay(row.content)"
                      @pause="onVoicePause(row.content)"
                      @ended="onVoicePause(row.content)"
                    />
                    <span v-if="playingVoiceUrl === row.content" class="msg-audio-tip">播放中</span>
                  </div>
                </template>
                <span v-else class="msg-text">{{ row.content || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="messagePageNum"
            :page-size="messagePageSize"
            :total="messageTotal"
            @update:current-page="messagePageNum = $event; loadMessages()"
            @update:page-size="messagePageSize = $event; messagePageNum = 1; loadMessages()"
          />
        </div>
      </div>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.session-info {
  margin-bottom: 16px;
}

.message-section {
  margin-top: 8px;
}

.message-table {
  margin-top: 12px;
}

.msg-image {
  width: 96px;
  height: 96px;
  border-radius: 6px;
  cursor: pointer;
}

.msg-video {
  width: 220px;
  max-height: 160px;
  border-radius: 6px;
  background: #000;
}

.msg-audio-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.msg-audio {
  width: 240px;
  height: 36px;
}

.msg-audio-tip {
  color: #01c3c5;
  font-size: 12px;
}

.msg-text {
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
