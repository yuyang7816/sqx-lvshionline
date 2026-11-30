import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 律师入驻审核分页（§6 /admin/practitioner/page） */
export function getPractitionerAuditPage(params = {}) {
  return post('admin/practitioner/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

/** 律师入驻审核详情 */
export function getPractitionerAuditInfo(id) {
  return post('admin/practitioner/info', { id }).then(resolveBusinessResponse)
}

/** 入驻通过/拒绝（§6 /admin/practitioner/audit） */
export function auditPractitionerApi(data) {
  return post('admin/practitioner/audit', data).then(resolveBusinessResponse)
}
