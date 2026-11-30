/**
 * uview-plus 内置 http（luch-request）。
 * 本项目统一使用 common/httpPlugin（$http），不走此实例。
 * 微信小程序下加载 luch-request 会偶发
 * 「module dispatchRequest.js is not defined」，因此改为轻量占位，避免启动即 require。
 */
const noopInterceptor = {
	use() {
		return 0
	},
	eject() {}
}

const http = {
	config: {},
	interceptors: {
		request: noopInterceptor,
		response: noopInterceptor
	},
	setConfig(fn) {
		if (typeof fn === 'function') {
			this.config = fn(this.config || {}) || this.config
		}
		return this.config
	},
	request() {
		return Promise.reject(new Error('请使用 $http，勿使用 uni.$u.http'))
	},
	get() {
		return Promise.reject(new Error('请使用 $http，勿使用 uni.$u.http'))
	},
	post() {
		return Promise.reject(new Error('请使用 $http，勿使用 uni.$u.http'))
	},
	put() {
		return Promise.reject(new Error('请使用 $http，勿使用 uni.$u.http'))
	},
	delete() {
		return Promise.reject(new Error('请使用 $http，勿使用 uni.$u.http'))
	},
	upload() {
		return Promise.reject(new Error('请使用 $http，勿使用 uni.$u.http'))
	},
	download() {
		return Promise.reject(new Error('请使用 $http，勿使用 uni.$u.http'))
	}
}

export default http
