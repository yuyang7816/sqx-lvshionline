import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getPrescriptionPage(params = {}) {
  return post('admin/prescription/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getPrescriptionInfo(id) {
  return post('admin/prescription/info', { id }).then(resolveBusinessResponse)
}
