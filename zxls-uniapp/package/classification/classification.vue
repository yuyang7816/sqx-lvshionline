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
					<view class="topCenter" @click="goNav('/package/search/search')">
						<up-search color="#999999" disabled
							searchIconColor="#999999" placeholderColor="#999999" bgColor="#FAFAFA" :showAction="false"
							placeholder="搜索律师" v-model="keyword"></up-search>
					</view>
				</view>
			</template>
		</up-navbar>
		<!-- #endif -->
		<!-- #ifdef H5 -->
		<view class="h5NavTools flex align-center" :style="{ backgroundColor: bgColor }">
			<view class="topCenter h5NavTools-search" @click="goNav('/package/search/search')">
				<up-search color="#999999" disabled
					searchIconColor="#999999" placeholderColor="#999999" bgColor="#FAFAFA" :showAction="false"
					placeholder="搜索律师" v-model="keyword"></up-search>
			</view>
		</view>
		<!-- #endif -->

		<!-- 分类专属头图：文案烘焙进图，仅展示 bannerImage -->
		<view v-if="categoryBannerUrl" class="catBannerWrap flex align-center justify-center">
			<image class="catBannerImg" :src="categoryBannerUrl" mode="scaleToFill"></image>
		</view>

		<view class="filter">
			<filterComp @setSelectComment="setSelectComment" @setSelectPrice="setSelectPrice"
				@setSelectList="setSelectList" @setRecommend="setRecommend" :troubleIds="troubleIds" />
		</view>
		<listItem @tap="goNav('/package/Info/Info?id=' + item.id)" :item="item" v-for="(item,index) in list"
			:key="item.id || index" />
		<up-loadmore v-if="list.length>0" :status="status" />
		<empty v-if="list.length == 0" contont="暂无律师" />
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
		onReachBottom
	} from '@dcloudio/uni-app';
	import filterComp from '@/components/filterComp/filterComp'
	import listItem from '@/components/listItem/listItem'
	import empty from '@/components/empty/empty'
	import { safeDecodeQuery } from '@/common/query.js'
	import {
		getCustomNavSafe,
		buildNavContentStyle
	} from '@/common/navSafe.js'

	const {
		proxy
	} = getCurrentInstance();

	const navSafe = getCustomNavSafe()
	const navContentStyle = buildNavContentStyle()
	const list = reactive([]);
	const page = ref(1);
	const pages = ref(1);
	const limit = ref(10);
	const status = ref('loadmore');
	const bgColor = ref('#ffffff');
	const keyword = ref('');
	const troubleIds = reactive([]);
	const troubleName = ref('');
	const isPriceOrComment = ref(-1);
	const priceOrCommentValue = ref('');

	/** 分类页顶栏：只读 trouble.bannerImage（文案已在图内） */
	const categoryBannerUrl = ref('')

	onLoad(option => {
		if (option.troubleId) {
			troubleIds.splice(0, troubleIds.length, Number(option.troubleId));
		}
		if (option.name) {
			troubleName.value = safeDecodeQuery(option.name)
		}
		loadCategoryBanner(option.troubleId ? Number(option.troubleId) : null)
		doctorList();
	});
	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1;
			doctorList();
		}
	});

	const loadCategoryBanner = (id) => {
		proxy.$http.get('/app/trouble/list').then(res => {
			if (res.code != 0 || !Array.isArray(res.data)) return
			let hit = null
			if (id) {
				hit = res.data.find(t => Number(t.troubleId || t.id) === Number(id))
			}
			if (!hit && troubleName.value) {
				hit = res.data.find(t => (t.name || '').trim() === troubleName.value.trim())
			}
			if (!hit) return
			if (hit.name) {
				troubleName.value = hit.name
			}
			categoryBannerUrl.value = hit.bannerImage || hit.banner_image || ''
		}).catch(() => {})
	}

	const setSelectComment = (data) => {
		isPriceOrComment.value = data ? 2 : -1;
		priceOrCommentValue.value = data || '';
		page.value = 1;
		doctorList();
	};
	const setSelectPrice = (data) => {
		isPriceOrComment.value = data ? 1 : -1;
		priceOrCommentValue.value = data || '';
		page.value = 1;
		doctorList();
	};
	const setRecommend = () => {
		isPriceOrComment.value = -1;
		priceOrCommentValue.value = '';
		page.value = 1;
		doctorList();
	};
	// 选法律分类后回到综合推荐，结果集内 VIP 优先（方案 B）
	const setSelectList = (data) => {
		troubleIds.splice(0, troubleIds.length, ...data);
		isPriceOrComment.value = -1;
		priceOrCommentValue.value = '';
		page.value = 1;
		doctorList();
	};

	const doctorList = () => {
		const data = {
			page: page.value,
			limit: limit.value,
			troubleIds: troubleIds,
			sortBy: isPriceOrComment.value === 1 ? 'price' : (isPriceOrComment.value === 2 ? 'comment' : 'default'),
			sortOrder: priceOrCommentValue.value || '',
			cityCode: uni.getStorageSync('selectedCityCode') || '',
			cityName: uni.getStorageSync('selectedCityName') || '',
		};
		proxy.$http.postJson('/app/practitioner/listByTroubleType', data).then(res => {
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1;
				status.value = page.value < pages.value ? 'loadmore' : 'nomore';
				if (page.value === 1) {
					list.splice(0, list.length, ...res.data.records || []);
				} else {
					list.push(...(res.data.records || []));
				}
			} else {
				if (page.value === 1) {
					list.splice(0, list.length);
				}
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				});
			}
		}).catch(() => {
			if (page.value === 1) {
				list.splice(0, list.length);
			}
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			});
		});
	};

	const goNav = (url) => {
		uni.navigateTo({
			url: url
		});
	};
	const backFun = () => {
		uni.navigateBack();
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
		margin-left: 20rpx;
		background-color: #FAFAFA;
		border-radius: 32rpx;
	}

	.catBannerWrap {
		width: 100%;
		margin-top: 20rpx;
		padding: 0 32rpx;
		box-sizing: border-box;
	}

	.catBannerImg {
		width: 686rpx;
		height: 200rpx;
		border-radius: 24rpx;
		display: block;
	}

	.filter {
		width: 100%;
		height: auto;
		padding: 20rpx 0;
	}
</style>
