<template>
	<view>
		<web-view v-if="url" :src="url"></web-view>
	</view>
</template>

<script setup>
	import {
		ref
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app';
	const url = ref('');
	onLoad(option => {
		if (option && option.aliPay == 1) {
			const html = uni.getStorageSync('aliPayFormHtml')
			uni.removeStorageSync('aliPayFormHtml')
			if (html) {
				// 将支付宝 form 写入本地临时页再打开（非 H5 兜底）
				const blobUrl = 'data:text/html;charset=utf-8,' + encodeURIComponent(html)
				url.value = blobUrl
				return
			}
		}
		url.value = option && option.url ? decodeURIComponent(option.url) : ''
	});
</script>

<style>

</style>
