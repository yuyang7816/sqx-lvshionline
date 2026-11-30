import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 退款审核分页（§6 /admin/indent/refundPage） */
export function getIndentRefundPage(params = {}) {
  return post('admin/indent/refundPage', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

/** 退款审核详情 */
export function getIndentRefundInfo(id) {
  return post('admin/indent/refundInfo', { id }).then(resolveBusinessResponse)
}

/** 退款审核通过/拒绝（§6 /admin/indent/refundAudit） */
export function auditIndentRefundApi(data) {
  return post('admin/indent/refundAudit', data).then(resolveBusinessResponse)
}
