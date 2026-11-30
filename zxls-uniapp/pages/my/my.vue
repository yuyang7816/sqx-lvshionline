<template>
	<view class="myPage">
		<!-- #ifndef H5 -->
		<up-navbar title="我的" :bgColor="navBg" :border="false" placeholder
			:autoBack="false" :safeAreaInsetTop="true" :height="navSafe.navBarHeight"
			:titleWidth="navSafe.titleWidth + 'px'" leftIcon="" titleColor="#1A1A1A" />
		<!-- #endif -->

		<!-- 律师端「我的」 -->
		<template v-if="isDoctor">
			<view class="doctorMy">
				<view class="overviewCard doctorOverview">
					<view class="topUserInfo">
						<view class="topUserInfo-box flex align-center justify-between" @click="goNav('/pages/my/userinfo')">
							<view class="topUserInfo-box-l flex align-center">
								<vipAvatar :show="isPractitionerVip" audience="practitioner" size="96rpx">
									<image class="vip-avatar-img" :src="avatar || '/static/logo.png'" mode="aspectFill"></image>
								</vipAvatar>
								<view class="topUserInfo-box-l-r">
									<view class="topUserInfo-box-l-r-name flex align-center">
										{{ doctorName || userName || '律师' }}
										<text v-if="isPractitionerVip" class="vipNameTag vipNameTag-pro">会员</text>
									</view>
									<view v-if="professionalTitle" class="titleFull">{{ professionalTitle }}</view>
									<view class="certRow flex align-center" v-if="certified">
										<up-icon name="checkmark-circle-fill" color="#FFFFFF" size="14"></up-icon>
										<text class="certRow-text">平台已认证</text>
									</view>
								</view>
							</view>
							<up-icon name="arrow-right" color="#FFFFFF" size="16"></up-icon>
						</view>
					</view>

					<view class="userNum">
						<view class="userNum-box flex align-center justify-around">
							<view class="userNum-box-i" @click="goNav('/package/wallet/income')">
								<view class="userNum-box-i-t walletStatAmount"><text>¥</text>{{ incomeAmount }}</view>
								<view class="userNum-box-i-b">收益余额</view>
							</view>
							<view class="statDivider"></view>
							<view class="userNum-box-i" @click="goNav('/package/doctorOrder/list')">
								<view class="userNum-box-i-t">{{ consultCount }}</view>
								<view class="userNum-box-i-b">累计咨询</view>
							</view>
							<view class="statDivider"></view>
							<view class="userNum-box-i" @click="goNav('/package/doctorEvaluate/list')">
								<view class="userNum-box-i-t">{{ evaluateCount }}</view>
								<view class="userNum-box-i-b">我的评价</view>
							</view>
							<view class="statDivider"></view>
							<view class="userNum-box-i" @click="goNav('/package/fans/fansList')">
								<view class="userNum-box-i-t">{{ fansCount }}</view>
								<view class="userNum-box-i-b">我的粉丝</view>
							</view>
						</view>
					</view>
				</view>

				<view class="doctorContent">
				<view class="doctorVipEntry">
					<vipCardComp audience="practitioner" />
				</view>

				<view class="quickSection">
					<view class="moduleHeading">账户服务</view>
					<view class="quickGrid">
						<view class="quickCard" @click="switchToUser">
							<view class="quickCard-top flex align-center justify-between">
								<view class="quickCard-icon flex align-center justify-center">
									<up-icon name="account" color="#2F6F9E" size="21"></up-icon>
								</view>
								<up-icon name="arrow-right" color="#9AA6B8" size="15"></up-icon>
							</view>
							<text class="quickCard-title">切换到用户端</text>
							<text class="quickCard-sub">预约咨询、管理零钱与订单</text>
						</view>
						<view class="quickCard quickCard-accent" @click="goNav('/package/settingIn/settingIn')">
							<view class="quickCard-top flex align-center justify-between">
								<view class="quickCard-icon flex align-center justify-center">
									<up-icon name="checkmark-circle" color="#2F6F9E" size="21"></up-icon>
								</view>
								<text class="quickCard-status">{{ certified ? '已认证' : '待认证' }}</text>
							</view>
							<text class="quickCard-title">认证资料</text>
							<text class="quickCard-sub">{{ certified ? '查看已认证的从业资料' : '完善律师认证资料' }}</text>
						</view>
					</view>
				</view>

				<view class="tool">
					<view class="tool-box">
						<view class="tool-box-title">常用工具</view>
						<view class="tool-box-list">
							<up-grid :border="false" col="4">
								<up-grid-item class="tool-box-list-i" @click="goNav(item.url)"
									v-for="(item,index) in doctorTools" :key="index">
									<view class="tool-icon-wrap flex align-center justify-center">
										<image class="tool-box-list-img" :src="item.img" mode="aspectFit"></image>
										<view v-if="item.badgeKey === 'appeal' && appealBadge > 0" class="tool-badge">
											{{ appealBadge > 99 ? '99+' : appealBadge }}
										</view>
									</view>
									<text class="tool-box-list-txt">{{ item.title }}</text>
								</up-grid-item>
							</up-grid>
						</view>
					</view>
				</view>

				</view>
			</view>
		</template>

		<!-- 用户端「我的」 -->
		<template v-else>
			<view class="userMy">
				<view class="overviewCard userOverview">
					<view class="topUserInfo">
						<view @click="goNav('/pages/my/userinfo')" class="topUserInfo-box flex align-center justify-between">
							<view class="topUserInfo-box-l flex align-center">
								<vipAvatar :show="isUserVip" audience="user" size="96rpx">
									<image class="vip-avatar-img" :src="avatar?avatar:'/static/logo.png'" mode="aspectFill"></image>
								</vipAvatar>
								<view class="topUserInfo-box-l-r">
									<view class="topUserInfo-box-l-r-name flex align-center">
										{{userId?userName:'登录'}}
										<text v-if="isUserVip" class="vipNameTag">VIP</text>
									</view>
									<view v-if="invitationCode" class="topUserInfo-box-l-r-phone">
										邀请码: {{ invitationCode }}
									</view>
								</view>
							</view>
							<up-icon name="arrow-right" color="#FFFFFF" size="16"></up-icon>
						</view>
					</view>
					<view class="userNum">
						<view class="userNum-box flex align-center justify-around">
							<view @click="goNav('/package/wallet/balance')" class="userNum-box-i">
								<view class="userNum-box-i-t walletStatAmount">
									<template v-if="userId"><text>¥</text>{{ walletAmount }}</template>
									<template v-else>-</template>
								</view>
								<view class="userNum-box-i-b">钱包余额</view>
							</view>
							<view class="statDivider"></view>
							<view @click="goNav('/package/follow/followList')" class="userNum-box-i">
								<view class="userNum-box-i-t">
									{{ userId ? (followCount || 0) : '-' }}
								</view>
								<view class="userNum-box-i-b">
									我的关注
								</view>
							</view>
							<view class="statDivider"></view>
							<view @click="goNav('/package/myConsulting/myConsulting')" class="userNum-box-i">
								<view class="userNum-box-i-t">
									{{ userId ? (orderCount || 0) : '-' }}
								</view>
								<view class="userNum-box-i-b">
									我的咨询
								</view>
							</view>
							<view class="statDivider"></view>
							<view @click="goNav('/package/coupon/couponList?tab=mine')" class="userNum-box-i">
								<view class="userNum-box-i-t">
									{{ userId ? (couponCount || 0) : '-' }}
								</view>
								<view class="userNum-box-i-b">
									优惠券
								</view>
							</view>
						</view>
					</view>
					<view v-if="!userId" class="loginHint">
						<view class="loginHint-box" @click="goNav('/pages/public/login')">
							登录后同步钱包、关注、订单与优惠券
						</view>
					</view>
				</view>

				<view class="userContent">
					<view class="userVipEntry">
						<vipCardComp />
					</view>

					<view class="userServiceCard">
						<view class="orderInfo">
							<view class="orderInfo-box">
							<view class="orderInfo-box-title flex align-center justify-between">
								我的订单
								<view @click="goNav('/package/order/orderList')"
									class="orderInfo-box-title-r flex align-center">
									查看全部
									<up-icon style="margin-left: 10rpx;" name="arrow-right" color="#8A8F9C" size="14"></up-icon>
								</view>
							</view>
							<view class="orderInfo-box-list flex align-center justify-between">
							<view class="orderInfo-box-list-i" @click="goNav('/package/order/orderList?status=0')">
								<view class="orderIcon flex align-center justify-center"><image src="/static/image/my/dfk.png" mode="aspectFit"></image></view>
								<text>待付款</text>
							</view>
							<view class="orderInfo-box-list-i" @click="goNav('/package/order/orderList?status=1')">
								<view class="orderIcon flex align-center justify-center"><image src="/static/image/my/dzx.png" mode="aspectFit"></image></view>
								<text>待咨询</text>
							</view>
							<view class="orderInfo-box-list-i" @click="goNav('/package/order/orderList?status=2')">
								<view class="orderIcon flex align-center justify-center"><image src="/static/image/my/dpj.png" mode="aspectFit"></image></view>
								<text>待评价</text>
							</view>
							<view class="orderInfo-box-list-i" @click="goNav('/package/order/orderList?status=3')">
								<view class="orderIcon flex align-center justify-center"><image src="/static/image/my/ywc.png" mode="aspectFit"></image></view>
								<text>已完成</text>
								</view>
							</view>
						</view>
					</view>
					</view>

					<view v-if="canSwitchDoctor" @click="switchToDoctor" class="roleGateway roleGateway-doctor flex align-center justify-between">
						<view class="roleGateway-main flex align-center">
							<view class="roleGateway-icon flex align-center justify-center">
								<up-icon name="account-fill" color="#FFFFFF" size="19"></up-icon>
							</view>
							<view>
								<text class="roleGateway-title">律师工作台</text>
								<text class="roleGateway-sub">律师身份已认证</text>
							</view>
						</view>
						<view class="roleGateway-action flex align-center">
							<text>进入</text>
							<up-icon name="arrow-right" color="#2F6F9E" size="13"></up-icon>
						</view>
					</view>
					<view v-else @click="goNav('/package/settingIn/settingIn')" class="roleGateway flex align-center justify-between">
						<view class="roleGateway-main flex align-center">
							<view class="roleGateway-icon flex align-center justify-center">
								<up-icon name="checkmark-circle-fill" color="#2F6F9E" size="19"></up-icon>
							</view>
							<view>
								<text class="roleGateway-title">律师入驻</text>
								<text class="roleGateway-sub">平台从业身份认证</text>
							</view>
						</view>
						<view class="roleGateway-action flex align-center">
							<text>立即入驻</text>
							<up-icon name="arrow-right" color="#2F6F9E" size="13"></up-icon>
						</view>
					</view>

					<view class="tool userToolSection">
						<view class="tool-box">
						<view class="tool-box-title">常用工具</view>
						<view class="tool-box-list">
							<up-grid :border="false" col="4">
								<up-grid-item class="tool-box-list-i" @click="goNav(item.url)" v-for="(item,index) in toollist"
									:key="index">
									<view class="tool-icon-wrap flex align-center justify-center">
										<image class="tool-box-list-img" :src="item.img" mode="aspectFit"></image>
									</view>
									<text class="tool-box-list-txt">{{item.title}}</text>
								</up-grid-item>
							</up-grid>
						</view>
					</view>
					</view>
				</view>
			</view>
		</template>
	</view>
</template>

<script setup>
	import vipCardComp from '@/components/vipCardComp/vipCardComp'
	import vipAvatar from '@/components/vipAvatar/vipAvatar'
	import {
		ref,
		reactive,
		computed,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app';
	import {
		isPractitioner,
		isPractitionerMode,
		setAppViewRole,
		getPractitionerStatus,
		fetchPractitionerStatus
	} from '@/common/practitioner.js'
	import {
		syncHomeTabBar
	} from '@/common/tabRole.js'
	import {
		syncMsgTabBadge
	} from '@/common/tabBadge.js'
	import {
		getCustomNavSafe
	} from '@/common/navSafe.js'
	const {
		proxy
	} = getCurrentInstance() || {};
	const navSafe = getCustomNavSafe()
	const toollist = reactive([{
			img: '/static/image/my/kf.png',
			title: '客服中心',
			url: '/my/setting/customer'
		},
		{
			img: '/static/image/my/fx.png',
			title: '我的分销',
			url: '/package/tools/referral'
		},
		{
			img: '/static/image/my/yq.png',
			title: '邀请好友',
			url: '/package/tools/invite'
		},
		{
			img: '/static/image/my/td.png',
			title: '我的团队',
			url: '/package/tools/team'
		},
		{
			img: '/static/image/my/jb.png',
			title: '举报中心',
			url: '/package/tools/report'
		},
		{
			img: '/static/image/my/gy.png',
			title: '关于我们',
			url: '/package/tools/about'
		},
		{
			img: '/static/image/my/bz.png',
			title: '帮助中心',
			url: '/my/feedbackIndex/feedbackIndex'
		},
		{
			img: '/static/image/my/yj.png',
			title: '意见反馈',
			url: '/my/feedback/feedback'
		},
		{
			img: '/static/image/my/setting.png',
			title: '设置中心',
			url: '/package/setting/setting'
		}
	]);
	const doctorTools = reactive([{
			img: '/static/image/my/kf.png',
			title: '客服中心',
			url: '/my/setting/customer'
		},
		{
			img: '/static/image/my/fx.png',
			title: '我的分销',
			url: '/package/tools/referral'
		},
		{
			img: '/static/image/my/yq.png',
			title: '邀请好友',
			url: '/package/tools/invite'
		},
		{
			img: '/static/image/my/td.png',
			title: '我的团队',
			url: '/package/tools/team'
		},
		{
			img: '/static/image/my/setting.png',
			title: '设置中心',
			url: '/package/setting/setting'
		},
		{
			img: '/static/image/my/jb.png',
			title: '申诉中心',
			url: '/package/tools/appeal',
			badgeKey: 'appeal'
		},
		{
			img: '/static/image/my/bz.png',
			title: '帮助中心',
			url: '/my/feedbackIndex/feedbackIndex'
		},
		{
			img: '/static/image/my/yj.png',
			title: '意见反馈',
			url: '/my/feedback/feedback'
		}
	]);
	const userName = ref('');
	const avatar = ref('');
	const userId = ref('');
	const invitationCode = ref('');
	const isUserVip = ref(false);
	const isPractitionerVip = ref(false);
	const followCount = ref(0);
	const orderCount = ref(0);
	const couponCount = ref(0);
	const isDoctor = ref(false);
	const navBg = computed(() => '#EAF3F8')
	const canSwitchDoctor = ref(false);
	const doctorName = ref('');
	const professionalTitle = ref('');
	const certified = ref(false);
	const consultCount = ref(0);
	const evaluateCount = ref(0);
	const fansCount = ref(0);
	const walletAmount = ref('0.00');
	const incomeAmount = ref('0.00');
	const todayAppointCount = ref(0);
	const appealBadge = ref(0);

	onLoad(() => {});
	onShow(() => {
		userId.value = uni.getStorageSync('userId')
		if (uni.getStorageSync('token')) {
			fetchPractitionerStatus(proxy.$http).then(() => {
				refreshDoctorFlag()
				syncHomeTabBar()
				syncMsgTabBadge(proxy.$http)
				getUserInfo()
				if (isDoctor.value) {
					loadDoctorData()
				} else {
					getMyData()
				}
			})
		} else {
			resetUser()
			refreshDoctorFlag()
			syncHomeTabBar()
			syncMsgTabBadge(proxy.$http)
		}
	});

	const refreshDoctorFlag = () => {
		canSwitchDoctor.value = isPractitioner()
		isDoctor.value = isPractitionerMode()
		const st = getPractitionerStatus()
		doctorName.value = st.name || ''
		professionalTitle.value = st.professionalTitle || ''
		certified.value = !!st.certified
		if (isDoctor.value && st.avatar) avatar.value = st.avatar
	};

	const switchToUser = () => {
		setAppViewRole('user')
		refreshDoctorFlag()
		syncHomeTabBar()
		syncMsgTabBadge(proxy.$http)
		uni.showToast({
			title: '已切换到用户端',
			icon: 'none'
		})
		setTimeout(() => {
			uni.switchTab({
				url: '/pages/index/index'
			})
		}, 400)
	};

	const switchToDoctor = () => {
		if (!isPractitioner()) {
			uni.showToast({
				title: '请先完成入驻审核',
				icon: 'none'
			})
			return
		}
		setAppViewRole('practitioner')
		refreshDoctorFlag()
		syncHomeTabBar()
		syncMsgTabBadge(proxy.$http)
		uni.showToast({
			title: '已切换到律师端',
			icon: 'none'
		})
		setTimeout(() => {
			uni.switchTab({
				url: '/pages/index/index'
			})
		}, 400)
	};

	const resetUser = () => {
		userName.value = ''
		avatar.value = ''
		invitationCode.value = ''
		isUserVip.value = false
		isPractitionerVip.value = false
		followCount.value = 0
		orderCount.value = 0
		couponCount.value = 0
		consultCount.value = 0
		evaluateCount.value = 0
		fansCount.value = 0
		walletAmount.value = '0.00'
		incomeAmount.value = '0.00'
		todayAppointCount.value = 0
		appealBadge.value = 0
		canSwitchDoctor.value = false
		isDoctor.value = false
	};

	const getMyData = () => {
		proxy.$http.getT('/app/index/myData').then(res => {
			if (res.code == 0) {
				followCount.value = res.data.followCount
				orderCount.value = res.data.orderCount
				couponCount.value = res.data.couponCount
			}
		}).catch(() => {})
		proxy.$http.getT('/app/userWallet/wallet').then(res => {
			if (res.code == 0 && res.data) {
				walletAmount.value = Number(res.data.amount || 0).toFixed(2)
			}
		}).catch(() => {
			walletAmount.value = '0.00'
		})
	};

	const getUserInfo = () => {
		proxy.$http.getT('/app/base/user/info').then(res => {
			if (res.code == 0) {
				userName.value = res.data.userName
				avatar.value = res.data.avatar || avatar.value
				invitationCode.value = res.data.invitationCode
				if (res.data.avatar) {
					uni.setStorageSync('avatar', res.data.avatar)
				}
			}
		}).catch(() => {})
		loadVipBadges()
	};

	const loadVipBadges = () => {
		if (!uni.getStorageSync('token')) {
			isUserVip.value = false
			isPractitionerVip.value = false
			return
		}
		proxy.$http.getT('/app/vip/myInfo').then(res => {
			if (res.code == 0 && res.data) {
				isUserVip.value = !!res.data.isVip
			}
		}).catch(() => {
			isUserVip.value = false
		})
		proxy.$http.getT('/app/practitioner/vip/myInfo').then(res => {
			if (res.code == 0 && res.data) {
				isPractitionerVip.value = !!res.data.isVip
			}
		}).catch(() => {
			isPractitionerVip.value = false
		})
	};

	const loadDoctorData = () => {
		proxy.$http.getT('/app/practitioner/workbench/summary').then(res => {
			if (res.code == 0 && res.data) {
				const d = res.data
				consultCount.value = d.consultCount ?? 0
				evaluateCount.value = d.evaluateCount ?? 0
				fansCount.value = d.fansCount ?? 0
				todayAppointCount.value = d.todayAppointCount ?? 0
				if (d.name) doctorName.value = d.name
				if (d.avatar) avatar.value = d.avatar
				if (d.professionalTitle) professionalTitle.value = d.professionalTitle
				certified.value = !!d.certified
			}
		}).catch(() => {
			consultCount.value = 0
			evaluateCount.value = 0
			fansCount.value = 0
			todayAppointCount.value = 0
		})
		// 与工作台卡片口径对齐，避免 summary 与 daySummary 不一致
		proxy.$http.getT('/app/appointment/daySummary', {
			days: 1
		}).then(res => {
			if (res.code == 0 && Array.isArray(res.data) && res.data[0]) {
				todayAppointCount.value = res.data[0].count || 0
			}
		}).catch(() => {})
		proxy.$http.getT('/app/userWallet/wallet').then(res => {
			if (res.code == 0 && res.data) {
				incomeAmount.value = Number(res.data.incomeAmount != null ? res.data.incomeAmount : 0).toFixed(2)
				walletAmount.value = Number(res.data.amount || 0).toFixed(2)
			}
		}).catch(() => {
			incomeAmount.value = '0.00'
		})
		loadAppealBadge()
	};

	const loadAppealBadge = () => {
		proxy.$http.postJson('/app/report/appealPendingCount', {}).then(res => {
			if (res.code === 0 && res.data) {
				appealBadge.value = Number(res.data.count || 0)
			}
		}).catch(() => {
			appealBadge.value = 0
		})
	};

	const goNav = (url) => {
		if (!url) return
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/pages/public/login'
			})
			return
		}
		uni.navigateTo({
			url: url
		})
	};
</script>

<style lang="scss" scoped>
	.myPage {
		min-height: 100vh;
		background: #EAF3F8;
		box-sizing: border-box;
	}

	.userMy {
		min-height: 100%;
		background: #EAF3F8;
		padding-bottom: calc(120rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
	}

	.topInfo {
		width: 100%;
		background: transparent;
	}

	.doctorMy {
		min-height: 100%;
		background: linear-gradient(to bottom, #F0F4FF, #EAF3F8 280rpx, #EAF3F8);
		padding-bottom: calc(120rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
	}

	.certRow-text {
		margin-left: 6rpx;
	}

	.topUserInfo {
		width: 100%;
		height: auto;
		padding-top: 30rpx;

		.topUserInfo-box {
			width: 686rpx;
			height: 100%;
			padding: 0 30rpx;
			box-sizing: border-box;
		}

		.topUserInfo-box-l {
			/* 小程序 scoped 吃不到子组件 vipAvatar 根节点的 margin-right，间距写在同页文字块上 */
			:deep(.vip-avatar) {
				flex-shrink: 0;
			}

			image,
			.vip-avatar-img {
				width: 78rpx;
				height: 78rpx;
				border-radius: 50%;
			}

			.topUserInfo-box-l-r {
				margin-left: 20rpx;
				min-width: 0;
				flex: 1;
			}

			.topUserInfo-box-l-r-name {
				color: #333333;
				font-size: 30rpx;
				font-weight: bold;
				max-width: 460rpx;
				min-width: 0;
				overflow: visible;
			}

			.vipNameTag {
				flex-shrink: 0;
				margin-left: 10rpx;
				padding: 2rpx 10rpx;
				border-radius: 8rpx;
				font-size: 18rpx;
				font-weight: 600;
				line-height: 1.4;
				color: #8A5220;
				background: linear-gradient(90deg, #FFE7C8 0%, #F5C78A 100%);
			}

			.vipNameTag-pro {
				color: #F3D2B6;
				background: linear-gradient(90deg, #3A3D45 0%, #2A2C31 100%);
			}

			.topUserInfo-box-l-r-phone {
				margin-top: 6rpx;
				color: #989DAC;
				font-size: 22rpx;
				font-weight: 400;
			}

			.titleFull {
				margin-top: 6rpx;
				max-width: 460rpx;
				color: #666666;
				font-size: 22rpx;
				font-weight: 500;
				line-height: 1.4;
				word-break: break-all;
			}

			.certRow {
				margin-top: 8rpx;
				color: #2F6F9E;
				font-size: 22rpx;
			}
		}

	}

	.userNum {
		width: 100%;
		height: auto;
		margin-top: 60rpx;

		.userNum-box {
			width: 686rpx;
			height: 100%;
		}

		.userNum-box-i {
			text-align: center;
		}

		.userNum-box-i-t {
			color: #333333;
			font-size: 38rpx;
			font-weight: bold;
		}

		.userNum-box-i-b {
			color: #989DAC;
			font-size: 26rpx;
		}
	}

	/* 用户端：收紧数据栏并收进白卡 */
	.userMy .userNum {
		margin-top: 28rpx;

		.userNum-box {
			width: 686rpx;
			box-sizing: border-box;
			padding: 28rpx 16rpx;
			background: #ffffff;
			border-radius: 24rpx;
		}

		.userNum-box-i-t {
			font-size: 36rpx;
		}

		.userNum-box-i-b {
			margin-top: 6rpx;
			font-size: 24rpx;
		}
	}

	.loginHint {
		margin-top: 16rpx;
		margin-bottom: 8rpx;

		.loginHint-box {
			width: 686rpx;
			text-align: center;
			font-size: 24rpx;
			color: #2F6F9E;
			background: #EAF3F8;
			border-radius: 16rpx;
			padding: 16rpx 0;
		}
	}

	.walletCard {
		margin-top: 20rpx;

		.walletCard-box {
			width: calc(686rpx - 60rpx);
			padding: 30rpx;
			border-radius: 24rpx;
			background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
			position: relative;
			overflow: hidden;

			&::after {
				content: '¥';
				position: absolute;
				right: 40rpx;
				top: 20rpx;
				font-size: 160rpx;
				color: rgba(255, 255, 255, 0.12);
				font-weight: bold;
			}
		}

		.walletCard-title {
			color: rgba(255, 255, 255, 0.9);
			font-size: 26rpx;
			position: relative;
			z-index: 1;
		}

		.walletCard-amount {
			margin-top: 16rpx;
			color: #ffffff;
			font-size: 48rpx;
			font-weight: bold;
			position: relative;
			z-index: 1;
		}

		.walletCard-actions {
			margin-top: 28rpx;
			position: relative;
			z-index: 1;

			.walletCard-actions-i {
				margin-right: 40rpx;
				color: #ffffff;
				font-size: 24rpx;

				text {
					margin-left: 8rpx;
				}
			}
		}
	}

	.roleSwitch {
		margin-top: 20rpx;

		.roleSwitch-box {
			width: calc(686rpx - 60rpx);
			padding: 28rpx 30rpx;
			background: #ffffff;
			border-radius: 24rpx;
		}

		.roleSwitch-l {
			gap: 16rpx;
		}

		.roleSwitch-title {
			color: #1A1A1A;
			font-size: 30rpx;
			font-weight: bold;
		}

		.roleSwitch-sub {
			margin-top: 6rpx;
			color: #989DAC;
			font-size: 24rpx;
		}
	}

	.authBanner {
		margin-top: 20rpx;

		.authBanner-box {
			width: calc(686rpx - 48rpx);
			padding: 20rpx 24rpx;
			background: #EAF3F8;
			border-radius: 40rpx;
		}

		.authBanner-l {
			color: #333333;
			font-size: 26rpx;

			text {
				margin-left: 10rpx;
			}
		}

		.authBanner-btn {
			padding: 10rpx 24rpx;
			background: #2F6F9E;
			color: #ffffff;
			font-size: 24rpx;
			border-radius: 30rpx;
		}
	}

	.orderInfo {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.orderInfo-box {
			width: 686rpx;
			box-sizing: border-box;
			padding: 28rpx 30rpx 30rpx;
			background-color: #ffffff;
			border-radius: 24rpx;
		}

		.orderInfo-box-title {
			color: #1A1A1A;
			font-size: 30rpx;
			font-weight: bold;
		}

		.orderInfo-box-title-r {
			color: #8A8F9C;
			font-size: 24rpx;
			font-weight: normal;
		}

		.orderInfo-box-list {
			margin-top: 28rpx;

			.orderInfo-box-list-i {
				display: flex;
				align-items: center;
				justify-content: center;
				flex-direction: column;

				image {
					width: 46rpx;
					height: 46rpx;
				}

				text {
					color: #333333;
					font-size: 24rpx;
					margin-top: 10rpx;
				}
			}
		}
	}

	.walletEntry {
		width: 100%;
		margin-top: 20rpx;

		.walletEntry-box {
			width: 686rpx;
			background: #fff;
			border-radius: 24rpx;
			padding: 28rpx 30rpx;
			box-sizing: border-box;
		}

		.walletEntry-label {
			margin-left: 12rpx;
			color: #1A1A1A;
			font-size: 28rpx;
			font-weight: 500;
		}

		.walletEntry-amount {
			margin-right: 8rpx;
			color: #333333;
			font-size: 28rpx;
		}
	}

	.tool {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.tool-box {
			width: 686rpx;
			height: 100%;
			background-color: #ffffff;
			border-radius: 24rpx;
		}

		.tool-box-title {
			color: #1A1A1A;
			font-size: 30rpx;
			font-weight: bold;
			padding: 28rpx 30rpx 8rpx;
		}

		.tool-box-list {
			padding: 8rpx 8rpx 28rpx;

			.tool-box-list-i {
				margin-top: 20rpx;
			}

			.tool-icon-wrap {
				position: relative;
				width: 46rpx;
				height: 46rpx;
			}

			.tool-badge {
				position: absolute;
				top: -12rpx;
				right: -18rpx;
				min-width: 28rpx;
				height: 28rpx;
				padding: 0 6rpx;
				border-radius: 14rpx;
				background: #F56C6C;
				color: #fff;
				font-size: 18rpx;
				line-height: 28rpx;
				text-align: center;
				box-sizing: border-box;
			}

			.tool-box-list-img {
				width: 46rpx;
				height: 46rpx;
			}

			.tool-box-list-txt {
				color: #333333;
				font-size: 24rpx;
				margin-top: 10rpx;
			}
		}
	}

	/* 用户端工具区（与全局 tool 一致，保留选择器避免旧样式残留） */
	.userMy .tool {
		margin-top: 20rpx;
	}
</style>

<style lang="scss" scoped>
	.myPage,
	.doctorMy,
	.userMy {
		background: #F7F9FC;
	}

	.doctorMy,
	.userMy {
		min-height: 100vh;
		padding: 24rpx 32rpx calc(120rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.overviewCard,
	.walletCard-box,
	.accountCard,
	.orderInfo-box,
	.walletEntry-box,
	.tool-box {
		width: 100% !important;
		box-sizing: border-box;
		border: 1px solid #D4E6F0;
		border-radius: 20rpx !important;
		background: #FFFFFF !important;
		box-shadow: 0 6rpx 20rpx rgba(40, 76, 128, .04);
	}

	.overviewCard {
		overflow: hidden;
		border: none;
		box-shadow: 0 14rpx 30rpx rgba(47, 111, 158, .14);
	}

	.topInfo {
		background: transparent;
	}

	.topUserInfo {
		padding-top: 0;
		background: #2F6F9E;
	}

	.topUserInfo .topUserInfo-box {
		width: 100%;
		min-width: 0;
		padding: 28rpx 28rpx 24rpx;
		box-sizing: border-box;
	}

	.topUserInfo .topUserInfo-box-l {
		flex: 1;
		min-width: 0;
	}

	.topUserInfo .topUserInfo-box-l :deep(.vip-avatar),
	.topUserInfo .topUserInfo-box-l image,
	.topUserInfo .topUserInfo-box-l .vip-avatar-img {
		width: 96rpx !important;
		height: 96rpx !important;
		border-radius: 50%;
	}

	.topUserInfo .topUserInfo-box-l :deep(.vip-avatar) {
		border: 3rpx solid rgba(255, 255, 255, .8);
		box-sizing: border-box;
	}

	.topUserInfo .topUserInfo-box-l-r {
		flex: 1;
		min-width: 0;
		margin-left: 20rpx;
	}

	.topUserInfo .topUserInfo-box-l-r-name {
		max-width: 440rpx;
		min-width: 0;
		overflow: hidden;
		color: #FFFFFF;
		font-size: 32rpx;
		font-weight: 700;
		line-height: 1.35;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.topUserInfo .titleFull {
		display: -webkit-box;
		max-width: 440rpx;
		margin-top: 7rpx;
		overflow: hidden;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		color: rgba(255, 255, 255, .78);
		font-size: 22rpx;
		font-weight: 400;
		line-height: 1.5;
	}

	.topUserInfo .topUserInfo-box-l-r-phone {
		margin-top: 7rpx;
		color: rgba(255, 255, 255, .74);
		font-size: 22rpx;
	}

	.topUserInfo .vipNameTag,
	.topUserInfo .vipNameTag-pro {
		margin-left: 10rpx;
		padding: 3rpx 9rpx;
		border-radius: 6rpx;
		background: rgba(255, 255, 255, .18) !important;
		color: #FFFFFF !important;
		font-size: 18rpx;
		font-weight: 600;
	}

	.certRow {
		margin-top: 8rpx;
		color: rgba(255, 255, 255, .88);
		font-size: 21rpx;
	}

	.userNum,
	.userMy .userNum {
		width: auto;
		margin: 0;
		padding: 0 28rpx;
		border-top: none;
		background: #FFFFFF;
	}

	.userNum .userNum-box,
	.userMy .userNum .userNum-box {
		width: 100%;
		padding: 22rpx 0 24rpx;
		background: transparent;
		border-radius: 0;
	}

	.userNum .userNum-box-i {
		flex: 1;
		min-width: 0;
		text-align: center;
	}

	.userNum .userNum-box-i-t,
	.userMy .userNum .userNum-box-i-t {
		color: #2F6F9E;
		font-size: 34rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.userNum .userNum-box-i-b,
	.userMy .userNum .userNum-box-i-b {
		margin-top: 7rpx;
		color: #7D8BA1;
		font-size: 23rpx;
		line-height: 1.4;
	}

	.statDivider {
		width: 1px;
		height: 38rpx;
		flex-shrink: 0;
		background: #D4E6F0;
	}

	.loginHint {
		margin: 0 28rpx 24rpx;
	}

	.loginHint .loginHint-box {
		width: 100%;
		padding: 14rpx 0;
		border-radius: 8rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 22rpx;
		text-align: center;
	}

	.myPage :deep(.vipCard) {
		margin-top: 16rpx;
	}

	.myPage :deep(.vipCard-box) {
		width: 100%;
		min-height: 76rpx;
		padding: 16rpx 22rpx;
		border: 1px solid #DCE9FB;
		border-radius: 16rpx;
		background: #EAF3F8;
		box-shadow: none;
	}

	.myPage :deep(.vipCard-box-title) {
		color: #2F6F9E;
		font-size: 23rpx;
	}

	.myPage :deep(.vipCard-box-tips) {
		color: #42526A;
		font-size: 24rpx;
		font-weight: 500;
	}

	.myPage :deep(.vipCard-box-right .u-icon__icon) {
		color: #2F6F9E !important;
	}

	.walletCard,
	.walletEntry,
	.orderInfo,
	.tool {
		width: 100%;
		margin-top: 16rpx;
	}

	.walletCard .walletCard-box {
		position: relative;
		overflow: hidden;
		padding: 28rpx;
		border-color: #D4E6F0;
		box-shadow: 0 12rpx 28rpx rgba(40, 76, 128, .08);
	}

	.walletCard .walletCard-box::after {
		display: none;
	}

	.walletCard .walletCard-box::before {
		position: absolute;
		top: 0;
		bottom: 0;
		left: 0;
		width: 7rpx;
		background: #2F6F9E;
		content: '';
	}

	.walletCard .walletCard-title {
		position: relative;
		z-index: auto;
		color: #536176;
		font-size: 24rpx;
		font-weight: 600;
	}

	.walletTitle-icon {
		width: 48rpx;
		height: 48rpx;
		margin-right: 12rpx;
		border-radius: 12rpx;
		background: #EAF3F8;
	}

	.walletCard .walletCard-amount {
		position: relative;
		z-index: auto;
		margin-top: 12rpx;
		color: #2F6F9E;
		font-size: 50rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.amountSymbol {
		margin-right: 6rpx;
		color: #2F6F9E;
		font-size: 26rpx;
	}

	.walletCard .walletCard-actions {
		position: relative;
		z-index: auto;
		margin-top: 22rpx;
		padding-top: 20rpx;
		border-top: 1px solid #EAF3F8;
	}

	.walletCard .walletCard-actions-i {
		min-height: 54rpx;
		margin-right: 0;
		padding: 0 18rpx;
		border-radius: 8rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 23rpx;
	}

	.walletCard .walletCard-actions-i text {
		margin-left: 7rpx;
	}

	.walletCard .walletWithdraw {
		margin-left: auto;
		background: #2F6F9E;
		color: #FFFFFF;
	}

	.accountCard {
		margin-top: 20rpx;
		padding: 0 26rpx;
	}

	.accountCard-title {
		padding: 24rpx 0 18rpx;
		color: #172033;
		font-size: 29rpx;
		font-weight: 700;
		line-height: 1.35;
	}

	.accountTitleDivider {
		height: 1px;
		background: #EAF3F8;
	}

	.accountRow {
		min-height: 100rpx;
	}

	.accountRow-main {
		flex: 1;
		min-width: 0;
	}

	.accountRow-icon {
		width: 58rpx;
		height: 58rpx;
		flex-shrink: 0;
		margin-right: 16rpx;
		border-radius: 14rpx;
		background: #EAF3F8;
	}

	.accountRow-title {
		color: #25334A;
		font-size: 27rpx;
		font-weight: 600;
		line-height: 1.35;
	}

	.accountRow-sub {
		margin-top: 5rpx;
		color: #8793A5;
		font-size: 21rpx;
		line-height: 1.4;
	}

	.accountDivider {
		height: 1px;
		margin-left: 74rpx;
		background: #EAF3F8;
	}

	.accountRow-tail {
		flex-shrink: 0;
		margin-left: 14rpx;
		color: #2F6F9E;
		font-size: 22rpx;
	}

	.accountRow-tail text {
		margin-right: 4rpx;
	}

	.walletEntry .walletEntry-box {
		padding: 24rpx 26rpx;
	}

	.walletEntry .walletEntry-label {
		margin-left: 12rpx;
		color: #25334A;
		font-size: 27rpx;
		font-weight: 600;
	}

	.walletEntry .walletEntry-amount {
		margin-right: 8rpx;
		color: #2F6F9E;
		font-size: 27rpx;
		font-weight: 600;
	}

	.orderInfo .orderInfo-box {
		padding: 26rpx;
	}

	.orderInfo .orderInfo-box-title,
	.tool .tool-box-title {
		color: #172033;
		font-size: 29rpx;
		font-weight: 700;
	}

	.orderInfo .orderInfo-box-title-r {
		color: #7D8BA1;
		font-size: 22rpx;
		font-weight: 400;
	}

	.orderInfo .orderInfo-box-list {
		margin-top: 24rpx;
	}

	.orderInfo .orderInfo-box-list-i {
		flex: 1;
		min-width: 0;
	}

	.orderInfo .orderIcon {
		width: 62rpx;
		height: 62rpx;
		border-radius: 14rpx;
		background: #F1F6FD;
	}

	.orderInfo .orderIcon image {
		width: 34rpx;
		height: 34rpx;
	}

	.orderInfo .orderInfo-box-list-i text {
		margin-top: 9rpx;
		color: #536176;
		font-size: 22rpx;
	}

	.tool .tool-box {
		padding: 0;
	}

	.tool .tool-box-title {
		padding: 26rpx 26rpx 20rpx;
		border-bottom: 1px solid #EAF3F8;
	}

	.tool .tool-box-list {
		padding: 10rpx 8rpx 24rpx;
	}

	.tool .tool-box-list-i {
		min-height: 116rpx;
		margin-top: 14rpx;
	}

	.tool .tool-icon-wrap {
		position: relative;
		width: 62rpx;
		height: 62rpx;
		border-radius: 14rpx;
		background: #F1F6FD;
	}

	.tool .tool-box-list-img {
		width: 34rpx;
		height: 34rpx;
	}

	.tool .tool-box-list-txt {
		margin-top: 9rpx;
		color: #536176;
		font-size: 22rpx;
	}

	.tool .tool-badge {
		top: -10rpx;
		right: -14rpx;
		border: 2rpx solid #FFFFFF;
		background: #E55757;
	}

	.doctorMy {
		padding: 0;
		background: #F7F9FC;
	}

	.doctorOverview {
		overflow: visible;
		width: 100% !important;
		border-radius: 0 !important;
		background: transparent !important;
		box-shadow: none;
	}

	.doctorOverview .topUserInfo {
		border-radius: 0 0 40rpx 40rpx;
		background: #2F6F9E;
	}

	.doctorOverview .topUserInfo-box {
		padding: 36rpx 32rpx 92rpx;
	}

	.doctorOverview .topUserInfo-box-l :deep(.vip-avatar) {
		box-shadow: 0 8rpx 22rpx rgba(20, 71, 145, .22);
	}

	.doctorOverview .topUserInfo .topUserInfo-box-l-r-name {
		color: #FFFFFF;
	}

	.doctorOverview .topUserInfo .titleFull {
		color: rgba(255, 255, 255, .8);
	}

	.doctorOverview .topUserInfo .certRow {
		color: rgba(255, 255, 255, .9);
	}

	.doctorOverview .userNum {
		position: relative;
		z-index: 2;
		margin: -62rpx 32rpx 0;
		padding: 0 20rpx;
		border: 1px solid #DFE9F7;
		border-radius: 20rpx;
		background: #FFFFFF;
		box-shadow: 0 14rpx 30rpx rgba(34, 72, 126, .13);
	}

	.doctorOverview .userNum-box {
		padding: 24rpx 0;
	}

	.doctorOverview .walletStatAmount,
	.userOverview .walletStatAmount {
		font-size: 27rpx;
		white-space: nowrap;
	}

	.doctorOverview .walletStatAmount text,
	.userOverview .walletStatAmount text {
		margin-right: 2rpx;
		font-size: 18rpx;
		font-weight: 600;
	}

	.doctorContent {
		padding: 28rpx 32rpx calc(120rpx + env(safe-area-inset-bottom));
	}

	.doctorVipEntry :deep(.vipCard) {
		margin-top: 0;
	}

	.doctorVipEntry :deep(.vipCard-box) {
		min-height: 116rpx;
		padding: 24rpx 28rpx;
		border-color: #CFE1FC;
		border-radius: 18rpx;
		background: #EAF3F8;
		box-shadow: 0 10rpx 24rpx rgba(47, 111, 158, .08);
	}

	.doctorVipEntry :deep(.vipCard-box-title) {
		font-size: 27rpx;
	}

	.doctorVipEntry :deep(.vipCard-box-tips) {
		font-size: 23rpx;
	}

	.quickSection {
		margin-top: 28rpx;
	}

	.moduleHeading {
		padding: 0 4rpx;
		color: #172033;
		font-size: 31rpx;
		font-weight: 700;
		line-height: 1.35;
	}

	.quickGrid {
		display: flex;
		gap: 16rpx;
		margin-top: 16rpx;
	}

	.quickCard {
		min-width: 0;
		min-height: 190rpx;
		flex: 1;
		padding: 22rpx;
		box-sizing: border-box;
		border: 1px solid #E2EAF5;
		border-radius: 18rpx;
		background: #FFFFFF;
		box-shadow: 0 10rpx 24rpx rgba(40, 76, 128, .06);
	}

	.quickCard-accent {
		border-color: #BDD8EE;
		background: #FFFFFF;
	}

	.quickCard-icon {
		width: 58rpx;
		height: 58rpx;
		border-radius: 16rpx;
		background: #EAF3F8;
	}

	.quickCard-accent .quickCard-icon {
		background: #EAF4FB;
	}

	.quickCard-status {
		padding: 5rpx 10rpx;
		border-radius: 6rpx;
		background: #FFFFFF;
		color: #2F6F9E;
		font-size: 19rpx;
		font-weight: 600;
	}

	.quickCard-title,
	.quickCard-sub {
		display: block;
	}

	.quickCard-title {
		margin-top: 20rpx;
		color: #25334A;
		font-size: 26rpx;
		font-weight: 700;
		line-height: 1.35;
	}

	.quickCard-sub {
		display: -webkit-box;
		margin-top: 7rpx;
		overflow: hidden;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		color: #7D8BA1;
		font-size: 20rpx;
		line-height: 1.5;
	}

	.doctorMy .tool {
		margin-top: 28rpx;
	}

	.doctorMy .tool .tool-box {
		border: none;
		border-radius: 0 !important;
		background: transparent !important;
		box-shadow: none;
	}

	.doctorMy .tool .tool-box-title {
		padding: 0 4rpx 16rpx;
		border-bottom: none;
		font-size: 31rpx;
	}

	.doctorMy .tool .tool-box-list {
		padding: 12rpx 8rpx 24rpx;
		border: 1px solid #E2EAF5;
		border-radius: 20rpx;
		background: #FFFFFF;
		box-shadow: 0 10rpx 24rpx rgba(40, 76, 128, .06);
	}

	.userMy {
		padding: 0;
		background: #F7F9FC;
	}

	.userOverview {
		overflow: visible;
		width: 100% !important;
		border-radius: 0 !important;
		background: transparent !important;
		box-shadow: none;
	}

	.userOverview .topUserInfo {
		border-radius: 0 0 40rpx 40rpx;
		background: #2F6F9E;
	}

	.userOverview .topUserInfo-box {
		padding: 38rpx 32rpx 96rpx;
	}

	.userOverview .topUserInfo-box-l :deep(.vip-avatar),
	.userOverview .topUserInfo-box-l image,
	.userOverview .topUserInfo-box-l .vip-avatar-img {
		width: 104rpx !important;
		height: 104rpx !important;
	}

	.userOverview .topUserInfo-box-l :deep(.vip-avatar) {
		box-shadow: 0 8rpx 22rpx rgba(20, 71, 145, .22);
	}

	.userOverview .topUserInfo .topUserInfo-box-l .topUserInfo-box-l-r-name {
		color: #FFFFFF;
	}

	.userOverview .topUserInfo .topUserInfo-box-l .topUserInfo-box-l-r-phone {
		color: rgba(255, 255, 255, .74);
	}

	.userOverview .userNum {
		position: relative;
		z-index: 2;
		margin: -62rpx 32rpx 0;
		padding: 0 20rpx;
		border: 1px solid #DFE9F7;
		border-radius: 20rpx;
		background: #FFFFFF;
		box-shadow: 0 14rpx 30rpx rgba(34, 72, 126, .13);
	}

	.userOverview .userNum-box {
		padding: 24rpx 0;
	}

	.userOverview .loginHint {
		margin: 16rpx 32rpx 0;
	}

	.userContent {
		padding: 28rpx 32rpx calc(120rpx + env(safe-area-inset-bottom));
	}

	.userServiceCard {
		overflow: hidden;
		margin-top: 24rpx;
		border: 1px solid #DFE8F5;
		border-radius: 20rpx;
		background: #FFFFFF;
		box-shadow: 0 12rpx 28rpx rgba(40, 76, 128, .08);
	}

	.userVipEntry :deep(.vipCard) {
		margin-top: 0;
	}

	.userVipEntry :deep(.vipCard-box) {
		min-height: 116rpx;
		padding: 24rpx 28rpx;
		border-color: #CFE1FC;
		border-radius: 18rpx;
		background: #EAF3F8;
		box-shadow: 0 10rpx 24rpx rgba(47, 111, 158, .08);
	}

	.userVipEntry :deep(.vipCard-box-title) {
		font-size: 27rpx;
	}

	.userVipEntry :deep(.vipCard-box-tips) {
		font-size: 23rpx;
	}

	.userServiceCard .orderInfo {
		margin-top: 0;
	}

	.userServiceCard .orderInfo-box {
		padding: 26rpx 28rpx 30rpx;
		border: none;
		border-radius: 0 !important;
		background: #FFFFFF !important;
		box-shadow: none;
	}

	.roleGateway {
		min-height: 112rpx;
		margin-top: 24rpx;
		padding: 20rpx 22rpx;
		box-sizing: border-box;
		border: 1px solid #D4E6F0;
		border-radius: 18rpx;
		background: #FFFFFF;
		box-shadow: 0 8rpx 22rpx rgba(40, 76, 128, .05);
	}

	.roleGateway-main {
		min-width: 0;
		flex: 1;
	}

	.roleGateway-icon {
		width: 58rpx;
		height: 58rpx;
		flex-shrink: 0;
		margin-right: 16rpx;
		border-radius: 16rpx;
		background: #EAF3F8;
	}

	.roleGateway-title,
	.roleGateway-sub {
		display: block;
	}

	.roleGateway-title {
		color: #25334A;
		font-size: 26rpx;
		font-weight: 700;
		line-height: 1.35;
	}

	.roleGateway-sub {
		margin-top: 5rpx;
		color: #8793A5;
		font-size: 20rpx;
		line-height: 1.35;
	}

	.roleGateway-action {
		min-height: 48rpx;
		flex-shrink: 0;
		margin-left: 16rpx;
		padding: 0 13rpx;
		border-radius: 8rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 21rpx;
		font-weight: 600;
	}

	.roleGateway-action text {
		margin-right: 3rpx;
	}

	.roleGateway-doctor {
		border-color: #2F6F9E;
		background: #2F6F9E;
		box-shadow: 0 12rpx 26rpx rgba(47, 111, 158, .18);
	}

	.roleGateway-doctor .roleGateway-icon {
		background: rgba(255, 255, 255, .16);
	}

	.roleGateway-doctor .roleGateway-title {
		color: #FFFFFF;
	}

	.roleGateway-doctor .roleGateway-sub {
		color: rgba(255, 255, 255, .72);
	}

	.roleGateway-doctor .roleGateway-action {
		background: #FFFFFF;
	}

	.userToolSection {
		margin-top: 30rpx;
	}

	.userToolSection .tool-box {
		border: none;
		border-radius: 0 !important;
		background: transparent !important;
		box-shadow: none;
	}

	.userToolSection .tool-box-title {
		padding: 0 4rpx 16rpx;
		border-bottom: none;
		font-size: 31rpx;
	}

	.userToolSection .tool-box-list {
		padding: 12rpx 8rpx 24rpx;
		border: 1px solid #E2EAF5;
		border-radius: 20rpx;
		background: #FFFFFF;
		box-shadow: 0 10rpx 24rpx rgba(40, 76, 128, .06);
	}

	@media screen and (min-width: 768px) {
		.doctorMy,
		.userMy {
			max-width: 750px;
			margin: 0 auto;
		}
	}
</style>
