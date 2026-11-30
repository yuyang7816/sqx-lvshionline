import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 律师排班配置分页（§6 /admin/practitioner/schedule/page） */
export function getPractitionerSchedulePage(params = {}) {
  return post('admin/practitioner/schedule/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

/** 排班配置详情 */
export function getPractitionerScheduleInfo(practitionerId) {
  return post('admin/practitioner/schedule/info', { practitionerId }).then(resolveBusinessResponse)
}

/** 保存排班配置 */
export function savePractitionerScheduleApi(data) {
  return post('admin/practitioner/schedule/save', data).then(resolveBusinessResponse)
}
