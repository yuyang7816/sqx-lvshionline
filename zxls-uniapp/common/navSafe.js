/**
 * 自定义导航安全区（微信小程序胶囊 / 刘海 / 状态栏）
 * - MP-WEIXIN：按胶囊垂直居中算导航高度，并预留右侧胶囊宽度
 * - APP：使用系统 statusBarHeight
 * - H5：不展示自定义 navbar，高度一律按 0（避免 sticky / 占位多出空白）
 */

let cached = null

function readStatusBarHeight(sys) {
	const raw = Number(sys && sys.statusBarHeight)
	// 允许 0（H5）；缺省时不垫假高度，避免桌面 H5 顶部多出空白
	if (Number.isFinite(raw) && raw >= 0) return raw
	return 0
}

function safeSystemInfo() {
	try {
		return uni.getSystemInfoSync() || {}
	} catch (e) {
		return {}
	}
}

/** H5 不展示自定义导航栏（小程序 / App 才展示） */
export function shouldShowCustomNav() {
	// #ifdef H5
	return false
	// #endif
	// #ifndef H5
	return true
	// #endif
}

export function getCustomNavSafe(force = false) {
	if (cached && !force) return cached

	const sys = safeSystemInfo()
	const windowWidth = Number(sys.windowWidth) || 375

	// #ifdef H5
	cached = {
		statusBarHeight: 0,
		navBarHeight: 0,
		capsuleGapRight: 12,
		capsuleWidth: 0,
		capsuleHeight: 0,
		capsuleTop: 0,
		totalNavHeight: 0,
		contentMaxWidth: Math.max(180, windowWidth - 26),
		titleWidth: Math.max(120, windowWidth - 88),
		windowWidth,
		showCustomNav: false
	}
	return cached
	// #endif

	// #ifndef H5
	const statusBarHeight = readStatusBarHeight(sys)
	let navBarHeight = 44
	let capsuleGapRight = 12
	let capsuleWidth = 0
	let capsuleHeight = 32
	let capsuleTop = statusBarHeight

	// #ifdef MP-WEIXIN
	try {
		const menu = uni.getMenuButtonBoundingClientRect()
		if (menu && menu.width) {
			const gap = Math.max(0, menu.top - statusBarHeight)
			navBarHeight = Math.max(32, gap * 2 + menu.height)
			// 预留胶囊左缘到屏幕右侧的距离（含 8px 缓冲）
			capsuleGapRight = Math.max(12, windowWidth - menu.left + 8)
			capsuleWidth = menu.width
			capsuleHeight = menu.height
			capsuleTop = menu.top
		}
	} catch (e) {}
	// #endif

	// u-navbar left 槽自带约 13px 内边距，避免内容顶到胶囊
	const contentMaxWidth = Math.max(180, windowWidth - capsuleGapRight - 26)
	// 居中标题可用宽度（左右各留返回区 + 胶囊）
	const titleWidth = Math.max(120, windowWidth - capsuleGapRight - 88)

	cached = {
		statusBarHeight,
		navBarHeight,
		capsuleGapRight,
		capsuleWidth,
		capsuleHeight,
		capsuleTop,
		totalNavHeight: statusBarHeight + navBarHeight,
		contentMaxWidth,
		titleWidth,
		windowWidth,
		showCustomNav: true
	}
	return cached
	// #endif
}

/** 自定义导航 left 槽内容样式：宽度避开胶囊 */
export function buildNavContentStyle(extra = {}) {
	const nav = getCustomNavSafe()
	return {
		width: nav.contentMaxWidth + 'px',
		maxWidth: nav.contentMaxWidth + 'px',
		boxSizing: 'border-box',
		...extra
	}
}

/**
 * 全屏自定义顶栏（弹层覆盖原生导航时仍会露出微信胶囊）
 * 用于城市选择等 fullscreen popup
 */
export function buildFullscreenPageStyle(extra = {}) {
	const nav = getCustomNavSafe()
	return {
		paddingTop: nav.statusBarHeight + 'px',
		boxSizing: 'border-box',
		...extra
	}
}

/** 全屏顶栏行：高度对齐胶囊，右侧留白避开胶囊（弹层顶栏 H5 也需可用高度） */
export function buildFullscreenNavRowStyle(extra = {}) {
	const nav = getCustomNavSafe()
	return {
		height: Math.max(44, nav.navBarHeight) + 'px',
		paddingRight: Math.max(12, nav.capsuleGapRight) + 'px',
		boxSizing: 'border-box',
		...extra
	}
}
