import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { getNavApi, loginApi, logoutApi, refreshSessionApi } from '@/api/modules/auth'
import { clearPermissions, normalizeMenuTree, setPermissions } from '@/utils/tool'

const STORAGE_KEY = 'admin-auth'

function getStoredAuth() {
  if (typeof window === 'undefined') {
    return null
  }
  const raw = window.sessionStorage.getItem(STORAGE_KEY)
  return raw ? JSON.parse(raw) : null
}

export const useAuthStore = defineStore('auth', () => {
  const stored = getStoredAuth()
  const token = ref(stored?.token || '')
  const refreshToken = ref(stored?.refreshToken || '')
  const expiresAt = ref(stored?.expiresAt || 0)
  const profile = ref(stored?.profile || { name: '', roleCode: '', roleName: '', email: '' })
  const permissions = ref(stored?.permissions || [])
  const menuList = ref(stored?.menuList || [])
  const navLoaded = ref(Boolean((stored?.permissions || []).length || (stored?.menuList || []).length))
  const isLoggedIn = computed(() => Boolean(token.value) && expiresAt.value > Date.now())

  function persist() {
    if (token.value) {
      window.sessionStorage.setItem(STORAGE_KEY, JSON.stringify({
        token: token.value,
        refreshToken: refreshToken.value,
        expiresAt: expiresAt.value,
        profile: profile.value,
        permissions: permissions.value,
        menuList: menuList.value,
      }))
    } else {
      window.sessionStorage.removeItem(STORAGE_KEY)
    }
  }

  function applyStoredAuth(cached) {
    token.value = cached.token
    refreshToken.value = cached.refreshToken
    expiresAt.value = cached.expiresAt
    profile.value = cached.profile
    permissions.value = cached.permissions || []
    menuList.value = cached.menuList || []
    navLoaded.value = Boolean(permissions.value.length || menuList.value.length)
    setPermissions(permissions.value)
  }

  function clearSession() {
    token.value = ''
    refreshToken.value = ''
    expiresAt.value = 0
    profile.value = { name: '', roleCode: '', roleName: '', email: '' }
    permissions.value = []
    menuList.value = []
    navLoaded.value = false
    clearPermissions()
    persist()
  }

  function extractNavPayload(navData) {
    return navData?.data || navData || {}
  }

  function normalizePermissions(raw) {
    const source = Array.isArray(raw)
      ? raw
      : (raw && typeof raw === 'object' ? Object.values(raw) : [])
    const set = new Set()
    source.forEach((item) => {
      String(item || '')
        .split(',')
        .map((s) => s.trim())
        .filter(Boolean)
        .forEach((perm) => set.add(perm))
    })
    return [...set]
  }

  async function fetchNavData() {
    const navData = await getNavApi()
    const payload = extractNavPayload(navData)
    permissions.value = normalizePermissions(payload.permissions || [])
    menuList.value = normalizeMenuTree(payload.menuList || [])
    navLoaded.value = true
    setPermissions(permissions.value)
    persist()
    return payload
  }

  async function restore() {
    const cached = getStoredAuth()
    if (!cached || !cached.token || cached.expiresAt <= Date.now()) {
      clearSession()
      return false
    }
    // 同会话内已恢复且菜单已就绪：路由切换不再重复读缓存 / 拉 nav
    if (token.value === cached.token && navLoaded.value) {
      return true
    }
    applyStoredAuth(cached)
    if (navLoaded.value) {
      return true
    }
    try {
      await fetchNavData()
    } catch (error) {
      clearSession()
      throw error
    }
    return true
  }

  async function login(form) {
    const data = await loginApi(form)
    token.value = data.token
    refreshToken.value = data.refreshToken || ''
    expiresAt.value = data.expiresAt || Date.now() + 2 * 60 * 60 * 1000
    profile.value = data.profile || { name: form.username, roleCode: '', roleName: '', email: '' }
    permissions.value = []
    menuList.value = []
    navLoaded.value = false
    persist()
    // 菜单在路由守卫 restore 中拉取，登录页先跳转再加载 nav，减少按钮转圈时间
    return data
  }

  async function logout() {
    const hadSession = Boolean(token.value)
    try {
      // 先带 token 通知后端注销，再清本地；失败不阻塞跳登录
      if (hadSession) {
        await logoutApi()
      }
    } catch {
      // ignore logout api errors
    } finally {
      clearSession()
    }
  }

  async function refreshSession() {
    if (!token.value || expiresAt.value <= Date.now()) {
      return false
    }
    const data = await refreshSessionApi()
    token.value = data.token
    expiresAt.value = data.expiresAt
    persist()
    return true
  }

  function hasPermission(permission) {
    if (!permission) return true
    const list = permissions.value || []
    if (list.includes(permission)) return true
    // 兼容历史系统配置权限码
    if (permission === 'sys:config:list' && list.includes('allocationList:list')) return true
    return false
  }

  return { token, refreshToken, expiresAt, profile, permissions, menuList, navLoaded, isLoggedIn, clearSession, restore, login, logout, refreshSession, hasPermission }
})
