/**
 * 全端统一文件上传（用户端 / 律师端）
 * 与管理后台一致：POST {APIHOST}/alioss/upload，表单字段名 file
 */
import config from './config.js'

export function getUploadUrl() {
	const base = String(config.APIHOST || '').replace(/\/+$/, '')
	const path = config.UPLOAD_PATH || '/alioss/upload'
	return `${base}${path.startsWith('/') ? path : `/${path}`}`
}

export function parseUploadUrl(raw) {
	try {
		const body = typeof raw === 'string' ? JSON.parse(raw) : raw
		if (!body) return ''
		const data = body.data
		if (typeof data === 'string' && data) return data
		if (data && typeof data === 'object') {
			return data.path || data.url || data.fileUrl || data.relativePath || ''
		}
		return body.path || body.url || ''
	} catch (e) {
		return ''
	}
}

function authHeader() {
	return {
		token: uni.getStorageSync('token') || ''
	}
}

/** 本地临时路径上传，返回可访问 URL */
export function uploadFilePath(filePath) {
	return new Promise((resolve, reject) => {
		uni.uploadFile({
			url: getUploadUrl(),
			filePath,
			name: 'file',
			header: authHeader(),
			success: (res) => {
				const url = parseUploadUrl(res.data)
				if (url) {
					resolve(url)
					return
				}
				try {
					const body = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
					reject(new Error((body && body.msg) || '上传失败'))
				} catch (e) {
					reject(new Error('上传失败'))
				}
			},
			fail: reject
		})
	})
}

/** H5 blob / File 上传（聊天语音等） */
export function uploadBlobFile(blob, filename = 'file.bin') {
	const form = new FormData()
	form.append('file', blob, filename)
	return fetch(getUploadUrl(), {
		method: 'POST',
		headers: authHeader(),
		body: form
	}).then((res) => res.json()).then((body) => {
		const url = parseUploadUrl(body)
		if (url) return url
		throw new Error((body && body.msg) || '上传失败')
	})
}

/**
 * 上传本地路径；blob:/data: 先尝试 uni.uploadFile，失败再走 FormData
 */
export function uploadAny(filePath, fallbackName = 'image.jpg') {
	const path = String(filePath || '')
	const viaBlob = () => fetch(path)
		.then((res) => res.blob())
		.then((blob) => {
			const name = (blob.type && blob.type.indexOf('video') >= 0)
				? 'video.mp4'
				: fallbackName
			return uploadBlobFile(blob, name)
		})

	if (path.indexOf('blob:') === 0 || path.indexOf('data:') === 0) {
		return uploadFilePath(path).catch(() => viaBlob())
	}
	return uploadFilePath(path)
}
