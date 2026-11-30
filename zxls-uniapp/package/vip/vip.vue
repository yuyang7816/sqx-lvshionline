<template>
	<!-- 律师端：按原型还原；套餐区撑满剩余高度，避免中间空一块 -->
	<view v-if="isPractitioner" class="vip-page vip-page-pro">
		<view class="pro-body">
			<view class="pro-hero">
				<view class="pro-card">
					<view class="pro-card-rings"></view>
					<view class="pro-card-brand flex align-center">
						<image v-if="vipBrandIcon" :src="vipBrandIcon" mode="aspectFit"></image>
						<text>VIP会员</text>
					</view>
					<view class="pro-card-headline">让患者第一时间找到你</view>
					<view class="pro-card-meta flex align-center justify-between">
						<view class="pro-status-pill">{{ proStatusText }}</view>
						<view class="pro-price-from flex align-end">
							<text class="pro-price-yen">¥</text>
							<text class="pro-price-num">{{ proPriceFrom }}</text>
							<text class="pro-price-unit">/月起</text>
						</view>
					</view>
				</view>
			</view>

			<view class="pro-section">
				<view class="pro-section-title">/ VIP专属特权 /</view>
				<view class="pro-rights flex justify-between">
					<view class="pro-right-item" v-for="(item, index) in privilegeList" :key="item.id || index">
						<image class="pro-right-img" :src="item.img" mode="aspectFit"></image>
						<text class="pro-right-name">{{ item.name }}</text>
					</view>
				</view>
			</view>

			<view id="plan-section" class="pro-section pro-section-plans">
				<view class="pro-section-title">/ VIP会员套餐 /</view>
				<view v-if="vipClassifyList.length" class="pro-plan-row flex align-stretch justify-between">
					<view
						v-for="(item, index) in vipClassifyList"
						:key="item.id || index"
						class="pro-plan-card"
						:class="{ 'pro-plan-card-active': current === index }"
						@click="selectPlan(index)"
					>
						<view v-if="planBadge(item)" class="pro-plan-ribbon" :class="planBadgeTone(item)">
							{{ planBadge(item) }}
						</view>
						<view class="pro-plan-name">{{ item.name }}</view>
						<view class="pro-plan-price">
							<text class="pro-plan-symbol">¥</text>
							<text class="pro-plan-num">{{ formatAmount(item.amount) }}</text>
						</view>
						<view v-if="hasOriginal(item)" class="pro-plan-origin">¥{{ formatAmount(item.originalAmount) }}</view>
						<view v-else class="pro-plan-origin pro-plan-origin-placeholder">&nbsp;</view>
						<view class="pro-plan-foot">尊享权益{{ planDays(item) }}天</view>
					</view>
				</view>
				<view v-else class="plan-empty">暂无可用套餐</view>
			</view>
		</view>

		<view class="bottom-bar pro-bottom-bar safe-fixed-bottom">
			<view class="agree-row flex align-center" @click="toggleAgreement">
				<view class="agree-check" :class="{ 'agree-check-on': isAgreed }">
					<up-icon v-if="isAgreed" name="checkmark" color="#FFFFFF" size="12"></up-icon>
				</view>
				<text class="agree-text">立即购买即同意</text>
				<text class="agree-link" @click.stop="goAgreement">{{ agreementTitle(memberAgreementName) }}</text>
			</view>
			<view class="cta-row flex align-center justify-between">
				<view class="cta-price">
					<view class="cta-now">
						<text class="cta-symbol">¥</text>
						<text class="cta-num">{{ displayAmount }}</text>
					</view>
					<text v-if="showOriginalPrice" class="cta-origin">原价：¥{{ displayOriginalAmount }}</text>
				</view>
				<view
					class="cta-btn flex align-center justify-center"
					:class="{ 'cta-btn-disabled': !selectedPlan }"
					@click="paySubmit"
				>
					<text>立即购买</text>
				</view>
			</view>
		</view>
	</view>

	<!-- 用户端：既有布局 -->
	<view v-else class="vip-page safe-page-bottom">
		<view class="hero">
			<view class="id-card">
				<view class="id-card-top flex align-center justify-between">
					<view class="id-card-brand flex align-center">
						<image v-if="vipBrandIcon" :src="vipBrandIcon" mode="aspectFit"></image>
						<text>{{ brandTitle }}</text>
					</view>
					<view class="id-card-badge" :class="statusBadgeClass">
						{{ statusBadgeText }}
					</view>
				</view>
				<view class="id-card-status">
					{{ statusHeadline }}
				</view>
				<view v-if="currentPlanLabel" class="id-card-plan">
					当前套餐：{{ currentPlanLabel }}
				</view>
				<view class="id-card-sub">
					{{ statusSubline }}
				</view>
				<view v-if="showRenewAnchor" class="id-card-action" @click="scrollToPlans">
					{{ renewAnchorText }}
					<up-icon name="arrow-down" color="#E8B88A" size="14"></up-icon>
				</view>
			</view>
		</view>

		<view class="section rights-section">
			<view class="section-head flex align-center">
				<view class="section-mark"></view>
				<text class="section-title">{{ isVip ? '你已享有的权益' : '开通后可享权益' }}</text>
			</view>
			<view class="rights-list">
				<view class="rights-item flex align-center" v-for="(item, index) in privilegeList" :key="item.id || index">
					<image class="rights-icon-img" :src="item.img" mode="aspectFit"></image>
					<view class="rights-body">
						<view class="rights-name">{{ item.name }}</view>
						<view class="rights-desc">{{ item.description }}</view>
					</view>
					<view class="rights-tag" :class="isVip ? 'rights-tag-on' : 'rights-tag-off'">
						{{ isVip ? '生效中' : '开通后' }}
					</view>
				</view>
			</view>
		</view>

		<view id="plan-section" class="section plan-section">
			<view class="section-head flex align-center justify-between">
				<view class="flex align-center">
					<view class="section-mark"></view>
					<text class="section-title">{{ planSectionTitle }}</text>
				</view>
				<text v-if="recommendedHint" class="section-hint">{{ recommendedHint }}</text>
			</view>

			<view v-if="vipClassifyList.length" class="plan-row flex align-stretch justify-between">
				<view
					v-for="(item, index) in vipClassifyList"
					:key="item.id || index"
					class="plan-card"
					:class="{
						'plan-card-active': current === index,
						'plan-card-featured': index === recommendedIndex,
						'plan-card-side': index !== recommendedIndex
					}"
					@click="selectPlan(index)"
				>
					<view v-if="index === recommendedIndex" class="plan-ribbon">最划算</view>
					<view v-else-if="planTag(item)" class="plan-tag">{{ planTag(item) }}</view>
					<view class="plan-name">{{ item.name }}</view>
					<view class="plan-price">
						<text class="plan-symbol">¥</text>
						<text class="plan-num">{{ formatAmount(item.amount) }}</text>
					</view>
					<view class="plan-daily">约 ¥{{ dailyPrice(item) }}/天</view>
					<view v-if="saveAmount(item) > 0" class="plan-save">省 ¥{{ formatAmount(saveAmount(item)) }}</view>
					<view v-else class="plan-save plan-save-muted">咨询{{ item.month }}月</view>
					<view v-if="planDiscountText(item)" class="plan-discount">{{ planDiscountText(item) }}</view>
					<view class="plan-duration">{{ item.month }}个月</view>
				</view>
			</view>
			<view v-else class="plan-empty">暂无可用套餐</view>

			<!-- 选中套餐的权益预览：与上方「已享有」区分，随点击切换 -->
			<view v-if="selectedPlan" class="plan-rights-preview">
				<view class="plan-rights-preview-title">{{ selectedPlanRightsTitle }}</view>
				<view class="plan-rights-preview-item flex align-center">
					<view class="plan-rights-dot"></view>
					<text class="plan-rights-label">咨询折扣</text>
					<text class="plan-rights-value">{{ selectedPlanDiscountLabel }}</text>
				</view>
				<view class="plan-rights-preview-item flex align-center" @click="goVipCoupon">
					<view class="plan-rights-dot"></view>
					<text class="plan-rights-label">VIP专属优惠券</text>
					<text class="plan-rights-value">去领取</text>
				</view>
				<view class="plan-rights-preview-item flex align-center">
					<view class="plan-rights-dot"></view>
					<text class="plan-rights-label">无理由取消</text>
					<text class="plan-rights-value">周期内1次·待咨询免审</text>
				</view>
				<view v-if="showSelectedVsCurrentHint" class="plan-rights-hint">{{ selectedVsCurrentHint }}</view>
			</view>
		</view>

		<view class="bottom-bar safe-fixed-bottom">
			<view class="agree-row flex align-center" @click="toggleAgreement">
				<view class="agree-check" :class="{ 'agree-check-on': isAgreed }">
					<up-icon v-if="isAgreed" name="checkmark" color="#FFFFFF" size="12"></up-icon>
				</view>
				<text class="agree-text">已阅读并同意</text>
				<text class="agree-link" @click.stop="goAgreement">{{ agreementTitle(memberAgreementName) }}</text>
			</view>
			<view class="cta-row flex align-center justify-between">
				<view class="cta-price">
					<view class="cta-now">
						<text class="cta-symbol">¥</text>
						<text class="cta-num">{{ displayAmount }}</text>
					</view>
					<text v-if="showOriginalPrice" class="cta-origin">原价 ¥{{ displayOriginalAmount }}</text>
				</view>
				<view
					class="cta-btn flex align-center justify-center"
					:class="{ 'cta-btn-disabled': !selectedPlan }"
					@click="paySubmit"
				>
					<text>{{ ctaText }}</text>
				</view>
			</view>
		</view>
	</view>

	<up-popup :show="showPaySheet" mode="bottom" :round="16" :safeAreaInsetBottom="true"
		:closeOnClickOverlay="true" @close="showPaySheet = false">
		<view class="vip-pay-sheet">
			<view class="vip-pay-sheet-title">选择支付方式</view>
			<view v-for="item in vipPayOptions" :key="item.type" class="vip-pay-option flex align-center"
				@click="selectPayType(item.type)">
				<image :src="item.icon" mode="aspectFit"></image>
				<text>{{ item.label }}</text>
				<up-icon name="arrow-right" color="#A8B1BD" size="16"></up-icon>
			</view>
			<view class="vip-pay-sheet-cancel" @click="showPaySheet = false">取消</view>
		</view>
	</up-popup>
</template>

<script setup>
	import {
		reactive,
		ref,
		computed,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'
	import {
		payActionSheetItems,
		runPayFlow
	} from '@/common/pay.js'
	import {
		vipBrandIcon,
		ensureVipAssets
	} from '@/common/vipAssets.js'
	import {
		AGREEMENT_TYPE,
		agreementTitle,
		fetchAgreementMeta,
		openAgreement
	} from '@/common/agreements.js'

	const {
		proxy
	} = getCurrentInstance()

	const memberAgreementName = ref('协议')
	const showPaySheet = ref(false)
	const payIconMap = {
		0: '/static/image/public/lqPay.png',
		1: '/static/image/public/zfbPay.png',
		2: '/static/image/public/wxPay.png'
	}
	const vipPayOptions = computed(() => payActionSheetItems().map((item) => ({
		...item,
		icon: payIconMap[item.type]
	})))
	const loadMemberAgreement = () => {
		fetchAgreementMeta(proxy.$http, AGREEMENT_TYPE.MEMBER_SERVICE).then((meta) => {
			if (meta && meta.name) memberAgreementName.value = meta.name
		})
	}
	const vipClassifyList = reactive([]);
	const current = ref(0);
	const checkXieyi = reactive([]);
	const privilegeList = reactive([]);
	const isVip = ref(false)
	const vipExpireTime = ref('')
	const currentPlanName = ref('')
	const currentGraphicDiscountRate = ref(null)
	const currentPhoneDiscountRate = ref(null)
	/** user | practitioner */
	const audience = ref('user')
	const isPractitioner = computed(() => audience.value === 'practitioner')
	const brandTitle = computed(() => 'VIP会员')

	const NEAR_EXPIRE_DAYS = 15

	const formatZhe = (rate) => {
		const n = Number(rate)
		if (Number.isNaN(n) || n <= 0 || n > 1) return ''
		const zhe = Math.round(n * 1000) / 100
		const text = Number.isInteger(zhe) ? String(zhe) : String(zhe)
		return `${text}折`
	}

	const planDiscountText = (item) => {
		if (!item || isPractitioner.value) return ''
		const graphic = formatZhe(item.graphicDiscountRate)
		const phone = formatZhe(item.phoneDiscountRate)
		if (graphic && phone) {
			if (graphic === phone) return `咨询${graphic}`
			return `图文${graphic} · 电话${phone}`
		}
		return graphic || phone || ''
	}

	const currentDiscountText = computed(() => {
		const graphic = formatZhe(currentGraphicDiscountRate.value)
		const phone = formatZhe(currentPhoneDiscountRate.value)
		if (graphic && phone) {
			if (graphic === phone) return `咨询${graphic}`
			return `图文${graphic} · 电话${phone}`
		}
		return graphic || phone || ''
	})

	const currentPlanLabel = computed(() => {
		if (!isVip.value) return ''
		return (currentPlanName.value || '').trim()
	})


	const apiPaths = computed(() => {
		if (isPractitioner.value) {
			return {
				myInfo: '/app/practitioner/vip/myInfo',
				planList: '/app/practitioner/vip/plan/list',
				rightsList: '/app/practitioner/vip/rights/list',
				createAndPay: '/app/practitioner/vip/order/createAndPay',
				payResult: '/app/practitioner/vip/order/payResult',
				redirect: '/package/vip/vip?audience=practitioner'
			}
		}
		return {
			myInfo: '/app/vip/myInfo',
			planList: '/app/vipPlan/list',
			rightsList: '/app/vipRights/list',
			createAndPay: '/app/vip/order/createAndPay',
			payResult: '/app/vip/order/payResult',
			redirect: '/package/vip/vip'
		}
	})


	const expireDate = computed(() => {
		if (!vipExpireTime.value) return null
		const raw = String(vipExpireTime.value).replace(/-/g, '/')
		const d = new Date(raw.slice(0, 19))
		return Number.isNaN(d.getTime()) ? null : d
	})

	const remainDays = computed(() => {
		if (!expireDate.value) return null
		const end = new Date(expireDate.value)
		end.setHours(23, 59, 59, 999)
		const diff = end.getTime() - Date.now()
		return Math.ceil(diff / (24 * 60 * 60 * 1000))
	})

	const vipPhase = computed(() => {
		if (!isVip.value) return 'none'
		const days = remainDays.value
		if (days === null) return 'active'
		if (days <= 0) return 'expired'
		if (days <= NEAR_EXPIRE_DAYS) return 'near'
		return 'active'
	})

	const expireDateText = computed(() => {
		if (!vipExpireTime.value) return ''
		return String(vipExpireTime.value).slice(0, 10)
	})

	const statusBadgeText = computed(() => {
		if (vipPhase.value === 'active') return '权益生效中'
		if (vipPhase.value === 'near') return '即将到期'
		if (vipPhase.value === 'expired') return '已过期'
		return '暂未开通'
	})

	const statusBadgeClass = computed(() => {
		if (vipPhase.value === 'active') return 'badge-on'
		if (vipPhase.value === 'near') return 'badge-warn'
		if (vipPhase.value === 'expired') return 'badge-off'
		return 'badge-mute'
	})

	/** 原型未开通态文案；已开通时仅替换状态胶囊 */
	const proStatusText = computed(() => {
		if (vipPhase.value === 'none') return '暂未开通'
		if (vipPhase.value === 'expired') return '已过期'
		if (vipPhase.value === 'near') return '即将到期'
		return '已开通'
	})

	const proPriceFrom = computed(() => {
		const list = vipClassifyList
		if (!list.length) return '29'
		const monthly = list.find((item) => {
			const name = String(item?.name || '')
			const month = Number(item?.month) || 0
			return (/月/.test(name) && !/周/.test(name)) || month === 1
		})
		if (monthly) return formatAmount(monthly.amount)
		return '29'
	})

	const statusHeadline = computed(() => {
		const plan = currentPlanLabel.value
		if (vipPhase.value === 'active' || vipPhase.value === 'near') {
			if (remainDays.value !== null && remainDays.value > 0) {
				return plan
					? `${plan}生效中 · 剩余 ${remainDays.value} 天`
					: `权益生效中 · 剩余 ${remainDays.value} 天`
			}
			return plan ? `${plan}权益生效中` : '会员权益生效中'
		}
		if (vipPhase.value === 'expired') {
			return plan ? `${plan}已失效` : '会员权益已失效'
		}
		return '开通会员，咨询更从容'
	})

	const statusSubline = computed(() => {
		const discount = currentDiscountText.value
		if (vipPhase.value === 'active') {
			if (expireDateText.value && discount) {
				return `有效期至 ${expireDateText.value} · ${discount}`
			}
			return expireDateText.value
				? `有效期至 ${expireDateText.value}`
				: (discount || '尊享会员专属咨询权益')
		}
		if (vipPhase.value === 'near') {
			return expireDateText.value
				? `将于 ${expireDateText.value} 到期，续费后权益无缝衔接`
				: '即将到期，建议提前续费'
		}
		if (vipPhase.value === 'expired') {
			return '恢复会员后即可继续享受折扣与优先匹配'
		}
		return '折扣 · 追问 · 高峰优先匹配'
	})

	const showRenewAnchor = computed(() => vipPhase.value === 'near' || vipPhase.value === 'expired' || vipPhase.value === 'none')

	const renewAnchorText = computed(() => {
		if (vipPhase.value === 'near') return '提前续费'
		if (vipPhase.value === 'expired') return '一键恢复权益'
		return '查看开通方案'
	})

	const planSectionTitle = computed(() => {
		if (vipPhase.value === 'active' || vipPhase.value === 'near') return '续费延长权益'
		if (vipPhase.value === 'expired') return '恢复会员权益'
		return '选择开通方案'
	})

	const recommendedIndex = computed(() => pickRecommendedIndex(vipClassifyList))

	const recommendedHint = computed(() => {
		const plan = vipClassifyList[recommendedIndex.value]
		if (!plan) return ''
		const save = saveAmount(plan)
		if (save > 0) return `推荐${plan.name}，省 ¥${formatAmount(save)}`
		return `推荐${plan.name}`
	})

	const selectedPlan = computed(() => vipClassifyList[current.value] || null)

	const selectedPlanRightsTitle = computed(() => {
		const plan = selectedPlan.value
		if (!plan) return ''
		const name = plan.name || '该套餐'
		if (vipPhase.value === 'active' || vipPhase.value === 'near') {
			return `续费「${name}」后可享`
		}
		if (vipPhase.value === 'expired') {
			return `恢复「${name}」后可享`
		}
		return `开通「${name}」后可享`
	})

	const selectedPlanDiscountLabel = computed(() => {
		const text = planDiscountText(selectedPlan.value)
		return text || '以管理端套餐配置为准'
	})

	const showSelectedVsCurrentHint = computed(() => {
		if (!(vipPhase.value === 'active' || vipPhase.value === 'near')) return false
		if (!currentDiscountText.value || !selectedPlan.value) return false
		const next = planDiscountText(selectedPlan.value)
		return !!next && next !== currentDiscountText.value
	})

	const selectedVsCurrentHint = computed(() => {
		if (!showSelectedVsCurrentHint.value) return ''
		return `当前生效：${currentDiscountText.value}；续费后按新套餐折扣执行`
	})

	const displayAmount = computed(() => formatAmount(selectedPlan.value?.amount))

	const displayOriginalAmount = computed(() => formatAmount(selectedPlan.value?.originalAmount))

	const showOriginalPrice = computed(() => {
		const plan = selectedPlan.value
		if (!plan) return false
		return hasOriginal(plan)
	})

	const isAgreed = computed(() => checkXieyi.length > 0)

	const ctaText = computed(() => {
		const plan = selectedPlan.value
		if (!plan) return '请选择套餐'
		const price = formatAmount(plan.amount)
		if (vipPhase.value === 'active' || vipPhase.value === 'near') {
			return `续费${plan.name} · ¥${price}`
		}
		if (vipPhase.value === 'expired') {
			return `恢复${plan.name} · ¥${price}`
		}
		return `开通${plan.name} · ¥${price}`
	})

	const selectPlan = (index) => {
		current.value = index
	}

	const hasOriginal = (item) => {
		if (!item) return false
		const amount = Number(item.amount)
		const original = Number(item.originalAmount)
		return !Number.isNaN(original) && original > 0 && original > amount
	}

	const planTag = (item) => {
		if (isVip.value) return ''
		const desc = (item && item.description) ? String(item.description).trim() : ''
		if (!desc) return ''
		if (/新人|体验/.test(desc) && Number(item.month) <= 1) return desc
		return ''
	}

	/** 与原型一致：优先后台 days，否则周7/月30/年365 */
	const planDays = (item) => {
		if (!item) return 30
		const days = Number(item.days)
		if (!Number.isNaN(days) && days > 0) return days
		const name = String(item.name || '')
		const month = Number(item.month) || 0
		if (/周/.test(name)) return 7
		if (/年/.test(name) || month >= 12) return 365
		if (/月/.test(name) || month === 1) return 30
		if (month > 0) return month * 30
		return 30
	}

	/** 角标只用后台 description（原型：限时65折 / 限时49折 / 0.1元/天） */
	const planBadge = (item) => {
		if (!item) return ''
		return (item.description || '').trim()
	}

	const planBadgeTone = (item) => {
		const badge = planBadge(item)
		if (/元\/天/.test(badge)) return 'ribbon-hot'
		return 'ribbon-sale'
	}

	const saveAmount = (item) => {
		if (!item) return 0
		const amount = Number(item.amount)
		const original = Number(item.originalAmount)
		if (Number.isNaN(amount) || Number.isNaN(original) || original <= amount) return 0
		return Math.round((original - amount) * 100) / 100
	}

	const pickRecommendedIndex = (list) => {
		if (!list.length) return 0
		// 律师端按列表顺序默认选中第一项（与原型一致）
		if (isPractitioner.value) return 0
		let best = 0
		let bestMonth = Number(list[0].month) || 0
		let bestSave = saveAmount(list[0])
		list.forEach((item, index) => {
			const month = Number(item.month) || 0
			const save = saveAmount(item)
			if (month > bestMonth || (month === bestMonth && save > bestSave)) {
				best = index
				bestMonth = month
				bestSave = save
			}
		})
		return best
	}

	const dailyPrice = (item) => {
		const amount = Number(item?.amount)
		const month = Number(item?.month) || 1
		if (Number.isNaN(amount) || amount <= 0) return '0'
		const days = month * 30
		const daily = amount / days
		return daily < 1 ? daily.toFixed(2) : (daily % 1 === 0 ? String(daily) : daily.toFixed(1))
	}

	const toggleAgreement = () => {
		if (isAgreed.value) {
			checkXieyi.splice(0, checkXieyi.length)
		} else {
			checkXieyi.splice(0, checkXieyi.length, true)
		}
	}

	const scrollToPlans = () => {
		const query = uni.createSelectorQuery()
		query.select('#plan-section').boundingClientRect()
		query.selectViewport().scrollOffset()
		query.exec((res) => {
			const rect = res && res[0]
			const viewport = res && res[1]
			if (!rect) return
			const scrollTop = (viewport && viewport.scrollTop ? viewport.scrollTop : 0) + rect.top - 12
			uni.pageScrollTo({
				scrollTop: Math.max(scrollTop, 0),
				duration: 280
			})
		})
	}

	onLoad((options) => {
		const role = options && options.audience === 'practitioner' ? 'practitioner' : 'user'
		audience.value = role
		uni.setNavigationBarTitle({
			title: '会员权益'
		})
		// 原型默认已勾选协议
		if (role === 'practitioner') {
			checkXieyi.splice(0, checkXieyi.length, true)
		}
		getVipList()
		ensureVipAssets(proxy.$http)
		vipRightsList()
		loadMemberAgreement()
	});
	onShow(() => {
		loadMyVip()
	})

	const loadMyVip = () => {
		if (!uni.getStorageSync('token')) {
			isVip.value = false
			vipExpireTime.value = ''
			currentPlanName.value = ''
			currentGraphicDiscountRate.value = null
			currentPhoneDiscountRate.value = null
			refreshPrivileges()
			return
		}
		proxy.$http.getT(apiPaths.value.myInfo).then(res => {
			if (res.code == 0 && res.data) {
				isVip.value = !!res.data.isVip
				vipExpireTime.value = res.data.vipExpireTime || res.data.expireTime || ''
				currentPlanName.value = res.data.planName || ''
				currentGraphicDiscountRate.value = res.data.graphicDiscountRate ?? null
				currentPhoneDiscountRate.value = res.data.phoneDiscountRate ?? null
				refreshPrivileges()
			}
		}).catch(() => {})
	}

	const goAgreement = () => {
		openAgreement(AGREEMENT_TYPE.MEMBER_SERVICE, memberAgreementName.value)
	}

	const goVipCoupon = () => {
		uni.navigateTo({
			url: '/package/coupon/couponList?tab=claim'
		})
	}

	const paySubmit = () => {
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/pages/public/login'
			})
			return
		}
		if (checkXieyi.length == 0) {
			uni.showToast({
				title: `请阅读并同意${agreementTitle(memberAgreementName.value)}`,
				icon: 'none'
			})
			return
		}
		const plan = vipClassifyList[current.value]
		if (!plan || !plan.id) {
			uni.showToast({
				title: '请选择会员套餐',
				icon: 'none'
			})
			return
		}
		showPaySheet.value = true
	}

	const selectPayType = (payType) => {
		const plan = vipClassifyList[current.value]
		if (!plan || !plan.id) return
		showPaySheet.value = false
		startVipPay(plan, payType)
	}

	const startVipPay = (plan, payType) => {
		uni.showLoading({
			title: '提交中...'
		})
		runPayFlow({
			http: proxy.$http,
			payType,
			redirectHashPath: apiPaths.value.redirect,
			payResultPath: apiPaths.value.payResult,
			successTitle: '开通成功',
			pendingTitle: '请完成支付后查看会员状态',
			createPayFn: (openId, meta) => proxy.$http.postJson(apiPaths.value.createAndPay, {
				planId: plan.id,
				channel: meta.channel,
				tradeType: meta.tradeType,
				wxScene: meta.wxScene || '',
				openId: openId || '',
				redirectUri: meta.redirectUri
			})
		}).then(() => {
			uni.hideLoading()
			loadMyVip()
		}).catch(() => {
			uni.hideLoading()
			uni.showToast({
				title: '开通失败，请稍后重试',
				icon: 'none'
			})
		})
	}

	const formatAmount = (n) => {
		const num = Number(n)
		if (Number.isNaN(num)) return '0'
		return num % 1 === 0 ? String(num) : num.toFixed(2)
	}

	const getVipList = () => {
		proxy.$http.postT(apiPaths.value.planList).then(res => {
			if (res.code == 0 && Array.isArray(res.data)) {
				vipClassifyList.splice(0, vipClassifyList.length, ...res.data)
				current.value = pickRecommendedIndex(vipClassifyList)
				refreshPrivileges()
			}
		})
	};

	const decoratePrivilege = (item) => {
		const name = (item && item.name) ? String(item.name) : ''
		let description = (item && item.description) ? String(item.description).trim() : ''
		if (name === '咨询折扣') {
			if (currentDiscountText.value) {
				description = currentDiscountText.value
			} else if (!isVip.value) {
				const sample = vipClassifyList.find((p) => planDiscountText(p))
				if (sample) description = planDiscountText(sample)
			}
		}
		const rawImg = (item && item.img) ? String(item.img).trim() : ''
		return {
			...item,
			name,
			description,
			img: rawImg
		}
	}

	const refreshPrivileges = () => {
		if (!privilegeList.length) return
		privilegeList.splice(0, privilegeList.length, ...privilegeList.map(decoratePrivilege))
	}

	const normalizePrivileges = (list) => {
		const raw = Array.isArray(list) ? list : []
		return raw.filter(item => {
			const name = (item && item.name) ? String(item.name) : ''
			const desc = (item && item.description) ? String(item.description).trim() : ''
			if (!name || /^特权\d+$/.test(name)) return !!desc
			return true
		}).map(decoratePrivilege)
	}

	const vipRightsList = () => {
		proxy.$http.postT(apiPaths.value.rightsList).then(res => {
			if (res.code == 0) {
				privilegeList.splice(0, privilegeList.length, ...normalizePrivileges(res.data))
			} else {
				privilegeList.splice(0, privilegeList.length)
			}
		}).catch(() => {
			privilegeList.splice(0, privilegeList.length)
		})
	};
</script>

<style lang="scss" scoped>
	.vip-page {
		min-height: 100vh;
		background: linear-gradient(180deg, #FFE2C4 0%, #F7F4F0 28%, #F7F4F0 100%);
		padding-bottom: calc(220rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	/* ===== 律师端：严格还原原型；套餐区拉高填满，无中间空洞 ===== */
	.vip-page-pro {
		min-height: 100vh !important;
		display: flex;
		flex-direction: column;
		box-sizing: border-box;
		background: linear-gradient(180deg, #FFCC9F 0%, #FFE3C4 12%, #F5F5F7 22%, #F5F5F7 100%);
		padding-bottom: calc(208rpx + env(safe-area-inset-bottom)) !important;
	}

	.pro-body {
		flex: 1;
		display: flex;
		flex-direction: column;
		padding-top: 28rpx;
		min-height: 0;
	}

	.pro-hero {
		padding: 0 30rpx;
		flex-shrink: 0;
	}

	.pro-section {
		margin: 28rpx 30rpx 0;
		flex-shrink: 0;
	}

	.pro-section-plans {
		flex: 1;
		display: flex;
		flex-direction: column;
		min-height: 0;
		margin-bottom: 0;
	}

	.pro-card {
		position: relative;
		overflow: hidden;
		border-radius: 24rpx;
		min-height: 280rpx;
		padding: 32rpx 36rpx 32rpx;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
		background: #2B2D38;
		box-shadow: 0 12rpx 36rpx rgba(42, 44, 49, 0.16);
	}

	.pro-card-rings {
		position: absolute;
		right: -90rpx;
		bottom: -40rpx;
		width: 420rpx;
		height: 420rpx;
		border-radius: 50%;
		border: 2rpx solid rgba(255, 200, 150, 0.12);
		pointer-events: none;

		&::before,
		&::after {
			content: '';
			position: absolute;
			border-radius: 50%;
			border: 2rpx solid rgba(255, 200, 150, 0.1);
		}

		&::before {
			inset: 56rpx;
		}

		&::after {
			inset: 112rpx;
		}
	}

	.pro-card-brand {
		position: relative;
		z-index: 1;
		color: #FACDB1;
		font-size: 26rpx;
		font-weight: 600;

		image {
			width: 36rpx;
			height: 30rpx;
			margin-right: 10rpx;
		}
	}

	.pro-card-headline {
		position: relative;
		z-index: 1;
		margin-top: 28rpx;
		color: #FACDB1;
		font-size: 40rpx;
		font-weight: 700;
		line-height: 1.35;
		letter-spacing: 1rpx;
	}

	.pro-card-meta {
		position: relative;
		z-index: 1;
		margin-top: auto;
		padding-top: 36rpx;
	}

	.pro-status-pill {
		font-size: 24rpx;
		padding: 12rpx 28rpx;
		border-radius: 999rpx;
		line-height: 1.2;
		background: #FFCB9F;
		color: #2B2D38;
		font-weight: 500;
	}

	.pro-price-from {
		color: #FACDB1;
		line-height: 1;
	}

	.pro-price-yen {
		font-size: 24rpx;
		font-weight: 600;
		margin-right: 2rpx;
		padding-bottom: 6rpx;
	}

	.pro-price-num {
		font-size: 48rpx;
		font-weight: 700;
	}

	.pro-price-unit {
		font-size: 24rpx;
		font-weight: 500;
		padding-bottom: 6rpx;
		margin-left: 2rpx;
	}

	.pro-section-title {
		text-align: center;
		color: #C8874E;
		font-size: 28rpx;
		font-weight: 600;
		letter-spacing: 2rpx;
		margin-bottom: 24rpx;
		font-style: italic;
		flex-shrink: 0;
	}

	.pro-rights {
		padding: 0 8rpx;
	}

	.pro-right-item {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.pro-right-img {
		width: 110rpx;
		height: 110rpx;
		display: block;
		border-radius: 50%;
	}

	.pro-right-name {
		margin-top: 14rpx;
		color: #3D2C1E;
		font-size: 22rpx;
		font-weight: 500;
		text-align: center;
		line-height: 1.3;
	}

	.pro-plan-row {
		flex: 1;
		gap: 14rpx;
		min-height: 300rpx;
	}

	.pro-plan-card {
		position: relative;
		flex: 1;
		min-width: 0;
		height: 100%;
		background: #F8F1E8;
		border-radius: 20rpx;
		padding: 48rpx 8rpx 0;
		border: 2rpx solid #E8D5C0;
		box-sizing: border-box;
		overflow: hidden;
		display: flex;
		flex-direction: column;
	}

	.pro-plan-card-active {
		background: #2C2C34;
		border-color: #2C2C34;

		.pro-plan-name {
			color: #FFFFFF;
		}

		.pro-plan-price {
			color: #FFFFFF;
		}

		.pro-plan-origin {
			color: rgba(255, 255, 255, 0.4);
		}

		.pro-plan-foot {
			color: #E8C4A0;
			border-top-color: rgba(255, 255, 255, 0.1);
			background: rgba(0, 0, 0, 0.12);
		}
	}

	.pro-plan-ribbon {
		position: absolute;
		top: 0;
		left: 0;
		padding: 6rpx 14rpx;
		border-radius: 18rpx 0 14rpx 0;
		font-size: 18rpx;
		font-weight: 600;
		line-height: 1.2;
		max-width: 96%;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #FFFFFF;
	}

	.ribbon-sale {
		background: #F0A06A;
	}

	.ribbon-hot {
		background: #F0745A;
	}

	.pro-plan-name {
		text-align: center;
		color: #3D2C1E;
		font-size: 26rpx;
		font-weight: 600;
	}

	.pro-plan-price {
		margin-top: 20rpx;
		text-align: center;
		font-weight: 700;
		line-height: 1;
		color: #C8874E;
	}

	.pro-plan-symbol {
		font-size: 24rpx;
		margin-right: 2rpx;
	}

	.pro-plan-num {
		font-size: 48rpx;
	}

	.pro-plan-origin {
		margin-top: 12rpx;
		text-align: center;
		color: #B5A79A;
		font-size: 22rpx;
		text-decoration: line-through;
		min-height: 30rpx;
	}

	.pro-plan-origin-placeholder {
		text-decoration: none;
	}

	.pro-plan-foot {
		margin-top: auto;
		padding: 18rpx 8rpx;
		text-align: center;
		color: #8A7A6C;
		font-size: 20rpx;
		border-top: 1rpx solid rgba(180, 150, 120, 0.18);
		background: rgba(255, 255, 255, 0.35);
	}

	.pro-bottom-bar {
		.agree-check-on {
			border-color: #4A7DFF;
			background: #4A7DFF;
		}

		.agree-link {
			color: #4A7DFF;
		}

		.cta-origin {
			text-decoration: line-through;
		}

		.cta-btn {
			min-width: 260rpx;
		}

		.cta-btn text {
			font-size: 30rpx;
		}
	}

	/* ===== 用户端既有样式 ===== */
	.hero {
		padding: 32rpx 32rpx 8rpx;
	}

	.id-card {
		position: relative;
		overflow: hidden;
		border-radius: 28rpx;
		padding: 36rpx 36rpx 32rpx;
		background: linear-gradient(145deg, #2A2C31 0%, #3A3D45 48%, #2F323A 100%);
		box-shadow: 0 16rpx 40rpx rgba(42, 44, 49, 0.18);

		&::before {
			content: '';
			position: absolute;
			top: -80rpx;
			right: -50rpx;
			width: 260rpx;
			height: 260rpx;
			background: radial-gradient(circle, rgba(255, 203, 159, 0.22) 0%, transparent 70%);
			pointer-events: none;
		}

		&::after {
			content: '';
			position: absolute;
			left: -40rpx;
			bottom: -60rpx;
			width: 180rpx;
			height: 180rpx;
			background: radial-gradient(circle, rgba(232, 184, 138, 0.12) 0%, transparent 72%);
			pointer-events: none;
		}
	}

	.id-card-brand {
		position: relative;
		z-index: 1;
		color: #F3D2B6;
		font-size: 28rpx;
		font-weight: 600;
		letter-spacing: 1rpx;

		image {
			width: 40rpx;
			height: 34rpx;
			margin-right: 12rpx;
		}
	}

	.id-card-badge {
		position: relative;
		z-index: 1;
		font-size: 22rpx;
		padding: 8rpx 18rpx;
		border-radius: 999rpx;
		line-height: 1.2;
	}

	.badge-on {
		color: #F3D2B6;
		background: rgba(243, 210, 182, 0.12);
		border: 1rpx solid rgba(243, 210, 182, 0.45);
	}

	.badge-warn {
		color: #FFE0B8;
		background: rgba(255, 176, 96, 0.18);
		border: 1rpx solid rgba(255, 184, 112, 0.55);
	}

	.badge-off,
	.badge-mute {
		color: rgba(243, 210, 182, 0.78);
		background: rgba(255, 255, 255, 0.06);
		border: 1rpx solid rgba(243, 210, 182, 0.28);
	}

	.id-card-status {
		position: relative;
		z-index: 1;
		margin-top: 36rpx;
		color: #FFF6EE;
		font-size: 36rpx;
		font-weight: 600;
		line-height: 1.35;
	}

	.id-card-plan {
		position: relative;
		z-index: 1;
		margin-top: 12rpx;
		color: #E8B88A;
		font-size: 26rpx;
		font-weight: 500;
		line-height: 1.4;
	}

	.id-card-sub {
		position: relative;
		z-index: 1;
		margin-top: 12rpx;
		color: rgba(243, 210, 182, 0.82);
		font-size: 24rpx;
		line-height: 1.5;
	}

	.id-card-action {
		position: relative;
		z-index: 1;
		display: inline-flex;
		align-items: center;
		gap: 6rpx;
		margin-top: 28rpx;
		color: #E8B88A;
		font-size: 24rpx;
		font-weight: 500;
	}

	.section {
		margin: 24rpx 32rpx 0;
	}

	.section-head {
		margin-bottom: 20rpx;
	}

	.section-mark {
		width: 8rpx;
		height: 28rpx;
		border-radius: 8rpx;
		background: linear-gradient(180deg, #E8B88A 0%, #C8844E 100%);
		margin-right: 14rpx;
	}

	.section-title {
		color: #3D2C1E;
		font-size: 30rpx;
		font-weight: 600;
	}

	.section-hint {
		color: #B07A4A;
		font-size: 22rpx;
	}

	.rights-list {
		background: #FFFFFF;
		border-radius: 24rpx;
		padding: 8rpx 28rpx;
		box-shadow: 0 8rpx 28rpx rgba(90, 60, 30, 0.04);
	}

	.rights-item {
		padding: 28rpx 0;
		border-bottom: 1rpx solid #F3EBE3;

		&:last-child {
			border-bottom: none;
		}
	}

	.rights-icon-img {
		width: 88rpx;
		height: 88rpx;
		flex-shrink: 0;
		display: block;
	}

	.rights-body {
		flex: 1;
		min-width: 0;
		margin: 0 20rpx;
	}

	.rights-name {
		color: #2F241C;
		font-size: 28rpx;
		font-weight: 600;
	}

	.rights-desc {
		margin-top: 6rpx;
		color: #8A7A6C;
		font-size: 22rpx;
		line-height: 1.4;
	}

	.rights-tag {
		flex-shrink: 0;
		font-size: 20rpx;
		padding: 6rpx 14rpx;
		border-radius: 999rpx;
		line-height: 1.2;
	}

	.rights-tag-on {
		color: #9A6233;
		background: #FFF1E3;
	}

	.rights-tag-off {
		color: #A08974;
		background: #F6F1EB;
	}

	.plan-row {
		gap: 16rpx;
	}

	.plan-card {
		position: relative;
		flex: 1;
		min-width: 0;
		background: #FFFFFF;
		border-radius: 22rpx;
		padding: 36rpx 12rpx 28rpx;
		border: 2rpx solid transparent;
		box-sizing: border-box;
		transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
	}

	.plan-card-side {
		padding-top: 40rpx;
	}

	.plan-card-featured {
		flex: 1.18;
		background: linear-gradient(180deg, #FFF9F3 0%, #FFFFFF 100%);
		box-shadow: 0 10rpx 28rpx rgba(168, 110, 60, 0.08);
	}

	.plan-card-active {
		border-color: #D4A06A;
		box-shadow: 0 12rpx 32rpx rgba(168, 110, 60, 0.14);
		transform: translateY(-4rpx);
	}

	.plan-ribbon {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		margin: 0 auto;
		width: fit-content;
		max-width: 92%;
		padding: 6rpx 16rpx;
		border-radius: 0 0 14rpx 14rpx;
		background: linear-gradient(90deg, #E8B88A 0%, #D4925A 100%);
		color: #FFFFFF;
		font-size: 20rpx;
		font-weight: 600;
		line-height: 1.2;
		text-align: center;
	}

	.plan-tag {
		position: absolute;
		top: 0;
		left: 0;
		padding: 6rpx 12rpx;
		border-radius: 20rpx 0 14rpx 0;
		background: #F3E4D4;
		color: #9A6233;
		font-size: 18rpx;
		line-height: 1.2;
		max-width: 90%;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.plan-name {
		text-align: center;
		color: #3D2C1E;
		font-size: 26rpx;
		font-weight: 600;
		margin-top: 8rpx;
	}

	.plan-price {
		margin-top: 12rpx;
		text-align: center;
		color: #B8764C;
		font-weight: 600;
		line-height: 1;
	}

	.plan-symbol {
		font-size: 24rpx;
		margin-right: 2rpx;
	}

	.plan-num {
		font-size: 44rpx;
	}

	.plan-card-featured .plan-num {
		font-size: 50rpx;
	}

	.plan-daily {
		margin-top: 10rpx;
		text-align: center;
		color: #A08974;
		font-size: 20rpx;
	}

	.plan-save {
		margin-top: 8rpx;
		text-align: center;
		color: #C8844E;
		font-size: 20rpx;
		font-weight: 500;
	}

	.plan-save-muted {
		color: #B5A79A;
		font-weight: 400;
	}

	.plan-discount {
		margin-top: 8rpx;
		text-align: center;
		color: #8B5A2B;
		font-size: 20rpx;
		line-height: 1.3;
	}

	.plan-duration {
		margin-top: 16rpx;
		text-align: center;
		color: #8A7A6C;
		font-size: 22rpx;
	}

	.plan-empty {
		background: #FFFFFF;
		border-radius: 24rpx;
		padding: 80rpx 0;
		text-align: center;
		color: #999999;
		font-size: 28rpx;
	}

	.plan-rights-preview {
		margin-top: 20rpx;
		background: #FFFFFF;
		border-radius: 20rpx;
		padding: 24rpx 28rpx 20rpx;
		border: 1rpx solid rgba(200, 132, 78, 0.18);
	}

	.plan-rights-preview-title {
		color: #3D2C1E;
		font-size: 28rpx;
		font-weight: 600;
		margin-bottom: 16rpx;
	}

	.plan-rights-preview-item {
		padding: 10rpx 0;
	}

	.plan-rights-dot {
		width: 10rpx;
		height: 10rpx;
		border-radius: 50%;
		background: #C8844E;
		margin-right: 14rpx;
		flex-shrink: 0;
	}

	.plan-rights-label {
		color: #5C4A3A;
		font-size: 26rpx;
		min-width: 200rpx;
	}

	.plan-rights-value {
		flex: 1;
		text-align: right;
		color: #C8844E;
		font-size: 26rpx;
		font-weight: 500;
	}

	.plan-rights-hint {
		margin-top: 8rpx;
		padding-top: 12rpx;
		border-top: 1rpx dashed rgba(184, 154, 126, 0.35);
		color: #A08B78;
		font-size: 22rpx;
		line-height: 1.45;
	}

	.bottom-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 10;
		padding: 16rpx 32rpx;
		padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
		background: rgba(255, 255, 255, 0.96);
		box-shadow: 0 -8rpx 28rpx rgba(60, 40, 20, 0.06);
		backdrop-filter: blur(12px);
	}

	.agree-row {
		margin-bottom: 16rpx;
	}

	.agree-check {
		width: 32rpx;
		height: 32rpx;
		border-radius: 50%;
		border: 2rpx solid #D2C4B6;
		box-sizing: border-box;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 12rpx;
		flex-shrink: 0;
	}

	.agree-check-on {
		border-color: #C8844E;
		background: #C8844E;
	}

	.agree-text {
		color: #8A7A6C;
		font-size: 24rpx;
	}

	.agree-link {
		color: #B07A4A;
		font-size: 24rpx;
	}

	.cta-row {
		height: 96rpx;
		border-radius: 48rpx;
		overflow: hidden;
		background: #2B2E3A;
	}

	.cta-price {
		flex: 1;
		min-width: 0;
		padding-left: 36rpx;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.cta-now {
		display: flex;
		align-items: baseline;
		color: #FFCCA0;
		font-weight: 700;
	}

	.cta-symbol {
		font-size: 26rpx;
		margin-right: 4rpx;
	}

	.cta-num {
		font-size: 44rpx;
		line-height: 1;
	}

	.cta-origin {
		margin-top: 2rpx;
		color: #9094AC;
		font-size: 20rpx;
		text-decoration: line-through;
	}

	.cta-btn {
		min-width: 240rpx;
		padding: 0 36rpx;
		height: 96rpx;
		background: linear-gradient(90deg, #FFCB9F 0%, #FFB870 100%);
		box-sizing: border-box;

		text {
			color: #6A370C;
			font-size: 28rpx;
			font-weight: 700;
			white-space: nowrap;
		}
	}

	.cta-btn-disabled {
		opacity: 0.72;
	}

	.vip-pay-sheet {
		background: #FFFFFF;
		padding: 28rpx 32rpx 20rpx;
	}

	.vip-pay-sheet-title {
		padding-bottom: 16rpx;
		color: #263545;
		font-size: 30rpx;
		font-weight: 700;
		text-align: center;
	}

	.vip-pay-option {
		height: 104rpx;
		border-top: 1rpx solid #EDF0F4;
	}

	.vip-pay-option image {
		width: 42rpx;
		height: 42rpx;
		margin-right: 20rpx;
	}

	.vip-pay-option text {
		flex: 1;
		color: #2F3C4C;
		font-size: 29rpx;
	}

	.vip-pay-sheet-cancel {
		height: 88rpx;
		margin-top: 16rpx;
		border-radius: 8rpx;
		background: #F2F5F8;
		color: #52677C;
		font-size: 28rpx;
		line-height: 88rpx;
		text-align: center;
	}
</style>
