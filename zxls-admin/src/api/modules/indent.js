import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getIndentPage(params = {}) {
  return post('admin/indent/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getIndentInfo(id) {
  return post('admin/indent/info', { id }).then(resolveBusinessResponse)
}

export function updateIndentRemark(data) {
  return post('admin/indent/updateRemark', data).then(resolveBusinessResponse)
}

export function forceIndentAction(data) {
  return post('admin/indent/forceAction', data).then(resolveBusinessResponse)
}

export function retryIndentSettle(data) {
  return post('admin/indent/retrySettle', data).then(resolveBusinessResponse)
}
