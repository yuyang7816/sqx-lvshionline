import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getEvaluatePage(params = {}) {
  return post('admin/evaluate/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getEvaluateInfo(id) {
  return post('admin/evaluate/info', { id }).then(resolveBusinessResponse)
}

export function updateEvaluateVisible(data) {
  return post('admin/evaluate/updateVisible', data).then(resolveBusinessResponse)
}
