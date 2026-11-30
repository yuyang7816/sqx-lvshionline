<template>
	<view class="page">
		<view class="brandHero">
			<image class="brandImage" src="/package/static/image/brand-lockup.png" mode="widthFix"></image>
		</view>

		<view class="principleBand">
			<view class="principleItem" v-for="(item, index) in principles" :key="item.title">
				<view class="principleIcon flex align-center justify-center">
					<up-icon :name="item.icon" color="#2F6F9E" size="20"></up-icon>
				</view>
				<text class="principleTitle">{{ item.title }}</text>
				<text class="principleDesc">{{ item.desc }}</text>
				<view v-if="index < principles.length - 1" class="principleDivider"></view>
			</view>
		</view>

		<view class="aboutSection">
			<view class="sectionEyebrow flex align-center">
				<text>ABOUT US</text>
				<view class="eyebrowLine"></view>
			</view>
			<view v-if="loading" class="statusBox">
				<up-loading-icon color="#2F6F9E" size="24"></up-loading-icon>
				<text>正在加载品牌介绍</text>
			</view>
			<up-parse v-else class="contentBody" :content="content"></up-parse>
		</view>

		<view class="supportSection">
			<view class="supportHeading">
				<text class="supportTitle">我们随时为您服务</text>
				<text class="supportDesc">服务疑问与产品建议，都可以在这里告诉我们</text>
			</view>
			<view class="supportList">
				<view class="supportRow flex align-center justify-between" @click="goNav('/my/feedbackIndex/feedbackIndex')">
					<view class="supportMain flex align-center">
						<view class="supportIcon flex align-center justify-center">
							<up-icon name="question-circle" color="#2F6F9E" size="20"></up-icon>
						</view>
						<view>
							<text class="supportName">帮助中心</text>
							<text class="supportTip">常见问题与服务说明</text>
						</view>
					</view>
					<up-icon name="arrow-right" color="#9AA6B8" size="15"></up-icon>
				</view>
				<view class="supportRow flex align-center justify-between" @click="goNav('/my/feedback/feedback')">
					<view class="supportMain flex align-center">
						<view class="supportIcon flex align-center justify-center">
							<up-icon name="edit-pen" color="#2F6F9E" size="20"></up-icon>
						</view>
						<view>
							<text class="supportName">意见反馈</text>
							<text class="supportTip">帮助我们持续改善体验</text>
						</view>
					</view>
					<up-icon name="arrow-right" color="#9AA6B8" size="15"></up-icon>
				</view>
			</view>
		</view>

		<view class="pageFooter">专业法律 · 守护权益</view>
	</view>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()
	const content = ref('')
	const loading = ref(true)
	const principles = [{
			title: '专业甄选',
			desc: '严格审核专业资料',
			icon: 'checkmark-circle'
		},
		{
			title: '隐私守护',
			desc: '重视个人信息保护',
			icon: 'lock'
		},
		{
			title: '权益守护',
			desc: '认真回应每次咨询',
			icon: 'order'
		}
	]

	onLoad(() => {
		proxy.$http.get('/app/common/about').then(res => {
			if (res.code === 0 && res.data && res.data.content) {
				content.value = res.data.content
			} else {
				content.value = '<h2>关于我们</h2><p>品牌介绍正在完善中，您可以通过帮助中心或意见反馈联系我们。</p>'
			}
		}).catch(() => {
			content.value = '<h2>暂时无法加载</h2><p>请稍后重试，或通过下方入口联系我们。</p>'
		}).finally(() => {
			loading.value = false
		})
	})

	const goNav = (url) => {
		uni.navigateTo({
			url
		})
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		padding-bottom: calc(44rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		background: #EAF3F8;
	}

	.brandHero {
		width: 100%;
		background: #EAF3F8;
	}

	.brandImage {
		display: block;
		width: 100%;
	}

	.principleBand {
		display: flex;
		padding: 30rpx 18rpx 28rpx;
		background: #FFFFFF;
	}

	.principleItem {
		position: relative;
		min-width: 0;
		flex: 1;
		text-align: center;
	}

	.principleIcon {
		width: 54rpx;
		height: 54rpx;
		margin: 0 auto;
		border-radius: 14rpx;
		background: #EAF3F8;
	}

	.principleTitle,
	.principleDesc {
		display: block;
	}

	.principleTitle {
		margin-top: 12rpx;
		color: #1D2A3D;
		font-size: 25rpx;
		font-weight: 700;
		line-height: 1.35;
	}

	.principleDesc {
		margin-top: 6rpx;
		color: #8793A5;
		font-size: 21rpx;
		line-height: 1.4;
	}

	.principleDivider {
		position: absolute;
		top: 18rpx;
		right: 0;
		width: 1px;
		height: 78rpx;
		background: #E6ECF4;
	}

	.aboutSection {
		margin-top: 16rpx;
		padding: 38rpx 32rpx 42rpx;
		background: #FFFFFF;
	}

	.sectionEyebrow {
		color: #2F6F9E;
		font-size: 20rpx;
		font-weight: 700;
		line-height: 1;
	}

	.eyebrowLine {
		width: 54rpx;
		height: 3rpx;
		margin-left: 12rpx;
		border-radius: 2rpx;
		background: #2F6F9E;
	}

	.statusBox {
		display: flex;
		min-height: 220rpx;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		color: #8793A5;
		font-size: 23rpx;
	}

	.statusBox text {
		margin-top: 18rpx;
	}

	.contentBody {
		display: block;
		margin-top: 24rpx;
		color: #42526A;
		font-size: 28rpx;
		line-height: 1.85;
	}

	.contentBody :deep(h1),
	.contentBody :deep(h2),
	.contentBody :deep(h3) {
		margin: 0 0 18rpx;
		color: #172033;
		font-size: 34rpx;
		font-weight: 700;
		line-height: 1.4;
		text-align: left;
	}

	.contentBody :deep(p) {
		margin: 0 0 14rpx;
		color: #42526A;
		font-size: 28rpx;
		line-height: 1.85;
	}

	.supportSection {
		margin-top: 16rpx;
		padding: 36rpx 32rpx 12rpx;
		background: #FFFFFF;
	}

	.supportTitle,
	.supportDesc,
	.supportName,
	.supportTip {
		display: block;
	}

	.supportTitle {
		color: #172033;
		font-size: 31rpx;
		font-weight: 700;
		line-height: 1.4;
	}

	.supportDesc {
		margin-top: 7rpx;
		color: #8793A5;
		font-size: 22rpx;
		line-height: 1.5;
	}

	.supportList {
		margin-top: 22rpx;
		border-top: 1px solid #EAF3F8;
	}

	.supportRow {
		min-height: 112rpx;
		border-bottom: 1px solid #EAF3F8;
	}

	.supportMain {
		min-width: 0;
		flex: 1;
	}

	.supportIcon {
		width: 58rpx;
		height: 58rpx;
		flex-shrink: 0;
		margin-right: 18rpx;
		border-radius: 15rpx;
		background: #EAF3F8;
	}

	.supportName {
		color: #25334A;
		font-size: 26rpx;
		font-weight: 600;
		line-height: 1.4;
	}

	.supportTip {
		margin-top: 4rpx;
		color: #8793A5;
		font-size: 21rpx;
		line-height: 1.4;
	}

	.pageFooter {
		padding: 34rpx 32rpx 0;
		color: #A1ABBA;
		font-size: 21rpx;
		line-height: 1.4;
		text-align: center;
	}

	@media screen and (min-width: 768px) {
		.page {
			max-width: 750px;
			margin: 0 auto;
		}
	}
</style>
