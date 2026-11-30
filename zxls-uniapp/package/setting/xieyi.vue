<template>
	<view class="xieyi">
		<up-parse v-if="content" :content="content"></up-parse>
		<view v-else class="emptyTip">协议内容加载中，若长时间空白请稍后重试</view>
	</view>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app'
	import { safeDecodeQuery } from '@/common/query.js'
	const content = ref('')
	const {
		proxy
	} = getCurrentInstance();
	const type = ref('');
	onLoad(option => {
		if (option.name) {
			uni.setNavigationBarTitle({
				title: safeDecodeQuery(option.name)
			})
		}
		if (option.type) {
			type.value = option.type;
			getXYFun();
		} else {
			content.value = '<p>暂无协议内容</p>'
		}
	});
	const getXYFun = () => {
		proxy.$http.get('/app/common/type/' + type.value).then(res => {
			if (res.code == 0 && res.data && res.data.value) {
				content.value = res.data.value
				if (res.data.name) {
					uni.setNavigationBarTitle({
						title: res.data.name
					})
				}
			} else {
				content.value = '<p>暂无协议内容，请稍后重试</p>'
			}
		}).catch(() => {
			content.value = '<p>协议加载失败，请稍后重试</p>'
		})
	};
</script>

<style lang="scss" scoped>
	page {
		background-color: #ffffff;
	}

	.xieyi {
		padding: 24rpx 32rpx 48rpx;
		font-size: 28rpx;
		line-height: 1.7;
		color: #333333;
	}

	.emptyTip {
		padding: 80rpx 24rpx;
		text-align: center;
		color: #999999;
		font-size: 28rpx;
	}
</style>
