import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getLogoffPage(data = {}) {
  return post('admin/user/logoff/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

export function auditLogoff(data) {
  return post('admin/user/logoff/audit', data).then(resolveBusinessResponse)
}
