<template>
	<view class="page">
		<scroll-view scroll-x class="dayScroll" :show-scrollbar="false">
			<view class="dayScroll-inner flex">
				<view class="dayCard" v-for="(day, idx) in dayCards" :key="idx"
					:class="'dayCard-' + (day.theme || (idx === 0 ? 'today' : 'tomorrow'))" @click="activeDay = idx">
					<view class="dayCard-date">{{ day.dateLabel }}</view>
					<view class="dayCard-title">{{ day.title }}</view>
					<view class="dayCard-bottom flex align-center justify-between">
						<view class="avatars flex align-center">
							<image v-for="(av, i) in (day.avatars || []).slice(0, 2)" :key="i" :src="av" mode="aspectFill">
							</image>
							<view class="avatars-more" v-if="day.count > 2">{{ day.count }}+</view>
						</view>
						<text>预约人数：{{ day.count || 0 }}</text>
					</view>
				</view>
			</view>
		</scroll-view>

		<view class="sectionHead">
			{{ activeDay === 0 ? '今日预约' : '预约列表' }}
			<view class="sectionHead-line"></view>
		</view>

		<view class="grid flex flex-wrap">
			<view class="grid-item" v-for="(item, index) in list" :key="index" @click="openDetail(item)">
				<image class="grid-avatar" :src="item.userAvatar || '/static/logo.png'" mode="aspectFill"></image>
				<view class="grid-time">{{ item.time }}</view>
				<view class="grid-type">{{ item.category }} {{ item.consultTypeText }}</view>
				<view class="grid-left flex align-center justify-center">
					<up-icon name="clock" color="#7A8BAA" size="14"></up-icon>
					<text>{{ leftLabel(item) }}</text>
				</view>
			</view>
		</view>
		<empty v-if="list.length === 0" contont="暂无预约，用户下单支付后将显示在此" />

		<up-popup :show="showDetail" mode="center" round="16" @close="showDetail = false">
			<view class="detailPop" v-if="current">
				<view class="detailPop-close" @click="showDetail = false">
					<up-icon name="close" color="#999999" size="20"></up-icon>
				</view>
				<image class="detailPop-avatar" :src="current.userAvatar || '/static/logo.png'" mode="aspectFill">
				</image>
				<view class="detailPop-row">用户信息：{{ current.userName }} {{ current.userSex }} {{ current.userAge }}</view>
				<view class="detailPop-row">
					情况描述：{{ current.description }}
					<text class="link" @click="previewImgs">查看图片</text>
				</view>
				<view class="detailPop-row">咨询类型：{{ current.consultTypeText }}</view>
				<view class="detailPop-row" v-if="current.phoneNumber">联系电话：{{ current.phoneNumber }}</view>
				<view class="detailPop-btns flex align-center justify-between">
					<view class="btn ghost" v-if="current.phoneNumber" @click="callUser">拨打电话</view>
					<view class="btn ghost" v-if="current.canChangeTime" @click="openChangeTime">修改时间</view>
					<view class="btn primary" @click="startConsult">{{ current.canStart ? '开始咨询' : '进入咨询' }}</view>
				</view>
			</view>
		</up-popup>

		<selectTimeComp :show="showTime" :practitionerId="practitionerId" @close="showTime = false"
			@confirm="onTimeConfirm" />
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		watch,
		getCurrentInstance
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import empty from '@/components/empty/empty'
	import selectTimeComp from '@/components/selectTimeComp/selectTimeComp.vue'
	import {
		getPractitionerStatus
	} from '@/common/practitioner.js'

	const {
		proxy
	} = getCurrentInstance()

	const activeDay = ref(0)
	const showDetail = ref(false)
	const showTime = ref(false)
	const current = ref(null)
	const dayCards = reactive([])
	const list = reactive([])
	const practitionerId = ref(getPractitionerStatus().practitionerId || '')

	const mapSexText = (sex) => {
		if (sex === 1 || sex === '男') return '男'
		if (sex === 2 || sex === '女') return '女'
		return sex || ''
	}

	const mapCardItem = (r) => ({
		...r,
		category: r.category || r.troubleName || '',
		userSex: mapSexText(r.userSex)
	})

	const leftLabel = (item) => {
		if (item && (item.orderStatus === 2 || item.leftText === '咨询中')) return '咨询中'
		const text = item && item.leftText ? String(item.leftText) : ''
		if (!text || text === '0min' || text === '可开始') return '可开始'
		return '还有' + text
	}

	const loadDayList = () => {
		const day = dayCards[activeDay.value]
		if (!day || !day.date) {
			list.splice(0, list.length)
			return
		}
		proxy.$http.postJson('/app/appointment/dayList', {
			date: day.date
		}).then(res => {
			if (res.code == 0 && res.data && Array.isArray(res.data.records)) {
				list.splice(0, list.length, ...res.data.records.map(mapCardItem))
			} else {
				list.splice(0, list.length)
			}
		}).catch(() => {
			list.splice(0, list.length)
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	const loadSummary = () => {
		proxy.$http.getT('/app/appointment/daySummary', {
			days: 2
		}).then(res => {
			if (res.code == 0 && Array.isArray(res.data)) {
				dayCards.splice(0, dayCards.length, ...res.data.map((d, idx) => ({
					...d,
					count: d.count || 0,
					avatars: d.avatars || [],
					theme: idx === 0 ? 'today' : 'tomorrow'
				})))
				loadDayList()
			} else {
				dayCards.splice(0, dayCards.length)
				list.splice(0, list.length)
			}
		}).catch(() => {
			dayCards.splice(0, dayCards.length)
			list.splice(0, list.length)
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	watch(activeDay, () => {
		loadDayList()
	})

	onShow(() => {
		practitionerId.value = getPractitionerStatus().practitionerId || ''
		loadSummary()
	})

	const callUser = () => {
		const phone = current.value && current.value.phoneNumber
		if (!phone) {
			uni.showToast({
				title: '暂无可拨打号码',
				icon: 'none'
			})
			return
		}
		uni.makePhoneCall({
			phoneNumber: String(phone)
		})
	}

	const openDetail = (item) => {
		if (!item.orderId) return
		proxy.$http.postJson('/app/appointment/info', {
			orderId: item.orderId
		}).then(res => {
			if (res.code == 0 && res.data) {
				const d = res.data
				current.value = {
					...mapCardItem(d),
					images: d.imageUrls || []
				}
				showDetail.value = true
			} else {
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	const previewImgs = () => {
		const imgs = current.value?.images || []
		if (!imgs.length) {
			uni.showToast({
				title: '暂无图片',
				icon: 'none'
			})
			return
		}
		uni.previewImage({
			urls: imgs
		})
	}

	const openChangeTime = () => {
		if (!current.value?.orderId) return
		if (!practitionerId.value) {
			uni.showToast({
				title: '未获取到律师信息',
				icon: 'none'
			})
			return
		}
		showDetail.value = false
		showTime.value = true
	}

	const onTimeConfirm = (payload) => {
		const orderId = current.value?.orderId
		const appointTime = payload?.appointTime
		if (!orderId || !appointTime) return
		proxy.$http.postJson('/app/appointment/changeTime', {
			orderId,
			appointTime
		}).then(res => {
			if (res.code == 0) {
				showTime.value = false
				uni.showToast({
					title: '已修改',
					icon: 'none'
				})
				loadDayList()
				loadSummary()
			} else {
				uni.showToast({
					title: res.msg || '修改失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.showToast({
				title: '修改失败',
				icon: 'none'
			})
		})
	}

	const startConsult = () => {
		const orderId = current.value?.orderId
		if (!orderId) return
		if (current.value.canStart === false || current.value.orderStatus === 2) {
			showDetail.value = false
			const sid = current.value?.sessionId
			uni.navigateTo({
				url: sid ?
					`/pages/msg/msgInfo?sessionId=${sid}&orderId=${orderId}` :
					`/pages/msg/msgInfo?orderId=${orderId}`
			})
			return
		}
		proxy.$http.postJson('/app/indent/start', {
			orderId
		}).then(res => {
			if (res.code == 0) {
				showDetail.value = false
				const sid = (res.data && res.data.sessionId) || current.value?.sessionId
				uni.navigateTo({
					url: sid ?
						`/pages/msg/msgInfo?sessionId=${sid}&orderId=${orderId}` :
						`/pages/msg/msgInfo?orderId=${orderId}`
				})
			} else {
				uni.showToast({
					title: res.msg || '操作失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.showToast({
				title: '操作失败',
				icon: 'none'
			})
		})
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
	}

	.dayScroll {
		width: 100%;
		white-space: nowrap;
		padding: 24rpx 0 10rpx;
	}

	.dayScroll-inner {
		padding-left: 32rpx;
	}

	.dayCard {
		width: 520rpx;
		height: 200rpx;
		border-radius: 24rpx;
		padding: 28rpx;
		margin-right: 20rpx;
		box-sizing: border-box;
		color: #ffffff;
		display: inline-flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.dayCard-today {
		background: linear-gradient(135deg, #3B82F6, #2563EB);
	}

	.dayCard-tomorrow {
		background: linear-gradient(135deg, #14B8A6, #0D9488);
	}

	.dayCard-date {
		font-size: 24rpx;
		opacity: 0.9;
	}

	.dayCard-title {
		font-size: 32rpx;
		font-weight: bold;
	}

	.dayCard-bottom {
		background: rgba(0, 0, 0, 0.12);
		border-radius: 12rpx;
		padding: 10rpx 16rpx;
		font-size: 22rpx;
	}

	.avatars {
		image {
			width: 40rpx;
			height: 40rpx;
			border-radius: 50%;
			border: 2rpx solid #fff;
			margin-left: -12rpx;

			&:first-child {
				margin-left: 0;
			}
		}

		.avatars-more {
			width: 40rpx;
			height: 40rpx;
			border-radius: 50%;
			background: #ffffff;
			color: #2F6F9E;
			font-size: 18rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			margin-left: -12rpx;
		}
	}

	.sectionHead {
		padding: 20rpx 32rpx 10rpx;
		color: #333333;
		font-size: 30rpx;
		font-weight: bold;

		.sectionHead-line {
			width: 56rpx;
			height: 6rpx;
			background: #2F6F9E;
			border-radius: 4rpx;
			margin-top: 8rpx;
		}
	}

	.grid {
		padding: 0 24rpx;
		justify-content: space-between;
	}

	.grid-item {
		width: calc(50% - 12rpx);
		background: #ffffff;
		border-radius: 24rpx;
		padding: 28rpx 16rpx;
		box-sizing: border-box;
		margin-top: 20rpx;
		text-align: center;
	}

	.grid-avatar {
		width: 88rpx;
		height: 88rpx;
		border-radius: 50%;
	}

	.grid-time {
		margin-top: 16rpx;
		color: #2F6F9E;
		font-size: 36rpx;
		font-weight: bold;
	}

	.grid-type {
		margin-top: 8rpx;
		color: #666666;
		font-size: 24rpx;
	}

	.grid-left {
		margin-top: 12rpx;
		color: #7A8BAA;
		font-size: 22rpx;

		text {
			margin-left: 6rpx;
		}
	}

	.detailPop {
		width: 620rpx;
		padding: 40rpx 32rpx 32rpx;
		box-sizing: border-box;
		position: relative;

		.detailPop-close {
			position: absolute;
			right: 24rpx;
			top: 24rpx;
		}

		.detailPop-avatar {
			width: 120rpx;
			height: 120rpx;
			border-radius: 50%;
			display: block;
			margin: 0 auto 24rpx;
		}

		.detailPop-row {
			color: #333333;
			font-size: 26rpx;
			line-height: 1.6;
			margin-bottom: 16rpx;

			.link {
				color: #2F6F9E;
				margin-left: 8rpx;
			}
		}

		.detailPop-btns {
			margin-top: 30rpx;

			.btn {
				width: 48%;
				height: 80rpx;
				border-radius: 40rpx;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 28rpx;
			}

			.ghost {
				background: #F2F3F5;
				color: #333333;
			}

			.primary {
				background: #2F6F9E;
				color: #ffffff;
			}
		}
	}
</style>
