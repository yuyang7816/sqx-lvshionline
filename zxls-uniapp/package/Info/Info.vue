<template>
	<view class="infoPage">
		<!-- #ifndef H5 -->
		<up-navbar :bgColor="bgColor" :border="false" placeholder :autoBack="false" :safeAreaInsetTop="true"
			:height="navSafe.navBarHeight" :titleWidth="0" leftIcon="">
			<template #left>
				<view class="nav-capsule-safe flex align-center" :style="navContentStyle" @tap="gonaBack">
					<view class="topLieft flex align-center justify-center">
						<up-icon name="arrow-left" color="#2F6F9E" size="16"></up-icon>
					</view>
				</view>
			</template>
		</up-navbar>
		<!-- #endif -->

		<view class="profileHero">
			<view class="pageInner">
				<view class="profileTop flex align-start">
					<view class="profileAvatar">
						<vipAvatar :show="!!doctorInfo.isVip" audience="practitioner" size="144rpx" placement="tr">
							<image class="vip-avatar-img" :src="doctorInfo.avatar || '/static/logo.png'" mode="aspectFill"></image>
						</vipAvatar>
					</view>
					<view class="profileIdentity">
						<view class="profileNameLine flex align-center">
							<text class="docName">{{ doctorInfo.name || '匿名' }}</text>
							<view class="certifiedMark flex align-center">
								<image src="/package/static/image/rz.png" mode="aspectFit"></image>
								<text>已认证</text>
							</view>
							<text v-if="doctorInfo.isVip" class="vipProTag">会员</text>
						</view>
						<text class="profileTitle">{{ doctorInfo.professionalTitle || '律师' }}</text>
						<view v-if="identityTroubles.length" class="profileTags flex flex-wrap">
							<text class="profileTag" v-for="(item, index) in identityTroubles" :key="item.troubleId || index">
								{{ item.troubleName }}
							</text>
							<text v-if="identityMoreCount" class="profileTag profileTag-more">+{{ identityMoreCount }}</text>
						</view>
					</view>
					<view v-if="!isSelf" class="followAction flex align-center justify-center" @tap="setIsFollow">
						<up-icon :name="doctorInfo.isFollow ? 'heart-fill' : 'heart'" color="#2F6F9E" size="15"></up-icon>
						<text>{{ doctorInfo.isFollow ? '已关注' : '关注' }}</text>
					</view>
				</view>

				<view class="profileStats flex align-center">
					<view class="profileStat">
						<view class="profileStatValue">{{ doctorInfo.licenseYear || doctorInfo.workYears || 0 }}<text>年</text></view>
						<text class="profileStatLabel">从业年限</text>
					</view>
					<view class="profileStatDivider"></view>
					<view class="profileStat">
						<view class="profileStatValue">{{ doctorInfo.served || doctorInfo.serviceCount || 0 }}<text>人</text></view>
						<text class="profileStatLabel">服务人数</text>
					</view>
					<view class="profileStatDivider"></view>
					<view class="profileStat">
						<view class="profileStatValue">{{ displayGoodCount }}<text>{{ goodUnit }}</text></view>
						<text class="profileStatLabel">累计好评</text>
					</view>
				</view>

				<view v-if="!isSelf" class="consultActions flex">
					<view class="consultAction flex align-center justify-center" @tap="goNav('/package/order/order?practitionerId=' + id + '&consultType=1')">
						<image src="/package/static/image/twzx.png" mode="aspectFit"></image>
						<text>图文咨询</text>
					</view>
					<view class="consultAction flex align-center justify-center" @tap="goNav('/package/order/order?practitionerId=' + id + '&consultType=2')">
						<image src="/package/static/image/dhzx.png" mode="aspectFit"></image>
						<text>电话咨询</text>
					</view>
				</view>
				<view v-else class="selfTip">这是你的律师主页</view>
			</view>
		</view>

		<vipCardComp />

		<view class="detailContent">
			<view v-if="doctorInfo.description" class="contentSection">
				<view class="sectionInner">
					<view class="sectionHeader flex align-center">
						<view class="sectionMarker"></view>
						<text class="sectionTitle">个人简介</text>
					</view>
					<text class="introText">{{ doctorInfo.description }}</text>
				</view>
			</view>

			<view v-if="abilityDescriptions.length || abilityTags.length" class="contentSection">
				<view class="sectionInner">
					<view class="sectionHeader flex align-center">
						<view class="sectionMarker"></view>
						<text class="sectionTitle">擅长方向</text>
					</view>
					<view v-if="abilityDescriptions.length" class="abilityList">
						<view class="abilityItem" v-for="(item, index) in visibleAbilityDescriptions" :key="'desc-' + index">
							<view class="abilityHead flex align-center">
								<view class="abilityDot"></view>
								<text>{{ item.name }}</text>
							</view>
							<text class="abilityText">{{ item.description }}</text>
						</view>
						<view v-if="hasAbilityDescriptionOverflow" class="abilityExpand flex align-center justify-center" @tap="abilityExpanded = !abilityExpanded">
							<text>{{ abilityExpanded ? '收起擅长方向' : '查看全部 ' + abilityDescriptions.length + ' 个方向' }}</text>
							<up-icon :name="abilityExpanded ? 'arrow-up' : 'arrow-down'" color="#2F6F9E" size="14"></up-icon>
						</view>
					</view>
					<view v-else class="abilityTags flex flex-wrap">
						<text class="abilityTag" v-for="(item, index) in visibleAbilityTags" :key="item.troubleId || index">
							{{ item.troubleName }}
						</text>
						<view v-if="hasAbilityTagOverflow" class="abilityExpand abilityTagExpand flex align-center" @tap="abilityExpanded = !abilityExpanded">
							<text>{{ abilityExpanded ? '收起' : '全部 ' + abilityTags.length + ' 个方向' }}</text>
							<up-icon :name="abilityExpanded ? 'arrow-up' : 'arrow-down'" color="#2F6F9E" size="14"></up-icon>
						</view>
						</view>
					</view>
			</view>

			<view v-if="certificateUrls.length" class="contentSection certificateSection">
				<view class="sectionInner">
					<view class="sectionHeader flex align-center justify-between">
						<view class="flex align-center">
							<view class="sectionMarker"></view>
							<text class="sectionTitle">资质证书</text>
						</view>
						<text class="sectionMeta">共 {{ certificateUrls.length }} 张</text>
					</view>
					<view class="certificateGrid">
						<image v-for="(url, index) in certificateUrls" :key="url || index" class="certificateImage"
							:src="url" mode="aspectFit" @tap="previewCertificate(index)"></image>
					</view>
				</view>
			</view>

			<view v-if="complaintList.length > 0" class="contentSection complaintSection">
				<view class="sectionInner">
					<view class="sectionHeader flex align-center justify-between">
						<view class="flex align-center">
							<view class="sectionMarker complaintMarker"></view>
							<text class="sectionTitle">投诉公示</text>
						</view>
						<text class="sectionMeta">共 {{ complaintTotal }} 条</text>
					</view>
					<view class="complaintItem" v-for="(item, index) in complaintList" :key="item.id || index">
						<text class="complaintReason">{{ item.reasonText || '用户投诉' }}</text>
						<view class="complaintMeta flex align-center justify-between">
							<text>{{ formatComplaintTime(item.createTime) }}</text>
							<text>{{ complaintStatusText(item.status) }}</text>
						</view>
					</view>
				</view>
			</view>

			<view v-if="practitionerList.length" class="contentSection reviewSection">
				<view class="sectionInner">
					<view class="sectionHeader flex align-center justify-between">
						<view class="flex align-center">
							<view class="sectionMarker"></view>
							<text class="sectionTitle">委托人评价</text>
						</view>
						<view class="sectionMore flex align-center" @tap="goNav('/package/evaluate/evaluate?id=' + id)">
							<text>全部</text>
							<up-icon name="arrow-right" color="#8C96A8" size="14"></up-icon>
						</view>
					</view>
					<evaluateItem width="686rpx" :item="item" v-for="(item, index) in practitionerList" :key="item.id || index" />
				</view>
			</view>
		</view>

		<view class="bottomRight">
			<view class="bottomRight-i flex align-center justify-center" @tap="onShare">
				<image src="/package/static/image/shareIcon.png" mode="aspectFit"></image>
				分享
			</view>
			<view class="bottomRight-i flex align-center justify-center" @tap="onReport">
				<image src="/package/static/image/jubao.png" mode="aspectFit"></image>
				举报
			</view>
		</view>
	</view>
</template>

<script setup>
	import evaluateItem from '@/components/evaluateItem/evaluateItem'
	import vipCardComp from '@/components/vipCardComp/vipCardComp'
	import vipAvatar from '@/components/vipAvatar/vipAvatar'
	import {
		getCustomNavSafe,
		buildNavContentStyle
	} from '@/common/navSafe.js'
	import {
		ref,
		reactive,
		computed,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom,
		onShareAppMessage
	} from '@dcloudio/uni-app';
	import {
		buildPageShareLink,
		copyText
	} from '@/common/inviteShare.js'
	import {
		BRAND_NAME
	} from '@/common/brand.js'
	const {
		proxy
	} = getCurrentInstance();
	const navSafe = getCustomNavSafe()
	const navContentStyle = buildNavContentStyle()
	const bgColor = ref('#EAF3F8');
	const id = ref(''); //医生id
	const doctorInfo = reactive({}); //医生信息
	const practitionerTroubles = reactive([]); //法律分类列表
	const practitionerList = reactive([]); //评价列表
	const complaintList = reactive([]); //投诉公示
	const complaintTotal = ref(0);
	const certificateUrls = computed(() => {
		return Array.isArray(doctorInfo.certificateUrls)
			? doctorInfo.certificateUrls.filter((url) => String(url || '').trim())
			: []
	})
	const displayGoodCount = computed(() => {
		if (doctorInfo.goodReview != null && doctorInfo.goodReview !== '') return doctorInfo.goodReview
		if (doctorInfo.goodRate != null && doctorInfo.goodRate !== '') return doctorInfo.goodRate
		if (doctorInfo.finalScore != null && doctorInfo.finalScore !== '') return doctorInfo.finalScore
		return 0
	})
	const goodUnit = computed(() => {
		if (doctorInfo.goodReview != null && doctorInfo.goodReview !== '') return '次'
		if (doctorInfo.goodRate != null || doctorInfo.finalScore != null) return '分'
		return '次'
	})
	const identityTroubles = computed(() => {
		const list = Array.isArray(doctorInfo.troubles) ? doctorInfo.troubles : []
		return list.slice(0, 3)
	})
	const identityMoreCount = computed(() => {
		const list = Array.isArray(doctorInfo.troubles) ? doctorInfo.troubles : []
		return Math.max(0, list.length - identityTroubles.value.length)
	})
	const abilityExpanded = ref(false)
	const abilityDescriptions = computed(() => {
		const descriptions = Array.isArray(doctorInfo.troubleDescs) ? doctorInfo.troubleDescs : []
		const troubles = Array.isArray(doctorInfo.troubles) ? doctorInfo.troubles : []
		return descriptions.map((description, index) => ({
			name: (troubles[index] && troubles[index].troubleName) || '擅长方向',
			description: String(description || '').trim()
		})).filter((item) => item.description)
	})
	const abilityTags = computed(() => {
		return Array.isArray(doctorInfo.troubles) ? doctorInfo.troubles : []
	})
	const visibleAbilityDescriptions = computed(() => {
		return abilityExpanded.value ? abilityDescriptions.value : abilityDescriptions.value.slice(0, 3)
	})
	const visibleAbilityTags = computed(() => {
		return abilityExpanded.value ? abilityTags.value : abilityTags.value.slice(0, 6)
	})
	const hasAbilityDescriptionOverflow = computed(() => abilityDescriptions.value.length > 3)
	const hasAbilityTagOverflow = computed(() => abilityTags.value.length > 6)
	const isSelf = computed(() => {
		const uid = uni.getStorageSync('userId')
		if (doctorInfo.userId && uid && String(doctorInfo.userId) === String(uid)) return true
		let pid = ''
		try {
			const status = uni.getStorageSync('practitionerStatus')
			const obj = typeof status === 'string' ? JSON.parse(status || '{}') : (status || {})
			pid = obj.practitionerId
		} catch (e) {}
		return !!(id.value && pid && String(id.value) === String(pid))
	})
	onLoad(option => {
		const pid = option.id || option.practitionerId
		if (pid) {
			id.value = pid
			getInfos();
			pagePractitioner();
			loadComplaints();
		} else {
			uni.showToast({
				title: '律师信息缺失',
				icon: 'none'
			})
		}
	});
	//获取医生评价列表
	const pagePractitioner = () => {
		let data = {
			page: 1,
			limit: 5,
			practitionerId: id.value
		}
		proxy.$http.postJson('/app/user/comment/pagePractitioner', data).then(res => {
			if (res.code == 0) {
				practitionerList.splice(0, practitionerList.length, ...res.data.records)
			}
		})
	};
	// 投诉公示（仅平台已处理且未申诉通过的记录）
	const loadComplaints = () => {
		proxy.$http.postJson('/app/report/publicPage', {
			page: 1,
			limit: 10,
			practitionerId: Number(id.value)
		}).then(res => {
			if (res.code === 0 && res.data) {
				complaintList.splice(0, complaintList.length, ...(res.data.records || []))
				complaintTotal.value = res.data.total || complaintList.length
			}
		}).catch(() => {})
	};
	const formatComplaintTime = (t) => {
		if (!t) return ''
		return String(t).replace('T', ' ').slice(0, 10)
	};
	const previewCertificate = (index) => {
		uni.previewImage({
			current: certificateUrls.value[index],
			urls: certificateUrls.value
		})
	};
	const complaintStatusText = (status) => {
		const map = {
			0: '平台处理中',
			1: '平台已处理',
			2: '投诉未成立'
		}
		return map[status] || '平台处理中'
	};
	//关注/取消关注
	const setIsFollow = () => {
		if (isSelf.value) {
			uni.showToast({
				title: '不能关注自己',
				icon: 'none'
			})
			return
		}
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/pages/public/login'
			})
			return
		}
		let data = {
			userId: uni.getStorageSync('userId'),
			targetUserId: doctorInfo.userId
		}
		uni.showLoading({
			title: '加载中...'
		})
		proxy.$http.postJson('/app/userFollow/save', data).then(res => {
			uni.hideLoading()
			if (res.code == 0) {
				getInfos();
			} else {
				uni.showToast({
					title: res.msg,
					icon: 'none'
				})
			}
		})
	};
	//获取医生详情
	const getInfos = () => {
		let data = {
			id: id.value,
			userId: uni.getStorageSync('userId')
		}
		proxy.$http.postJson('/app/practitioner/info', data).then(res => {
			if (res.code == 0) {
				Object.assign(doctorInfo, res.data)
				abilityExpanded.value = false
			} else {
				uni.hideLoading()
				uni.showToast({
					title: res.msg,
					icon: 'none'
				})
			}
		})
	};
	const goNav = (url) => {
		uni.navigateTo({
			url: url
		})
	};
	const gonaBack = () => {
		uni.navigateBack()
	};
	const onShare = () => {
		const path = '/package/Info/Info?id=' + id.value
		const link = buildPageShareLink(path)
		copyText(link, '链接已复制')
	};
	onShareAppMessage(() => ({
		title: (doctorInfo.name ? `${doctorInfo.name} · ${BRAND_NAME}` : BRAND_NAME),
		path: '/package/Info/Info?id=' + id.value
	}));
	const onReport = () => {
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/pages/public/login'
			})
			return
		}
		if (isSelf.value) {
			uni.showToast({
				title: '不能举报自己',
				icon: 'none'
			})
			return
		}
		uni.showActionSheet({
			itemList: ['虚假资质', '服务态度差', '诱导私下交易', '其他违规'],
			success: (ret) => {
				const reasons = ['fake_cert', 'bad_attitude', 'offline_trade', 'other']
				const texts = ['虚假资质', '服务态度差', '诱导私下交易', '其他违规']
				const idx = ret.tapIndex
				uni.navigateTo({
					url: `/package/tools/reportSubmit?targetId=${id.value}&reasonCode=${reasons[idx]}&reasonText=${encodeURIComponent(texts[idx])}`
				})
			}
		})
	};
</script>

<style lang="scss">
	.topLieft {
		color: #ffffff;
		font-size: 30rpx;
		font-weight: 500;

		.topLieft-icon {
			margin-right: 0;
		}
	}

	.bgColorTop {
		width: 100%;
		background: #ffffff;
		position: relative;
		padding-top: 40rpx;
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
		/* 确保在垂直渐变之上 */
	}

	.bgColorTop::after {
		content: "";
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to bottom, transparent, #ffffff);
		/* 垂直渐变，结束颜色为透明 */
		z-index: 2;
		/* 确保在水平渐变之上 */
	}

	.userInfo {
		width: 100%;
		height: auto;
		position: relative;
		z-index: 3;

		.userInfo-box {
			width: 686rpx;
			height: 100%;
			background: linear-gradient(-36deg, #ECF1FF 0%, #FFFFFF 100%);
			border-radius: 24rpx;
		}

		.userInfo-box-info {
			margin-top: 40rpx;
			padding: 0 50rpx;

			.userInfo-box-info-l {
				width: calc(100% - 160rpx);
				min-width: 0;

				.userInfo-box-info-l-txt {
					color: #333333;
					font-size: 26rpx;
					margin-top: 10rpx;
					font-weight: 500;
					overflow: hidden;
					text-overflow: ellipsis;
					display: -webkit-box;
					-webkit-line-clamp: 2;
					-webkit-box-orient: vertical;
					word-break: break-all;
				}

				.userInfo-box-info-l-t {
					.docName {
						color: #1A1A1A;
						font-size: 40rpx;
						font-weight: bold;
					}

					image {
						width: 28rpx;
						height: 34rpx;
						margin: 0 8rpx 0 16rpx;
					}

					.certifiedTxt {
						color: #D18855;
						font-size: 26rpx;
						font-weight: bold;
					}

					.vipProTag {
						margin-left: 12rpx;
						padding: 2rpx 12rpx;
						border-radius: 8rpx;
						font-size: 20rpx;
						font-weight: 600;
						line-height: 1.4;
						color: #F3D2B6;
						background: linear-gradient(90deg, #3A3D45 0%, #2A2C31 100%);
					}
				}

				.userInfo-box-info-l-lable {


					.userInfo-box-info-l-lable-i {
						margin-top: 10rpx;
						background-color: #EAF3F8;
						color: #2F6F9E;
						font-size: 24rpx;
						border-radius: 10rpx;
						padding: 10rpx;
						margin-right: 10rpx;
					}
				}
			}

			.userInfo-box-info-r {
				flex-direction: column;

				.vip-avatar image,
				.vip-avatar .vip-avatar-img,
				> image {
					width: 124rpx;
					height: 124rpx;
					border-radius: 50%;
				}

				.userInfo-box-info-r-b {
					width: 150rpx;
					// padding: 0 10rpx;
					height: 51rpx;
					border-radius: 26rpx;
					border: 1px solid #2F6F9E;
					color: #2F6F9E;
					font-size: 26rpx;
					font-weight: 500;
					margin-top: 20rpx;

					image {
						width: 38rpx;
						height: 34rpx;
						border-radius: 0;
					}
				}
			}
		}

		.userInfo-box-num {
			margin-top: 30rpx;
			padding: 0 60rpx;

			.userInfo-box-num-l {
				width: 1px;
				height: 41rpx;
				background-color: #C7C7C7;
			}

			.userInfo-box-num-i {
				text-align: center;

				.userInfo-box-num-it {
					color: #000000;
					font-size: 24rpx;

					text {
						font-size: 44rpx;
						font-weight: bold;
					}
				}

				.userInfo-box-num-il {
					color: #999999;
					font-size: 24rpx;
				}
			}
		}

		.userInfo-box-btn {
			width: 100%;
			height: 80rpx;
			margin-top: 50rpx;

			.selfTip {
				width: 100%;
				text-align: center;
				color: #999999;
				font-size: 26rpx;
				line-height: 80rpx;
			}

			.userInfo-box-btn-l {
				width: 50%;
				height: 100%;
				border-radius: 0 0 0 24rpx;
				background: linear-gradient(-18deg, #2F6F9E 0%, #4A8BB5 100%);
				position: relative;

				image {
					width: 42rpx;
					height: 42rpx;
				}

				text {
					color: #FFFFFF;
					font-size: 30rpx;
					font-weight: 500;
					margin-left: 10rpx;
				}

				.userInfo-box-btn-ls {
					position: absolute;
					top: 0;
					right: 0;
					width: 0;
					height: 0;
					border-top: 0 solid transparent;
					border-bottom: 80rpx solid transparent;
					/* 盒子高度 */
					border-right: 26rpx solid #ffffff;
					/* 白色直角三角形 */
				}
			}

			.userInfo-box-btn-r {
				width: 50%;
				height: 100%;
				border-radius: 0 0 24rpx 0;
				background: linear-gradient(-18deg, #2F6F9E 0%, #4A8BB5 100%);
				position: relative;

				image {
					width: 42rpx;
					height: 42rpx;
				}

				text {
					color: #FFFFFF;
					font-size: 30rpx;
					font-weight: 500;
					margin-left: 10rpx;
				}

				.userInfo-box-btn-rs {
					position: absolute;
					top: 0;
					left: 0;
					width: 0;
					height: 0;
					border-top: 80rpx solid transparent;
					/* 盒子高度 */
					border-bottom: 0 solid transparent;
					border-left: 26rpx solid #ffffff;
					/* 白色直角三角形 */
				}
			}
		}
	}

	.userDetail {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.userDetail-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			background-color: #ffffff;
			border-radius: 24rpx;
			padding: 40rpx 30rpx;
		}

		.userDetail-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;
		}

		.userDetail-box-titles {
			color: #333333;
			font-size: 26rpx;
			font-weight: 500;
			margin-top: 20rpx;
		}

		.userDetail-box-txts {
			margin-top: 10rpx !important;
		}

		.userDetail-box-txt {
			color: #666666;
			font-size: 26rpx;
			margin-top: 20rpx;
		}
	}

	.complaint {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.complaint-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			background-color: #ffffff;
			padding: 35rpx 30rpx;
			border-radius: 24rpx;
		}

		.complaint-box-title {
			margin-bottom: 8rpx;

			.complaint-box-title-l {
				color: #333333;
				font-size: 32rpx;
				font-weight: bold;
			}

			.complaint-box-title-r {
				color: #999999;
				font-size: 24rpx;
			}
		}

		.complaint-item {
			padding: 24rpx 0;
			border-bottom: 1px solid #F0F0F0;

			&:last-child {
				border-bottom: none;
				padding-bottom: 0;
			}
		}

		.complaint-item-reason {
			color: #333333;
			font-size: 28rpx;
			margin-bottom: 10rpx;
		}

		.complaint-item-meta {
			color: #999999;
			font-size: 24rpx;
		}
	}

	.evaluate {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.evaluate-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			background-color: #ffffff;
			padding: 35rpx 30rpx;
			border-radius: 24rpx;
		}

		.evaluate-box-title {
			.evaluate-box-title-l {
				color: #333333;
				font-size: 32rpx;
				font-weight: bold;
			}

			.evaluate-box-title-r {
				color: #999999;
				font-size: 26rpx;
			}
		}
	}

	.bottomRight {
		width: 132rpx;
		height: auto;
		position: fixed;
		right: 24rpx;
		bottom: calc(48rpx + constant(safe-area-inset-bottom));
		bottom: calc(48rpx + env(safe-area-inset-bottom));
		z-index: 20;

		.bottomRight-i {
			width: 100%;
			height: 64rpx;
			background: linear-gradient(-18deg, #2F6F9E 0%, #4A8BB5 100%);
			border-radius: 32rpx;
			margin-top: 20rpx;
			color: #ffffff;
			font-size: 24rpx;
			font-weight: 500;
			box-shadow: 0 8rpx 20rpx rgba(47, 111, 158, 0.25);

			image {
				width: 32rpx;
				height: 32rpx;
				margin-right: 6rpx;
			}
		}
	}
</style>

<style lang="scss">
	.infoPage {
		min-height: 100vh;
		padding-bottom: calc(48rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
		background: #EAF3F8;
		color: #172033;
	}

	.infoPage .topLieft {
		width: 64rpx;
		height: 64rpx;
		color: #2F6F9E;
	}

	.navActions {
		height: 64rpx;
		padding-right: 24rpx;
	}

	.navAction {
		padding: 10rpx 12rpx;
		color: rgba(255, 255, 255, 0.9);
		font-size: 24rpx;
		font-weight: 500;
	}

	.pageInner,
	.sectionInner {
		width: 686rpx;
		margin: 0 auto;
	}

	.profileHero {
		padding: 8rpx 0 28rpx;
		background: #EAF3F8;
	}

	.profileHero .pageInner {
		padding: 30rpx 24rpx 24rpx;
		background: #FFFFFF;
		border: 1rpx solid #D4E6F0;
		border-radius: 16rpx;
		box-shadow: 0 10rpx 24rpx rgba(47, 76, 115, 0.05);
	}

	.profileTop {
		min-width: 0;
		align-items: center;
	}

	.profileAvatar {
		width: 144rpx;
		height: 144rpx;
		flex-shrink: 0;
		padding: 4rpx;
		box-sizing: border-box;
		border: 2rpx solid #CFE2FF;
		border-radius: 50%;
	}

	.profileAvatar .vip-avatar,
	.profileAvatar .vip-avatar-img {
		width: 132rpx !important;
		height: 132rpx !important;
		border-radius: 50%;
	}

	.profileIdentity {
		flex: 1;
		min-width: 0;
		margin-left: 22rpx;
	}

	.profileNameLine {
		min-width: 0;
	}

	.docName {
		max-width: 180rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #1E2C43;
		font-size: 38rpx;
		font-weight: 700;
	}

	.certifiedMark {
		flex-shrink: 0;
		margin-left: 12rpx;
		color: #4F7FBE;
		font-size: 22rpx;
	}

	.certifiedMark image {
		width: 24rpx;
		height: 28rpx;
		margin-right: 4rpx;
	}

	.vipProTag {
		flex-shrink: 0;
		margin-left: 10rpx;
		padding: 2rpx 8rpx;
		border-radius: 6rpx;
		background: #273750;
		color: #F5D5B7;
		font-size: 20rpx;
		font-weight: 600;
	}

	.profileTitle {
		display: block;
		margin-top: 8rpx;
		white-space: normal;
		word-break: break-all;
		color: #76859A;
		font-size: 24rpx;
		line-height: 1.5;
	}

	.profileTags {
		margin-top: 10rpx;
	}

	.profileTag {
		max-width: 148rpx;
		margin: 0 8rpx 8rpx 0;
		padding: 4rpx 10rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		border-radius: 6rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 20rpx;
	}

	.profileTag-more {
		max-width: none;
	}

	.followAction {
		width: 112rpx;
		height: 56rpx;
		flex-shrink: 0;
		box-sizing: border-box;
		margin-left: 12rpx;
		border: 1px solid #B8D5FE;
		border-radius: 8rpx;
		background: #F4F9FF;
		color: #2F6F9E;
		font-size: 22rpx;
	}

	.followAction text {
		white-space: nowrap;
		margin-left: 4rpx;
	}

	.followAction .u-icon {
		transform: translateY(2rpx);
	}

	.profileStats {
		margin-top: 24rpx;
		padding: 20rpx 0;
		background: #F5F8FD;
		border-radius: 8rpx;
	}

	.profileStat {
		flex: 1;
		min-width: 0;
		text-align: center;
	}

	.profileStatValue {
		color: #2F6F9E;
		font-size: 36rpx;
		font-weight: 700;
		line-height: 1.15;
	}

	.profileStatValue text {
		margin-left: 2rpx;
		font-size: 22rpx;
		font-weight: 500;
	}

	.profileStatLabel {
		display: block;
		margin-top: 8rpx;
		color: #7B899B;
		font-size: 22rpx;
	}

	.profileStatDivider {
		width: 1px;
		height: 48rpx;
		background: #D4E6F0;
	}

	.consultActions {
		gap: 14rpx;
		margin-top: 22rpx;
	}

	.consultAction {
		flex: 1;
		height: 80rpx;
		border: 1px solid #2F6F9E;
		border-radius: 8rpx;
		background: #2F6F9E;
		color: #FFFFFF;
		font-size: 28rpx;
		font-weight: 600;
	}

	.consultAction image {
		width: 36rpx;
		height: 36rpx;
		margin-right: 10rpx;
	}

	.consultAction:nth-child(2) {
		background: #F1F7FF;
		border-color: #C4DCFE;
		color: #2F6F9E;
	}

	.selfTip {
		margin-top: 28rpx;
		padding: 20rpx 0;
		border-top: 1px solid #E7EDF5;
		color: #7B899B;
		font-size: 24rpx;
		text-align: center;
	}

	.detailContent {
		margin-top: 20rpx;
	}

	.contentSection {
		margin-top: 20rpx;
		padding: 36rpx 0;
		background: #FFFFFF;
	}

	.sectionHeader {
		min-width: 0;
	}

	.sectionMarker {
		width: 8rpx;
		height: 32rpx;
		flex-shrink: 0;
		margin-right: 14rpx;
		border-radius: 4rpx;
		background: #2F6F9E;
	}

	.sectionTitle {
		color: #172033;
		font-size: 32rpx;
		font-weight: 700;
	}

	.sectionMeta,
	.sectionMore {
		color: #8C96A8;
		font-size: 24rpx;
	}

	.sectionMore {
		padding: 6rpx 0 6rpx 16rpx;
	}

	.sectionMore .u-icon {
		margin-left: 4rpx;
	}

	.introText {
		display: block;
		margin-top: 22rpx;
		color: #4D5A70;
		font-size: 27rpx;
		line-height: 1.8;
		white-space: pre-line;
	}

	.certificateGrid {
		display: flex;
		flex-wrap: wrap;
		margin-top: 20rpx;
	}

	.certificateImage {
		width: calc((100% - 24rpx) / 3);
		height: 190rpx;
		margin: 0 12rpx 12rpx 0;
		border: 1rpx solid #DCE8F7;
		border-radius: 10rpx;
		background: #EAF3F8;
		box-sizing: border-box;
	}

	.certificateImage:nth-child(3n) {
		margin-right: 0;
	}

	.abilityList {
		margin-top: 18rpx;
	}

	.abilityItem {
		padding: 22rpx 0;
		border-bottom: 1px solid #EEF1F6;
	}

	.abilityItem:last-child {
		padding-bottom: 0;
		border-bottom: none;
	}

	.abilityHead {
		color: #1E2C43;
		font-size: 28rpx;
		font-weight: 600;
	}

	.abilityDot {
		width: 10rpx;
		height: 10rpx;
		flex-shrink: 0;
		margin-right: 12rpx;
		border-radius: 50%;
		background: #4A8BB5;
	}

	.abilityText {
		display: block;
		margin: 10rpx 0 0 22rpx;
		color: #6D7A90;
		font-size: 26rpx;
		line-height: 1.65;
	}

	.abilityExpand {
		height: 64rpx;
		margin-top: 22rpx;
		border: 1px solid #D6E6FF;
		border-radius: 8rpx;
		color: #2F6F9E;
		font-size: 24rpx;
		font-weight: 600;
	}

	.abilityExpand .u-icon {
		margin-left: 8rpx;
	}

	.abilityTags {
		margin-top: 22rpx;
	}

	.abilityTag {
		margin: 0 14rpx 14rpx 0;
		padding: 10rpx 16rpx;
		border-radius: 6rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 25rpx;
	}

	.abilityTagExpand {
		height: auto;
		margin: 0 14rpx 14rpx 0;
		padding: 10rpx 14rpx;
	}

	.complaintMarker {
		background: #E58A54;
	}

	.complaintItem {
		padding: 24rpx 0;
		border-bottom: 1px solid #EEF1F6;
	}

	.complaintItem:last-child {
		padding-bottom: 0;
		border-bottom: none;
	}

	.complaintReason {
		color: #25334A;
		font-size: 28rpx;
		font-weight: 600;
	}

	.complaintMeta {
		margin-top: 12rpx;
		color: #8C96A8;
		font-size: 24rpx;
	}

	.reviewSection {
		padding-bottom: 0;
	}

	.reviewSection .evaluateItem {
		border-bottom: 1px solid #EEF1F6;
	}

	.reviewSection .evaluateItem:last-child {
		border-bottom: none;
	}

	.reviewSection .evaluateItem-box {
		width: 100% !important;
		padding: 28rpx 0 !important;
		box-sizing: border-box;
		border-radius: 0 !important;
		background: transparent !important;
	}

	.reviewSection .evaluateItem-box-info-r-t {
		padding-left: 0 !important;
	}

	.reviewSection .evaluateItem-box-contont {
		color: #39465B;
		font-size: 27rpx;
		line-height: 1.65;
	}

	.reviewSection .evaluateItem-box-time {
		padding-top: 4rpx;
	}
</style>
