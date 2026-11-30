<template>
	<view class="wbPage">
		<!-- 顶部：左对齐标题，对齐原型（H5 不展示 navbar） -->
		<!-- 背景需不透明：fixed 时内容上滑不能透到标题下方造成重叠 -->
		<!-- #ifndef H5 -->
		<up-navbar bgColor="#DCEBF5" :border="false" :placeholder="true"
			:autoBack="false" :safeAreaInsetTop="true" leftIcon="" title=""
			:height="navSafe.navBarHeight" :titleWidth="0">
			<template #left>
				<view class="navTitleWrap nav-capsule-safe" :style="navContentStyle">
					<text class="navTitle">律师工作台</text>
				</view>
			</template>
		</up-navbar>
		<!-- #endif -->

		<!-- 头像信息：头像 + 姓名；职称单独一行（与「我的」对齐，不挤在姓名旁） -->
		<view class="profile flex align-center">
			<image class="profile-avatar" :src="avatar || '/static/logo.png'" mode="aspectFill"></image>
			<view class="profile-main">
				<view class="profile-name-row flex align-center">
					<text class="profile-name">{{ name || '律师' }}</text>
				</view>
				<view v-if="professionalTitle" class="profile-title-full">{{ professionalTitle }}</view>
				<view class="profile-cert flex align-center" v-if="certified">
					<up-icon name="checkmark-circle-fill" color="#2F6F9E" size="14"></up-icon>
					<text class="profile-cert-text">平台已认证</text>
				</view>
			</view>
		</view>

		<!-- 接单上下线：写入 practitioner.online_status，用户端列表据此展示在线/离线 -->
		<view class="onlineCard flex align-center justify-between">
			<view class="onlineCard-l">
				<view class="onlineCard-title">接单状态</view>
				<view class="onlineCard-sub">{{ onlineStatus === 1 ? '当前在线，用户端显示「在线」' : '当前离线，用户端显示「离线」' }}</view>
			</view>
			<view class="onlineCard-r flex align-center">
				<text class="onlineCard-label" :class="{ on: onlineStatus === 1 }">{{ onlineStatus === 1 ? '在线' : '离线' }}</text>
				<up-switch :modelValue="onlineStatus === 1" :loading="onlineLoading" :asyncChange="true"
					activeColor="#2F6F9E" inactiveColor="#E5E5E5" size="22" @change="onOnlineChange" />
			</view>
		</view>

		<!-- 今日咨询 -->
		<view class="card">
			<view class="card-title">今日咨询</view>
			<view class="todayRow flex align-center justify-between">
				<view class="todayCell today-pending" @click="goNav('/package/doctorOrder/list?status=1')">
					<view class="todayCell-num">{{ todayPendingCount }}</view>
					<view class="todayCell-label">今日待咨询</view>
				</view>
				<view class="todayCell today-doing" @click="goNav('/package/doctorOrder/list?status=2')">
					<view class="todayCell-num">{{ todayConsultingCount }}</view>
					<view class="todayCell-label">今日咨询中</view>
				</view>
				<view class="todayCell today-done" @click="goNav('/package/doctorOrder/list?status=3')">
					<view class="todayCell-num">{{ todayFinishedCount }}</view>
					<view class="todayCell-label">今日已咨询</view>
				</view>
			</view>
		</view>

		<!-- 昨日数据 -->
		<view class="card">
			<view class="card-title">昨日数据</view>
			<view class="yestRow flex align-center justify-between">
				<view class="yestCell yest-eval" @click="goNav('/package/doctorEvaluate/list?range=yesterday')">
					<view class="yestCell-num">{{ yesterdayEvaluateCount }}</view>
					<view class="yestCell-label">昨日评价</view>
					<image class="yestCell-deco" src="/static/workbench/icon-eval.png" mode="aspectFit"></image>
				</view>
				<view class="yestCell yest-income" @click="goNav('/package/wallet/income?range=yesterday')">
					<view class="yestCell-num">¥{{ yesterdayIncome }}</view>
					<view class="yestCell-label">昨日收益</view>
					<image class="yestCell-deco" src="/static/workbench/icon-income.png" mode="aspectFit"></image>
				</view>
			</view>
		</view>

		<!-- 今日待办 -->
		<view class="card">
			<view class="card-title">今日待办</view>
			<view class="todoRow flex align-center justify-between">
				<view class="todoCell" :class="{ 'todoCell-active': idx === 0 }"
					v-for="(d, idx) in todoDays" :key="d.date || idx" @click="goDay(d)">
					<view class="todoCell-top">
						<view class="todoCell-day">{{ d.dayLabel }}</view>
						<view class="todoCell-date">{{ d.dateLabel }}</view>
					</view>
					<view class="todoCell-bottom">{{ d.count || 0 }}人预约</view>
				</view>
			</view>
			<view class="todoTip" v-if="todayTodoTip">
				<template v-if="tipParts.prefix">
					{{ tipParts.prefix }}<text class="hl">{{ tipParts.count }}</text>{{ tipParts.mid }}
					<text class="hl">{{ tipParts.name }}</text>{{ tipParts.suffix }}
				</template>
				<template v-else>{{ todayTodoTip }}</template>
			</view>
		</view>

		<!-- Banner：后台「律师工作台轮播图」classify=3；无配置时不展示 -->
		<view v-if="workbenchBanners.length > 1" class="bannerWrap bannerWrap--swiper">
			<swiper class="bannerSwiper" circular autoplay :interval="4000" :duration="400">
				<swiper-item v-for="(item, idx) in workbenchBanners" :key="item.id || idx">
					<image class="bannerImg" :src="item.imageUrl" mode="aspectFill"
						@click="onBannerTap(item)"></image>
				</swiper-item>
			</swiper>
		</view>
		<view v-else-if="workbenchBanners.length === 1" class="bannerWrap" @click="onBannerTap(workbenchBanners[0])">
			<image class="bannerImg" :src="workbenchBanners[0].imageUrl" mode="widthFix"></image>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		computed,
		getCurrentInstance
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import {
		getCustomNavSafe,
		buildNavContentStyle
	} from '@/common/navSafe.js'

	const {
		proxy
	} = getCurrentInstance()

	const navSafe = getCustomNavSafe()
	const navContentStyle = buildNavContentStyle()

	const name = ref('')
	const avatar = ref('')
	const professionalTitle = ref('')
	const certified = ref(false)
	const onlineStatus = ref(0)
	const onlineLoading = ref(false)
	const todayPendingCount = ref(0)
	const todayConsultingCount = ref(0)
	const todayFinishedCount = ref(0)
	const yesterdayEvaluateCount = ref(0)
	const yesterdayIncome = ref('0')
	const todayTodoTip = ref('')
	const todoDays = reactive([])
	/** 后台「律师工作台轮播图」classify=3 */
	const workbenchBanners = reactive([])

	const tipParts = computed(() => {
		const tip = todayTodoTip.value || ''
		// 今日共有 3 位当事人 17:15 【李木子】 电话咨询
		const m = tip.match(/^今日共有\s*(\d+)\s*位当事人(.*?)(【.+?】)(.*)$/)
		if (!m) return {}
		return {
			prefix: '今日共有 ',
			count: m[1],
			mid: ' 位当事人' + m[2],
			name: m[3],
			suffix: m[4]
		}
	})

	const loadData = () => {
		proxy.$http.getT('/app/practitioner/workbench/summary').then(res => {
			if (res.code != 0 || !res.data) return
			const d = res.data
			name.value = d.name || ''
			avatar.value = d.avatar || ''
			professionalTitle.value = d.professionalTitle || ''
			certified.value = !!d.certified
			onlineStatus.value = d.onlineStatus === 1 ? 1 : 0
			todayPendingCount.value = d.todayPendingCount ?? 0
			todayConsultingCount.value = d.todayConsultingCount ?? 0
			todayFinishedCount.value = d.todayFinishedCount ?? 0
			yesterdayEvaluateCount.value = d.yesterdayEvaluateCount ?? 0
			const income = d.yesterdayIncome
			yesterdayIncome.value = income != null ? Number(income).toFixed(2).replace(/\.00$/, '') : '0'
			todayTodoTip.value = d.todayTodoTip || ''
			const days = Array.isArray(d.todoDays) ? d.todoDays : []
			todoDays.splice(0, todoDays.length, ...days)
		}).catch(() => {
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	const loadWorkbenchBanners = () => {
		proxy.$http.postJson('/app/base/banner/page', {
			classify: 3,
			state: 1,
			page: 1,
			limit: 20
		}).then(res => {
			if (res.code != 0 || !res.data) {
				workbenchBanners.splice(0, workbenchBanners.length)
				return
			}
			const records = Array.isArray(res.data.records) ? res.data.records : []
			const usable = records.filter((item) => item && item.imageUrl)
			workbenchBanners.splice(0, workbenchBanners.length, ...usable)
		}).catch(() => {
			workbenchBanners.splice(0, workbenchBanners.length)
		})
	}

	const onOnlineChange = (checked) => {
		if (onlineLoading.value) return
		const next = checked ? 1 : 0
		if (next === onlineStatus.value) return
		onlineLoading.value = true
		proxy.$http.postJson('/app/practitioner/onlineStatus', {
			onlineStatus: next
		}).then(res => {
			if (res.code == 0) {
				onlineStatus.value = next
				uni.showToast({
					title: next === 1 ? '已上线' : '已离线',
					icon: 'none'
				})
			} else {
				uni.showToast({
					title: res.msg || '切换失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.showToast({
				title: '切换失败',
				icon: 'none'
			})
		}).finally(() => {
			onlineLoading.value = false
		})
	}

	onShow(() => {
		loadData()
		loadWorkbenchBanners()
	})

	const goNav = (url) => {
		if (!url) return
		uni.navigateTo({
			url
		})
	}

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
	}

	const onBannerTap = (item) => {
		const url = (item && item.url) ? String(item.url).trim() : ''
		if (url) {
			goPage(url)
			return
		}
		// 未配置跳转时默认进预约列表
		goNav('/package/appointment/list')
	}

	const goDay = (d) => {
		if (d && d.date) {
			uni.navigateTo({
				url: '/package/appointment/list?date=' + d.date
			})
		} else {
			goNav('/package/appointment/list')
		}
	}
</script>

<style lang="scss" scoped>
	.wbPage {
		min-height: 100vh;
		padding: 0 32rpx calc(140rpx + constant(safe-area-inset-bottom));
		padding: 0 32rpx calc(140rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		/* 顶部色带拉长盖过导航栏高度，避免导航纯色与渐变交界出现硬线 */
		background: linear-gradient(
			180deg,
			#DCEBF5 0%,
			#DCEBF5 240rpx,
			#EEF5FA 400rpx,
			#F7F9FC 600rpx,
			#F7F9FC 100%
		);
	}

	/* 消掉导航底边可能的发丝线，并向下多铺 2px 同色，盖住 fixed 交界缝 */
	:deep(.u-navbar--fixed) {
		box-shadow: none !important;
	}

	:deep(.u-navbar__content) {
		border-bottom: none !important;
		box-shadow: none !important;
	}

	:deep(.u-navbar--fixed)::after {
		content: '';
		position: absolute;
		left: 0;
		right: 0;
		bottom: -2px;
		height: 4px;
		background: #DCEBF5;
		pointer-events: none;
	}

	.navTitleWrap {
		padding-left: 8rpx;
		overflow: hidden;
	}

	.navTitle {
		font-size: 36rpx;
		font-weight: 700;
		color: #1A1A1A;
		line-height: 1.2;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		display: block;
	}

	.profile {
		padding: 8rpx 0 32rpx;
	}

	.profile-avatar {
		width: 108rpx;
		height: 108rpx;
		border-radius: 50%;
		margin-right: 22rpx;
		background: #ffffff;
		flex-shrink: 0;
	}

	.profile-main {
		flex: 1;
		min-width: 0;
	}

	.profile-name-row {
		flex-wrap: nowrap;
		gap: 12rpx;
		min-width: 0;
	}

	.profile-name {
		font-size: 36rpx;
		font-weight: 700;
		color: #1A1A1A;
		flex-shrink: 0;
		line-height: 1.2;
	}

	.profile-title-full {
		margin-top: 6rpx;
		max-width: 520rpx;
		color: #666666;
		font-size: 22rpx;
		font-weight: 500;
		line-height: 1.4;
		word-break: break-all;
	}

	.profile-cert {
		margin-top: 12rpx;
		color: #2F6F9E;
		font-size: 24rpx;
		line-height: 1;

		.profile-cert-text {
			margin-left: 6rpx;
		}
	}

	.onlineCard {
		background: #ffffff;
		border-radius: 24rpx;
		padding: 28rpx 24rpx;
		margin-bottom: 24rpx;
		box-shadow: 0 8rpx 24rpx rgba(47, 111, 158, 0.06);
	}

	.onlineCard-l {
		flex: 1;
		min-width: 0;
		padding-right: 20rpx;
	}

	.onlineCard-title {
		font-size: 30rpx;
		font-weight: 700;
		color: #222222;
		line-height: 1.2;
	}

	.onlineCard-sub {
		margin-top: 10rpx;
		font-size: 22rpx;
		color: #888888;
		line-height: 1.4;
	}

	.onlineCard-r {
		flex-shrink: 0;
		gap: 14rpx;
	}

	.onlineCard-label {
		font-size: 26rpx;
		color: #999999;
		font-weight: 500;

		&.on {
			color: #2F6F9E;
		}
	}

	.card {
		background: #ffffff;
		border-radius: 24rpx;
		padding: 28rpx 24rpx 28rpx;
		margin-bottom: 24rpx;
		box-shadow: 0 8rpx 24rpx rgba(47, 111, 158, 0.06);
	}

	.card-title {
		font-size: 30rpx;
		font-weight: 700;
		color: #222222;
		margin-bottom: 22rpx;
	}

	.todayRow {
		gap: 16rpx;
	}

	.todayCell {
		flex: 1;
		height: 150rpx;
		border-radius: 18rpx;
		padding: 22rpx 18rpx;
		box-sizing: border-box;
		position: relative;
		overflow: hidden;
	}

	.today-pending {
		background: linear-gradient(135deg, #EEF2FF, #E4ECFF);
	}

	.today-doing {
		background: linear-gradient(135deg, #FFF3E8, #FFE8D6);
	}

	.today-done {
		background: linear-gradient(135deg, #E8FFF4, #D9F8EA);
	}

	.todayCell-num {
		font-size: 48rpx;
		font-weight: 700;
		line-height: 1.1;
		position: relative;
		z-index: 1;
	}

	.todayCell-label {
		margin-top: 14rpx;
		font-size: 22rpx;
		color: #5A6478;
		position: relative;
		z-index: 1;
	}

	.today-pending .todayCell-num {
		color: #4B6BFF;
	}

	.today-doing .todayCell-num {
		color: #FF8A3D;
	}

	.today-done .todayCell-num {
		color: #22B573;
	}

	.today-pending::after,
	.today-doing::after,
	.today-done::after {
		content: '';
		position: absolute;
		right: -16rpx;
		bottom: -20rpx;
		width: 110rpx;
		height: 110rpx;
		border-radius: 50%;
		opacity: 0.22;
	}

	.today-pending::after {
		background: #8BA4FF;
	}

	.today-doing::after {
		background: #FFB070;
	}

	.today-done::after {
		background: #5CDBA0;
	}

	.yestRow {
		gap: 18rpx;
	}

	.yestCell {
		flex: 1;
		height: 156rpx;
		border-radius: 20rpx;
		padding: 28rpx 24rpx;
		box-sizing: border-box;
		position: relative;
		overflow: hidden;
		color: #ffffff;
	}

	.yest-eval {
		background: linear-gradient(135deg, #4A8BB5 0%, #2F6F9E 100%);
	}

	.yest-income {
		background: linear-gradient(135deg, #3ED99A 0%, #1FBF73 100%);
	}

	.yestCell-num {
		font-size: 44rpx;
		font-weight: 700;
		line-height: 1.1;
		position: relative;
		z-index: 1;
	}

	.yestCell-label {
		margin-top: 14rpx;
		font-size: 24rpx;
		opacity: 0.95;
		position: relative;
		z-index: 1;
	}

	.yestCell-deco {
		position: absolute;
		right: 8rpx;
		bottom: 4rpx;
		width: 96rpx;
		height: 96rpx;
		opacity: 0.9;
		pointer-events: none;
	}

	.todoRow {
		gap: 16rpx;
	}

	.todoCell {
		flex: 1;
		border-radius: 16rpx;
		overflow: hidden;
		background: #F3F7FF;
		border: 2rpx solid transparent;
	}

	.todoCell-active {
		background: #EEF4FF;
		border-color: rgba(47, 111, 158, 0.18);
	}

	.todoCell-top {
		padding: 20rpx 10rpx 16rpx;
		text-align: center;
		background: #ffffff;
	}

	.todoCell-day {
		font-size: 28rpx;
		color: #222222;
		font-weight: 600;
	}

	.todoCell-date {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #8A94A6;
	}

	.todoCell-bottom {
		background: #2F6F9E;
		color: #ffffff;
		text-align: center;
		font-size: 24rpx;
		padding: 16rpx 0;
	}

	.todoTip {
		margin-top: 24rpx;
		font-size: 24rpx;
		color: #666666;
		line-height: 1.7;

		.hl {
			color: #2F6F9E;
			font-weight: 600;
		}
	}

	.bannerWrap {
		width: 100%;
		border-radius: 24rpx;
		overflow: hidden;
		position: relative;
		/* 不设蓝色底：图片未铺满时会露出，看起来像底部厚边框 */
		background: transparent;
		margin-top: 8rpx;
		line-height: 0;
	}

	.bannerWrap--swiper {
		height: 188rpx;
	}

	.bannerSwiper {
		width: 100%;
		height: 188rpx;
	}

	.bannerImg {
		width: 100%;
		display: block;
		vertical-align: top;
	}

	.bannerSwiper .bannerImg {
		height: 100%;
	}
</style>
