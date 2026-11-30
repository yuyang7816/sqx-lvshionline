/**
 * 会员相关图片：一律从接口 / 数据库读取（sys_config + vip_rights.img）
 * 前端不写死 OSS URL。
 */
import {
	ref
} from 'vue'

export const vipBrandIcon = ref('')
export const vipBadgeIcon = ref('')
export const vipCardBg = ref('')

let loadingPromise = null

/**
 * 拉取 sys_config 中的会员品牌图并缓存。
 * @param {object} http 页面里的 proxy.$http
 */
export function ensureVipAssets(http) {
	if (!http) {
		return Promise.resolve({
			brandIcon: vipBrandIcon.value,
			badgeIcon: vipBadgeIcon.value,
			cardBg: vipCardBg.value
		})
	}
	if (vipBrandIcon.value || vipBadgeIcon.value || vipCardBg.value) {
		return Promise.resolve({
			brandIcon: vipBrandIcon.value,
			badgeIcon: vipBadgeIcon.value,
			cardBg: vipCardBg.value
		})
	}
	if (loadingPromise) return loadingPromise
	const request = typeof http.getT === 'function'
		? http.getT('/app/common/vipAssets')
		: http.get('/app/common/vipAssets')
	loadingPromise = request.then((res) => {
		if (res && res.code == 0 && res.data) {
			vipBrandIcon.value = (res.data.brandIcon || '').trim()
			vipBadgeIcon.value = (res.data.badgeIcon || '').trim()
			vipCardBg.value = (res.data.cardBg || '').trim()
		}
		return {
			brandIcon: vipBrandIcon.value,
			badgeIcon: vipBadgeIcon.value,
			cardBg: vipCardBg.value
		}
	}).catch(() => ({
		brandIcon: vipBrandIcon.value,
		badgeIcon: vipBadgeIcon.value,
		cardBg: vipCardBg.value
	})).finally(() => {
		loadingPromise = null
	})
	return loadingPromise
}
