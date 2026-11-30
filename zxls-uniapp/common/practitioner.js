/**
 * 律师入驻状态 + App 端视角（用户端 / 律师端）
 * auditStatus: 0未申请 1审核中 2已通过 3已拒绝
 *
 * 身份与视角分离：
 * - isPractitioner()：是否已入驻通过（能力）
 * - isPractitionerMode()：当前是否处于律师端界面（需已入驻 + 主动选择）
 */
const STORAGE_KEY = 'practitionerStatus'
const VIEW_ROLE_KEY = 'appViewRole' // 'user' | 'practitioner'

const emptyStatus = () => ({
	auditStatus: 0,
	practitionerId: 0,
	name: '',
	avatar: '',
	professionalTitle: '',
	certified: false,
	rejectReason: ''
})

export function getPractitionerStatus() {
	try {
		const raw = uni.getStorageSync(STORAGE_KEY)
		if (!raw) return emptyStatus()
		return typeof raw === 'string' ? JSON.parse(raw) : raw
	} catch (e) {
		return emptyStatus()
	}
}

export function setPractitionerStatus(data = {}) {
	const next = {
		...getPractitionerStatus(),
		...data
	}
	uni.setStorageSync(STORAGE_KEY, next)
	return next
}

/** 是否已入驻审核通过（身份） */
export function isPractitioner() {
	return getPractitionerStatus().auditStatus === 2
}

/**
 * 当前 App 视角：user | practitioner
 * 未入驻通过时强制为 user；已通过且未设置偏好时默认 practitioner
 */
export function getAppViewRole() {
	if (!isPractitioner()) return 'user'
	const role = uni.getStorageSync(VIEW_ROLE_KEY)
	if (role === 'user') return 'user'
	return 'practitioner'
}

/**
 * 设置 App 视角。仅入驻通过后可切到 practitioner。
 * @returns {'user'|'practitioner'}
 */
export function setAppViewRole(role) {
	const next = role === 'practitioner' && isPractitioner() ? 'practitioner' : 'user'
	uni.setStorageSync(VIEW_ROLE_KEY, next)
	return next
}

/** 当前是否处于律师端界面（首页工作台 / 律师「我的」/ Tab） */
export function isPractitionerMode() {
	return getAppViewRole() === 'practitioner'
}

export function clearPractitionerStatus() {
	uni.removeStorageSync(STORAGE_KEY)
	uni.removeStorageSync(VIEW_ROLE_KEY)
}

/** 从服务端拉取入驻状态并写入本地缓存 */
export function fetchPractitionerStatus(http) {
	if (!http || !uni.getStorageSync('token')) {
		if (!isPractitioner()) {
			uni.setStorageSync(VIEW_ROLE_KEY, 'user')
		}
		return Promise.resolve(getPractitionerStatus())
	}
	return http.getT('/app/practitioner/myStatus').then(res => {
		if (res.code == 0 && res.data) {
			const d = res.data
			const next = setPractitionerStatus({
				auditStatus: d.auditStatus ?? 0,
				practitionerId: d.practitionerId ?? 0,
				name: d.name || '',
				avatar: d.avatar || '',
				professionalTitle: d.professionalTitle || '',
				certified: !!d.certified,
				rejectReason: d.rejectReason || ''
			})
			// 未通过时不允许停留在律师视角
			if (next.auditStatus !== 2) {
				uni.setStorageSync(VIEW_ROLE_KEY, 'user')
			} else if (!uni.getStorageSync(VIEW_ROLE_KEY)) {
				// 首次通过且无偏好：默认进律师端
				uni.setStorageSync(VIEW_ROLE_KEY, 'practitioner')
			}
			return next
		}
		return getPractitionerStatus()
	}).catch(() => getPractitionerStatus())
}
