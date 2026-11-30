/**
 * 邀请分享：链接、文案、海报保存（小程序 / App / H5）
 */
import config from '@/common/config.js'

const INVITE_KEYS = ['invite', 'invitationCode', 'superiorInvitationCode', 'inviterCode']

/** 读取可配置的 H5 落地页根地址（扫码注册依赖绝对链接） */
export function getShareH5Base() {
	const configured = (config.SHARE_H5_BASE || config.H5_BASE || '').replace(/\/$/, '')
	if (configured) return configured
	// #ifdef H5
	if (typeof window !== 'undefined' && window.location) {
		const {
			origin,
			pathname
		} = window.location
		// history 模式下去掉当前页 path，保留部署前缀（如 /h5）
		let prefix = ''
		const idx = pathname.indexOf('/pages/')
		if (idx > 0) prefix = pathname.slice(0, idx)
		else if (pathname.indexOf('/package/') > 0) prefix = pathname.slice(0, pathname.indexOf('/package/'))
		return (origin + prefix).replace(/\/$/, '')
	}
	// #endif
	return ''
}

/** 小程序内打开的邀请路径（注册页携带邀请码） */
export function buildMpInvitePath(code) {
	const c = encodeURIComponent(String(code || '').trim())
	return `/pages/public/login?invite=${c}`
}

/**
 * 扫码 / 外部分享用的邀请链接。
 * 优先绝对 H5 地址，保证微信/相机扫码可打开并注册绑定上级。
 */
export function buildInviteLink(code) {
	const path = buildMpInvitePath(code)
	const base = getShareH5Base()
	if (base) return `${base}${path}`
	return path
}

/** 普通页面（非邀请）的分享链接，仅路径或 H5 绝对地址 */
export function buildPageShareLink(pagePath) {
	const path = pagePath.startsWith('/') ? pagePath : `/${pagePath}`
	const base = getShareH5Base()
	if (base) return `${base}${path}`
	return path
}

export function buildInvitePromoText(code, link) {
	const c = String(code || '').trim()
	const url = link || buildInviteLink(c)
	// 对齐产品「文案推广」弹窗：提示语 + 邀请链接
	return `扫码下载填写邀请码\n${url}`
}

/** 从启动参数 / 页面参数写入 inviterCode，供注册登录绑定 */
export function captureInviteCode(source) {
	if (!source || typeof source !== 'object') return ''
	const query = source.query && typeof source.query === 'object' ? source.query : source
	let code = ''
	for (let i = 0; i < INVITE_KEYS.length; i++) {
		const key = INVITE_KEYS[i]
		if (query[key]) {
			code = String(query[key]).trim()
			break
		}
	}
	// 微信小程序扫普通二维码进入可能带 q=urlencode(fullUrl)
	if (!code && query.q) {
		try {
			const raw = decodeURIComponent(String(query.q))
			const m = raw.match(/[?&](?:invite|invitationCode|superiorInvitationCode)=([^&#]+)/)
			if (m && m[1]) code = decodeURIComponent(m[1]).trim()
		} catch (e) {}
	}
	if (code) {
		uni.setStorageSync('inviterCode', code)
	}
	return code
}

export function copyText(text, tip = '已复制') {
	const data = String(text || '')
	if (!data) {
		uni.showToast({
			title: '内容为空',
			icon: 'none'
		})
		return Promise.reject(new Error('empty'))
	}
	return new Promise((resolve, reject) => {
		uni.setClipboardData({
			data,
			success: () => {
				uni.showToast({
					title: tip,
					icon: 'none'
				})
				resolve()
			},
			fail: (err) => {
				uni.showToast({
					title: '复制失败',
					icon: 'none'
				})
				reject(err)
			}
		})
	})
}

/**
 * 将远程封面转为可绘制到 canvas 的本地源。
 * H5：经后端同源代理转 base64，规避 OSS CORS；App/小程序：downloadFile。
 * @param {string} remoteUrl sys_config 中的 OSS 地址（仅展示用）
 * @returns {Promise<string>} base64 或本地临时路径
 */
export function resolvePosterCoverSrc(remoteUrl) {
	const remote = String(remoteUrl || '').trim()
	// #ifdef H5
	return new Promise((resolve, reject) => {
		const token = uni.getStorageSync('token') || ''
		uni.request({
			url: `${config.APIHOST}/app/common/inviteFriendsCover`,
			method: 'GET',
			responseType: 'arraybuffer',
			header: token ? {
				token
			} : {},
			success: (res) => {
				if (!res || res.statusCode !== 200 || !res.data) {
					reject(new Error('cover proxy failed'))
					return
				}
				const contentType = (res.header && (res.header['Content-Type'] || res.header['content-type'])) ||
					'image/png'
				const base64 = uni.arrayBufferToBase64(res.data)
				resolve(`data:${String(contentType).split(';')[0]};base64,${base64}`)
			},
			fail: reject
		})
	})
	// #endif

	// #ifndef H5
	if (!remote) {
		return Promise.reject(new Error('empty cover'))
	}
	return new Promise((resolve, reject) => {
		uni.downloadFile({
			url: remote,
			success: (res) => {
				if (res.statusCode === 200 && res.tempFilePath) {
					resolve(res.tempFilePath)
				} else {
					reject(new Error('download cover failed'))
				}
			},
			fail: reject
		})
	})
	// #endif
}

/** 读取图片宽高（失败时返回空） */
export function getImageSize(src) {
	return new Promise((resolve) => {
		if (!src) {
			resolve({
				width: 0,
				height: 0
			})
			return
		}
		uni.getImageInfo({
			src,
			success: (res) => {
				resolve({
					width: Number(res.width) || 0,
					height: Number(res.height) || 0
				})
			},
			fail: () => {
				resolve({
					width: 0,
					height: 0
				})
			}
		})
	})
}

/**
 * 多端保存图片到相册（H5 触发下载；小程序/App 调系统相册）
 */
export function saveImageToAlbum(filePath) {
	if (!filePath) {
		return Promise.reject(new Error('no file'))
	}
	// #ifdef H5
	return new Promise((resolve, reject) => {
		try {
			const a = document.createElement('a')
			a.href = filePath
			a.download = `invite-poster-${Date.now()}.png`
			a.target = '_blank'
			document.body.appendChild(a)
			a.click()
			document.body.removeChild(a)
			uni.showToast({
				title: '已开始下载海报',
				icon: 'none'
			})
			resolve(filePath)
		} catch (e) {
			// 兜底：预览后长按保存
			uni.previewImage({
				urls: [filePath],
				current: filePath
			})
			uni.showToast({
				title: '请长按图片保存',
				icon: 'none'
			})
			resolve(filePath)
		}
	})
	// #endif

	// #ifndef H5
	return new Promise((resolve, reject) => {
		const doSave = () => {
			uni.saveImageToPhotosAlbum({
				filePath,
				success: () => {
					uni.showToast({
						title: '已保存到相册',
						icon: 'success'
					})
					resolve(filePath)
				},
				fail: (err) => {
					const msg = (err && (err.errMsg || err.message)) || ''
					if (/auth|authorize|权限|deny/i.test(msg)) {
						uni.showModal({
							title: '需要相册权限',
							content: '请允许访问相册后重试保存海报',
							confirmText: '去设置',
							success: (res) => {
								if (res.confirm) uni.openSetting({})
							}
						})
					} else {
						uni.showToast({
							title: '保存失败',
							icon: 'none'
						})
					}
					reject(err)
				}
			})
		}
		if (typeof uni.getSetting === 'function' && typeof uni.authorize === 'function') {
			uni.getSetting({
				success: (setRes) => {
					const ok = setRes.authSetting && setRes.authSetting['scope.writePhotosAlbum']
					if (ok === false) {
						uni.authorize({
							scope: 'scope.writePhotosAlbum',
							success: doSave,
							fail: () => {
								uni.showModal({
									title: '需要相册权限',
									content: '保存海报需要相册权限',
									confirmText: '去设置',
									success: (r) => {
										if (r.confirm) uni.openSetting({})
									}
								})
								reject(new Error('no auth'))
							}
						})
					} else {
						doSave()
					}
				},
				fail: doSave
			})
		} else {
			doSave()
		}
	})
	// #endif
}

export default {
	getShareH5Base,
	buildMpInvitePath,
	buildInviteLink,
	buildPageShareLink,
	buildInvitePromoText,
	captureInviteCode,
	resolvePosterCoverSrc,
	getImageSize,
	copyText,
	saveImageToAlbum
}
