<template>
	<view class="emptyWrap">
		<up-empty :mode="image" :text="contont">
		</up-empty>
	</view>
</template>

<script setup>
	defineProps({
		//内容
		contont: {
			type: String,
			default: '暂无数据'
		},
		//图片
		image: {
			type: String,
			default: 'list'
		}
	})
</script>

<style lang="scss">
	.emptyWrap {
		padding-top: 80rpx;
		padding-bottom: 40rpx;
	}
</style>
