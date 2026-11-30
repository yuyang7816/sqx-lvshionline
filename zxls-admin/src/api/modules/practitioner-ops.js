import { get, post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getPractitionerOpsPage(params = {}) {
  return post('admin/practitioner/opsPage', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getPractitionerOpsInfo(id) {
  return post('admin/practitioner/info', { id }).then(resolveBusinessResponse)
}

export function updatePractitionerOps(data) {
  return post('admin/practitioner/updateOps', data).then(resolveBusinessResponse)
}

export function updatePractitionerShelf(data) {
  return post('admin/practitioner/updateShelf', data).then(resolveBusinessResponse)
}

export function getPractitionerTitleDict() {
  return get('admin/practitioner/titleDict').then(resolveBusinessResponse)
}
