import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getFollowPage(data = {}) {
  return post('admin/follow/page', data).then(resolveBusinessResponse).then(resolvePageData)
}
