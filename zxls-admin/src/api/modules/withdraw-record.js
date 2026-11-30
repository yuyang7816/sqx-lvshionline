import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 提现记录分页（§6 /admin/withdrawRecord/page） */
export function getWithdrawRecordPage(params = {}) {
  return post('admin/withdrawRecord/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

/** 提现记录详情 */
export function getWithdrawRecordInfo(id) {
  return post('admin/withdrawRecord/info', { id }).then(resolveBusinessResponse)
}

/** 提现审核通过/驳回（§6 /admin/withdrawRecord/confirm，status=2 已到账 / 3 已驳回退回余额） */
export function confirmWithdrawRecordApi(data) {
  return post('admin/withdrawRecord/confirm', data).then(resolveBusinessResponse)
}
