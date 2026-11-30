/**
 * 协议 type（对应 sys_config.param_key）。
 * 标题与正文一律由接口 / 管理端配置提供，前端不写死文案。
 */
export const AGREEMENT_TYPE = {
	USER_SERVICE: 'app_user_service_agreement',
	USER_PAYMENT: 'app_user_payment_agreement',
	MEMBER_SERVICE: 'app_member_service_agreement',
	MEMBER_CANCEL: 'app_member_cancel_agreement',
	PRIVACY: 'app_privacy_policy',
	INFORMED_CONSENT: 'app_informed_consent',
	PRACTITIONER_SERVICE: 'app_practitioner_service_agreement',
	USER_CANCEL: 'app_user_cancel_agreement'
}

/** 下单页需勾选的协议顺序 */
export const ORDER_AGREEMENT_TYPES = [
	AGREEMENT_TYPE.USER_SERVICE,
	AGREEMENT_TYPE.INFORMED_CONSENT,
	AGREEMENT_TYPE.PRIVACY
]

/** 登录页需勾选的协议顺序 */
export const LOGIN_AGREEMENT_TYPES = [
	AGREEMENT_TYPE.USER_SERVICE,
	AGREEMENT_TYPE.PRIVACY
]

export function agreementPageUrl(type, name = '') {
	const t = encodeURIComponent(type || '')
	if (name) {
		return `/package/setting/xieyi?name=${encodeURIComponent(name)}&type=${t}`
	}
	return `/package/setting/xieyi?type=${t}`
}

export function openAgreement(type, name = '') {
	if (!type) return
	uni.navigateTo({
		url: agreementPageUrl(type, name)
	})
}

/**
 * 拉取单个协议元信息（标题来自 sys_config.remark）
 */
export function fetchAgreementMeta(http, type) {
	return http.get('/app/common/type/' + type).then((res) => {
		if (res && res.code == 0 && res.data) {
			return {
				type: res.data.type || type,
				name: res.data.name || '协议'
			}
		}
		return {
			type,
			name: '协议'
		}
	}).catch(() => ({
		type,
		name: '协议'
	}))
}

/**
 * 按指定 type 列表拉取标题
 */
export function fetchAgreementMetas(http, types) {
	const list = Array.isArray(types) ? types : []
	return Promise.all(list.map((type) => fetchAgreementMeta(http, type)))
}

/**
 * 设置中心协议列表（不含关于我们）
 */
export function fetchAgreementList(http) {
	return http.get('/app/common/agreements').then((res) => {
		if (res && res.code == 0 && Array.isArray(res.data)) {
			return res.data.map((item) => ({
				type: item.type,
				name: item.name || '协议'
			})).filter((item) => !!item.type)
		}
		return []
	}).catch(() => [])
}

/** 展示用书名号标题 */
export function agreementTitle(name) {
	const n = (name || '协议').replace(/^《|》$/g, '')
	return `《${n}》`
}
