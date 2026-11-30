import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getChatSessionPage(params = {}) {
  return post('admin/chat/sessionPage', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getChatSessionInfo(sessionId) {
  return post('admin/chat/sessionInfo', { sessionId }).then(resolveBusinessResponse)
}

export function getChatMessagePage(params = {}) {
  return post('admin/chat/messagePage', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}
