<template>
	<view class="page" :class="{ 'page--lock': pageLocked }">
		<!-- #ifdef MP-WEIXIN -->
		<page-meta :page-style="pageLocked ? 'overflow:hidden;' : ''" />
		<!-- #endif -->

		<!-- 海报预览区 -->
		<view class="posterCard" v-if="inviteCode">
			<view class="posterSheet">
				<image v-if="coverUrl" class="posterHero" :src="coverUrl" mode="widthFix"></image>
				<view v-else class="posterHero-placeholder"></view>
			</view>
		</view>
		<view v-else class="emptyTip">正在获取邀请码...</view>

		<!-- 用户信息 + 二维码卡片 -->
		<view class="infoCard flex align-center justify-between" v-if="inviteCode">
			<view class="infoCard-l flex align-center">
				<image class="avatar" :src="avatar || '/static/logo.png'" mode="aspectFill"></image>
				<view class="meta">
					<text class="phone">{{ displayName }}</text>
					<text class="code">邀请码: {{ inviteCode }}</text>
				</view>
			</view>
			<view class="qrWrap">
				<!-- 弹层/合成时卸掉原生二维码，避免 canvas 穿透；用已导出的静态图占位，避免空白 -->
				<up-qrcode v-if="inviteLink && !pageLocked" ref="pageQrRef" :key="inviteLink" :val="inviteLink"
					:size="qrSizePx" :showLoading="false" background="#ffffff" foreground="#111111" />
				<image v-else-if="posterQrSrc" class="qrStatic" :src="posterQrSrc" mode="aspectFit"></image>
			</view>
		</view>

		<!-- 双按钮 -->
		<view class="actionRow flex align-center" v-if="inviteCode && !previewPath">
			<view class="actionBtn actionBtn--copy" @tap="onCopyText">复制文案</view>
			<view class="actionBtn actionBtn--poster" @tap="onSavePoster">生成海报</view>
		</view>

		<!-- 底部入口 -->
		<view class="footLinks flex align-center justify-center" v-if="inviteCode">
			<text class="footLink" @tap="goNav('/package/tools/team')">我的团队</text>
			<text class="footDot">·</text>
			<text class="footLink" @tap="goNav('/package/tools/referral')">收益明细</text>
		</view>

		<!-- 海报预览：合成图只保留二维码区，用户信息只在下方展示一次 -->
		<up-popup :show="!!previewPath" mode="center" :round="20" :zIndex="20080" :closeOnClickOverlay="true"
			@close="previewPath = ''">
			<view class="previewModal" v-if="previewPath" @touchmove.stop.prevent>
				<view class="previewTitle">海报预览</view>
				<image class="previewImg" :src="previewPath" mode="widthFix" :show-menu-by-longpress="true"></image>
				<view class="previewUser flex align-center">
					<image class="avatar sm" :src="avatar || '/static/logo.png'" mode="aspectFill"></image>
					<view class="meta">
						<text class="phone">{{ displayName }}</text>
						<text class="code">邀请码: {{ inviteCode }}</text>
					</view>
				</view>
				<view class="previewActions flex align-center">
					<view class="previewBtn ghost" @tap="previewPath = ''">关闭</view>
					<view class="previewBtn primary" @tap="onResavePreview">保存海报</view>
				</view>
			</view>
		</up-popup>

		<!-- 绘制用：移出视口但保持可见，避免 opacity:0 导致二维码导出空白 -->
		<view class="posterHost">
			<up-poster ref="posterRef" :json="posterJson" />
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		getCurrentInstance,
		nextTick
	} from 'vue'
	import {
		onLoad,
		onShareAppMessage,
		onShareTimeline
	} from '@dcloudio/uni-app'
	import {
		BRAND_NAME
	} from '@/common/brand.js'
	import {
		buildInviteLink,
		buildMpInvitePath,
		buildInvitePromoText,
		copyText,
		saveImageToAlbum,
		resolvePosterCoverSrc,
		getImageSize
	} from '@/common/inviteShare.js'

	const POSTER_W = 650
	const FOOT_H = 220
	const DEFAULT_COVER_H = 780
	/** 页面信息卡二维码：120rpx */
	const qrSizePx = uni.upx2px(120)

	const {
		proxy
	} = getCurrentInstance()
	const inviteCode = ref(uni.getStorageSync('invitationCode') || '')
	const avatar = ref(uni.getStorageSync('avatar') || '')
	const phone = ref(uni.getStorageSync('phone') || '')
	const userName = ref(uni.getStorageSync('userName') || '')
	const coverUrl = ref('')
	const posterCoverSrc = ref('')
	const coverHeightRpx = ref(DEFAULT_COVER_H)
	const posterRef = ref(null)
	const pageQrRef = ref(null)
	const posterQrSrc = ref('')
	const saving = ref(false)
	const previewPath = ref('')

	const inviteLink = computed(() => buildInviteLink(inviteCode.value))
	const mpPath = computed(() => buildMpInvitePath(inviteCode.value))
	const promoText = computed(() => buildInvitePromoText(inviteCode.value, inviteLink.value))
	const pageLocked = computed(() => !!(previewPath.value || saving.value))
	const displayName = computed(() => phone.value || userName.value || '我的邀请')

	/** 画布海报：封面 + 底部引导文案/二维码（用户信息只在预览弹窗展示，避免重复） */
	const posterJson = computed(() => {
		const coverH = coverHeightRpx.value || DEFAULT_COVER_H
		const totalH = coverH + FOOT_H
		const views = []
		if (posterCoverSrc.value) {
			views.push({
				type: 'image',
				src: posterCoverSrc.value,
				css: {
					left: '0rpx',
					top: '0rpx',
					width: `${POSTER_W}rpx`,
					height: `${coverH}rpx`
				}
			})
		}
		views.push({
			type: 'view',
			css: {
				left: '0rpx',
				top: `${coverH}rpx`,
				width: `${POSTER_W}rpx`,
				height: `${FOOT_H}rpx`,
				background: '#ffffff'
			}
		}, {
			type: 'text',
			text: '扫码注册 · 填写邀请码',
			css: {
				left: '36rpx',
				top: `${coverH + 70}rpx`,
				width: '360rpx',
				fontSize: '28rpx',
				fontWeight: 'bold',
				color: '#1A2333',
				textAlign: 'left'
			}
		}, {
			type: 'text',
			text: '长按识别二维码加入',
			css: {
				left: '36rpx',
				top: `${coverH + 118}rpx`,
				width: '360rpx',
				fontSize: '24rpx',
				color: '#8A97A8',
				textAlign: 'left'
			}
		})
		// 优先用页面已渲染二维码导出的本地图，避免 up-poster 内置 qrcode 空白
		if (posterQrSrc.value) {
			views.push({
				type: 'image',
				src: posterQrSrc.value,
				css: {
					left: '450rpx',
					top: `${coverH + 35}rpx`,
					width: '150rpx',
					height: '150rpx'
				}
			})
		} else if (inviteLink.value) {
			views.push({
				type: 'qrcode',
				text: inviteLink.value,
				css: {
					left: '450rpx',
					top: `${coverH + 35}rpx`,
					width: '150rpx',
					height: '150rpx'
				}
			})
		}
		return {
			css: {
				width: `${POSTER_W}rpx`,
				height: `${totalH}rpx`,
				background: '#2F6F9E'
			},
			views
		}
	})

	/** 从页面可见二维码导出临时图，供海报合成 */
	const capturePageQr = () => {
		return new Promise((resolve, reject) => {
			const qr = pageQrRef.value
			if (!qr || typeof qr.toTempFilePath !== 'function') {
				reject(new Error('qr unavailable'))
				return
			}
			const run = () => {
				qr.toTempFilePath({
					success: (res) => {
						const path = (res && (res.tempFilePath || res.path)) || ''
						if (!path) reject(new Error('empty qr path'))
						else resolve(path)
					},
					fail: (err) => reject(err || new Error('qr export fail'))
				})
			}
			// 确保二维码已画完
			const maybeMake = typeof qr._makeCode === 'function' ? qr._makeCode() : null
			Promise.resolve(maybeMake).finally(() => {
				setTimeout(run, 120)
			})
		})
	}

	const goNav = (url) => {
		uni.navigateTo({
			url
		})
	}

	const preparePosterCover = async (remote) => {
		if (!remote) {
			posterCoverSrc.value = ''
			return
		}
		try {
			const local = await resolvePosterCoverSrc(remote)
			posterCoverSrc.value = local
			const size = await getImageSize(local)
			if (size.width > 0 && size.height > 0) {
				coverHeightRpx.value = Math.max(360, Math.round(POSTER_W * size.height / size.width))
			}
		} catch (e) {
			posterCoverSrc.value = ''
		}
	}

	const loadCover = () => {
		proxy.$http.postJson('/app/config/info', {
			key: 'invite_friends_cover'
		}).then(res => {
			if (res && res.code === 0 && res.data && res.data.value) {
				const url = String(res.data.value).trim()
				coverUrl.value = url
				preparePosterCover(url)
			}
		}).catch(() => {})
	}

	const ensureInviteCode = () => {
		proxy.$http.getT('/app/base/user/info').then(res => {
			if (res.code === 0 && res.data) {
				const d = res.data
				if (d.invitationCode) {
					inviteCode.value = d.invitationCode
					uni.setStorageSync('invitationCode', d.invitationCode)
				}
				if (d.avatar) {
					avatar.value = d.avatar
					uni.setStorageSync('avatar', d.avatar)
				}
				if (d.phone) {
					phone.value = d.phone
					uni.setStorageSync('phone', d.phone)
				}
				if (d.userName) {
					userName.value = d.userName
					uni.setStorageSync('userName', d.userName)
				}
			}
		}).catch(() => {})
		if (!inviteCode.value) {
			proxy.$http.get('/app/referral/userCommission/info').then(res => {
				if (res.code === 0 && res.data && res.data.invitationCode) {
					inviteCode.value = res.data.invitationCode
					uni.setStorageSync('invitationCode', res.data.invitationCode)
				}
			}).catch(() => {})
		}
	}

	const onCopyText = async () => {
		await copyText(promoText.value, '文案已复制')
	}

	const onResavePreview = async () => {
		if (!previewPath.value) return
		await saveImageToAlbum(previewPath.value)
	}

	const onSavePoster = async () => {
		if (!inviteCode.value || saving.value) return
		if (!inviteLink.value || inviteLink.value.indexOf('http') !== 0) {
			uni.showModal({
				title: '提示',
				content: '未配置 H5 分享域名时，站外扫码可能无法打开。是否仍生成海报？',
				success: (r) => {
					if (r.confirm) doExportPoster()
				}
			})
			return
		}
		doExportPoster()
	}

	const doExportPoster = async () => {
		uni.showLoading({
			title: '生成海报...',
			mask: true
		})
		try {
			if (!posterCoverSrc.value && coverUrl.value) {
				await preparePosterCover(coverUrl.value)
			}
			if (!posterCoverSrc.value) {
				throw new Error('cover unavailable')
			}
			// 先在页面锁定前导出可见二维码，再进入合成（避免原生层被卸掉 / 离屏空白）
			try {
				posterQrSrc.value = await capturePageQr()
			} catch (qrErr) {
				console.warn('[invite] capture page qr failed, fallback poster qrcode', qrErr)
				posterQrSrc.value = ''
			}
			saving.value = true
			await nextTick()
			await new Promise((r) => setTimeout(r, 100))
			const comp = posterRef.value
			if (!comp || typeof comp.exportImage !== 'function') {
				throw new Error('poster unavailable')
			}
			if (comp.qrCodeMap && typeof comp.qrCodeMap.clear === 'function') {
				comp.qrCodeMap.clear()
			}
			const result = await comp.exportImage()
			const path = (result && (result.tempFilePath || result.path)) || ''
			if (!path) throw new Error('empty path')
			uni.hideLoading()
			previewPath.value = path
			uni.showToast({
				title: '海报已生成',
				icon: 'none'
			})
		} catch (e) {
			uni.hideLoading()
			console.error('[invite] poster export failed', e)
			uni.showToast({
				title: '海报生成失败',
				icon: 'none'
			})
		} finally {
			saving.value = false
		}
	}

	onLoad(() => {
		if (!uni.getStorageSync('token')) {
			uni.showToast({
				title: '请先登录',
				icon: 'none'
			})
			setTimeout(() => {
				uni.navigateTo({
					url: '/pages/public/login'
				})
			}, 400)
			return
		}
		loadCover()
		ensureInviteCode()
	})

	onShareAppMessage(() => ({
		title: `邀请你一起使用${BRAND_NAME}`,
		path: mpPath.value,
		imageUrl: coverUrl.value || ''
	}))

	onShareTimeline(() => ({
		title: `邀请你一起使用${BRAND_NAME}｜邀请码${inviteCode.value}`,
		query: `invite=${encodeURIComponent(inviteCode.value || '')}`
	}))
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 24rpx 32rpx calc(48rpx + constant(safe-area-inset-bottom));
		padding: 24rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.page--lock {
		overflow: hidden;
		height: 100vh;
	}

	.posterHost {
		position: fixed;
		left: -9999px;
		top: 0;
		width: 800px;
		height: 1200px;
		overflow: hidden;
		pointer-events: none;
		z-index: -1;
		/* 勿用 opacity:0，部分端会导致 canvas/二维码导出空白 */
		opacity: 1;
	}

	.posterCard {
		display: flex;
		justify-content: center;
	}

	.posterSheet {
		width: 650rpx;
		background: #fff;
		border-radius: 24rpx;
		overflow: hidden;
		box-shadow: 0 12rpx 36rpx rgba(47, 111, 158, 0.12);
	}

	.posterHero {
		width: 650rpx;
		display: block;
		vertical-align: top;
	}

	.posterHero-placeholder {
		width: 650rpx;
		height: 520rpx;
		background: linear-gradient(180deg, #4A8BB5 0%, #2F6F9E 100%);
	}

	.infoCard {
		margin: 28rpx 16rpx 0;
		padding: 28rpx 28rpx;
		background: #fff;
		border-radius: 24rpx;
		box-shadow: 0 8rpx 24rpx rgba(42, 70, 110, 0.06);
	}

	.avatar {
		width: 88rpx;
		height: 88rpx;
		border-radius: 50%;
		margin-right: 20rpx;
		background: #EAF3F8;
		flex-shrink: 0;
	}

	.avatar.sm {
		width: 72rpx;
		height: 72rpx;
	}

	.meta {
		min-width: 0;
	}

	.phone {
		display: block;
		font-size: 32rpx;
		font-weight: 700;
		color: #1A2333;
	}

	.code {
		display: block;
		margin-top: 8rpx;
		font-size: 24rpx;
		color: #8A97A8;
	}

	.qrWrap {
		width: 120rpx;
		height: 120rpx;
		flex-shrink: 0;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.qrStatic {
		width: 120rpx;
		height: 120rpx;
		display: block;
	}

	.actionRow {
		margin: 36rpx 16rpx 0;
		gap: 24rpx;
	}

	.actionBtn {
		flex: 1;
		height: 92rpx;
		border-radius: 46rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 32rpx;
		font-weight: 700;
		color: #fff;
	}

	.actionBtn--copy {
		background: linear-gradient(135deg, #4A8BB5 0%, #2F6F9E 100%);
		box-shadow: 0 10rpx 24rpx rgba(47, 111, 158, 0.28);
	}

	.actionBtn--poster {
		background: linear-gradient(135deg, #5BA0FF 0%, #4A8BB5 100%);
		box-shadow: 0 10rpx 24rpx rgba(61, 139, 255, 0.28);
	}

	.footLinks {
		margin-top: 36rpx;
		gap: 16rpx;
	}

	.footLink {
		font-size: 26rpx;
		color: #8A97A8;
	}

	.footDot {
		color: #C5CEDA;
		font-size: 26rpx;
	}

	.emptyTip {
		margin-top: 120rpx;
		text-align: center;
		color: #999;
		font-size: 28rpx;
	}

	.previewModal {
		width: 640rpx;
		background: #fff;
		border-radius: 24rpx;
		overflow: hidden;
		padding: 28rpx 24rpx 28rpx;
		box-sizing: border-box;
	}

	.previewTitle {
		text-align: center;
		font-size: 34rpx;
		font-weight: 700;
		color: #1A2333;
		margin-bottom: 20rpx;
	}

	.previewImg {
		width: 100%;
		display: block;
		border-radius: 12rpx;
	}

	.previewUser {
		margin-top: 20rpx;
		padding: 8rpx 8rpx 0;
	}

	.previewActions {
		margin-top: 28rpx;
		gap: 20rpx;
	}

	.previewBtn {
		flex: 1;
		height: 84rpx;
		border-radius: 42rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 30rpx;
		font-weight: 650;
	}

	.previewBtn.ghost {
		background: #F2F5FA;
		color: #3D4B63;
	}

	.previewBtn.primary {
		background: linear-gradient(135deg, #2F6F9E 0%, #4A8BB5 100%);
		color: #fff;
		box-shadow: 0 10rpx 24rpx rgba(47, 111, 158, 0.28);
	}
</style>
