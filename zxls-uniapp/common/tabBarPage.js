const TAB_BAR_PAGES = new Set([
	'pages/index/index',
	'pages/msg/msg',
	'pages/my/my'
])

function normalizeRoute(route) {
	return String(route || '').replace(/^\/+/, '').split('?')[0]
}

export function isCurrentTabBarPage() {
	const pages = getCurrentPages()
	if (!Array.isArray(pages) || !pages.length) {
		return false
	}
	const current = pages[pages.length - 1] || {}
	const route = normalizeRoute(
		current.route ||
		(current.$page && (current.$page.route || current.$page.fullPath)) ||
		current.__route__
	)
	return TAB_BAR_PAGES.has(route)
}
