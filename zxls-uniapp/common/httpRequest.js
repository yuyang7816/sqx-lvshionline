import config from './config';

const LOGIN_PAGE = '/pages/public/login';
let authRedirecting = false;

const isAuthError = (code, msg) => {
	if (code === 401) return true;
	const text = (msg || '').toString();
	return text.includes('token不能为空') || text.includes('token失效') || text.includes('请重新登录');
};

const friendlyAuthMessage = (msg) => {
	const text = (msg || '').toString();
	if (!text || text.includes('token不能为空') || text.includes('token失效')) {
		return '请先登录';
	}
	if (text.includes('用户信息失效')) {
		return '登录已过期，请重新登录';
	}
	return text;
};

const clearAuthStorage = () => {
	uni.removeStorageSync('token');
	uni.removeStorageSync('userId');
	uni.removeStorageSync('phone');
	uni.removeStorageSync('openId');
};

const goLoginOnce = (title) => {
	if (authRedirecting) return;
	authRedirecting = true;
	uni.showToast({
		title: title || '请先登录',
		icon: 'none'
	});
	const pages = getCurrentPages ? getCurrentPages() : [];
	const cur = pages && pages.length ? pages[pages.length - 1] : null;
	const route = cur && (cur.route || (cur.$page && cur.$page.fullPath)) || '';
	if (route && String(route).indexOf('pages/public/login') !== -1) {
		setTimeout(() => {
			authRedirecting = false;
		}, 800);
		return;
	}
	setTimeout(() => {
		uni.navigateTo({
			url: LOGIN_PAGE,
			complete: () => {
				setTimeout(() => {
					authRedirecting = false;
				}, 500);
			}
		});
	}, 300);
};

const handle401 = (hasToken, msg) => {
	const tip = friendlyAuthMessage(msg);
	if (hasToken) {
		clearAuthStorage();
	}
	goLoginOnce(tip);
};

const normalizeResult = (result, hasToken) => {
	const data = result && result.data ? result.data : {};
	if (isAuthError(data.code, data.msg)) {
		handle401(!!hasToken, data.msg);
		return {
			...data,
			msg: friendlyAuthMessage(data.msg)
		};
	}
	return data;
};

const sendRequest = (url, data, method, header, hasToken = true) => {
	return new Promise((succ, error) => {
		const token = hasToken ? uni.getStorageSync('token') : null;
		uni.request({
			url,
			data,
			method,
			header: {
				'content-type': header,
				// 用户端：后端 WxUtil.getToken / 支付等依赖此头
				clientType: '1',
				...(hasToken && {
					token
				})
			},
			success: (result) => {
				succ(normalizeResult(result, !!token));
			},
			fail: (e) => {
				error(e);
			}
		});
	});
};

export const post = (url, data, header = 'application/x-www-form-urlencoded') => {
	const fullUrl = config.APIHOST + url;
	return sendRequest(fullUrl, data, 'POST', header);
};

export const postT = (url, data, header = 'application/x-www-form-urlencoded') => {
	const fullUrl = config.APIHOST + url;
	return sendRequest(fullUrl, data, 'POST', header);
};

export const postJson = (url, data, header = 'application/json') => {
	const fullUrl = config.APIHOST + url;
	return sendRequest(fullUrl, data, 'POST', header);
};

export const getT = (url, data, header = 'application/x-www-form-urlencoded') => {
	const fullUrl = config.APIHOST + url;
	return sendRequest(fullUrl, data, 'GET', header);
};

export const get = (url, data, header = 'application/x-www-form-urlencoded') => {
	const fullUrl = config.APIHOST + url;
	return sendRequest(fullUrl, data, 'GET', header);
};
