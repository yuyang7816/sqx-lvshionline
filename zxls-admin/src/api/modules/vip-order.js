import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getVipOrderPage(data = {}) {
  return post('admin/vip/order/page', data).then(resolveBusinessResponse).then(resolvePageData)
}
