/**
 * 真实支付：零钱 / 微信 / 支付宝
 * 渠道策略：
 * - 普通浏览器 H5：零钱 + 支付宝
 * - 微信内置浏览器(公众号)：零钱 + 微信(JSAPI)（不开放支付宝，微信内无法跳转支付宝）
 * - 微信小程序：零钱 + 微信（不开放支付宝）
 * - APP：零钱 + 微信 + 支付宝
 */

const OA_OPENID_KEY = 'wxOpenId'
const OA_OAUTH_STATE = 'wx_oa_pay'

/** 是否在微信内置浏览器（公众号 H5） */
export function isWeixinBrowser() {
	// #ifdef H5
	try {
		return /MicroMessenger/i.test(navigator.userAgent || '')
	} catch (e) {
		return false
	}
	// #endif
	return false
}

/**
 * 是否开放微信支付
 * 小程序、APP、微信内置浏览器开放；普通 H5 不开放
 */
export function isWxPayEnabled() {
	// #ifdef MP-WEIXIN
	return true
	// #endif
	// #ifdef APP-PLUS
	return true
	// #endif
	// #ifdef H5
	return isWeixinBrowser()
	// #endif
	return false
}

/**
 * 是否开放支付宝
 * 微信小程序、微信内置浏览器不开放；普通 H5 / APP 开放
 */
export function isAliPayEnabled() {
	// #ifdef MP-WEIXIN
	return false
	// #endif
	// #ifdef H5
	// 微信内无法可靠跳转支付宝收银台
	if (isWeixinBrowser()) {
		return false
	}
	// #endif
	return true
}

/**
 * 微信场景：ma 小程序 / oa 公众号 / app / h5
 */
export function resolveWxScene() {
	// #ifdef MP-WEIXIN
	return 'ma'
	// #endif
	// #ifdef APP-PLUS
	return 'app'
	// #endif
	// #ifdef H5
	return isWeixinBrowser() ? 'oa' : 'h5'
	// #endif
	return 'h5'
}

export function resolveTradeType() {
	// #ifdef MP-WEIXIN
	return 'JSAPI'
	// #endif
	// #ifdef APP-PLUS
	return 'APP'
	// #endif
	// #ifdef H5
	// 公众号内走 JSAPI；普通浏览器仅支付宝/零钱，tradeType 给支付宝用 H5
	return isWeixinBrowser() ? 'JSAPI' : 'H5'
	// #endif
	return 'H5'
}

/**
 * 按渠道选择最终 tradeType
 */
export function resolveTradeTypeForChannel(channel) {
	const base = resolveTradeType()
	if (channel === 'ali') {
		if (base === 'APP') return 'APP'
		return 'H5'
	}
	if (channel === 'wallet') {
		return 'H5'
	}
	return base
}

export function channelOfPayType(type) {
	if (Number(type) === 0) return 'wallet'
	if (Number(type) === 1) return 'ali'
	return 'wx'
}

function matchPayChannel(item) {
	if (!item) return ''
	if (item.channel === 'wallet' || Number(item.type) === 0) return 'wallet'
	if (item.channel === 'ali' || Number(item.type) === 1) return 'ali'
	if (item.channel === 'wx' || Number(item.type) === 2) return 'wx'
	return ''
}

/**
 * 过滤支付方式列表
 * item 需含 type：0 零钱 / 1 支付宝 / 2 微信；或 channel：wallet|ali|wx
 */
export function filterPayOptions(list) {
	const src = Array.isArray(list) ? list : []
	const wxOk = isWxPayEnabled()
	const aliOk = isAliPayEnabled()
	return src.filter((item) => {
		const ch = matchPayChannel(item)
		if (ch === 'wx') return wxOk
		if (ch === 'ali') return aliOk
		return true
	})
}

/** ActionSheet 文案：按当前环境生成 */
export function payActionSheetItems() {
	const items = [{
		label: '零钱支付',
		type: 0
	}]
	if (isWxPayEnabled()) {
		items.push({
			label: '微信支付',
			type: 2
		})
	}
	if (isAliPayEnabled()) {
		items.push({
			label: '支付宝支付',
			type: 1
		})
	}
	return items
}

export function redirectUriOf(hashPath) {
	try {
		if (typeof location !== 'undefined' && location.origin) {
			return location.origin + '/#' + hashPath
		}
	} catch (e) {
		// ignore
	}
	return hashPath
}

function currentPageHref() {
	try {
		if (typeof location === 'undefined') return ''
		const hash = location.hash || ''
		const cleanHash = hash.replace(/([?&])code=[^&]*&?/g, '$1')
			.replace(/([?&])state=[^&]*&?/g, '$1')
			.replace(/[?&]$/, '')
		return location.origin + location.pathname + (cleanHash || '#/')
	} catch (e) {
		return ''
	}
}

function readOAuthCodeFromUrl() {
	// #ifdef H5
	try {
		const hash = location.hash || ''
		const qIdx = hash.indexOf('?')
		const query = qIdx >= 0 ? hash.slice(qIdx + 1) : (location.search || '').replace(/^\?/, '')
		const params = new URLSearchParams(query)
		if (params.get('state') !== OA_OAUTH_STATE) return ''
		return params.get('code') || ''
	} catch (e) {
		return ''
	}
	// #endif
	return ''
}

function clearOAuthCodeFromUrl() {
	// #ifdef H5
	try {
		const hash = location.hash || ''
		const qIdx = hash.indexOf('?')
		if (qIdx < 0) return
		const path = hash.slice(0, qIdx)
		const params = new URLSearchParams(hash.slice(qIdx + 1))
		params.delete('code')
		params.delete('state')
		const next = params.toString()
		history.replaceState(null, '', location.pathname + location.search + path + (next ? ('?' + next) : ''))
	} catch (e) {
		// ignore
	}
	// #endif
}

function redirectWxMpOauth(appId, redirectUri) {
	const url = 'https://open.weixin.qq.com/connect/oauth2/authorize'
		+ '?appid=' + encodeURIComponent(appId)
		+ '&redirect_uri=' + encodeURIComponent(redirectUri)
		+ '&response_type=code'
		+ '&scope=snsapi_base'
		+ '&state=' + encodeURIComponent(OA_OAUTH_STATE)
		+ '#wechat_redirect'
	window.location.href = url
}

/**
 * 获取微信支付所需 openId
 * - 小程序：uni.login → /wxLogin
 * - 公众号 H5：OAuth snsapi_base → /wxMpOauth
 */
export function ensureWxOpenId(http) {
	const scene = resolveWxScene()
	if (scene === 'oa') {
		const cached = uni.getStorageSync(OA_OPENID_KEY) || uni.getStorageSync('openId')
		if (cached && !readOAuthCodeFromUrl()) {
			return Promise.resolve(cached)
		}
		const code = readOAuthCodeFromUrl()
		if (code) {
			return http.getT('/app/base/auth/wxMpOauth?code=' + encodeURIComponent(code)).then(res => {
				clearOAuthCodeFromUrl()
				const openid = res.data && (res.data.openid || res.data.openId || res.data.wxOpenId)
				if (res.code == 0 && openid) {
					uni.setStorageSync(OA_OPENID_KEY, openid)
					return openid
				}
				return ''
			}).catch(() => {
				clearOAuthCodeFromUrl()
				return ''
			})
		}
		return http.getT('/app/base/auth/wxMpAppId').then(res => {
			const appId = res.data && (res.data.appId || res.data)
			if (res.code != 0 || !appId) {
				return ''
			}
			const redirectUri = currentPageHref() || redirectUriOf('/package/order/orderList')
			redirectWxMpOauth(String(appId), redirectUri)
			return new Promise(() => {})
		}).catch(() => '')
	}

	const cached = uni.getStorageSync('openId')
	if (cached) {
		return Promise.resolve(cached)
	}
	// #ifdef MP-WEIXIN
	return new Promise((resolve) => {
		uni.login({
			provider: 'weixin',
			success: (loginRes) => {
				if (!loginRes.code) {
					resolve('')
					return
				}
				http.getT('/app/base/auth/wxLogin?code=' + encodeURIComponent(loginRes.code)).then(res => {
					const openid = res.data && (res.data.openid || res.data.openId)
					if (res.code == 0 && openid) {
						uni.setStorageSync('openId', openid)
						if (res.data.loginVO && res.data.loginVO.token) {
							uni.setStorageSync('token', res.data.loginVO.token)
						}
						resolve(openid)
					} else {
						resolve('')
					}
				}).catch(() => resolve(''))
			},
			fail: () => resolve('')
		})
	})
	// #endif
	return Promise.resolve('')
}

function normalizePayPayload(payload) {
	if (payload == null) return null
	if (typeof payload === 'object') return payload
	if (typeof payload !== 'string') return payload
	const trimmed = payload.trim()
	if (!trimmed) return null
	if (trimmed.indexOf('<form') >= 0 || trimmed.indexOf('<FORM') >= 0) {
		return {
			__aliFormHtml: trimmed
		}
	}
	// 支付宝 APP 通常返回 orderString（非 JSON）
	if (trimmed.indexOf('alipay_sdk=') >= 0 || trimmed.indexOf('app_id=') === 0) {
		return {
			orderInfo: trimmed
		}
	}
	try {
		return JSON.parse(trimmed)
	} catch (e) {
		return {
			raw: trimmed
		}
	}
}

function submitAliFormHtml(html) {
	// #ifdef H5
	const div = document.createElement('div')
	div.innerHTML = html
	document.body.appendChild(div)
	const form = div.querySelector('form')
	if (form) {
		form.submit()
		return true
	}
	// #endif
	return false
}

function invokeWxJsBridgePay(payArgs) {
	return new Promise((resolve, reject) => {
		const run = () => {
			try {
				WeixinJSBridge.invoke('getBrandWCPayRequest', {
					appId: payArgs.appId || payArgs.appid,
					timeStamp: String(payArgs.timeStamp || payArgs.timestamp || ''),
					nonceStr: payArgs.nonceStr || payArgs.nonce_str,
					package: String(payArgs.packageValue || payArgs.package || '').indexOf('prepay_id=') === 0
						? (payArgs.packageValue || payArgs.package)
						: ('prepay_id=' + (payArgs.packageValue || payArgs.package || payArgs.prepayId || payArgs.prepay_id)),
					signType: payArgs.signType || payArgs.sign_type || 'MD5',
					paySign: payArgs.paySign || payArgs.sign
				}, (res) => {
					const msg = (res && (res.err_msg || res.errMsg)) || ''
					if (msg.indexOf(':ok') >= 0) {
						resolve({
							paid: false,
							waitNotify: true
						})
					} else {
						reject(new Error(msg || '微信支付取消或失败'))
					}
				})
			} catch (e) {
				reject(e || new Error('微信支付拉起失败'))
			}
		}
		if (typeof WeixinJSBridge === 'undefined') {
			if (typeof document !== 'undefined') {
				document.addEventListener('WeixinJSBridgeReady', run, false)
				setTimeout(() => {
					if (typeof WeixinJSBridge === 'undefined') {
						reject(new Error('请在微信内打开完成支付'))
					}
				}, 3000)
			} else {
				reject(new Error('请在微信内打开完成支付'))
			}
		} else {
			run()
		}
	})
}

export function launchChannelPay({
	channel,
	tradeType,
	payload
}) {
	if (channel === 'wx' && !isWxPayEnabled()) {
		return Promise.reject(new Error('当前环境不支持微信支付，请使用支付宝或零钱'))
	}
	if (channel === 'ali' && !isAliPayEnabled()) {
		return Promise.reject(new Error('当前环境不支持支付宝，请使用微信或零钱'))
	}
	if (channel === 'wallet') {
		return Promise.resolve({
			paid: true
		})
	}
	const data = normalizePayPayload(payload)
	if (!data) {
		return Promise.reject(new Error('支付参数为空'))
	}
	if (data.paid === true || data.channel === 'wallet') {
		return Promise.resolve({
			paid: true
		})
	}

	// 微信 JSAPI：小程序/APP 用 uni.requestPayment；公众号 H5 用 WeixinJSBridge
	if (channel === 'wx' && (tradeType === 'JSAPI' || tradeType === 'APP')) {
		const payArgs = data || {}
		const timeStamp = String(payArgs.timeStamp || payArgs.timestamp || '')
		const nonceStr = payArgs.nonceStr || payArgs.nonce_str
		const pkg = payArgs.packageValue || payArgs.package || payArgs.prepayId || payArgs.prepay_id
		const paySign = payArgs.paySign || payArgs.sign
		if (!timeStamp || !nonceStr || !pkg || !paySign) {
			return Promise.reject(new Error('微信支付参数不完整，请检查后台微信配置'))
		}
		// #ifdef H5
		if (isWeixinBrowser() && tradeType === 'JSAPI') {
			return invokeWxJsBridgePay(payArgs)
		}
		// #endif
		return new Promise((resolve, reject) => {
			uni.requestPayment({
				provider: 'wxpay',
				timeStamp,
				nonceStr,
				package: String(pkg).indexOf('prepay_id=') === 0 ? pkg : ('prepay_id=' + pkg),
				signType: payArgs.signType || payArgs.sign_type || 'MD5',
				paySign,
				success: () => resolve({
					paid: false,
					waitNotify: true
				}),
				fail: (err) => reject(err || new Error('微信支付取消或失败'))
			})
		})
	}

	// 微信 H5/MWEB（普通浏览器一般不开放；保留兜底）
	if (channel === 'wx') {
		const url = (data && (data.mwebUrl || data.mweb_url || data.h5Url || data.h5_url)) || ''
		if (url) {
			// #ifdef H5
			window.location.href = url
			// #endif
			// #ifndef H5
			uni.navigateTo({
				url: '/pages/webView/webView?url=' + encodeURIComponent(url)
			})
			// #endif
			return Promise.resolve({
				paid: false,
				waitNotify: true
			})
		}
		return Promise.reject(new Error('未获取到微信 H5 支付链接，请检查 pay_wx_h5_app_id 等配置'))
	}

	// 支付宝：form HTML / APP orderInfo
	if (channel === 'ali') {
		const formHtml = data.__aliFormHtml || (typeof payload === 'string' && payload.indexOf('<form') >= 0 ? payload : '')
		if (formHtml) {
			const ok = submitAliFormHtml(formHtml)
			if (!ok) {
				// #ifndef H5
				uni.setStorageSync('aliPayFormHtml', formHtml)
				uni.navigateTo({
					url: '/pages/webView/webView?aliPay=1'
				})
				// #endif
			}
			return Promise.resolve({
				paid: false,
				waitNotify: true
			})
		}
		const orderInfo = data.orderInfo || data.orderString || data.body
		if (orderInfo && tradeType === 'APP') {
			return new Promise((resolve, reject) => {
				uni.requestPayment({
					provider: 'alipay',
					orderInfo,
					success: () => resolve({
						paid: false,
						waitNotify: true
					}),
					fail: (err) => reject(err || new Error('支付宝支付取消或失败'))
				})
			})
		}
		return Promise.reject(new Error('未获取到支付宝支付参数，请检查 pay_ali_* 配置'))
	}

	return Promise.resolve({
		paid: false,
		waitNotify: true
	})
}

export function pollPayResult(http, orderId, times, payResultPath) {
	const max = times || 8
	const path = payResultPath || '/app/indent/payResult'
	const loop = (left) => {
		if (left <= 0) {
			return Promise.resolve(false)
		}
		return http.getT(path + '?orderId=' + orderId).then(res => {
			if (res.code == 0 && res.data && res.data.paid) {
				return true
			}
			return new Promise((resolve) => {
				setTimeout(() => resolve(loop(left - 1)), 1200)
			})
		}).catch(() => false)
	}
	return loop(max)
}

/**
 * 组装支付请求公共字段（渠道 / 交易类型 / 公众号场景 / 回跳）
 */
export function buildPayMeta(payType, redirectHashPath) {
	const channel = channelOfPayType(payType)
	const tradeType = channel === 'wallet' ? 'H5' : resolveTradeTypeForChannel(channel)
	const wxScene = channel === 'wx' ? resolveWxScene() : ''
	return {
		channel,
		tradeType,
		wxScene,
		redirectUri: redirectUriOf(redirectHashPath || '/package/order/orderList')
	}
}

/**
 * 统一：取 openId → 调业务下单接口 → 拉起渠道 → 轮询结果
 * createPayFn(openId) 需返回 Promise<payRes>，payRes.data 为 payload 或含 payPayload
 */
export function runPayFlow({
	http,
	payType,
	redirectHashPath,
	createPayFn,
	orderId,
	payResultPath,
	successTitle,
	pendingTitle
}) {
	const meta = buildPayMeta(payType, redirectHashPath)
	const execute = (openId) => {
		return createPayFn(openId || '', meta).then(payRes => {
			if (!payRes || payRes.code != 0) {
				uni.showToast({
					title: (payRes && payRes.msg) || '支付失败',
					icon: 'none'
				})
				return false
			}
			const payload = payRes.data && (payRes.data.payPayload != null ? payRes.data.payPayload : payRes.data)
			const oid = orderId || (payRes.data && (payRes.data.orderId || payRes.data.id))
			return launchChannelPay({
				channel: meta.channel,
				tradeType: meta.tradeType,
				payload
			}).then((result) => {
				if (result && result.paid) {
					return true
				}
				if (!oid) {
					return false
				}
				return pollPayResult(http, oid, 8, payResultPath)
			}).catch((err) => {
				uni.showToast({
					title: (err && (err.errMsg || err.message)) || '支付未完成',
					icon: 'none'
				})
				return false
			}).then((ok) => {
				uni.showToast({
					title: ok ? (successTitle || '支付成功') : (pendingTitle || '请完成支付后查看订单'),
					icon: ok ? 'success' : 'none'
				})
				return ok
			})
		})
	}

	if (meta.channel === 'wx' && meta.tradeType === 'JSAPI') {
		return ensureWxOpenId(http).then((openId) => {
			if (!openId) {
				uni.showToast({
					title: '请先完成微信授权',
					icon: 'none'
				})
				return false
			}
			return execute(openId)
		})
	}
	const openId = meta.channel === 'wx'
		? (uni.getStorageSync(OA_OPENID_KEY) || uni.getStorageSync('openId') || '')
		: (uni.getStorageSync('openId') || '')
	return execute(openId)
}
