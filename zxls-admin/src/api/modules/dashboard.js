import { get, post, resolveBusinessResponse } from '@/api/http'

/** 兼容旧版今日概览 */
export function getBusinessOverview() {
  return get('admin/dashboard/overview').then(resolveBusinessResponse)
}

/** 统一时间筛选 payload */
export function buildDashboardRangePayload(range) {
  return {
    rangeType: range?.rangeType || 'last7Days',
    startTime: range?.startTime || undefined,
    endTime: range?.endTime || undefined,
  }
}

export function getDashboardSummary(range) {
  return post('admin/dashboard/summary', buildDashboardRangePayload(range)).then(resolveBusinessResponse)
}

export function getDashboardTodo() {
  return post('admin/dashboard/todo', {}).then(resolveBusinessResponse)
}

export function getDashboardOrderTrend(range) {
  return post('admin/dashboard/orderTrend', buildDashboardRangePayload(range)).then(resolveBusinessResponse)
}

export function getDashboardOrderPie(range) {
  return post('admin/dashboard/orderPie', buildDashboardRangePayload(range)).then(resolveBusinessResponse)
}

export function getDashboardUserBar(range) {
  return post('admin/dashboard/userBar', buildDashboardRangePayload(range)).then(resolveBusinessResponse)
}

export function getDashboardRankList(range) {
  return post('admin/dashboard/rankList', buildDashboardRangePayload(range)).then(resolveBusinessResponse)
}
