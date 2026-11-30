import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getNoticePage(data = {}) {
  return post('admin/notice/page', data).then(resolveBusinessResponse).then(resolvePageData)
}

export function broadcastNotice(data) {
  return post('admin/notice/broadcast', data).then(resolveBusinessResponse)
}
