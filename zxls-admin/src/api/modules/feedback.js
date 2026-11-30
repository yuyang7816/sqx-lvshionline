import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getFeedbackPage(params = {}) {
  return post('admin/feedback/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getFeedbackInfo(id) {
  return post('admin/feedback/info', { id }).then(resolveBusinessResponse)
}

export function handleFeedback(data) {
  return post('admin/feedback/handle', data).then(resolveBusinessResponse)
}
