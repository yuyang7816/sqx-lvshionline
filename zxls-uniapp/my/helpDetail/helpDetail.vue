<template>
	<view class="helpDetail">
		<view class="title">{{ title }}</view>
		<up-parse v-if="content" :content="content"></up-parse>
		<view v-else class="emptyTip">{{ loading ? '加载中...' : '暂无内容' }}</view>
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

	const {
		proxy
	} = getCurrentInstance()
	const title = ref('帮助详情')
	const content = ref('')
	const loading = ref(true)

	onLoad((option) => {
		const helpWordId = option.helpWordId || option.id
		if (!helpWordId) {
			loading.value = false
			content.value = '<p>未找到帮助内容</p>'
			return
		}
		proxy.$http.get('/app/help/article/info', {
			helpWordId
		}).then(res => {
			loading.value = false
			if (res.code == 0 && res.data) {
				title.value = res.data.title || '帮助详情'
				content.value = res.data.content || '<p>暂无内容</p>'
				uni.setNavigationBarTitle({
					title: title.value
				})
			} else {
				content.value = '<p>' + (res.msg || '加载失败') + '</p>'
			}
		}).catch(() => {
			loading.value = false
			content.value = '<p>加载失败，请稍后重试</p>'
		})
	})
</script>

<style lang="scss" scoped>
	.helpDetail {
		min-height: 100vh;
		background: #ffffff;
		padding: 32rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
	}

	.title {
		font-size: 36rpx;
		font-weight: bold;
		color: #333333;
		margin-bottom: 28rpx;
		line-height: 1.4;
	}

	.emptyTip {
		padding: 80rpx 0;
		text-align: center;
		color: #999999;
		font-size: 28rpx;
	}
</style>
