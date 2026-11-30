<!-- 帮助中心 -->
<template>
	<view class="help-page">
		<view class="help-hero">
			<view class="help-hero-icon flex align-center justify-center">
				<up-icon name="question-circle" color="#FFFFFF" size="24"></up-icon>
			</view>
			<view class="help-hero-body">
				<text class="help-hero-title">帮助与反馈</text>
				<text class="help-hero-subtitle">查找常见问题，或将你的建议告诉我们</text>
			</view>
		</view>

		<view v-if="helpClassifyList.length" class="help-content">
			<view class="help-section-label">常见问题</view>
			<view v-for="(item, index) in helpClassifyList" :key="index" class="help-category"
				:class="{ 'help-category-open': item.parentId === 0 }">
				<view class="help-category-head flex align-center" @click="openList(item)">
					<view class="help-category-index flex align-center justify-center">
						<up-icon :name="index % 2 === 0 ? 'account' : 'file-text'" color="#2F6F9E" size="19"></up-icon>
					</view>
					<view class="help-category-main">
						<text class="help-category-title">{{ item.name }}</text>
						<text class="help-category-count">{{ item.articleList ? item.articleList.length : 0 }} 个常见问题</text>
					</view>
					<up-icon :name="item.parentId === 0 ? 'arrow-up' : 'arrow-down'"
						:color="item.parentId === 0 ? '#2F6F9E' : '#8190A1'" size="16"></up-icon>
				</view>
				<view v-if="item.parentId === 0" class="help-question-list">
					<view v-for="(problemItem, problemIndex) in item.articleList" :key="problemIndex"
						class="help-question flex align-center justify-between" hover-class="help-question-pressed"
						@click="onClick(problemItem)">
						<text>{{ problemItem.title }}</text>
						<up-icon name="arrow-right" color="#AAB5C2" size="14"></up-icon>
					</view>
				</view>
			</view>
		</view>

		<empty v-else contont="暂无帮助内容" />

		<view class="help-bottom">
			<!-- #ifdef MP-WEIXIN -->
			<button v-if="SelKeFu == 3" class="help-bottom-action flex align-center justify-center" open-type="contact">
				<up-icon name="chat" color="#2F6F9E" size="18"></up-icon>
				<text>联系客服</text>
			</button>
			<view v-else class="help-bottom-action flex align-center justify-center" @click="toFeedbackList">
				<up-icon name="chat" color="#2F6F9E" size="18"></up-icon>
				<text>联系客服</text>
			</view>
			<!-- #endif -->
			<!-- #ifndef MP-WEIXIN -->
			<view class="help-bottom-action flex align-center justify-center" @click="toFeedbackList">
				<up-icon name="chat" color="#2F6F9E" size="20"></up-icon>
				<text>联系客服</text>
			</view>
			<!-- #endif -->
			<view class="help-bottom-divider"></view>
			<view class="help-bottom-action flex align-center justify-center" @click="toFeedback">
			<up-icon name="edit-pen" color="#2F6F9E" size="18"></up-icon>
				<text>我要反馈</text>
			</view>
		</view>
	</view>
</template>

<script setup>
	import empty from '@/components/empty/empty'
	import {
		reactive,
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()
	const helpClassifyList = reactive([])
	const SelKeFu = ref('1')

	onLoad(() => {
		SelKeFu.value = uni.getStorageSync('SelKeFu')
		getList()
	})

	const openList = (item) => {
		item.parentId = item.parentId === 1 ? 0 : 1
	}

	const getList = () => {
		proxy.$http.get('/app/help/category/list').then(res => {
			if (res.code === 0) {
				helpClassifyList.splice(0, helpClassifyList.length, ...res.data.map(item => ({
					...item,
					parentId: 1,
					articleList: Array.isArray(item.articleList) ? item.articleList : []
				})))
			} else {
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
}

	const onClick = (item) => {
		uni.navigateTo({
			url: '/my/helpDetail/helpDetail?helpWordId=' + item.helpWordId
		})
	}

	const toFeedbackList = () => {
		let mode = uni.getStorageSync('SelKeFu')
		if (mode === '' || mode === undefined || mode === null) mode = '3'
		if (mode + '' === '1') {
			const phone = uni.getStorageSync('kefuPhone')
			if (!phone) return toCustomerService()
			uni.makePhoneCall({ phoneNumber: phone })
		} else if (mode + '' === '2') {
			const link = uni.getStorageSync('SelKeFuLink')
			if (!link) return toCustomerService()
			// #ifdef MP-WEIXIN
			wx.openCustomerServiceChat({
				extInfo: { url: link },
				corpId: uni.getStorageSync('kefuAppId')
			})
			// #endif
			// #ifdef H5
			window.location.href = link
			// #endif
			// #ifdef APP
			plus.runtime.openURL(link)
			// #endif
		} else {
			toCustomerService()
		}
	}

	const toCustomerService = () => {
		uni.navigateTo({ url: '/my/setting/customer' })
	}

	const toFeedback = () => {
		uni.navigateTo({ url: '/my/feedback/feedback' })
	}
</script>

<style lang="scss" scoped>
	.help-page {
		min-height: 100vh;
		background: #F3F6FA;
		padding-bottom: calc(136rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.help-hero {
		position: relative;
		display: flex;
		align-items: center;
		height: 288rpx;
		padding: 46rpx 40rpx 38rpx;
		box-sizing: border-box;
		background: #2F6F9E;
	}

	.help-hero-icon {
		width: 56rpx;
		height: 56rpx;
		position: absolute;
		top: 46rpx;
		left: 40rpx;
		margin-right: 0;
		border: 1rpx solid rgba(255, 255, 255, 0.32);
		border-radius: 10rpx;
		background: rgba(255, 255, 255, 0.14);
	}

	.help-hero-body { align-self: flex-end; }
	.help-hero-body text { display: block; }
	.help-hero-title { color: #FFFFFF; font-size: 36rpx; font-weight: 700; }
	.help-hero-subtitle { margin-top: 10rpx; color: rgba(255, 255, 255, 0.8); font-size: 24rpx; }

	.help-content { margin-top: 30rpx; padding: 0 32rpx; }
	.help-section-label { margin: 0 0 14rpx; color: #718095; font-size: 24rpx; font-weight: 600; }

	.help-category {
		margin-bottom: 18rpx;
		border: 1rpx solid #E4EAF1;
		border-radius: 8rpx;
		background: #FFFFFF;
		overflow: hidden;
	}

	.help-category-open { border-color: #BCD3E5; box-shadow: 0 8rpx 18rpx rgba(37, 75, 110, 0.06); }
	.help-category-head { min-height: 100rpx; padding: 0 22rpx; }
	.help-category-index { width: 48rpx; height: 48rpx; margin-right: 18rpx; border-radius: 6rpx; background: #EAF3F8; }
	.help-category-main { flex: 1; min-width: 0; }
	.help-category-main text { display: block; }
	.help-category-title { color: #263545; font-size: 30rpx; font-weight: 650; }
	.help-category-count { margin-top: 5rpx; color: #8A97A8; font-size: 22rpx; }

	.help-question-list { margin: 0 26rpx; border-top: 1rpx solid #E9EEF4; }
	.help-question { min-height: 92rpx; border-bottom: 1rpx solid #EDF1F5; }
	.help-question:last-child { border-bottom: none; }
	.help-question text { flex: 1; min-width: 0; padding-right: 20rpx; overflow: hidden; color: #526174; font-size: 27rpx; text-overflow: ellipsis; white-space: nowrap; }
	.help-question-pressed { background: #F6F9FC; }

	.help-bottom {
		position: fixed;
		z-index: 100;
		display: flex;
		align-items: center;
		left: 0;
		right: 0;
		bottom: 0;
		height: calc(106rpx + env(safe-area-inset-bottom));
		padding: 14rpx 32rpx calc(14rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		background: #FFFFFF;
		box-shadow: 0 -4rpx 14rpx rgba(32, 55, 82, 0.05);
	}

	.help-bottom::before {
		content: '';
		position: absolute;
		top: 14rpx;
		left: 32rpx;
		right: 32rpx;
		bottom: calc(14rpx + env(safe-area-inset-bottom));
		border: 1rpx solid #E2E9F0;
		border-radius: 6rpx;
		pointer-events: none;
	}

	.help-bottom-action { position: relative; z-index: 1; flex: 1; height: 78rpx; }
	.help-bottom-action text { margin-left: 12rpx; color: #2F6F9E; font-size: 28rpx; font-weight: 600; }
	.help-bottom-divider { position: relative; z-index: 1; width: 1rpx; height: 36rpx; background: #DDE5EC; }
</style>
