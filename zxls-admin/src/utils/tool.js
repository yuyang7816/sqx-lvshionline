export function getUUID() {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const random = (Math.random() * 16) | 0
    const value = c === 'x' ? random : (random & 0x3) | 0x8
    return value.toString(16)
  })
}

export function getApiBaseUrl() {
  // const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:9139/sqx_fast/'
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'https://zxlsadmin.xianmaxiong.com/sqx_fast/'
  return baseUrl.endsWith('/') ? baseUrl : `${baseUrl}/`
}

export function getCaptchaUrl(uuid) {
  return `${getApiBaseUrl()}captcha.jpg?uuid=${uuid}`
}

export function isAuth(key) {
  const permissions = JSON.parse(window.sessionStorage.getItem('permissions') || '[]')
  if (permissions.indexOf(key) !== -1) return true
  const legacyMap = {
    'sys:config:list': 'allocationList:list',
    'sys:config:update': 'allocationList:update',
    'sys:config:save': 'allocationList:update',
    'sys:config:delete': 'allocationList:update',
    'sys:user:list': 'sys:user:list',
  }
  const legacy = legacyMap[key]
  return legacy ? permissions.indexOf(legacy) !== -1 : false
}

export function setPermissions(permissions = []) {
  window.sessionStorage.setItem('permissions', JSON.stringify(permissions))
}

export function clearPermissions() {
  window.sessionStorage.removeItem('permissions')
}

export function clearAuthCache() {
  window.sessionStorage.removeItem('admin-auth')
  clearPermissions()
}

const routePathMap = {
  home: '/dashboard',
  dashboard: '/dashboard',
  user: '/system/admins',
  role: '/system/roles',
  menu: '/system/menus',
  dict: '/system/dicts',
  log: '/system/logs',
  permission: '/system/permissions',
  perms: '/system/permissions',
  'sys/user': '/system/admins',
  'sys/role': '/system/roles',
  'sys/menu': '/system/menus',
  'sys/dict': '/system/dicts',
  'sys/config': '/system/configs',
  'sys/log': '/system/logs',
  userList: '/users',
  appUserList: '/users',
  userManage: '/users',
  orderManage: '/orders',
  indentList: '/orders',
  indentRefundAudit: '/orders',
  indentRefundAuditList: '/orders',
  practitionerManage: '/practitioners',
  practitionerAudit: '/practitioners',
  practitionerAuditList: '/practitioners',
  practitionerOps: '/practitioners',
  practitionerSchedule: '/practitioners',
  withdrawManage: '/withdraws',
  withdrawRecord: '/withdraws',
  withdrawalAccount: '/withdraws',
  walletManage: '/wallets',
  userWallet: '/wallets',
  walletTransaction: '/wallets',
  payRecord: '/wallets?tab=pay',
  vipManage: '/vip',
  vipPlan: '/vip',
  vipRights: '/vip',
  referralManage: '/users',
  referralCommission: '/users',
  referralUserCommission: '/users',
  helpManage: '/help',
  helpCategory: '/help',
  helpArticle: '/help',
  consultingProfileList: '/users',
  evaluateList: '/evaluates',
  chatSessionList: '/chat-sessions',
  appointmentList: '/appointments',
  feedbackList: '/feedbacks',
  prescriptionList: '/prescriptions',
  reportAudit: '/reports',
  reportAuditList: '/reports',
  couponTemplate: '/coupons',
  couponManage: '/coupons',
  followManage: '/users',
  cityManage: '/cities',
  noticeManage: '/notices',
  logoffManage: '/logoffs',
  opsConfig: '/system/configs',
  bannerList: '/banners',
  workbenchBanner: '/banners?tab=workbench',
  workbenchBannerList: '/banners?tab=workbench',
  message: '/messages',
  messageList: '/messages',
  troubleList: '/troubles',
  customerService: '/customer-service',
  smsTemplate: '/sms',
  smsManage: '/sms',
  smsLog: '/sms?tab=log',
  allocationList: '/system/configs',
  common: '/system/configs',
  business: '/orders',
}

export function mapMenuUrlToPath(url) {
  const key = String(url || '').trim()
  if (!key) return ''
  if (key.startsWith('/')) return key
  return routePathMap[key] || ''
}

export function buildMissingPagePath(menuUrl = '', title = '') {
  const query = new URLSearchParams({
    menuUrl,
    title,
  })
  return `/404?${query.toString()}`
}

function isGarbledMenuName(name = '') {
  const text = String(name).trim()
  return !text || /^[?？]+$/.test(text)
}

export function normalizeMenuTree(menuList = []) {
  return menuList
    .map((item) => ({
      id: item.menuId,
      title: item.name,
      icon: item.icon,
      type: item.type,
      perms: item.perms || '',
      path: item.type === 1 ? mapMenuUrlToPath(item.url) || buildMissingPagePath(item.url, item.name) : '',
      children: normalizeMenuTree(item.list || []),
    }))
    .filter((item) => item.type !== 2 && !isGarbledMenuName(item.title))
}
