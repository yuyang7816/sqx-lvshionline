import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

const TAB_KEY = 'admin-tabs'

const LEGACY_TAB_PATH_MAP = {
  '/business/indents': '/orders',
  '/business/indent-refund-audit': '/orders?tab=refund',
  '/business/practitioner-audit': '/practitioners',
  '/business/practitioner-ops': '/practitioners?tab=ops',
  '/business/practitioner-schedule': '/practitioners?tab=ops',
  '/business/withdraw-records': '/withdraws',
  '/business/withdrawal-accounts': '/withdraws?tab=account',
  '/business/wallets': '/wallets',
  '/business/wallet-transactions': '/wallets?tab=flow',
  '/business/pay-records': '/wallets?tab=pay',
  '/business/vip-plans': '/vip',
  '/business/vip-rights': '/vip?tab=rights',
  '/business/referral-commissions': '/users',
  '/business/referral-user-commissions': '/users',
  '/business/help-categories': '/help',
  '/business/help-articles': '/help?tab=article',
  '/business/consulting-profiles': '/users?tab=profile',
  '/business/feedbacks': '/feedbacks',
  '/business/evaluates': '/evaluates',
  '/business/chat-sessions': '/chat-sessions',
  '/business/appointments': '/appointments',
  '/business/prescriptions': '/prescriptions',
  '/business/report-audit': '/reports',
  '/business/banners': '/banners',
  '/workbench-banners': '/banners?tab=workbench',
  '/business/coupon-templates': '/coupons',
  '/business/messages': '/messages',
  '/business/troubles': '/troubles',
  '/business/customer-service': '/customer-service',
  '/business/sms-templates': '/sms',
}

function normalizeTabPath(path = '') {
  const value = String(path || '').trim()
  if (!value || value.startsWith('/404')) {
    return ''
  }
  return LEGACY_TAB_PATH_MAP[value] || value
}

function readTabs() {
  if (typeof window === 'undefined') {
    return []
  }
  const raw = window.sessionStorage.getItem(TAB_KEY)
  const tabs = raw ? JSON.parse(raw) : []
  return tabs
    .map((item) => ({
      ...item,
      path: normalizeTabPath(item.path),
    }))
    .filter((item) => item.path)
}

export const useAppStore = defineStore('app', () => {
  const collapsed = ref(false)
  const routeLoading = ref(false)
  const initialTabs = readTabs()
  const tabs = ref(initialTabs)
  if (typeof window !== 'undefined') {
    window.sessionStorage.setItem(TAB_KEY, JSON.stringify(initialTabs))
  }
  const tabPaths = computed(() => tabs.value.map((item) => item.path))

  function persistTabs() {
    window.sessionStorage.setItem(TAB_KEY, JSON.stringify(tabs.value))
  }

  function toggleCollapsed() {
    collapsed.value = !collapsed.value
  }

  function setRouteLoading(value) {
    routeLoading.value = Boolean(value)
  }

  function addTab(tab) {
    if (!tab.path || tabPaths.value.includes(tab.path)) {
      return
    }
    tabs.value.push(tab)
    persistTabs()
  }

  function removeTab(path) {
    tabs.value = tabs.value.filter((item) => item.path !== path)
    persistTabs()
  }

  function clearTabs(keepAffix = true) {
    tabs.value = keepAffix ? tabs.value.filter((item) => item.affix) : []
    persistTabs()
  }

  function closeOtherTabs(path) {
    tabs.value = tabs.value.filter((item) => item.affix || item.path === path)
    persistTabs()
  }

  function closeRightTabs(path) {
    const currentIndex = tabs.value.findIndex((item) => item.path === path)
    if (currentIndex === -1) {
      return
    }
    tabs.value = tabs.value.filter((item, index) => item.affix || index <= currentIndex)
    persistTabs()
  }

  return {
    collapsed,
    routeLoading,
    tabs,
    toggleCollapsed,
    setRouteLoading,
    addTab,
    removeTab,
    clearTabs,
    closeOtherTabs,
    closeRightTabs,
  }
})
