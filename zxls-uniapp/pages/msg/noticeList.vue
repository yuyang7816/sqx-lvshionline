<template>
	<view class="page">
		<view class="list" v-if="list.length">
			<view class="item" v-for="(item, index) in list" :key="item.id || index" @click="openItem(item)">
				<view class="row">
					<text class="title">{{ item.title || '系统通知' }}</text>
					<text class="time">{{ formatTime(item.createTime) }}</text>
				</view>
				<view class="content">{{ item.content || '' }}</view>
			</view>
		</view>
		<empty v-else contont="暂无系统通知" />
	</view>
</template>

<script setup>
	import empty from '@/components/empty/empty'
	import {
		reactive,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app'
	import {
		syncMsgTabBadge
	} from '@/common/tabBadge.js'
	import {
		isPractitionerMode
	} from '@/common/practitioner.js'
	const {
		proxy
	} = getCurrentInstance()
	const list = reactive([])
	const page = reactive({
		page: 1,
		limit: 10,
		pages: 1
	})

	const currentAudience = () => (isPractitionerMode() ? 'practitioner' : 'user')

	const formatTime = (t) => {
		if (!t) return ''
		const s = String(t)
		return s.length >= 16 ? s.slice(0, 16) : s
	}

	/** 进入列表即全部已读（仅当前端），无需逐条点 */
	const markAllRead = () => {
		return proxy.$http.postJson('/app/notice/read', {
			all: true,
			audience: currentAudience()
		}).catch(() => null).then(() => {
			syncMsgTabBadge(proxy.$http)
		})
	}

	const loadList = (reset) => {
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/pages/public/login'
			})
			return
		}
		if (reset) page.page = 1
		proxy.$http.postJson('/app/notice/page', {
			page: page.page,
			limit: page.limit,
			type: '系统通知',
			audience: currentAudience()
		}).then(res => {
			uni.stopPullDownRefresh()
			if (res.code === 0 && res.data) {
				page.pages = res.data.pages || 1
				const records = (res.data.records || []).map(r => ({
					...r,
					isRead: 1
				}))
				if (page.page === 1) list.splice(0, list.length, ...records)
				else list.push(...records)
			} else if (res.code !== 401 && page.page === 1) {
				list.splice(0, list.length)
			}
		}).catch(() => {
			uni.stopPullDownRefresh()
		})
	}

	const openItem = (item) => {
		if (item && item.url) {
			const url = String(item.url)
			if (url.indexOf('/pages/') === 0) {
				uni.switchTab({
					url,
					fail: () => uni.navigateTo({ url, fail: () => showContent(item) })
				})
				return
			}
			uni.navigateTo({
				url: item.dataId ? `${url}${url.indexOf('?') >= 0 ? '&' : '?'}id=${item.dataId}` : url,
				fail: () => showContent(item)
			})
			return
		}
		showContent(item)
	}

	const showContent = (item) => {
		uni.showModal({
			title: (item && item.title) || '系统通知',
			content: (item && item.content) || '暂无内容',
			showCancel: false
		})
	}

	onLoad(() => {
		markAllRead().finally(() => loadList(true))
	})
	onPullDownRefresh(() => {
		markAllRead().finally(() => loadList(true))
	})
	onReachBottom(() => {
		if (page.page < page.pages) {
			page.page += 1
			loadList(false)
		}
	})
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 24rpx 32rpx 48rpx;
	}

	.item {
		background: #fff;
		border-radius: 20rpx;
		padding: 28rpx 32rpx;
		margin-bottom: 20rpx;
	}

	.row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 12rpx;
	}

	.title {
		font-size: 30rpx;
		font-weight: 600;
		color: #1a1a2e;
		flex: 1;
		padding-right: 16rpx;
	}

	.time {
		font-size: 22rpx;
		color: #999;
		flex-shrink: 0;
	}

	.content {
		font-size: 26rpx;
		color: #666;
		line-height: 1.6;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
	}
</style>
