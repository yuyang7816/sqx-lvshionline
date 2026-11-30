import { createPageApi } from '@/api/admin'
import { post, resolveBusinessResponse } from '@/api/http'

/** 举报分页/详情（§6 /admin/report） */
export const reportApi = createPageApi('admin/report')

/** 举报审核（§6 /admin/report/audit） */
export function auditReportApi(data) {
  return post('admin/report/audit', data).then(resolveBusinessResponse)
}

/** 申诉审核 */
export function auditAppealApi(data) {
  return post('admin/report/appealAudit', data).then(resolveBusinessResponse)
}
