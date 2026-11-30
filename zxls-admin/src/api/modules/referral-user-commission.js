import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

export function getReferralUserCommissionPage(params = {}) {
  return post('admin/referral/userCommission/page', params)
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}

export function getReferralUserCommissionInfo(userId) {
  return post('admin/referral/userCommission/info', { userId }).then(resolveBusinessResponse)
}

export function updateReferralUserCommission(data) {
  return post('admin/referral/userCommission/update', data).then(resolveBusinessResponse)
}
