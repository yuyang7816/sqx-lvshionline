import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getConsultingProfilePage(params = {}) {
  return post('admin/consultingProfile/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getConsultingProfileInfo(id) {
  return post('admin/consultingProfile/info', { id }).then(resolveBusinessResponse)
}
