<template>
	<view class="doctor-order-page">
		<!-- #ifdef H5 -->
		<view class="page-head">
			<view class="page-title-row">
				<view class="page-title-mark"></view>
				<text class="page-title">累计咨询</text>
			</view>
			<view class="page-count">
				<text class="page-count-number">{{ total }}</text>
				<text class="page-count-label">条记录</text>
			</view>
		</view>
		<!-- #endif -->

		<up-sticky :customNavHeight="0">
			<view class="filter-tabs">
				<view class="filter-tab" :class="{ active: current === index }" v-for="(item, index) in tabs" :key="item.name"
					@tap="clickTab(index)">
					{{ item.name }}
				</view>
			</view>
		</up-sticky>

		<view v-if="list.length" class="order-list">
			<view class="order-card" v-for="(item, index) in list" :key="item.orderId || index">
				<view class="order-card-top" @tap="goChat(item)">
					<view class="order-person">
						<image class="order-avatar" :src="item.userAvatar || '/static/logo.png'" mode="aspectFill"></image>
						<view class="order-person-copy">
							<view class="order-name-row">
								<text class="order-name">{{ item.userName || '匿名委托人' }}</text>
								<text v-if="item.userAge || item.userSex" class="order-demographic">{{ item.userAge }} {{ item.userSex }}</text>
							</view>
							<view class="order-meta">
								<text class="order-type">{{ item.consultTypeText || '咨询服务' }}</text>
								<view class="order-meta-dot"></view>
								<text>{{ item.date || '日期待定' }}</text>
							</view>
						</view>
					</view>
					<view class="order-status" :style="{ color: item.statusColor }">{{ item.statusText }}</view>
				</view>
				<view class="order-description" @tap="goChat(item)">{{ item.description || '暂无咨询内容' }}</view>
				<view class="order-actions" v-if="current === 0">
					<view class="order-btn secondary" v-if="item.consultType === 2 && item.phoneNumber" @tap.stop="callUser(item)">
						<up-icon name="phone" color="#2F6F9E" size="14"></up-icon>
						<text>拨打电话</text>
					</view>
					<view class="order-btn secondary" @tap.stop="openChangeTime(item)">
						<up-icon name="clock" color="#2F6F9E" size="14"></up-icon>
						<text>修改时间</text>
					</view>
					<view class="order-btn primary" @tap.stop="startConsult(item)">
						<up-icon name="play-right-fill" color="#FFFFFF" size="14"></up-icon>
						<text>开始咨询</text>
					</view>
				</view>
				<view class="order-actions" v-else-if="current === 1">
					<view class="order-btn secondary" v-if="item.consultType === 2 && item.phoneNumber" @tap.stop="callUser(item)">
						<up-icon name="phone" color="#2F6F9E" size="14"></up-icon>
						<text>拨打电话</text>
					</view>
					<view class="order-btn secondary" @tap.stop="finishConsult(item)">
						<up-icon name="close-circle" color="#2F6F9E" size="14"></up-icon>
						<text>结束咨询</text>
					</view>
					<view class="order-btn primary" @tap.stop="goChat(item)">
						<up-icon name="chat-fill" color="#FFFFFF" size="14"></up-icon>
						<text>继续咨询</text>
					</view>
				</view>
			</view>
		</view>
		<empty v-else contont="暂无咨询" />

		<selectTimeComp :show="showTime" :practitionerId="practitionerId" @close="showTime = false"
			@confirm="onTimeConfirm" />
	</view>
</template>

<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onShow,
		onReachBottom,
		onPullDownRefresh
	} from '@dcloudio/uni-app'
	import empty from '@/components/empty/empty'
	import selectTimeComp from '@/components/selectTimeComp/selectTimeComp.vue'
	import {
		getPractitionerStatus
	} from '@/common/practitioner.js'

	const {
		proxy
	} = getCurrentInstance()

	const tabs = reactive([{
		name: '待咨询'
	}, {
		name: '咨询中'
	}, {
		name: '已咨询'
	}])
	const tabStatusMap = [1, 2, 3]
	const current = ref(0)
	const list = reactive([])
	const page = ref(1)
	const pages = ref(1)
	const total = ref(0)
	const showTime = ref(false)
	const changingOrderId = ref(null)
	const practitionerId = ref(getPractitionerStatus().practitionerId || '')

	const mapItem = (r) => ({
		...r,
		userSex: r.userSex === 1 ? '男' : r.userSex === 2 ? '女' : '',
		date: (r.appointTime || '').slice(0, 10)
	})

	const loadList = (reset) => {
		if (reset) page.value = 1
		proxy.$http.postJson('/app/indent/practitionerPage', {
			page: page.value,
			limit: 10,
			status: tabStatusMap[current.value]
		}).then(res => {
			uni.stopPullDownRefresh()
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1
				total.value = Number(res.data.total ?? res.data.totalCount ?? res.data.records?.length ?? 0)
				const rows = (res.data.records || []).map(mapItem)
				if (page.value === 1) {
					list.splice(0, list.length, ...rows)
				} else {
					list.push(...rows)
				}
			} else if (page.value === 1) {
				total.value = 0
				list.splice(0, list.length)
			}
		}).catch(() => {
			uni.stopPullDownRefresh()
			if (page.value === 1) {
				total.value = 0
				list.splice(0, list.length)
			}
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	onLoad((option) => {
		const st = option && option.status !== undefined ? Number(option.status) : NaN
		const idx = tabStatusMap.indexOf(st)
		if (idx >= 0) current.value = idx
		practitionerId.value = getPractitionerStatus().practitionerId || ''
	})

	onShow(() => {
		practitionerId.value = getPractitionerStatus().practitionerId || ''
		loadList(true)
	})

	onPullDownRefresh(() => {
		loadList(true)
	})

	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1
			loadList(false)
		}
	})

	const clickTab = (index) => {
		current.value = index
		loadList(true)
	}

	const callUser = (item) => {
		const phone = item && item.phoneNumber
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

	const goChat = (item) => {
		const sid = item?.sessionId
		const oid = item?.orderId
		if (sid) {
			uni.navigateTo({
				url: `/pages/msg/msgInfo?sessionId=${sid}&orderId=${oid || ''}`
			})
			return
		}
		if (oid) {
			uni.navigateTo({
				url: `/pages/msg/msgInfo?orderId=${oid}`
			})
			return
		}
		uni.showToast({
			title: '暂无法进入会话',
			icon: 'none'
		})
	}

	const openChangeTime = (item) => {
		if (!item?.orderId) return
		if (!practitionerId.value) {
			uni.showToast({
				title: '未获取到律师信息',
				icon: 'none'
			})
			return
		}
		changingOrderId.value = item.orderId
		showTime.value = true
	}

	const onTimeConfirm = (payload) => {
		const orderId = changingOrderId.value
		const appointTime = payload?.appointTime
		if (!orderId || !appointTime) return
		proxy.$http.postJson('/app/appointment/changeTime', {
			orderId,
			appointTime
		}).then(res => {
			if (res.code == 0) {
				showTime.value = false
				changingOrderId.value = null
				uni.showToast({
					title: '已修改',
					icon: 'none'
				})
				loadList(true)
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

	const startConsult = (item) => {
		if (!item?.orderId) return
		uni.showModal({
			title: '提示',
			content: '确认开始咨询吗？',
			confirmColor: '#2F6F9E',
			success(ret) {
				if (!ret.confirm) return
				proxy.$http.postJson('/app/indent/start', {
					orderId: item.orderId
				}).then(res => {
					if (res.code == 0) {
						const sid = (res.data && res.data.sessionId) || item.sessionId
						uni.navigateTo({
							url: sid ?
								`/pages/msg/msgInfo?sessionId=${sid}&orderId=${item.orderId}` :
								`/pages/msg/msgInfo?orderId=${item.orderId}`
						})
						loadList(true)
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
		})
	}

	const finishConsult = (item) => {
		if (!item?.orderId) return
		uni.showModal({
			title: '提示',
			content: '结束咨询后将无法继续沟通，确认结束吗？',
			confirmColor: '#2F6F9E',
			success(ret) {
				if (!ret.confirm) return
				proxy.$http.postJson('/app/indent/finishIndent', {
					orderId: item.orderId,
					indentId: item.orderId
				}).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title: '已结束',
							icon: 'none'
						})
						loadList(true)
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
		})
	}
</script>

<style lang="scss" scoped>
	.doctor-order-page {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 0 24rpx;
		padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.page-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx 8rpx 28rpx;
	}

	.page-title-row {
		display: flex;
		align-items: center;
	}

	.page-title-mark {
		width: 8rpx;
		height: 32rpx;
		margin-right: 14rpx;
		border-radius: 6rpx;
		background: #2F6F9E;
	}

	.page-title {
		color: #172033;
		font-size: 36rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.page-count {
		display: flex;
		align-items: baseline;
		padding: 12rpx 16rpx;
		border: 1rpx solid #D4E6F0;
		border-radius: 12rpx;
		background: #FFFFFF;
		white-space: nowrap;
	}

	.page-count-number {
		color: #2F6F9E;
		font-size: 32rpx;
		font-weight: 700;
		line-height: 1;
	}

	.page-count-label {
		margin-left: 4rpx;
		color: #6D7D94;
		font-size: 21rpx;
	}

	.filter-tabs {
		display: flex;
		padding: 6rpx;
		border: 1rpx solid #E0EAF7;
		border-radius: 14rpx;
		background: #FFFFFF;
	}

	.filter-tab {
		flex: 1;
		height: 68rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 10rpx;
		color: #718199;
		font-size: 25rpx;
		white-space: nowrap;
	}

	.filter-tab.active {
		background: #2F6F9E;
		box-shadow: 0 6rpx 14rpx rgba(47, 111, 158, 0.2);
		color: #FFFFFF;
		font-weight: 600;
	}

	.order-list {
		display: flex;
		flex-direction: column;
		gap: 16rpx;
		margin-top: 18rpx;
	}

	.order-card {
		padding: 24rpx;
		border: 1rpx solid #EAF3F8;
		border-radius: 16rpx;
		background: #FFFFFF;
		box-shadow: 0 8rpx 20rpx rgba(39, 83, 145, 0.04);
	}

	.order-card-top {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
	}

	.order-person {
		display: flex;
		align-items: center;
		min-width: 0;
		flex: 1;
	}

	.order-avatar {
		width: 88rpx;
		height: 88rpx;
		border-radius: 50%;
		background: #EFF5FC;
		flex-shrink: 0;
	}

	.order-person-copy {
		min-width: 0;
		flex: 1;
		margin-left: 18rpx;
	}

	.order-name-row {
		display: flex;
		align-items: center;
		min-width: 0;
	}

	.order-name {
		max-width: 260rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #172033;
		font-size: 29rpx;
		font-weight: 700;
		line-height: 1.3;
	}

	.order-demographic {
		margin-left: 12rpx;
		color: #8491A5;
		font-size: 22rpx;
		white-space: nowrap;
	}

	.order-meta {
		display: flex;
		align-items: center;
		margin-top: 10rpx;
		color: #8A97A9;
		font-size: 22rpx;
		line-height: 1;
	}

	.order-type {
		padding: 6rpx 10rpx;
		border-radius: 6rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 21rpx;
		white-space: nowrap;
	}

	.order-meta-dot {
		width: 6rpx;
		height: 6rpx;
		margin: 0 10rpx;
		border-radius: 50%;
		background: #C6D3E3;
	}

	.order-status {
		margin-left: 12rpx;
		padding: 6rpx 10rpx;
		border-radius: 6rpx;
		background: #F4F8FD;
		font-size: 21rpx;
		line-height: 1;
		white-space: nowrap;
	}

	.order-description {
		margin-top: 20rpx;
		padding: 16rpx 18rpx;
		border-left: 4rpx solid #CFE2FF;
		border-radius: 0 8rpx 8rpx 0;
		background: #EAF3F8;
		color: #3D4B61;
		font-size: 25rpx;
		line-height: 1.6;
		overflow: hidden;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
	}

	.order-actions {
		display: flex;
		align-items: center;
		justify-content: flex-end;
		gap: 12rpx;
		margin-top: 20rpx;
	}

	.order-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		min-width: 132rpx;
		height: 60rpx;
		padding: 0 16rpx;
		border-radius: 10rpx;
		box-sizing: border-box;
		font-size: 23rpx;
		white-space: nowrap;
	}

	.order-btn text {
		margin-left: 6rpx;
		white-space: nowrap;
	}

	.order-btn.secondary {
		border: 1rpx solid #CFE1FB;
		background: #F4F8FE;
		color: #2F6F9E;
	}

	.order-btn.primary {
		border: 1rpx solid #2F6F9E;
		background: #2F6F9E;
		color: #FFFFFF;
		box-shadow: 0 6rpx 14rpx rgba(47, 111, 158, 0.18);

	}
</style>
