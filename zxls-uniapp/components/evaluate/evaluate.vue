<template>
	<view>
		<up-popup :show="show" @close="close" mode="center" :round="24" closeable :closeOnClickOverlay="false">
			<view class="from">
				<view class="from-title">
					请您评价本次服务
				</view>
				<view class="from-titles">
					{{from.rate == 1?'非常差':(from.rate == 2?'差':(from.rate == 3?'一般':(from.rate == 4?'满意':'非常满意')))}}
				</view>
				<view class="from-rate flex align-center justify-center">
					<up-rate :count="5" size="30" activeColor="#01C3C5" inactiveColor="#E2E2E2" inactiveIcon="star-fill"
						v-model="from.rate"></up-rate>
				</view>
				<view class="from-list flex flex-wrap">
					<view class="from-list-i" @click="selectSe(item)" :class="item.isSelect?'from-list-is':''"
						v-for="(item,index) in contontList" :key="index">
						{{item.text}}
					</view>
				</view>
				<view class="from-contont">
					<up-textarea v-model="from.remark" border="none"
						style="background-color: #F5F6F9;border-radius: 24rpx;" height="110"
						placeholder="请输入内容"></up-textarea>
				</view>
				<view class="from-submit flex align-center justify-center">
					<view @click="submitEva()" class="from-submits flex align-center justify-center">
						提交评价
					</view>
				</view>
			</view>
		</up-popup>
	</view>
</template>

<script setup>
	import {
		ref,
		reactive,
		getCurrentInstance,
		onMounted
	} from 'vue'

	const props = defineProps({
		show: {
			type: Boolean,
			default: false
		},
		indentNumber: {
			type: [String, Number],
			default: ''
		}
	})
	const emit = defineEmits(['close'])
	const {
		proxy
	} = getCurrentInstance()

	const from = reactive({
		rate: 5,
		remark: ''
	})
	const contontList = reactive([])

	const close = () => {
		emit('close', false)
	}

	const selectSe = (item) => {
		item.isSelect = !item.isSelect
	}

	const submitEva = () => {
		if (!from.remark) {
			uni.showToast({
				title: '请输入评价内容',
				icon: 'none'
			})
			return
		}
		const arr = contontList.filter(item => item.isSelect).map(item => item.text)
		const indentNumber = props.indentNumber
		const data = {
			indentNumber,
			orderId: indentNumber && /^\d+$/.test(String(indentNumber)) ? Number(indentNumber) : undefined,
			evaluateMessage: from.remark,
			content: from.remark,
			satisfactionFlag: from.rate,
			star: from.rate,
			evaluateTags: arr.join(','),
			tags: arr.join(',')
		}
		proxy.$http.postJson('/app/evaluate/addEvaluate', data).then(res => {
			if (res.code == 0) {
				uni.showToast({
					title: '评价成功',
					icon: 'success'
				})
				close()
			} else {
				uni.showToast({
					title: res.msg || '评价失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.showToast({
				title: '评价失败',
				icon: 'none'
			})
		})
	}

	const getContontList = () => {
		proxy.$http.get('/app/dict/selectDictList', {
			type: '评价标签'
		}).then(res => {
			if (res.code == 0 && res.data && res.data.length > 0) {
				contontList.splice(0, contontList.length, ...res.data.map(item => ({
					text: item.value,
					isSelect: false
				})))
			}
		})
	}

	onMounted(() => {
		getContontList()
	})
</script>

<style lang="scss">
	:deep(.u-popup__content__close--top-right) {
		top: 56rpx !important;
	}

	.from {
		width: calc(686rpx - 80rpx);
		height: auto;
		background: linear-gradient(to bottom, rgba(1, 195, 197, 0.2) 0%, #ffffff 10%);
		border-radius: 24px;
		padding: 50rpx 40rpx 40rpx 40rpx;
	}

	.from-title {
		width: 100%;
		text-align: center;
		color: #0C0C0C;
		font-size: 32rpx;
		font-weight: bold;
	}

	.from-titles {
		width: 100%;
		text-align: center;
		color: #0C0C0C;
		font-size: 30rpx;
		margin-top: 60rpx;
	}

	.from-rate {
		margin-top: 10rpx;
	}

	.from-list {
		width: 100%;
		height: auto;

		.from-list-i {
			background-color: #F5F6F9;
			border: 1px solid #F5F6F9;
			color: #0C0C0C;
			font-size: 26rpx;
			font-weight: 500;
			margin-top: 20rpx;
			margin-right: 20rpx;
			border-radius: 40rpx;
			padding: 20rpx 30rpx;
		}

		.from-list-is {
			border-color: #85F2F3 !important;
			background-color: #E9FFFF !important;
		}
	}

	.from-contont {
		width: 100%;
		margin-top: 30rpx;
		border-radius: 24rpx;
	}

	.from-submit {
		width: 100%;
		margin-top: 40rpx;

		.from-submits {
			width: 100%;
			height: 88rpx;
			border-radius: 44rpx;
			background-color: #01C3C5;
			color: #ffffff;
			font-size: 30rpx;
			font-weight: bold;
		}
	}
</style>
