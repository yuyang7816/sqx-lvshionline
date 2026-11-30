/**
 * 首页城市：定位优先 + 手动选择
 * 依赖后端 /app/map/reverseGeocode、/app/map/ipLocate、/app/region/cityList
 *
 * 失败 reason：
 * - auth_denied：用户拒绝定位权限
 * - locate_fail：系统定位失败（超时、GPS 关、H5 非安全域名等）
 * - geocode_fail：逆地理接口失败
 * - not_open：定位成功但该城未开城
 *
 * 说明：小程序隐私弹窗走平台默认，不在此手写 requirePrivacyAuthorize。
 */

const STORAGE_NAME = 'selectedCityName'
const STORAGE_CODE = 'selectedCityCode'
const STORAGE_SOURCE = 'citySelectSource' // manual | locate | hot | ip

export function getCachedCity() {
	const cityName = uni.getStorageSync(STORAGE_NAME) || ''
	const cityCode = uni.getStorageSync(STORAGE_CODE) || ''
	const source = uni.getStorageSync(STORAGE_SOURCE) || ''
	return { cityName, cityCode, source }
}

export function saveCity(city, source) {
	const cityName = withCitySuffix((city && (city.cityName || city.name)) || '')
	const cityCode = (city && city.cityCode) || ''
	uni.setStorageSync(STORAGE_NAME, cityName)
	uni.setStorageSync(STORAGE_CODE, cityCode)
	uni.setStorageSync(STORAGE_SOURCE, source || '')
	return { cityName, cityCode, source }
}

/** 展示用：普通城市补「市」；已有盟/州/地区等后缀的不重复加 */
export function withCitySuffix(name) {
	const n = String(name || '').trim()
	if (!n) return ''
	if (/(特别行政区|自治区|自治州|地区|盟|市|县|旗)$/.test(n)) return n
	return n + '市'
}

export function normalizeCityName(name) {
	return String(name || '')
		.trim()
		.replace(/(特别行政区|自治区|自治州|地区|盟|市|县|旗)$/g, '')
}

/**
 * 将逆地理城市名匹配到开城列表
 */
export function matchCityInList(cities, locatedName) {
	if (!Array.isArray(cities) || !cities.length || !locatedName) return null
	const raw = String(locatedName).trim()
	const norm = normalizeCityName(raw)
	const exact = cities.find((c) => {
		const n = c.cityName || c.name || ''
		return n === raw || normalizeCityName(n) === norm
	})
	if (exact) return exact
	const fuzzy = cities.find((c) => {
		const n = normalizeCityName(c.cityName || c.name || '')
		return n && (norm.indexOf(n) !== -1 || n.indexOf(norm) !== -1)
	})
	return fuzzy || null
}

export function pickHotCity(cities) {
	if (!Array.isArray(cities) || !cities.length) return null
	return cities.find((c) => c.hot == 1 || c.hot === true) || cities[0]
}

function isAuthFailMsg(msg) {
	return /auth|authorize|denied|permission|权限|拒绝|privacy|隐私/i.test(String(msg || ''))
}

function shortErrMsg(msg) {
	return String(msg || '')
		.replace(/^getLocation:fail[:\s]*/i, '')
		.replace(/^getFuzzyLocation:fail[:\s]*/i, '')
		.trim()
		.slice(0, 28)
}

function isWebH5() {
	try {
		const info = uni.getSystemInfoSync() || {}
		if (info.uniPlatform === 'web') return true
	} catch (e) {}
	return typeof window !== 'undefined' && typeof document !== 'undefined'
}

/** H5 非安全上下文（非 https / 非 localhost）时浏览器会禁定位 */
function h5InsecureHint() {
	if (!isWebH5()) return ''
	try {
		if (typeof window !== 'undefined' && window.isSecureContext === false) {
			return '请使用 https 或 localhost 访问'
		}
	} catch (e) {}
	return ''
}

/**
 * 仅小程序：曾明确拒绝位置权限时提示去设置。
 * H5 无此能力，交给浏览器默认弹窗。
 */
export function ensureLocationAuth() {
	return new Promise((resolve) => {
		if (isWebH5() || typeof uni.getSetting !== 'function') {
			resolve({ ok: true })
			return
		}
		uni.getSetting({
			success: (setRes) => {
				const status = setRes.authSetting && setRes.authSetting['scope.userLocation']
				if (status === false) {
					resolve({ ok: false, reason: 'auth_denied' })
					return
				}
				resolve({ ok: true })
			},
			fail: () => resolve({ ok: true })
		})
	})
}

export function promptOpenLocationSetting() {
	return new Promise((resolve) => {
		if (isWebH5() || typeof uni.openSetting !== 'function') {
			resolve(false)
			return
		}
		uni.showModal({
			title: '需要定位权限',
			content: '请允许访问位置信息，以便匹配您所在城市的律师',
			confirmText: '去设置',
			cancelText: '取消',
			success: (res) => {
				if (res.confirm) {
					uni.openSetting({
						success: (s) => {
							resolve(!!(s.authSetting && s.authSetting['scope.userLocation']))
						},
						fail: () => resolve(false)
					})
				} else {
					resolve(false)
				}
			},
			fail: () => resolve(false)
		})
	})
}

function getDeviceLocation() {
	return new Promise((resolve) => {
		const insecure = h5InsecureHint()
		if (insecure) {
			resolve({ ok: false, reason: 'locate_fail', message: insecure })
			return
		}
		uni.getLocation({
			type: 'gcj02',
			success: (loc) => {
				if (loc == null || loc.latitude == null || loc.longitude == null) {
					resolve({ ok: false, reason: 'locate_fail', message: 'empty coords' })
					return
				}
				resolve({ ok: true, latitude: loc.latitude, longitude: loc.longitude })
			},
			fail: (err) => {
				const msg = (err && (err.errMsg || err.message)) || ''
				resolve({
					ok: false,
					reason: isAuthFailMsg(msg) ? 'auth_denied' : 'locate_fail',
					message: msg || h5InsecureHint() || 'getLocation fail'
				})
			}
		})
	})
}

async function reverseAndMatch(http, cities, lat, lng) {
	try {
		const res = await http.getT(
			'/app/map/reverseGeocode?lat=' + encodeURIComponent(lat) + '&lng=' + encodeURIComponent(lng)
		)
		if (res.code != 0 || !res.data) {
			return { city: null, source: null, locatedName: '', reason: 'geocode_fail' }
		}
		const locatedName = res.data.city || res.data.district || res.data.province || ''
		if (!locatedName) {
			return { city: null, source: null, locatedName: '', reason: 'geocode_fail' }
		}
		const matched = matchCityInList(cities, locatedName)
		if (matched) {
			return { city: matched, source: 'locate', locatedName, reason: null }
		}
		return { city: null, source: 'locate', locatedName, reason: 'not_open' }
	} catch (e) {
		return { city: null, source: null, locatedName: '', reason: 'geocode_fail' }
	}
}

/** GPS 失败时：后端按请求 IP 估城市（H5 常用兜底） */
async function locateByIpFallback(http, cities) {
	try {
		const res = await http.getT('/app/map/ipLocate')
		if (res.code != 0 || !res.data) return null
		const locatedName = res.data.city || res.data.district || res.data.province || ''
		if (!locatedName) return null
		const matched = matchCityInList(cities, locatedName)
		if (matched) {
			return { city: matched, source: 'ip', locatedName, reason: null }
		}
		return { city: null, source: 'ip', locatedName, reason: 'not_open' }
	} catch (e) {
		return null
	}
}

/**
 * getLocation（平台默认权限/隐私弹窗）→ 逆地理 → IP 兜底 → 匹配开城
 * @param {object} http proxy.$http
 * @param {array} cities 开城列表
 * @param {{promptAuth?:boolean}} options 仅小程序：权限被拒时可引导去设置
 */
export async function locateAndMatchCity(http, cities, options = {}) {
	const promptAuth = !!(options && options.promptAuth)

	let auth = await ensureLocationAuth()
	if (!auth.ok && auth.reason === 'auth_denied' && promptAuth) {
		const opened = await promptOpenLocationSetting()
		if (opened) auth = { ok: true }
	}
	if (!auth.ok) {
		return { city: null, source: null, locatedName: '', reason: 'auth_denied' }
	}

	let loc = await getDeviceLocation()
	if (!loc.ok && loc.reason === 'auth_denied' && promptAuth) {
		const opened = await promptOpenLocationSetting()
		if (opened) loc = await getDeviceLocation()
	}

	if (loc.ok) {
		const matched = await reverseAndMatch(http, cities, loc.latitude, loc.longitude)
		if (matched && (matched.city || matched.reason === 'not_open')) {
			return matched
		}
	}

	const ipResult = await locateByIpFallback(http, cities)
	if (ipResult && (ipResult.city || ipResult.reason === 'not_open')) {
		return ipResult
	}

	if (loc.ok) {
		return { city: null, source: null, locatedName: '', reason: 'geocode_fail' }
	}
	return {
		city: null,
		source: null,
		locatedName: '',
		reason: loc.reason || 'locate_fail',
		message: loc.message || ''
	}
}

/** 根据 reason 生成提示文案 */
export function locateHintByReason(reason, locatedName, message) {
	switch (reason) {
		case 'auth_denied':
			return '未开启定位权限，已使用默认城市'
		case 'geocode_fail':
			return '地址解析失败，已使用默认城市'
		case 'not_open':
			return '定位到「' + withCitySuffix(locatedName || '') + '」暂未开城'
		case 'locate_fail':
		default: {
			const tip = shortErrMsg(message)
			return tip ? ('定位失败：' + tip) : '定位失败，已使用默认城市'
		}
	}
}
