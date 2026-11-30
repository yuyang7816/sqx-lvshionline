<template>
	<doctorWorkbench v-if="isDoctor" />
	<view v-else class="homePage">
		<!-- #ifndef H5 -->
		<up-navbar :bgColor="bgColor" :border="false" placeholder :autoBack="false" :safeAreaInsetTop="true"
			:height="navSafe.navBarHeight" :titleWidth="0" leftIcon="">
			<template #left>
				<view class="nav-capsule-safe flex align-center" :style="navContentStyle">
					<view @tap.stop="openCityPicker" class="topLieft flex align-center justify-center">
						{{ withCitySuffix(cityName) || '选择城市' }}
						<view class="topLieft-icon">
							<up-icon name="arrow-down-fill" color="#ffffff" size="10"></up-icon>
						</view>
					</view>
					<view class="topCenter" @click="goNav('/package/search/search')">
						<up-search color="#ffffff" disabled
							searchIconColor="#ffffff" placeholderColor="#ffffff" bgColor="transparent"
							:showAction="false" placeholder="搜索律师" v-model="keyword"></up-search>
					</view>
				</view>

			</template>
		</up-navbar>
		<!-- #endif -->
		<!-- #ifdef H5 -->
		<view class="h5NavTools flex align-center" :style="{ backgroundColor: bgColor }">
			<view @tap.stop="openCityPicker" class="topLieft flex align-center justify-center">
				{{ withCitySuffix(cityName) || '选择城市' }}
				<view class="topLieft-icon">
					<up-icon name="arrow-down-fill" color="#ffffff" size="10"></up-icon>
				</view>
			</view>
			<view class="topCenter" @click="goNav('/package/search/search')">
				<up-search color="#ffffff" disabled
					searchIconColor="#ffffff" placeholderColor="#ffffff" bgColor="transparent"
					:showAction="false" placeholder="搜索律师" v-model="keyword"></up-search>
			</view>
		</view>
		<!-- #endif -->
		<view v-if="swiperList.length>0" class="bgColorTop">
			<!-- 轮播图 -->
			<view v-if="swiperList.length>0" class="swipers flex align-center justify-center">
				<view class="swipers-box">
					<swiper class="swipers-box" :indicator-dots="false" :autoplay="true" interval="5000" duration="500"
						:circular="true">
						<swiper-item class="swipers-box" v-for="(item,index) in swiperList" :key='index'
							@tap="goPage(item.url,item)">
							<image :src="item.imageUrl" mode="aspectFill" style="width: 100%;height:100%;"></image>
						</swiper-item>
					</swiper>
				</view>
			</view>
		</view>
		<!-- 法律分类金刚区 -->
		<view v-if="classifyList.length>0" class="topTool flex justify-center">
			<view class="topTool-box">
				<view class="topTool-grid flex align-start flex-wrap">
					<view @click="goNav('/package/classification/classification?troubleId=' + (item.troubleId || item.id) + '&name=' + (item.name || ''))"
						class="topTool-item flex align-center justify-center"
						v-for="(item,index) in classifyList" :key="item.troubleId || item.id || index">
						<view class="topTool-item-icon">
							<image class="topTool-item-icon-img" :src="resolveTroubleIcon(item)" mode="aspectFill"></image>
						</view>
						<text class="topTool-item-label">{{ item.name }}</text>
					</view>
				</view>
			</view>
		</view>
		<!-- filter -->
		<filterComp @setSelectComment="setSelectComment" @setSelectPrice="setSelectPrice" @setSelectList="setSelectList"
			@setRecommend="setRecommend" :troubleIds="troubleIds" />
		<listItem @tap="goNav('/package/Info/Info?id='+item.id)" :item="item" v-for="(item,index) in list"
			:key="index" />
		<up-loadmore v-if="list.length>0" :status="status" />
		<empty v-if="list.length == 0" contont="暂无律师" />

		<cityPickerPanel :show="showCityPicker" :cities="cityList" :selected-name="cityName"
			:selected-code="cityCode" :locate-city-name="cityName" :locating="locating" :show-locate="true"
			@close="closeCityPicker" @select="selectCity" @relocate="relocateCity" />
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
		onShow,
		onPullDownRefresh,
		onReachBottom,
		onTabItemTap
	} from '@dcloudio/uni-app';
	import {
		captureInviteCode
	} from '@/common/inviteShare.js'
	const {
		proxy
	} = getCurrentInstance() || {};
	import filterComp from '@/components/filterComp/filterComp'
	import listItem from '@/components/listItem/listItem'
	import empty from '@/components/empty/empty'
	import doctorWorkbench from '@/components/doctorWorkbench/doctorWorkbench.vue'
	import cityPickerPanel from '@/components/cityPickerPanel/cityPickerPanel.vue'
	import {
		isPractitionerMode,
		fetchPractitionerStatus
	} from '@/common/practitioner.js'
	import {
		syncHomeTabBar
	} from '@/common/tabRole.js'
	import {
		getCustomNavSafe,
		buildNavContentStyle
	} from '@/common/navSafe.js'
	import {
		syncMsgTabBadge
	} from '@/common/tabBadge.js'
	import {
		getCachedCity,
		saveCity,
		pickHotCity,
		locateAndMatchCity,
		locateHintByReason,
		withCitySuffix
	} from '@/common/cityLocate.js'
	const isDoctor = ref(isPractitionerMode())
	const lastDoctorFlag = ref(isDoctor.value)
	const navSafe = getCustomNavSafe()
	const navContentStyle = buildNavContentStyle()
	const bgColor = ref('#2F6F9E');
	const keyword = ref('');
	const cityName = ref('');
	const cityCode = ref('');
	const cityList = reactive([]);
	const showCityPicker = ref(false);
	const locating = ref(false);
	const locateHint = ref('');
	const closeCityPicker = () => {
		showCityPicker.value = false
	}
	const swiperList = reactive([]);
	const classifyList = reactive([]);
	const list = reactive([]);
	const page = ref(1);
	const pages = ref(1);
	const limit = ref(10);
	const status = ref('loadmore');
	const troubleIds = reactive([]); //当前选中的法律分类
	const isPriceOrComment = ref(-1); //1:价格 2:评价
	const priceOrCommentValue = ref('');
	onLoad((option) => {
		captureInviteCode(option || {})
		if (!isDoctor.value) {
			loadUserHome(true)
		}
	});
	onShow(() => {
		const http = proxy && proxy.$http
		if (!http) {
			if (!isDoctor.value) loadUserHome(list.length === 0)
			return
		}
		fetchPractitionerStatus(http).then(() => {
			const nextIsDoctor = isPractitionerMode()
			const switchedToUser = lastDoctorFlag.value && !nextIsDoctor
			isDoctor.value = nextIsDoctor
			lastDoctorFlag.value = nextIsDoctor
			syncHomeTabBar()
			syncMsgTabBadge(http)
			if (!nextIsDoctor) {
				loadUserHome(switchedToUser || list.length === 0)
			}
		}).catch(() => {
			if (!isDoctor.value) loadUserHome(list.length === 0)
		})
	});
	let lastHomeTapAt = 0
	onTabItemTap(() => {
		if (isDoctor.value) return
		const now = Date.now()
		if (now - lastHomeTapAt < 800) return
		lastHomeTapAt = now
		silentRefreshHome()
	});
	const loadUserHome = (reloadList) => {
		getBannerList()
		getClassifyList()
		// 先拉列表，避免定位权限卡住导致首页长时间空白
		if (reloadList) {
			page.value = 1
			doctorList()
		}
		const needCity = !cityName.value || !cityList.length
		if (needCity) {
			loadCity(false).then(() => {
				if (reloadList) {
					page.value = 1
					doctorList()
				}
			}).catch(() => {})
		}
	};
	const silentRefreshHome = () => {
		getBannerList()
		getClassifyList()
		page.value = 1
		doctorList()
	};
	const loadCity = (forceLocate = false) => {
		const http = proxy && proxy.$http
		if (!http) return Promise.resolve()
		const cached = getCachedCity()
		if (cached.cityName && !forceLocate) {
			cityName.value = cached.cityName
			cityCode.value = cached.cityCode || ''
		}
		return http.getT('/app/region/cityList').then(async (res) => {
			if (res.code != 0) return
			const cities = Array.isArray(res.data) ? res.data : (res.data.records || [])
			cityList.splice(0, cityList.length, ...cities)

			// 用户曾手动选择：只回填缓存，不自动改城
			if (!forceLocate && cached.source === 'manual' && cached.cityCode) {
				cityName.value = cached.cityName
				cityCode.value = cached.cityCode || ''
				return
			}

			// 已有定位/热门缓存且非强制重定位：沿用
			if (!forceLocate && cached.cityCode && cityName.value) {
				return
			}

			// 首次 / 强制：经纬度定位 → 匹配开城 → 失败用热门
			await applyLocateOrHot(cities, forceLocate)
		}).catch(() => {})
	};
	const applyLocateOrHot = async (cities, forceLocate) => {
		if (locating.value) return
		const http = proxy && proxy.$http
		if (!http) return
		locating.value = true
		locateHint.value = forceLocate ? '正在定位...' : ''
		try {
			// 用户主动点「重新定位」时：权限被拒会弹窗引导去设置
			const result = await locateAndMatchCity(http, cities, {
				promptAuth: !!forceLocate
			})
			if (result && result.city) {
				applyCity(result.city, result.source || 'locate', false)
				const prefix = result.source === 'ip' ? '大致位置：' : '当前定位：'
				locateHint.value = prefix + withCitySuffix(result.locatedName || result.city.cityName)
				return
			}
			locateHint.value = locateHintByReason(
				result && result.reason,
				result && result.locatedName,
				result && result.message
			)
			const hot = pickHotCity(cities)
			if (hot) {
				applyCity(hot, 'hot', false)
			}
		} finally {
			locating.value = false
		}
	};
	const applyCity = (c, source, refreshList) => {
		const saved = saveCity(c, source)
		cityName.value = saved.cityName
		cityCode.value = saved.cityCode || ''
		if (refreshList) {
			page.value = 1
			doctorList()
		}
	};
	const selectCity = (c) => {
		applyCity(c, 'manual', true)
		closeCityPicker()
	};
	const relocateCity = async () => {
		if (locating.value) return
		if (!cityList.length) {
			loadCity(true)
			return
		}
		await applyLocateOrHot(cityList, true)
		page.value = 1
		doctorList()
	};
	const openCityPicker = () => {
		showCityPicker.value = true
		if (!cityList.length) loadCity()
	};
	const resolveTroubleIcon = (item) => {
		const url = item && item.imageUrl ? String(item.imageUrl) : ''
		return url || '/static/logo.png'
	};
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
	//获取医生列表
	const doctorList = () => {
		const http = proxy && proxy.$http
		if (!http) {
			uni.stopPullDownRefresh()
			return
		}
		let data = {
			page: page.value,
			limit: limit.value,
			troubleIds: troubleIds,
			sortBy: isPriceOrComment.value === 1 ? 'price' : (isPriceOrComment.value === 2 ? 'comment' : 'default'),
			sortOrder: priceOrCommentValue.value || '',
			cityCode: uni.getStorageSync('selectedCityCode') || '',
			cityName: cityName.value || uni.getStorageSync('selectedCityName') || '',
		}
		http.postJson('/app/practitioner/listByTroubleType', data).then(res => {
			uni.stopPullDownRefresh()
			if (res.code == 0) {
				pages.value = res.data.pages
				if (page.value < pages.value) {
					status.value = 'loadmore';
				} else {
					status.value = 'nomore';
				}
				if (page.value === 1) {
					list.splice(0, list.length, ...res.data.records);
				} else {
					list.push(...res.data.records);
				}
			}
		}).catch(() => {
			uni.stopPullDownRefresh()
		})
	};
	const isLikelyWrongBanner = (item) => {
		const url = (item && item.imageUrl) ? String(item.imageUrl) : ''
		// 历史误配：收纳/家居错误素材文件
		return !url || url.indexOf('5b15e60c612308eb43600037ddb701a2') !== -1
	};
	//获取轮播图
	const getBannerList = () => {
		const http = proxy && proxy.$http
		if (!http) return
		let data = {
			classify: 1,
			state: 1
		}
		http.postJson('/app/base/banner/page', data).then(res => {
			if (res.code == 0) {
				const records = (res.data && res.data.records) ? res.data.records : []
				const usable = records.filter(item => !isLikelyWrongBanner(item))
				swiperList.splice(0, swiperList.length, ...usable)
			} else {
				swiperList.splice(0, swiperList.length)
			}
		}).catch(() => {
			swiperList.splice(0, swiperList.length)
		})
	};
	//获取法律分类（金刚区）
	const getClassifyList = () => {
		const http = proxy && proxy.$http
		if (!http) return
		http.get('/app/trouble/list').then(res => {
			if (res.code == 0 && Array.isArray(res.data)) {
				classifyList.splice(0, classifyList.length, ...res.data)
			}
		}).catch(() => {
			// 兼容旧接口
			http.postJson('/app/base/banner/page', {
				classify: 2,
				state: 1
			}).then(res2 => {
				if (res2.code == 0 && res2.data && res2.data.records) {
					classifyList.splice(0, classifyList.length, ...res2.data.records)
				}
			}).catch(() => {})
		})
	};
	const goNav = (url) => {
		uni.navigateTo({
			url: url
		})
	};
	const goPage = (url) => {
		if (!url) return
		if (/^https?:\/\//.test(url)) {
			uni.navigateTo({
				url: '/pages/webView/webView?url=' + encodeURIComponent(url)
			})
			return
		}
		uni.navigateTo({
			url
		})
	};
</script>

<style lang="scss">
	.homePage {
		width: 100%;
		min-height: 100vh;
		background: #F3F5F7;
		overflow-x: hidden;
		padding-bottom: calc(120rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.h5NavTools {
		width: 100%;
		padding: 16rpx 24rpx;
		box-sizing: border-box;
	}

	.topLieft {
		color: #ffffff;
		font-size: 26rpx;
		font-weight: 500;
		flex-shrink: 0;
		max-width: 180rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;

		.topLieft-icon {
			margin-left: 8rpx;
			flex-shrink: 0;
		}
	}

	.topCenter {
		flex: 1;
		min-width: 0;
		margin-left: 20rpx;
		background-color: rgba(255, 255, 255, 0.3);
		border-radius: 32rpx;
	}

	.bgColorTop {
		width: 100%;
		background: #ffffff;
		position: relative;
		padding-top: 30rpx;
		overflow: hidden;
	}

	.bgColorTop::before {
		content: '';
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to bottom, #2F6F9E 50%, #EAF3F8 100%);
		z-index: 1;
	}

	.bgColorTop::after {
		content: "";
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to bottom, transparent, #EAF3F8);
		z-index: 2;
	}

	.swipers {
		width: 100%;
		height: auto;
		position: relative;
		z-index: 3;

		.swipers-box {
			width: 686rpx;
			height: 225rpx;
			border-radius: 24rpx;
			overflow: hidden;
		}
	}

	.topTool {
		width: 100%;
		height: auto;
		margin-top: 0;
		padding: 24rpx 0 20rpx;
		background: #F3F5F7;
		overflow: visible;

		.topTool-box {
			width: 686rpx;
			padding: 18rpx 16rpx;
			border: 1rpx solid #E1E7ED;
			border-radius: 12rpx;
			background-color: #FFFFFF;
			box-shadow: 0 8rpx 18rpx rgba(36, 57, 79, 0.05);
			box-sizing: border-box;
			overflow: visible;
		}

		.topTool-grid {
			width: 100%;
			justify-content: space-between;
			overflow: visible;
		}

		.topTool-item {
			width: 20%;
			height: 122rpx;
			margin: 0 0 10rpx;
			flex-direction: column;
			overflow: visible;
			box-sizing: border-box;

			.topTool-item-icon {
				width: 72rpx;
				height: 72rpx;
				min-width: 72rpx;
				min-height: 72rpx;
				max-width: 72rpx;
				max-height: 72rpx;
				border-radius: 50%;
				background: transparent;
				margin-bottom: 7rpx;
				overflow: hidden;
				flex-shrink: 0;
				flex-grow: 0;
				position: relative;
				box-sizing: border-box;
			}

			.topTool-item-icon-img {
				width: 72rpx;
				height: 72rpx;
				display: block;
				border-radius: 50%;
			}

			.topTool-item-label {
				max-width: 120rpx;
				overflow: hidden;
				color: #3A4757;
				font-size: 22rpx;
				line-height: 1.2;
				text-align: center;
				text-overflow: ellipsis;
				white-space: nowrap;
			}
		}
	}

	.filter {
		width: 100%;
		height: auto;
	}
</style>
