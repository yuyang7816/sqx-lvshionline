<template>
	<view class="msgPage">
		<!-- #ifndef H5 -->
		<up-navbar title="消息" bgColor="#EAF3F8" :border="false" placeholder :autoBack="false"
			:safeAreaInsetTop="true" :height="navSafe.navBarHeight" :titleWidth="navSafe.titleWidth + 'px'"
			leftIcon="" titleColor="#172033" />
		<!-- #endif -->
		<up-sticky :customNavHeight="navSafe.totalNavHeight" bgColor="#EAF3F8">
			<view class="messageHub">
				<view class="messageHub-inner">
					<view class="messageSearch">
						<up-search color="#263550" searchIconColor="#7D8BA1" placeholderColor="#9AA6B8"
							bgColor="#FFFFFF" shape="round" :showAction="false" placeholder="搜索联系人、聊天记录" v-model="keyword"
							@search="onSearch" @clear="onSearch"></up-search>
					</view>
					<view class="messageEntries flex align-center justify-between">
						<view class="messageEntry flex align-center justify-center" @tap="goNotice">
							<view class="entryIcon">
								<image class="entryIcon-img" src="/static/image/msg/tz.png" mode="aspectFit"></image>
								<view v-if="noticeUnread > 0" class="entryBadge">{{ noticeUnread > 99 ? '99+' : noticeUnread }}</view>
							</view>
							<text class="entryLabel">系统通知</text>
						</view>
						<view class="messageEntry flex align-center justify-center" @tap="focusConsult">
							<view class="entryIcon">
								<image class="entryIcon-img" src="/static/image/msg/zx.png" mode="aspectFit"></image>
							</view>
							<text class="entryLabel">咨询信息</text>
						</view>
						<view class="messageEntry flex align-center justify-center" @tap="goService">
							<view class="entryIcon">
								<image class="entryIcon-img" src="/static/image/msg/kf.png" mode="aspectFit"></image>
							</view>
							<text class="entryLabel">在线客服</text>
						</view>
					</view>
				</view>
			</view>
		</up-sticky>
		<view class="messageContent">
			<view v-if="loggedIn" class="sessionHeading flex align-center justify-between">
				<view class="sessionHeading-main flex align-center">
					<text>最近会话</text>
				</view>
				<text v-if="msgList.length" class="sessionHeading-meta">{{ msgList.length }} 个会话</text>
			</view>
			<view v-if="msgList.length" class="msgList">
				<mgsItem :item="item" v-for="(item,index) in msgList" :key="item.sessionId || index" />
			</view>
			<view v-else class="messageEmpty flex align-center justify-center">
				<view class="messageEmpty-inner">
					<view class="messageEmpty-icon flex align-center justify-center">
						<up-icon name="chat" color="#4A8BB5" size="36"></up-icon>
					</view>
					<text class="messageEmpty-text">{{ loggedIn ? '暂无咨询会话' : '登录后查看消息' }}</text>
					<view v-if="!loggedIn" class="loginTip-btn flex align-center justify-center" @tap="goLogin">去登录</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import mgsItem from '@/components/mgsItem/mgsItem'
	import {
		ref,
		reactive,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow,
		onHide,
		onUnload,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';
	import {
		isPractitionerMode
	} from '@/common/practitioner.js'
	import {
		syncMsgTabBadge,
		applyMsgTabBadge,
		resolveUnreadTotal,
		resolveNoticeUnread
	} from '@/common/tabBadge.js'
	import {
		getCustomNavSafe
	} from '@/common/navSafe.js'
	const {
		proxy
	} = getCurrentInstance() || {};
	const navSafe = getCustomNavSafe()
	const keyword = ref('');
	const msgList = reactive([]);
	const page = ref(1);
	const pages = ref(1);
	const limit = ref(10);
	const loggedIn = ref(!!uni.getStorageSync('token'));
	const noticeUnread = ref(0);
	const listPollTimer = ref(null);

	onLoad(() => {
		loadSessionList(true);
	});
	onShow(() => {
		loggedIn.value = !!uni.getStorageSync('token')
		loadSessionList(true);
		startListPoll();
	});
	onHide(() => {
		stopListPoll();
	});
	onUnload(() => {
		stopListPoll();
	});
	onPullDownRefresh(() => {
		loadSessionList(true);
	});
	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1;
			loadSessionList(false);
		}
	});

	const stopListPoll = () => {
		if (listPollTimer.value) {
			clearInterval(listPollTimer.value)
			listPollTimer.value = null
		}
	}
	const startListPoll = () => {
		stopListPoll()
		if (!uni.getStorageSync('token')) return
		listPollTimer.value = setInterval(() => {
			loadSessionList(true)
		}, 5000)
	}

	const ensureLogin = () => {
		if (uni.getStorageSync('token')) return true
		uni.navigateTo({
			url: '/pages/public/login'
		})
		return false
	}

	const goLogin = () => {
		uni.navigateTo({
			url: '/pages/public/login'
		})
	}

	const goNotice = () => {
		if (!ensureLogin()) return
		uni.navigateTo({
			url: '/pages/msg/noticeList'
		})
	}

	const focusConsult = () => {
		if (!ensureLogin()) return
		// 咨询信息 → 咨询业务列表（本页下方是聊天会话，不重复）
		uni.navigateTo({
			url: isPractitionerMode()
				? '/package/doctorOrder/list'
				: '/package/myConsulting/myConsulting'
		})
	}

	const goService = () => {
		uni.navigateTo({
			url: '/my/setting/customer'
		})
	}

	const onSearch = () => {
		if (!ensureLogin()) return
		loadSessionList(true);
	};

	const loadSessionList = (reset) => {
		loggedIn.value = !!uni.getStorageSync('token')
		if (!loggedIn.value) {
			uni.stopPullDownRefresh();
			msgList.splice(0, msgList.length);
			noticeUnread.value = 0
			syncMsgTabBadge(proxy.$http)
			return
		}
		if (reset) {
			page.value = 1;
		}
		const data = {
			page: page.value,
			limit: limit.value,
			keyword: keyword.value || '',
			viewerRole: isPractitionerMode() ? 'practitioner' : 'user'
		};
		proxy.$http.postJson('/app/chat/sessionPage', data).then(res => {
			uni.stopPullDownRefresh();
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1;
				const records = res.data.records || [];
				if (page.value === 1) {
					msgList.splice(0, msgList.length, ...records);
				} else {
					msgList.push(...records);
				}
			} else {
				msgList.splice(0, msgList.length);
				if (res.code !== 401) {
					uni.showToast({
						title: res.msg || '加载失败',
						icon: 'none'
					});
				}
			}
			refreshUnreadBadge()
		}).catch(() => {
			uni.stopPullDownRefresh();
			msgList.splice(0, msgList.length);
			refreshUnreadBadge()
		});
	};

	const refreshUnreadBadge = () => {
		proxy.$http.getT('/app/chat/unreadCount').then(res => {
			if (res.code == 0 && res.data) {
				noticeUnread.value = resolveNoticeUnread(res.data)
				applyMsgTabBadge(resolveUnreadTotal(res.data))
			} else {
				noticeUnread.value = 0
				applyMsgTabBadge(0)
			}
		}).catch(() => {})
	};
</script>

<style lang="scss" scoped>
	.msgPage {
		padding-bottom: calc(120rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		min-height: 100vh;
		background: #F7F9FC;
	}

	.messageHub {
		width: 100%;
		padding: 8rpx 0 20rpx;
		background: #F7F9FC;
	}

	.messageHub-inner,
	.sessionHeading,
	.msgList {
		width: 686rpx;
		margin: 0 auto;
	}

	.messageSearch {
		overflow: hidden;
		border: 1px solid #D4E6F0;
		border-radius: 38rpx;
		background: #FFFFFF;
		box-shadow: 0 6rpx 18rpx rgba(40, 76, 128, .05);
	}

	.messageSearch :deep(.u-search),
	.messageSearch :deep(.u-search__content) {
		border-radius: 38rpx !important;
	}

	.messageSearch :deep(.u-search__content) {
		min-height: 72rpx;
		padding: 0 22rpx;
		background: #FFFFFF !important;
	}

	.messageSearch :deep(.u-search__content__input) {
		color: #263550 !important;
		font-size: 26rpx;
	}

	.messageEntries {
		margin-top: 18rpx;
		padding: 24rpx 38rpx;
		border: 1px solid #D4E6F0;
		border-radius: 24rpx;
		background: #FFFFFF;
	}

	.messageEntry {
		flex-direction: column;
		min-width: 120rpx;
	}

	.entryIcon,
	.entryIcon-img {
		width: 72rpx;
		height: 72rpx;
	}

	.entryIcon {
		position: relative;
	}

	.entryIcon-img {
		display: block;
		border-radius: 50%;
	}

	.entryBadge {
		position: absolute;
		top: -8rpx;
		right: -12rpx;
		min-width: 32rpx;
		height: 32rpx;
		padding: 0 8rpx;
		box-sizing: border-box;
		border: 2rpx solid #FFFFFF;
		border-radius: 16rpx;
		background: #FF5A5F;
		color: #FFFFFF;
		font-size: 20rpx;
		line-height: 28rpx;
		text-align: center;
	}

	.entryLabel {
		margin-top: 10rpx;
		color: #536176;
		font-size: 24rpx;
		font-weight: 600;
	}

	.messageContent {
		width: 100%;
		min-height: 560rpx;
		padding-top: 14rpx;
		box-sizing: border-box;
		background: #F7F9FC;
	}

	.sessionHeading {
		padding: 8rpx 2rpx 16rpx;
	}

	.sessionHeading-main {
		color: #263550;
		font-size: 30rpx;
		font-weight: 700;
	}

	.sessionHeading-meta {
		color: #8A96AA;
		font-size: 24rpx;
	}

	.msgList {
		background: transparent;
	}

	.msgList :deep(.listItem + .listItem) {
		margin-top: 16rpx;
	}

	.messageEmpty {
		min-height: 460rpx;
		padding: 30rpx 0 90rpx;
		box-sizing: border-box;
		text-align: center;
	}

	.messageEmpty-inner {
		width: 100%;
	}

	.messageEmpty-icon {
		width: 112rpx;
		height: 112rpx;
		margin: 0 auto;
		border-radius: 50%;
		background: #E5F0FF;
	}

	.messageEmpty-text {
		display: block;
		margin-top: 22rpx;
		color: #7C899F;
		font-size: 27rpx;
	}

	.loginTip-btn {
		width: 184rpx;
		height: 72rpx;
		margin: 28rpx auto 0;
		border-radius: 8rpx;
		background: #2F6F9E;
		color: #FFFFFF;
		font-size: 27rpx;
		font-weight: 600;
	}
</style>
