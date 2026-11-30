<template>
	<view class="safe-page-bottom">
		<!-- #ifndef H5 -->
		<up-navbar :bgColor="bgColor" :border="false" placeholder :autoBack="false" :safeAreaInsetTop="true"
			:height="navSafe.navBarHeight" :titleWidth="0" leftIcon="">
			<template #left>
				<view class="nav-capsule-safe flex align-center" :style="navContentStyle">
					<view @click="backFun" class="topLieft flex align-center justify-center">
						<view class="topLieft-icon">
							<up-icon name="arrow-left" color="#333333" size="20"></up-icon>
						</view>
					</view>
					<view class="topCenter">
						<up-search color="#333333" searchIconColor="#666666" placeholderColor="#AAAAAA"
							bgColor="#F0F2F5" :showAction="true" actionText="搜索" :animation="false"
							placeholder="搜索律师" v-model="keyword" @search="onSearch" @custom="onSearch"
							@clear="onClear"></up-search>
					</view>
				</view>
			</template>
		</up-navbar>
		<!-- #endif -->
		<!-- #ifdef H5 -->
		<view class="h5NavTools flex align-center" :style="{ backgroundColor: bgColor }">
			<view class="topCenter h5NavTools-search">
				<up-search color="#333333" searchIconColor="#666666" placeholderColor="#AAAAAA"
					bgColor="#F0F2F5" :showAction="true" actionText="搜索" :animation="false"
					placeholder="搜索律师" v-model="keyword" @search="onSearch" @custom="onSearch"
					@clear="onClear"></up-search>
			</view>
		</view>
		<!-- #endif -->
		<up-sticky :customNavHeight="navSafe.totalNavHeight" bgColor="#EAF3F8">
			<view class="filter">
				<filterComp @setSelectComment="setSelectComment" @setSelectPrice="setSelectPrice"
					@setSelectList="setSelectList" @setRecommend="setRecommend" :troubleIds="troubleIds" />
			</view>
		</up-sticky>
		<view style="margin-top: 20rpx;">
			<listItem @tap="goNav('/package/Info/Info?id='+item.id)" :item="item" v-for="(item,index) in list"
				:key="index" />
		</view>

		<up-loadmore v-if="list.length>0" :status="status" />
		<empty v-if="list.length == 0" contont="暂无相关律师" />
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import filterComp from '@/components/filterComp/filterComp'
	import listItem from '@/components/listItem/listItem'
	import empty from '@/components/empty/empty'
	import {
		getCustomNavSafe,
		buildNavContentStyle
	} from '@/common/navSafe.js'

	const navSafe = getCustomNavSafe()
	const navContentStyle = buildNavContentStyle()
	const bgColor = ref('#ffffff');
	const keyword = ref('');
	const {
		proxy
	} = getCurrentInstance();

	const list = reactive([]);
	const page = ref(1);
	const pages = ref(1);
	const limit = ref(10);
	const status = ref('loadmore');
	const troubleIds = reactive([]); //当前选中的法律分类
	const isPriceOrComment = ref(-1); //1:价格 2:评价
	const priceOrCommentValue = ref('');
	onLoad(option => {
		if (option.keyword) {
			keyword.value = decodeURIComponent(option.keyword)
		}
		doctorList();
	});
	onPullDownRefresh(() => {
		page.value = 1
		doctorList();
	});
	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1
			doctorList();
		}
	});
	const onSearch = () => {
		page.value = 1
		doctorList();
	};
	const onClear = () => {
		keyword.value = ''
		page.value = 1
		doctorList();
	};
	//评价排序回调
	const setSelectComment = (data) => {
		isPriceOrComment.value = data ? 2 : -1
		priceOrCommentValue.value = data || ''
		page.value = 1
		doctorList();
	};
	//价格排序回调
	const setSelectPrice = (data) => {
		isPriceOrComment.value = data ? 1 : -1
		priceOrCommentValue.value = data || ''
		page.value = 1
		doctorList();
	};
	//综合推荐
	const setRecommend = () => {
		isPriceOrComment.value = -1
		priceOrCommentValue.value = ''
		page.value = 1
		doctorList();
	};
	//选择法律分类的回调：回到综合推荐，法律分类结果集内 VIP 优先（方案 B）
	const setSelectList = (data) => {
		troubleIds.splice(0, troubleIds.length, ...data)
		isPriceOrComment.value = -1
		priceOrCommentValue.value = ''
		page.value = 1
		doctorList();
	};
	//获取律师列表（含关键词搜索）
	const doctorList = () => {
		let data = {
			page: page.value,
			limit: limit.value,
			keyword: (keyword.value || '').trim(),
			troubleIds: troubleIds,
			sortBy: isPriceOrComment.value === 1 ? 'price' : (isPriceOrComment.value === 2 ? 'comment' : 'default'),
			sortOrder: priceOrCommentValue.value || '',
			cityCode: uni.getStorageSync('selectedCityCode') || '',
			cityName: uni.getStorageSync('selectedCityName') || '',
		}
		proxy.$http.postJson('/app/practitioner/listByTroubleType', data).then(res => {
			uni.stopPullDownRefresh()
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1
				if (page.value < pages.value) {
					status.value = 'loadmore';
				} else {
					status.value = 'nomore';
				}
				const records = res.data.records || []
				if (page.value === 1) {
					list.splice(0, list.length, ...records);
				} else {
					list.push(...records);
				}
			} else {
				if (page.value === 1) {
					list.splice(0, list.length);
				}
				uni.showToast({
					title: (res && res.msg) || '搜索失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.stopPullDownRefresh()
			if (page.value === 1) {
				list.splice(0, list.length);
			}
			uni.showToast({
				title: '搜索失败',
				icon: 'none'
			})
		})
	};
	const goNav = (url) => {
		uni.navigateTo({
			url: url
		})
	};
	const backFun = () => {
		const pages = getCurrentPages();
		if (pages.length > 1) {
			uni.navigateBack()
		} else {
			uni.switchTab({
				url: '/pages/index/index'
			})
		}
	};
</script>

<style lang="scss">
	.h5NavTools {
		width: 100%;
		padding: 16rpx 24rpx;
		box-sizing: border-box;
	}

	.h5NavTools-search {
		margin-left: 0;
	}

	.topLieft {
		color: #ffffff;
		font-size: 26rpx;
		font-weight: 500;

		.topLieft-icon {
			margin-left: 8rpx;
		}
	}

	.topCenter {
		flex: 1;
		min-width: 0;
		margin-left: 12rpx;
		border-radius: 32rpx;

		:deep(.u-search__content) {
			background-color: #F0F2F5 !important;
		}

		:deep(.u-search__content__input) {
			color: #333333 !important;
		}

		:deep(.u-search__action) {
			color: #2F6F9E !important;
			font-weight: 500;
		}
	}

	.filter {
		width: 100%;
		height: auto;
		background-color: #ffffff;
		// padding: 20rpx 0;
	}
</style>