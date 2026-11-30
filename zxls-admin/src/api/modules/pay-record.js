import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getPayRecordPage(data) {
  return post('admin/payRecord/page', data).then(resolveBusinessResponse).then(resolvePageData)
}
