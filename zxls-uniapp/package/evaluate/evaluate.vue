<template>
	<view class="page">
		<!-- 提交评价（订单入口） -->
		<template v-if="mode === 'submit'">
			<view class="card">
				<view class="title">请您评价本次服务</view>
				<view class="rateTip">{{ rateText }}</view>
				<view class="rateWrap flex align-center justify-center">
					<up-rate :count="5" size="30" activeColor="#2F6F9E" inactiveColor="#E2E2E2"
						inactiveIcon="star-fill" v-model="form.rate"></up-rate>
				</view>
				<view class="tags flex flex-wrap">
					<view class="tag" :class="{ on: item.on }" v-for="(item, index) in tags" :key="index"
						@click="item.on = !item.on">
						{{ item.text }}
					</view>
				</view>
				<up-textarea v-model="form.remark" border="none" height="120" maxlength="200"
					placeholder="请描述本次咨询体验，帮助我们做得更好"></up-textarea>
				<view class="submit flex align-center justify-center" @click="submitEva">提交评价</view>
			</view>
		</template>

		<!-- 律师评价列表 -->
		<template v-else>
			<evaluateItem width="686rpx" style="margin-top: 20rpx;" :item="item"
				v-for="(item,index) in practitionerList" :key="index" />
			<empty v-if="practitionerList.length == 0" contont="暂无评价" />
		</template>
	</view>
</template>

<script setup>
	import empty from '@/components/empty/empty'
	import evaluateItem from '@/components/evaluateItem/evaluateItem'
	import {
		onLoad,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app'
	import {
		ref,
		computed,
		getCurrentInstance,
		reactive
	} from 'vue'

	const {
		proxy
	} = getCurrentInstance()
	const mode = ref('list')
	const id = ref('')
	const orderId = ref('')
	const page = ref(1)
	const pages = ref(1)
	const limit = ref(10)
	const practitionerList = reactive([])
	const form = reactive({
		rate: 5,
		remark: ''
	})
	const tags = reactive([
		{ text: '专业耐心', on: false },
		{ text: '沟通顺畅', on: false },
		{ text: '建议实用', on: false },
		{ text: '氛围舒适', on: false },
		{ text: '准时守约', on: false }
	])
	const rateText = computed(() => {
		const map = { 1: '非常差', 2: '差', 3: '一般', 4: '满意', 5: '非常满意' }
		return map[form.rate] || '非常满意'
	})

	onLoad(option => {
		if (option.orderId || option.indentId || option.indentNumber) {
			mode.value = 'submit'
			orderId.value = option.orderId || option.indentId || ''
			uni.setNavigationBarTitle({ title: '评价服务' })
			return
		}
		if (option.id || option.practitionerId) {
			id.value = option.id || option.practitionerId
			uni.showLoading({ title: '加载中...' })
			pagePractitioner()
		}
	})
	onPullDownRefresh(() => {
		if (mode.value !== 'list') {
			uni.stopPullDownRefresh()
			return
		}
		page.value = 1
		pagePractitioner()
	})
	onReachBottom(() => {
		if (mode.value === 'list' && page.value < pages.value) {
			page.value += 1
			pagePractitioner()
		}
	})

	const pagePractitioner = () => {
		proxy.$http.postJson('/app/user/comment/pagePractitioner', {
			page: page.value,
			limit: limit.value,
			practitionerId: id.value
		}).then(res => {
			uni.hideLoading()
			uni.stopPullDownRefresh()
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1
				const rows = res.data.records || []
				if (page.value === 1) {
					practitionerList.splice(0, practitionerList.length, ...rows)
				} else {
					practitionerList.push(...rows)
				}
			}
		}).catch(() => {
			uni.hideLoading()
			uni.stopPullDownRefresh()
		})
	}

	const submitEva = () => {
		if (!form.remark || String(form.remark).trim().length < 2) {
			uni.showToast({ title: '请填写评价内容', icon: 'none' })
			return
		}
		const selected = tags.filter(t => t.on).map(t => t.text).join(',')
		uni.showLoading({ title: '提交中...' })
		proxy.$http.postJson('/app/evaluate/addEvaluate', {
			orderId: orderId.value ? Number(orderId.value) : undefined,
			indentId: orderId.value ? Number(orderId.value) : undefined,
			satisfactionFlag: form.rate,
			star: form.rate,
			evaluateTags: selected,
			tags: selected,
			evaluateMessage: form.remark,
			content: form.remark
		}).then(res => {
			uni.hideLoading()
			if (res.code == 0) {
				uni.showToast({ title: '评价成功', icon: 'success' })
				setTimeout(() => uni.navigateBack(), 800)
			} else {
				uni.showToast({ title: res.msg || '提交失败', icon: 'none' })
			}
		}).catch(() => {
			uni.hideLoading()
			uni.showToast({ title: '提交失败', icon: 'none' })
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

	.card {
		width: calc(686rpx - 60rpx);
		margin: 24rpx auto 0;
		padding: 36rpx 30rpx;
		background: #ffffff;
		border-radius: 24rpx;
	}

	.title {
		text-align: center;
		font-size: 34rpx;
		font-weight: bold;
		color: #333333;
	}

	.rateTip {
		margin-top: 16rpx;
		text-align: center;
		color: #2F6F9E;
		font-size: 28rpx;
	}

	.rateWrap {
		margin-top: 24rpx;
	}

	.tags {
		margin: 28rpx 0 20rpx;
		gap: 16rpx;
	}

	.tag {
		padding: 12rpx 24rpx;
		border-radius: 28rpx;
		background: #EAF3F8;
		color: #666666;
		font-size: 24rpx;
	}

	.tag.on {
		background: rgba(47, 111, 158, 0.12);
		color: #2F6F9E;
	}

	.submit {
		margin-top: 32rpx;
		height: 88rpx;
		border-radius: 44rpx;
		background: #2F6F9E;
		color: #ffffff;
		font-size: 30rpx;
		font-weight: bold;
	}
</style>
