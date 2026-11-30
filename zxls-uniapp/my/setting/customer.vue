<template>
	<view class="customer">
		<view class="card">
			<view class="tip">如需人工协助，可通过以下方式联系客服</view>
			<view class="btn" @click="callPhone" v-if="type === 1 && phone">拨打客服电话 {{ phone }}</view>
			<image class="qr" v-if="type === 2 && wxQrcodeUrl" :src="wxQrcodeUrl" mode="aspectFit" @click="previewQr(wxQrcodeUrl)"></image>
			<view class="qrLabel" v-if="type === 2 && wxQrcodeUrl">客服微信码</view>
			<image class="qr" v-if="type === 3 && wecomQrcodeUrl" :src="wecomQrcodeUrl" mode="aspectFit" @click="previewQr(wecomQrcodeUrl)"></image>
			<view class="qrLabel" v-if="type === 3 && wecomQrcodeUrl">企业微信码</view>
			<view class="empty" v-if="!hasContact">暂未配置客服联系方式</view>
			<view class="btn ghost" @click="goFeedback">意见反馈</view>
			<view class="btn ghost" @click="goHelp">帮助中心</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad
	} from '@dcloudio/uni-app'
	import config from '@/common/config.js'

	const {
		proxy
	} = getCurrentInstance()
	const type = ref(1)
	const phone = ref('')
	const wxQrcodeUrl = ref('')
	const wecomQrcodeUrl = ref('')

	const hasContact = computed(() => {
		if (type.value === 1) return !!phone.value
		if (type.value === 2) return !!wxQrcodeUrl.value
		if (type.value === 3) return !!wecomQrcodeUrl.value
		return false
	})

	const resolveAssetUrl = (url) => {
		if (!url) return ''
		const u = String(url).trim()
		if (!u) return ''
		if (/^(https?:)?\/\//i.test(u) || u.startsWith('data:')) return u
		const base = (config.APIHOST || '').replace(/\/$/, '')
		if (u.startsWith('/')) return base + u
		return base + '/' + u
	}

	onLoad(() => {
		phone.value = uni.getStorageSync('kefuPhone') || ''
		loadConfig()
	})

	const loadConfig = () => {
		proxy.$http.getT('/app/customerService/config').then(res => {
			if (res.code != 0 || !res.data) return
			const d = res.data
			type.value = Number(d.type) || 1
			if (d.phone) {
				phone.value = d.phone
				uni.setStorageSync('kefuPhone', d.phone)
			} else {
				phone.value = ''
			}
			wxQrcodeUrl.value = resolveAssetUrl(d.wxQrcodeUrl || '')
			wecomQrcodeUrl.value = resolveAssetUrl(d.wecomQrcodeUrl || '')
		}).catch(() => {})
	}

	const callPhone = () => {
		if (!phone.value) {
			uni.showToast({
				title: '暂未配置客服电话',
				icon: 'none'
			})
			return
		}
		uni.makePhoneCall({
			phoneNumber: String(phone.value).replace(/[^\d+]/g, '')
		})
	}

	const previewQr = (url) => {
		if (!url) return
		uni.previewImage({
			urls: [url],
			current: 0
		})
	}

	const goFeedback = () => {
		uni.navigateTo({
			url: '/my/feedback/feedback'
		})
	}

	const goHelp = () => {
		uni.navigateTo({
			url: '/my/feedbackIndex/feedbackIndex'
		})
	}
</script>

<style lang="scss" scoped>
	.customer {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 40rpx 32rpx calc(40rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.card {
		background: #ffffff;
		border-radius: 24rpx;
		padding: 48rpx 32rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.qr {
		width: 280rpx;
		height: 280rpx;
		margin: 24rpx 0 8rpx;
	}

	.qrLabel {
		color: #333333;
		font-size: 28rpx;
		margin-bottom: 12rpx;
	}

	.tip {
		color: #666666;
		font-size: 28rpx;
		text-align: center;
		line-height: 1.6;
		margin-bottom: 16rpx;
	}

	.empty {
		color: #999999;
		font-size: 26rpx;
		margin: 24rpx 0;
	}

	.btn {
		width: 100%;
		height: 88rpx;
		border-radius: 44rpx;
		background: #2F6F9E;
		color: #ffffff;
		font-size: 30rpx;
		font-weight: bold;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-top: 20rpx;
	}

	.btn.ghost {
		background: #F0F4FF;
		color: #2F6F9E;
		font-weight: 500;
	}
</style>
