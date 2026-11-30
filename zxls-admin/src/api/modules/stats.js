import { getBusinessOverview } from '@/api/modules/dashboard'

/**
 * 兼容旧调用；新看板请直接分模块请求 dashboard.js 下各接口。
 */
export async function getDashboardStats() {
  try {
    const business = await getBusinessOverview()
    return {
      adminTotal: 0,
      roleTotal: 0,
      menuTotal: 0,
      dictTotal: 0,
      logTotal: 0,
      appUserTotal: 0,
      ...business,
    }
  } catch {
    return {
      adminTotal: 0,
      roleTotal: 0,
      menuTotal: 0,
      dictTotal: 0,
      logTotal: 0,
      appUserTotal: 0,
      todayGmv: 0,
      totalGmv: 0,
      todayOrderCount: 0,
      totalOrderCount: 0,
      practitionerTotal: 0,
      pendingPractitionerAudit: 0,
      pendingRefund: 0,
      pendingWithdraw: 0,
      pendingReport: 0,
      pendingFeedback: 0,
      todayRefundAmount: 0,
      pendingSettleCount: 0,
      todayVipOrderCount: 0,
      todayCommissionAmount: 0,
      overduePendingConsult: 0,
      pendingLogoff: 0,
      pendingAppeal: 0,
    }
  }
}
