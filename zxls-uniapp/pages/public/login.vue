<template>
	<view class="login flex align-center justify-center">
		<!-- #ifndef H5 -->
		<up-navbar title="登录" safeAreaInsetTop :placeholder="false" :autoBack="true" bgColor="transparent"
			:height="navSafe.navBarHeight" :titleWidth="navSafe.titleWidth + 'px'" leftIconColor="#303133">
		</up-navbar>
		<!-- #endif -->
		<view class="loginBg"></view>
		<view class="contonts">
			<view class="brandHero flex align-center justify-center">
				<image class="brandHero-mark" :src="BRAND_LOGO" mode="aspectFit"></image>
				<view class="brandHero-name">{{ BRAND_NAME }}</view>
				<view class="brandHero-tag">{{ BRAND_TAGLINE }}</view>
			</view>

			<!-- H5 / App：账号密码 + 验证码登录 -->
			<!-- #ifndef MP-WEIXIN -->
			<view class="loginTitle flex align-center">
				<view @click="setTabs(0)" class="loginTitle-i" :class="current==0?'active':''">
					密码登录
				</view>
				<up-line direction="col" margin="0 20rpx" color="#D6D6D6" length="26rpx"></up-line>
				<view @click="setTabs(1)" class="loginTitle-i" :class="current==1?'active':''">
					验证码登录
				</view>
			</view>
			<view class="loginInp flex align-center justify-center">
				<view class="loginInp-box">
					<up-input style="height: 64rpx;" v-model="phone" maxlength="11" type="number" border="bottom"
						placeholder="请输入手机号" prefixIcon="/static/image/login/phone.png"></up-input>
				</view>
			</view>
			<view v-if="current == 0" class="loginInp flex align-center justify-center">
				<view class="loginInp-box">
					<up-input style="height: 64rpx;" type="password" v-model="password" border="bottom"
						placeholder="请输入账号密码" prefixIcon="/static/image/login/password.png"></up-input>
				</view>
			</view>
			<view v-if="current == 1" class="loginInp flex align-center justify-center">
				<view class="loginInp-box flex align-center" style="border-bottom: 0.5px solid #dadbde;">
					<up-input style="height: 64rpx;" v-model="code" border="bottom" placeholder="请输入验证码"
						prefixIcon="/static/image/login/password.png"></up-input>
					<view @click="getCode()" :class="timer?'activeCode':''" class="loginInpCode">
						{{text}}
					</view>
				</view>
			</view>
			<view class="loginNo flex align-center justify-center">
				<view @click.stop="goNav('/pages/public/resetPwd')" class="loginNo-box flex align-center justify-end">
					忘记密码?
				</view>
			</view>
			<view class="loginBtn flex align-center justify-center">
				<view @click="login()" class="loginBtn-box flex align-center justify-center">
					登录
				</view>
			</view>
			<!-- #endif -->

			<!-- 微信小程序：同一按钮两步——先授权手机号，再点一次完成登录 -->
			<!-- #ifdef MP-WEIXIN -->
			<view class="loginBtn loginBtn-mp flex align-center justify-center">
				<button
					class="loginBtn-box loginBtn-native flex align-center justify-center"
					:open-type="check && !wxPhoneReady ? 'getPhoneNumber' : ''"
					@click="onWxOneClickTap"
					@getphonenumber="onWxAuthPhone"
				>
					微信一键登录
				</button>
			</view>
			<!-- #endif -->

			<!-- 协议（标题来自 sys_config） -->
			<view class="loginXy flex align-center justify-center">
				<view class="loginXy-box flex align-center justify-center">
					<up-checkbox activeColor="#2F6F9E" shape="circle" label="" name="agree" usedAlone
						v-model:checked="check">
					</up-checkbox>
					<view @click="check = !check" class="flex align-center">
						同意
						<template v-for="(item, index) in loginAgreements" :key="item.type">
							<text v-if="index > 0 && index === loginAgreements.length - 1">及</text>
							<text
								@click.stop.prevent="openAgreement(item.type, item.name)">{{ agreementTitle(item.name) }}</text>
						</template>
					</view>
				</view>
			</view>
		</view>

	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app'
	import {
		BRAND_NAME,
		BRAND_TAGLINE,
		BRAND_LOGO
	} from '@/common/brand.js';
	import {
		getCustomNavSafe
	} from '@/common/navSafe.js';
	import {
		LOGIN_AGREEMENT_TYPES,
		agreementTitle,
		fetchAgreementMetas,
		openAgreement
	} from '@/common/agreements.js'
	import {
		captureInviteCode
	} from '@/common/inviteShare.js'
	const {
		proxy
	} = getCurrentInstance();
	const navSafe = getCustomNavSafe()
	const loginAgreements = ref(LOGIN_AGREEMENT_TYPES.map((type) => ({
		type,
		name: '协议'
	})))
	const loginAgreeTip = computed(() => {
		const names = loginAgreements.value.map((item) => agreementTitle(item.name))
		if (names.length <= 1) return `请阅读并同意${names[0] || '协议'}`
		return `请阅读并同意${names.slice(0, -1).join('、')}与${names[names.length - 1]}`
	})
	onLoad((option) => {
		captureInviteCode(option || {})
		fetchAgreementMetas(proxy.$http, LOGIN_AGREEMENT_TYPES).then((list) => {
			if (list && list.length) loginAgreements.value = list
		})
	})
	//登录类型
	const current = ref(0);
	//手机号
	const phone = ref('');
	//密码
	const password = ref('');
	//是否选择协议
	const check = ref(false);
	/** 微信授权得到的手机号（点「允许」后写入，供下一步登录） */
	const wxBoundPhone = ref('');
	const wxOpenId = ref('');
	const wxPhoneReady = computed(() => !!wxBoundPhone.value);
	//验证码
	const code = ref('');
	//倒计时
	const countDown = ref(60);
	//倒计时定时器
	const timer = ref(null);
	const text = ref('获取验证码')
	//切换登录方式
	const setTabs = (index) => {
		current.value = index;
		//如果有定时器，清除定时器
		if (timer.value) {
			clearInterval(timer.value)
			timer.value = null;
			countDown.value = 60;
			text.value = '获取验证码'
		}
		password.value = ''
	}
	//跳转
	const goNav = (url) => {
		if (!url) return
		uni.navigateTo({
			url,
			fail: () => {
				uni.redirectTo({
					url,
					fail: () => {
						uni.reLaunch({ url })
					}
				})
			}
		})
	}
	//获取验证码
	const getCode = () => {
		if (timer.value) {
			return
		}
		if (phone.value == '') {
			uni.showToast({
				title: '请输入手机号',
				icon: 'none'
			})
			return
		}
		let data = {
			phone: phone.value,
			bizCode: 'common'
		}
		uni.showLoading({
			title: '获取验证码...'
		})
		proxy.$http.postJson('/app/base/verifyCode/sendPhoneCode', data).then(res => {
			if (res.code == 0) {
				uni.hideLoading()
				uni.showToast({
					title: '验证码已发送',
					icon: 'none'
				})
				timer.value = setInterval(() => {
					countDown.value--;
					if (countDown.value == 0) {
						clearInterval(timer.value)
						timer.value = null;
						countDown.value = 60;
						text.value = '获取验证码'
					} else {
						text.value = countDown.value + 's后重新获取'
					}
				}, 1000)
			} else {
				uni.hideLoading()
				uni.showToast({
					title: res.msg,
					icon: 'none'
				})
			}
		})

	}
	//登录
	const validatePhone = (phone) => {
		// 中国手机号码正则表达式
		const regex = /^1[3-9]\d{9}$/;
		return regex.test(phone);
	};
	const login = () => {
		if (!phone.value) {
			uni.showToast({
				title: '请输入手机号',
				icon: 'none'
			});
			return
		};

		if (!validatePhone(phone.value)) {
			uni.showToast({
				title: '请输入正确的手机号',
				icon: 'none'
			});
			return
		};
		//密码登录
		if (current.value == 0) {
			if (!password.value) {
				uni.showToast({
					title: '请输入密码',
					icon: 'none'
				});
				return
			}
		}
		//验证码登录
		if (current.value == 1) {
			if (!code.value) {
				uni.showToast({
					title: '请输入验证码',
					icon: 'none'
				});
				return
			}
		}
		if (!check.value) {
			uni.showToast({
				title: loginAgreeTip.value,
				icon: 'none'
			});
			return
		};
		if (current.value == 0) {
			passwordLogin();
		} else { //验证码登录
			codeLogin();
		}

	};
	//验证码登录
	const codeLogin = () => {
		let data = {
			phoneNo: phone.value,
			verifyCode: code.value,
			openId: uni.getStorageSync('openId'),
			superiorInvitationCode: uni.getStorageSync('inviterCode') || ''
		}
		uni.showLoading({
			title: '登录中...'
		})
		proxy.$http.postJson('/app/base/auth/phoneCodeLogin', data).then(res => {
			if (res.code == 0) {
				onLoginSuccess(res.data)
			} else {
				uni.hideLoading()
				uni.showToast({
					title: res.msg,
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.hideLoading()
			uni.showToast({
				title: '登录失败，请稍后重试',
				icon: 'none'
			})
		})
	};
	//密码登录
	const passwordLogin = () => {
		let data = {
			password: password.value,
			phoneNo: phone.value,
			openId: uni.getStorageSync('openId')
		}
		uni.showLoading({
			title: '登录中...'
		})
		proxy.$http.postJson('/app/base/auth/phonePasswordLogin', data).then(res => {
			if (res.code == 0) {
				onLoginSuccess(res.data)
			} else {
				uni.hideLoading()
				uni.showToast({
					title: res.msg,
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.hideLoading()
			uni.showToast({
				title: '登录失败，请稍后重试',
				icon: 'none'
			})
		});
	}
	/** 登录成功：落库并跳转首页（Tab） */
	const onLoginSuccess = (data) => {
		uni.hideLoading()
		uni.setStorageSync('token', data.token);
		uni.setStorageSync('userId', data.user.userId);
		uni.setStorageSync('phone', data.user.phone);
		uni.setStorageSync('userName', data.user.userName);
		uni.setStorageSync('invitationCode', data.user.invitationCode);
		uni.setStorageSync('avatar', data.user.avatar);
		uni.showToast({
			title: '登录成功'
		})
		setTimeout(() => {
			uni.switchTab({
				url: '/pages/index/index'
			})
		}, 800)
	}

	const ensureAgree = () => {
		if (check.value) return true
		uni.showToast({
			title: loginAgreeTip.value,
			icon: 'none'
		})
		return false
	}

	/**
	 * 同一「微信一键登录」按钮：
	 * - 未授权：open-type 拉起手机号授权
	 * - 已授权：再次点击执行登录
	 */
	const onWxOneClickTap = () => {
		// #ifdef MP-WEIXIN
		if (!ensureAgree()) return
		if (wxPhoneReady.value) {
			wxDoLogin()
		}
		// #endif
	}

	/**
	 * 第一次：用户点「允许」后，仅缓存手机号，提示再点一次按钮登录
	 */
	const onWxAuthPhone = (e) => {
		// #ifdef MP-WEIXIN
		if (!ensureAgree()) return
		const detail = (e && e.detail) || {}
		if (detail.errMsg && detail.errMsg.indexOf('ok') === -1) {
			uni.showToast({
				title: '需要点击允许才能授权手机号',
				icon: 'none'
			})
			return
		}
		const phoneCode = detail.code
		if (!phoneCode) {
			uni.showToast({
				title: '获取手机号失败，请升级微信后重试',
				icon: 'none'
			})
			return
		}
		uni.showLoading({
			title: '授权中...'
		})
		uni.login({
			provider: 'weixin',
			success: (loginRes) => {
				if (!loginRes.code) {
					uni.hideLoading()
					uni.showToast({
						title: '微信授权失败',
						icon: 'none'
					})
					return
				}
				proxy.$http.getT('/app/base/auth/wxLogin?code=' + encodeURIComponent(loginRes.code)).then((res) => {
					if (res.code != 0 || !res.data) {
						uni.hideLoading()
						uni.showToast({
							title: (res && res.msg) || '微信授权失败',
							icon: 'none'
						})
						return
					}
					const openId = res.data.openid || res.data.openId || ''
					if (!openId) {
						uni.hideLoading()
						uni.showToast({
							title: '获取微信身份失败',
							icon: 'none'
						})
						return
					}
					wxOpenId.value = openId
					uni.setStorageSync('openId', openId)
					const phoneUrl = '/app/base/auth/getWxUserPhoneNumber?code=' + encodeURIComponent(phoneCode) +
						'&openId=' + encodeURIComponent(openId)
					return proxy.$http.getT(phoneUrl)
				}).then((phoneRes) => {
					if (!phoneRes) return
					uni.hideLoading()
					if (phoneRes.code != 0 || !phoneRes.data) {
						uni.showToast({
							title: (phoneRes && phoneRes.msg) || '获取手机号失败',
							icon: 'none'
						})
						return
					}
					const phoneNo = phoneRes.data.purePhoneNumber || phoneRes.data.phoneNumber || ''
					if (!phoneNo) {
						uni.showToast({
							title: '未获取到手机号',
							icon: 'none'
						})
						return
					}
					wxBoundPhone.value = phoneNo
					uni.showToast({
						title: '授权成功，请再次点击微信一键登录',
						icon: 'none'
					})
				}).catch(() => {
					uni.hideLoading()
					uni.showToast({
						title: '授权失败',
						icon: 'none'
					})
				})
			},
			fail: () => {
				uni.hideLoading()
				uni.showToast({
					title: '微信授权失败',
					icon: 'none'
				})
			}
		})
		// #endif
	}

	/** 第二次点击：用已授权手机号完成登录/注册 */
	const wxDoLogin = () => {
		// #ifdef MP-WEIXIN
		if (!ensureAgree()) return
		if (!wxBoundPhone.value) {
			uni.showToast({
				title: '请先授权手机号',
				icon: 'none'
			})
			return
		}
		uni.showLoading({
			title: '登录中...'
		})
		uni.login({
			provider: 'weixin',
			success: (loginRes) => {
				if (!loginRes.code) {
					uni.hideLoading()
					uni.showToast({
						title: '微信登录失败',
						icon: 'none'
					})
					return
				}
				proxy.$http.getT('/app/base/auth/wxLogin?code=' + encodeURIComponent(loginRes.code)).then((res) => {
					if (res.code != 0 || !res.data) {
						uni.hideLoading()
						uni.showToast({
							title: (res && res.msg) || '微信登录失败',
							icon: 'none'
						})
						return
					}
					const openId = res.data.openid || res.data.openId || wxOpenId.value || ''
					if (openId) {
						wxOpenId.value = openId
						uni.setStorageSync('openId', openId)
					}
					if (res.data.loginVO && res.data.loginVO.token) {
						onLoginSuccess(res.data.loginVO)
						return
					}
					if (!openId) {
						uni.hideLoading()
						uni.showToast({
							title: '获取微信身份失败',
							icon: 'none'
						})
						return
					}
					return proxy.$http.postJson('/app/base/auth/wxJsRegister', {
						openId,
						phone: wxBoundPhone.value,
						superiorInvitationCode: uni.getStorageSync('inviterCode') || '',
						username: '',
						avatar: ''
					})
				}).then((regRes) => {
					if (!regRes) return
					if (regRes.code != 0 || !regRes.data || !regRes.data.token) {
						uni.hideLoading()
						uni.showToast({
							title: (regRes && regRes.msg) || '注册登录失败',
							icon: 'none'
						})
						return
					}
					onLoginSuccess(regRes.data)
				}).catch(() => {
					uni.hideLoading()
					uni.showToast({
						title: '登录失败',
						icon: 'none'
					})
				})
			},
			fail: () => {
				uni.hideLoading()
				uni.showToast({
					title: '微信登录失败',
					icon: 'none'
				})
			}
		})
		// #endif
	}
</script>

<style lang="scss" scoped>
	page {
		background-color: #ffffff;
		overflow-x: hidden;
		width: 100%;
	}

	.activeCode {
		background-color: #999999 !important;
	}

	.login {
		width: 100%;
		max-width: 100%;
		overflow-x: hidden;
		flex-direction: column;
		box-sizing: border-box;
	}

	.loginBg {
		width: 100%;
		height: 327rpx;
		background: #ffffff;
		position: relative;
		overflow: hidden;
	}

	.loginBg::before {
		content: '';
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to right, #8BB5CC 0%, #D4E6F0 49%, #C5D9E8 100%);
		z-index: 1;
	}

	.brandHero {
		width: 100%;
		padding: 0 30rpx 36rpx;
		margin-bottom: 12rpx;
		flex-direction: column;

		.brandHero-mark {
			width: 148rpx;
			height: 148rpx;
			border-radius: 36rpx;
			box-shadow: 0 12rpx 32rpx rgba(47, 111, 158, 0.2);
		}

		.brandHero-name {
			margin-top: 20rpx;
			font-size: 44rpx;
			font-weight: 600;
			letter-spacing: 6rpx;
			color: #1E4F73;
		}

		.brandHero-tag {
			margin-top: 8rpx;
			font-size: 24rpx;
			color: #4A8BB5;
			letter-spacing: 2rpx;
		}
	}

	.loginBg::after {
		content: "";
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to bottom, transparent, #ffffff);
		/* 垂直渐变，结束颜色为透明 */
		z-index: 2;
		/* 确保在水平渐变之上 */
	}

	.contonts {
		position: relative;
		margin-top: -100rpx;
		z-index: 3;
	}

	.loginTitle {
		width: calc(100% - 60rpx);
		padding: 0 30rpx;

		.loginTitle-i {
			color: #999999;
			font-size: 32rpx;
		}
	}

	.active {
		color: #333333 !important;
		font-weight: bold;
	}

	.loginInp {
		width: 100%;
		height: auto;
		margin-top: 70rpx;

		.loginInp-box {
			width: 686rpx;
		}

		.loginInpCode {
			background-color: #2F6F9E;
			color: #ffffff;
			padding: 8rpx 20rpx;
			border-radius: 24rpx;
			font-size: 24rpx;

		}
	}

	.loginNo {
		width: 100%;
		height: auto;
		margin-top: 26rpx;

		.loginNo-box {
			width: 686rpx;
			color: #999999;
			font-size: 26rpx;
		}
	}

	.loginBtn {
		width: 100%;
		height: auto;
		margin-top: 200rpx;

		.loginBtn-box {
			width: 646rpx;
			height: 92rpx;
			background-color: #2F6F9E;
			border-radius: 46rpx;
			color: #FFFFFF;
			font-size: 30rpx;
			font-weight: bold;
		}

		.loginBtn-native {
			padding: 0;
			margin: 0;
			line-height: 92rpx;
			border: none;

			&::after {
				border: none;
			}
		}
	}

	.loginBtn-mp {
		margin-top: 120rpx;
	}

	.loginXy {
		width: 100%;
		margin-top: 26rpx;

		.loginXy-box {
			width: 646rpx;
			font-size: 24rpx;
			color: #999999;

			text {
				color: #2F6F9E;
			}
		}
	}
</style>