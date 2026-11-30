<template>
	<view class="page">
		<view class="card">
			<view class="cardTitle">收款渠道</view>
			<view class="channelTabs flex align-center">
				<view class="channelTab" :class="{ active: type === 2 }" @tap="switchType(2)">支付宝</view>
				<view class="channelTab" :class="{ active: type === 1 }" @tap="switchType(1)">微信收款</view>
			</view>
		</view>

		<!-- 支付宝：姓名 + 账号 -->
		<view class="card" v-if="type === 2">
			<view class="cardTitle">支付宝收款信息</view>
			<view class="field">
				<view class="label">真实姓名</view>
				<input class="input" v-model="accountName" placeholder="请输入收款人姓名" />
			</view>
			<view class="field">
				<view class="label">支付宝账号</view>
				<input class="input" v-model="accountNumber" placeholder="请输入支付宝账号 / 手机号" />
			</view>
			<view class="hint">请确保信息准确，审核通过后将按此账户打款。</view>
		</view>

		<!-- 微信：仅收款码图片 -->
		<view class="card" v-else>
			<view class="cardTitle">微信收款信息</view>
			<view class="field">
				<view class="label">微信收款码</view>
				<view class="qrBox" @tap="chooseQrcode">
					<image v-if="qrcodeUrl" class="qrImg" :src="qrcodeUrl" mode="aspectFill"></image>
					<view v-else class="qrEmpty flex align-center justify-center">
						<view class="qrEmptyInner">
							<up-icon name="camera-fill" color="#4A8BB5" size="36"></up-icon>
							<text class="qrEmptyText">上传微信收款码</text>
							<text class="qrEmptySub">点击选择图片</text>
						</view>
					</view>
					<view v-if="qrcodeUrl" class="qrReplace">更换</view>
				</view>
			</view>
			<view class="hint">请上传清晰的微信收款码图片，审核通过后将扫码打款。</view>
		</view>

		<view class="submit" @tap="saveAccount">保存收款账户</view>
	</view>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad
	} from '@dcloudio/uni-app'
	import {
		uploadFilePath
	} from '@/common/upload.js'

	const {
		proxy
	} = getCurrentInstance()

	/** 1微信 2支付宝（与提现记录 accountType / SQL 一致） */
	const type = ref(2)
	const accountName = ref('')
	const accountNumber = ref('')
	const qrcodeUrl = ref('')
	const accountId = ref(null)
	const saving = ref(false)

	const isImageUrl = (v) => {
		const s = String(v || '')
		return /^https?:\/\//i.test(s) || s.indexOf('/upload/') === 0 || /\.(png|jpe?g|webp|gif)(\?|$)/i.test(s)
	}

	const loadAccount = () => {
		proxy.$http.getT('/app/withdrawalAccount/getUserWithdrawalAccount', {
			type: type.value
		}).then(res => {
			if (res.code == 0 && res.data) {
				accountId.value = res.data.id || null
				accountName.value = res.data.accountName || ''
				const num = res.data.accountNumber || ''
				if (type.value === 1) {
					qrcodeUrl.value = isImageUrl(num) ? num : ''
					accountNumber.value = ''
				} else {
					accountNumber.value = num
					qrcodeUrl.value = ''
				}
			} else {
				accountId.value = null
				accountName.value = ''
				accountNumber.value = ''
				qrcodeUrl.value = ''
			}
		}).catch(() => {
			accountId.value = null
			accountName.value = ''
			accountNumber.value = ''
			qrcodeUrl.value = ''
		})
	}

	const switchType = (t) => {
		if (type.value === t) return
		type.value = t
		loadAccount()
	}

	const chooseQrcode = () => {
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			sourceType: ['album', 'camera'],
			success: (res) => {
				const filePath = res.tempFilePaths && res.tempFilePaths[0]
				if (!filePath) return
				uni.showLoading({
					title: '上传中'
				})
				uploadFilePath(filePath).then((url) => {
					uni.hideLoading()
					qrcodeUrl.value = url
				}).catch((err) => {
					uni.hideLoading()
					uni.showToast({
						title: (err && err.message) || '上传失败',
						icon: 'none'
					})
				})
			}
		})
	}

	const saveAccount = () => {
		let name = (accountName.value || '').trim()
		let number = ''
		if (type.value === 1) {
			number = (qrcodeUrl.value || '').trim()
			if (!number) {
				uni.showToast({
					title: '请上传微信收款码',
					icon: 'none'
				})
				return
			}
			// 微信仅绑定收款码，姓名用占位便于后台识别
			name = name || '微信收款码'
		} else {
			if (!name) {
				uni.showToast({
					title: '请输入真实姓名',
					icon: 'none'
				})
				return
			}
			number = (accountNumber.value || '').trim()
			if (!number) {
				uni.showToast({
					title: '请输入支付宝账号',
					icon: 'none'
				})
				return
			}
		}
		if (saving.value) return
		saving.value = true
		uni.showLoading({
			title: '保存中'
		})
		const payload = {
			accountName: name,
			accountNumber: number,
			type: type.value
		}
		const req = accountId.value
			? proxy.$http.postJson('/app/withdrawalAccount/update', {
				...payload,
				id: accountId.value
			})
			: proxy.$http.postJson('/app/withdrawalAccount/save', payload)
		req.then(res => {
			uni.hideLoading()
			saving.value = false
			if (res.code == 0) {
				uni.showToast({
					title: '已保存',
					icon: 'success'
				})
				setTimeout(() => {
					uni.navigateBack()
				}, 500)
			} else {
				uni.showToast({
					title: res.msg || '保存失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.hideLoading()
			saving.value = false
			uni.showToast({
				title: '保存失败',
				icon: 'none'
			})
		})
	}

	onLoad((option) => {
		const t = option && option.type != null ? Number(option.type) : 2
		type.value = t === 1 ? 1 : 2
		loadAccount()
	})
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 24rpx 28rpx calc(48rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.card {
		background: #fff;
		border-radius: 24rpx;
		padding: 28rpx;
		margin-bottom: 24rpx;
	}

	.cardTitle {
		font-size: 30rpx;
		font-weight: 700;
		color: #1A2333;
		margin-bottom: 20rpx;
	}

	.channelTabs {
		gap: 40rpx;
	}

	.channelTab {
		position: relative;
		padding-bottom: 14rpx;
		font-size: 28rpx;
		color: #8A97A8;
	}

	.channelTab.active {
		color: #2F6F9E;
		font-weight: 650;
	}

	.channelTab.active::after {
		content: '';
		position: absolute;
		left: 50%;
		bottom: 0;
		width: 40rpx;
		height: 6rpx;
		margin-left: -20rpx;
		border-radius: 3rpx;
		background: #2F6F9E;
	}

	.field + .field {
		margin-top: 24rpx;
	}

	.label {
		font-size: 24rpx;
		color: #8A97A8;
		margin-bottom: 12rpx;
	}

	.input {
		height: 88rpx;
		padding: 0 24rpx;
		background: #EAF3F8;
		border-radius: 16rpx;
		font-size: 28rpx;
		color: #1A2333;
		box-sizing: border-box;
	}

	.qrBox {
		position: relative;
		width: 100%;
		height: 360rpx;
		border-radius: 20rpx;
		background: #EAF3F8;
		overflow: hidden;
		border: 2rpx dashed rgba(47, 111, 158, 0.28);
		box-sizing: border-box;
	}

	.qrImg {
		width: 100%;
		height: 100%;
	}

	.qrEmpty {
		width: 100%;
		height: 100%;
	}

	.qrEmptyInner {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 10rpx;
	}

	.qrEmptyText {
		font-size: 28rpx;
		color: #3D4B63;
		font-weight: 600;
	}

	.qrEmptySub {
		font-size: 22rpx;
		color: #8A97A8;
	}

	.qrReplace {
		position: absolute;
		right: 16rpx;
		bottom: 16rpx;
		padding: 8rpx 20rpx;
		border-radius: 999rpx;
		background: rgba(47, 111, 158, 0.92);
		color: #fff;
		font-size: 22rpx;
	}

	.hint {
		margin-top: 20rpx;
		font-size: 22rpx;
		color: #8A97A8;
		line-height: 1.5;
	}

	.submit {
		margin-top: 24rpx;
		height: 92rpx;
		border-radius: 46rpx;
		background: linear-gradient(135deg, #2F6F9E 0%, #4A8BB5 100%);
		color: #fff;
		font-size: 32rpx;
		font-weight: 700;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 12rpx 28rpx rgba(47, 111, 158, 0.3);
	}
</style>
