import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getAppointmentPage(params = {}) {
  return post('admin/appointment/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getAppointmentChangeLogPage(params = {}) {
  return post('admin/appointment/changeLogPage', params, { silentError: true })
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function adminChangeAppointmentTime(data) {
  return post('admin/appointment/adminChangeTime', data).then(resolveBusinessResponse)
}
