<template>
	<view class="order-list-page safe-page-bottom">
		<!-- H5 已隐藏导航栏，勿使用 sticky 默认 44px 顶距 -->
		<up-sticky :customNavHeight="0">
			<view class="tabs">
				<up-tabs :activeStyle="activeStyle" :inactiveStyle="inactiveStyle" :list="tabs" @click="clickTab"
					:current="current" lineColor="#2F6F9E" :lineWidth="20" :lineHeight="3"></up-tabs>
			</view>
		</up-sticky>
		<view class="lists flex align-center justify-center">
			<view class="lists-box">
				<orderItem :item="item" v-for="(item,index) in list" :key="item.orderId || index"
					@refresh="loadList(true)" />
			</view>
		</view>
		<empty v-if="list.length == 0" contont="暂无订单" />
	</view>
</template>

<script setup>
	import empty from '@/components/empty/empty'
	import orderItem from '@/components/orderItem/orderItem'
	import {
		reactive,
		ref,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';

	const {
		proxy
	} = getCurrentInstance();

	const tabs = reactive([{
			name: '全部'
		},
		{
			name: '待付款'
		},
		{
			name: '待咨询'
		},
		{
			name: '待评价'
		},
		{
			name: '已完成'
		},
	]);
	const tabStatusMap = [null, 0, 1, 3, 4];
	const current = ref(0);
	const list = reactive([]);
	const page = ref(1);
	const pages = ref(1);
	const limit = ref(10);
	const inactiveStyle = ref({
		color: '#7F8B9C',
		fontWeight: '500'
	})
	const activeStyle = ref({
		color: '#1F2B3E',
		fontWeight: 'bold'
	})

	onLoad(option => {
		if (option.status !== undefined && option.status !== '') {
			const idx = Number(option.status) + 1;
			if (idx >= 1 && idx < tabs.length) {
				current.value = idx;
			}
		}
		loadList(true);
	});
	onShow(() => {
		loadList(true);
	});
	onPullDownRefresh(() => {
		loadList(true);
	});
	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1;
			loadList(false);
		}
	});

	const clickTab = (e) => {
		current.value = e.index;
		loadList(true);
	};

	const loadList = (reset) => {
		if (reset) {
			page.value = 1;
		}
		const data = {
			page: page.value,
			limit: limit.value
		};
		const orderStatus = tabStatusMap[current.value];
		if (orderStatus !== null && orderStatus !== undefined) {
			data.orderStatus = orderStatus;
		}
		proxy.$http.postJson('/app/indent/userPage', data).then(res => {
			uni.stopPullDownRefresh();
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1;
				const records = res.data.records || [];
				if (page.value === 1) {
					list.splice(0, list.length, ...records);
				} else {
					list.push(...records);
				}
			} else {
				list.splice(0, list.length);
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				});
			}
		}).catch(() => {
			uni.stopPullDownRefresh();
			list.splice(0, list.length);
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			});
		});
	};
</script>

<style lang="scss">
	.tabs {
		background: #FFFFFF;
		border-bottom: 1rpx solid #E9EEF5;
	}

	.order-list-page {
		min-height: 100vh;
		background: #EAF3F8;
	}

	.lists {
		width: 100%;
		height: auto;
		/* CSS sticky 仍占文档流，只需正常列表间距，勿再预留 tabs 高度 */
		padding: 20rpx 0 28rpx;

		.lists-box {
			width: 686rpx;
			height: 100%;
		}
	}
</style>
