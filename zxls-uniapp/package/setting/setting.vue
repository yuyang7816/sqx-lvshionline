<template>
	<view class="page">
		<view class="lists flex align-center justify-center">
			<view class="lists-box">
				<view
					v-for="(item, index) in menuList"
					:key="item.key || index"
					@click="onMenuClick(item)"
					class="lists-box-i flex align-center justify-between"
					:class="{ 'lists-box-i-last': index === menuList.length - 1 }"
				>
					{{ item.label }}
					<up-icon name="arrow-right" color="#333333" size="14"></up-icon>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import {
		AGREEMENT_TYPE,
		openAgreement
	} from '@/common/agreements.js'
	import {
		getAppViewRole
	} from '@/common/practitioner.js'

	/** 与原型设置中心一致；协议正文仍走 sys_config */
	const buildMenu = () => {
		const isPro = getAppViewRole() === 'practitioner'
		const serviceType = isPro
			? AGREEMENT_TYPE.PRACTITIONER_SERVICE
			: AGREEMENT_TYPE.MEMBER_SERVICE
		return [{
				key: 'service',
				label: '服务协议',
				action: 'agreement',
				type: serviceType
			},
			{
				key: 'user',
				label: '用户协议',
				action: 'agreement',
				type: AGREEMENT_TYPE.USER_SERVICE
			},
			{
				key: 'privacy',
				label: '隐私政策',
				action: 'agreement',
				type: AGREEMENT_TYPE.PRIVACY
			},
			{
				key: 'about',
				label: '关于我们',
				action: 'nav',
				url: '/package/tools/about'
			},
			{
				key: 'logoff',
				label: '注销账号',
				action: 'nav',
				url: '/package/setting/logOff'
			},
			{
				key: 'logout',
				label: '退出登录',
				action: 'logout'
			}
		]
	}

	const menuList = ref(buildMenu())

	onShow(() => {
		menuList.value = buildMenu()
	})

	const goNav = (url) => {
		uni.navigateTo({
			url
		})
	}

	const outLogin = () => {
		uni.showModal({
			title: '提示',
			content: '确认退出登录吗？',
			complete: (ret) => {
				if (ret.confirm) {
					uni.removeStorageSync('token')
					uni.removeStorageSync('avatar')
					uni.removeStorageSync('openId')
					uni.removeStorageSync('unionId')
					uni.removeStorageSync('userName')
					uni.removeStorageSync('phone')
					uni.removeStorageSync('invitationCode')
					uni.removeStorageSync('sex')
					uni.removeStorageSync('userId')
					uni.removeStorageSync('weixinPhone')
					uni.removeStorageSync('msgCount')
					uni.removeStorageSync('practitionerStatus')
					uni.removeStorageSync('appViewRole')
					uni.showToast({
						title: '已退出'
					})
					setTimeout(() => {
						uni.reLaunch({
							url: '/pages/public/login'
						})
					}, 800)
				}
			}
		})
	}

	const onMenuClick = (item) => {
		if (!item) return
		if (item.action === 'agreement') {
			openAgreement(item.type, item.label)
			return
		}
		if (item.action === 'nav' && item.url) {
			goNav(item.url)
			return
		}
		if (item.action === 'logout') {
			outLogin()
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #F7F7F7;
	}

	.lists {
		width: 100%;
		margin-top: 20rpx;

		.lists-box {
			width: calc(686rpx - 60rpx);
			background-color: #ffffff;
			border-radius: 24rpx;
			padding: 0 30rpx;
		}

		.lists-box-i {
			color: #333333;
			font-size: 28rpx;
			padding: 30rpx 0;
			border-bottom: 1px solid #f5f5f5;
		}

		.lists-box-i-last {
			border-bottom: none;
		}
	}
</style>
