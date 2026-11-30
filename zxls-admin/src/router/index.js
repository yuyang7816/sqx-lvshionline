import {
	createRouter,
	createWebHistory
} from 'vue-router'
import {
	useAuthStore
} from '@/stores/auth'
import {
	useAppStore
} from '@/stores/app'
import AdminLayout from '@/layouts/AdminLayout.vue'
import {
	protectedRoutes,
	whiteRoutes
} from '@/router/routes'
import { BRAND_ADMIN_SUFFIX } from '@/constants/brand'

function normalizeRedirect(target) {
	if (!target || typeof target !== 'string' || target.startsWith('/login')) {
		return '/dashboard'
	}
	return target
}

const routes = [
	...whiteRoutes,
	{
		path: '/',
		component: AdminLayout,
		redirect: '/dashboard',
		children: protectedRoutes,
	},
	{
		path: '/:pathMatch(.*)*',
		redirect: '/404',
	},
]

const router = createRouter({
	history: createWebHistory(import.meta.env.BASE_URL),
	routes,
})

router.beforeEach(async (to, from) => {
	const authStore = useAuthStore()
	const appStore = useAppStore()

	if (to.name !== 'login' && to.path !== from.path) {
		appStore.setRouteLoading(true)
	}

	if (to.name === 'login') {
		appStore.setRouteLoading(false)
		if (authStore.token && !authStore.isLoggedIn) {
			authStore.clearSession()
		}
		if (authStore.isLoggedIn) {
			try {
				if (!authStore.navLoaded) {
					await authStore.restore()
				}
			} catch {
				authStore.clearSession()
				return true
			}
			return normalizeRedirect(to.query.redirect)
		}
		return true
	}

	if (!authStore.isLoggedIn) {
		appStore.setRouteLoading(false)
		if (authStore.token) {
			authStore.clearSession()
		}
		return {
			path: '/login',
			query: {
				redirect: normalizeRedirect(to.fullPath)
			}
		}
	}

	// 已登录且菜单已就绪：跳过 restore，避免每次切页读缓存/打 nav 接口
	if (!authStore.navLoaded) {
		try {
			const restored = await authStore.restore()
			if (!restored) {
				appStore.setRouteLoading(false)
				return {
					path: '/login',
					query: {
						redirect: normalizeRedirect(to.fullPath)
					}
				}
			}
		} catch {
			authStore.clearSession()
			appStore.setRouteLoading(false)
			return {
				path: '/login',
				query: {
					redirect: normalizeRedirect(to.fullPath)
				}
			}
		}
	}

	if (to.meta?.permission && !authStore.hasPermission(to.meta.permission)) {
		const useRouteMenu = import.meta.env.VITE_USE_ROUTE_MENU !== 'false'
		if (!useRouteMenu) {
			return '/dashboard'
		}
	}
})

router.afterEach((to) => {
	useAppStore().setRouteLoading(false)
	document.title = `${to.meta?.title || '后台管理'} | ${BRAND_ADMIN_SUFFIX}`
})

export default router
