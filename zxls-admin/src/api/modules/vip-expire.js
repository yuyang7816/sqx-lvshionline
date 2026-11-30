import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getVipExpirePage(data = {}) {
  return post('admin/vip/expire/page', data).then(resolveBusinessResponse).then(resolvePageData)
}
