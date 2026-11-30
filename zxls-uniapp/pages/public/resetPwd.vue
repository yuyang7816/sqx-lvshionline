<template>
	<view class="login flex align-center justify-center">
		<!-- #ifndef H5 -->
		<up-navbar title="重置密码" safeAreaInsetTop :placeholder="false" :autoBack="true" bgColor="transparent"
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
			<view class="loginInp flex align-center justify-center">
				<view class="loginInp-box">
					<up-input style="height: 64rpx;" v-model="phone" maxlength="11" type="number" border="bottom"
						placeholder="请输入手机号" prefixIcon="/static/image/login/phone.png"></up-input>
				</view>
			</view>
			<view class="loginInp flex align-center justify-center">
				<view class="loginInp-box flex align-center" style="border-bottom: 0.5px solid #dadbde;">
					<up-input style="height: 64rpx;" v-model="code" border="bottom" placeholder="请输入验证码"
						prefixIcon="/static/image/login/password.png"></up-input>
					<view @click="getCode()" :class="timer?'activeCode':''" class="loginInpCode">
						{{text}}
					</view>
				</view>
			</view>
			<view class="loginInp flex align-center justify-center">
				<view class="loginInp-box">
					<up-input style="height: 64rpx;" type="password" v-model="password" border="bottom"
						placeholder="请输入新密码" prefixIcon="/static/image/login/password.png"></up-input>
				</view>
			</view>
			<view class="loginBtn flex align-center justify-center">
				<view @click="rustPwd()" class="loginBtn-box flex align-center justify-center">
					重置密码
				</view>
			</view>
		</view>

	</view>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance
	} from 'vue';
	import {
		BRAND_NAME,
		BRAND_TAGLINE,
		BRAND_LOGO
	} from '@/common/brand.js';
	import {
		getCustomNavSafe
	} from '@/common/navSafe.js';
	const {
		proxy
	} = getCurrentInstance();
	const navSafe = getCustomNavSafe()
	//手机号
	const phone = ref('');
	//密码
	const password = ref('');
	//验证码
	const code = ref('');
	//倒计时
	const countDown = ref(60);
	//倒计时定时器
	const timer = ref(null);
	const text = ref('获取验证码')
	//跳转
	const goNav = (url) => {
		uni.navigateTo({
			url: url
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
	//重置密码
	const rustPwd = () => {
		if (!phone.value) {
			uni.showToast({
				title: '请输入手机号',
				icon: 'none'
			})
			return
		}
		if (!validatePhone(phone.value)) {
			uni.showToast({
				title: '请输入正确的手机号',
				icon: 'none'
			});
			return
		};
		if (!code.value) {
			uni.showToast({
				title: '请输入验证码',
				icon: 'none'
			});
			return
		}
		if (!password.value) {
			uni.showToast({
				title: '请输入密码',
				icon: 'none'
			});
			return
		}
		let data = {
			phone: phone.value,
			code: code.value,
			password: password.value
		}
		uni.showLoading({
			title: '重置中...'
		})
		proxy.$http.postJson('/app/base/auth/resetPassword', data).then(res => {
			if (res.code == 0) {
				uni.hideLoading();
				uni.showToast({
					title: '已重置，请重新登录',
					icon: 'none'
				})
				setTimeout(() => {
					uni.navigateBack()
				}, 1000)
			} else {
				uni.hideLoading()
				uni.showToast({
					title: res.msg,
					icon: 'none'
				})
			}
		})
	};
</script>

<style lang="scss" scoped>
	page {
		background-color: #ffffff;
		overflow-x: hidden;
		width: 100%;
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
		padding: 0 30rpx 20rpx;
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
	}
</style>