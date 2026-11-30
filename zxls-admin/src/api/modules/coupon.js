import { createPageApi } from '@/api/admin'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 优惠券模板 CRUD（§6 /admin/coupon） */
export const couponTemplateApi = createPageApi('admin/coupon')

/** 向用户发放优惠券（§6 /admin/coupon/grant） */
export function grantCouponApi(data) {
  return post('admin/coupon/grant', data).then(resolveBusinessResponse)
}

/** 批量发放优惠券（§6 /admin/coupon/batchGrant） */
export function batchGrantCouponApi(data) {
  return post('admin/coupon/batchGrant', data).then(resolveBusinessResponse)
}

/** 用户优惠券台账 */
export function getCouponUserPage(data = {}) {
  return post('admin/coupon/userPage', data).then(resolveBusinessResponse).then(resolvePageData)
}

/** 作废用户优惠券 */
export function voidUserCouponApi(data) {
  return post('admin/coupon/voidUserCoupon', data).then(resolveBusinessResponse)
}
