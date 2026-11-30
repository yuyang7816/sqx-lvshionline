<!-- selectTimeComp.vue -->
<template>
	<up-popup :show="show" @close="close" mode="bottom">
		<view class="select-time-container">
			<view class="title">预约时间</view>

			<view class="date-tabs">
				<view v-for="(day, index) in dateList" :key="day.date || index"
					:class="['tab-item', { active: currentIndex === index }]" @click="switchDate(index)">
					{{ day.dateLabel || day.date }}
				</view>
			</view>

			<view class="time-list">
				<view v-for="(slot, idx) in currentSlots" :key="idx" class="time-item"
					:class="{ selected: selectedTime === slot.startTime, disabled: slot.enabled === false }"
					@click="selectTime(slot)">
					{{ formatSlot(slot) }}
				</view>
				<view v-if="!currentSlots.length" class="empty-tip">暂无可约时段</view>
			</view>

			<view class="confirm-btn" @click="confirm">
				确认
			</view>
		</view>
	</up-popup>
</template>

<script setup>
	import {
		ref,
		computed,
		watch,
		getCurrentInstance
	} from 'vue';

	const props = defineProps({
		show: {
			type: Boolean,
			default: false
		},
		practitionerId: {
			type: [String, Number],
			default: ''
		}
	});

	const emit = defineEmits(['close', 'confirm']);
	const {
		proxy
	} = getCurrentInstance();

	const currentIndex = ref(0);
	const dateList = ref([]);
	const selectedTime = ref('');
	const selectedSlot = ref(null);

	const currentSlots = computed(() => {
		const day = dateList.value[currentIndex.value]
		return (day && day.slots) ? day.slots : []
	})

	watch(() => props.show, (val) => {
		if (val) {
			loadAvailable()
		}
	})

	const loadAvailable = () => {
		if (!props.practitionerId) {
			dateList.value = []
			return
		}
		proxy.$http.postJson('/app/practitioner/schedule/available', {
			practitionerId: Number(props.practitionerId),
			days: 7
		}).then(res => {
			if (res.code == 0) {
				dateList.value = res.data || []
				currentIndex.value = 0
				selectedTime.value = ''
				selectedSlot.value = null
			} else {
				dateList.value = []
				uni.showToast({
					title: res.msg || '加载时段失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			dateList.value = []
			uni.showToast({
				title: '加载时段失败',
				icon: 'none'
			})
		})
	}

	const formatSlot = (slot) => {
		if (!slot) return ''
		if (slot.time) return slot.time
		const t = String(slot.startTime || '')
		return t.length >= 16 ? t.slice(11, 16) : t
	}

	const switchDate = (index) => {
		currentIndex.value = index;
		selectedTime.value = '';
		selectedSlot.value = null;
	};

	const selectTime = (slot) => {
		if (slot.enabled === false) return
		selectedTime.value = slot.startTime;
		selectedSlot.value = slot;
	};

	const confirm = () => {
		if (!selectedSlot.value) return;
		const day = dateList.value[currentIndex.value] || {}
		emit('confirm', {
			appointTime: selectedSlot.value.startTime,
			text: `${day.dateLabel || day.date || ''} ${formatSlot(selectedSlot.value)}`,
			slot: selectedSlot.value
		});
	};

	const close = () => {
		emit('close');
	};
</script>

<style lang="scss" scoped>
	.select-time-container {
		padding: 30rpx;
		background: #fff;
		border-radius: 24rpx 24rpx 0 0;
	}

	.title {
		text-align: center;
		font-size: 32rpx;
		font-weight: bold;
		margin-bottom: 30rpx;
	}

	.date-tabs {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
		margin-bottom: 24rpx;
	}

	.tab-item {
		padding: 12rpx 24rpx;
		background: #F5F5F5;
		border-radius: 12rpx;
		font-size: 26rpx;
		color: #666;
	}

	.tab-item.active {
		background: #EAF3F8;
		color: #2F6F9E;
	}

	.time-list {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
		max-height: 420rpx;
		overflow-y: auto;
	}

	.time-item {
		width: 150rpx;
		height: 64rpx;
		line-height: 64rpx;
		text-align: center;
		background: #F7F8FA;
		border-radius: 12rpx;
		font-size: 26rpx;
	}

	.time-item.selected {
		background: #2F6F9E;
		color: #fff;
	}

	.time-item.disabled {
		opacity: 0.4;
	}

	.empty-tip {
		width: 100%;
		text-align: center;
		color: #999;
		padding: 40rpx 0;
		font-size: 26rpx;
	}

	.confirm-btn {
		margin-top: 30rpx;
		height: 80rpx;
		line-height: 80rpx;
		text-align: center;
		background: #2F6F9E;
		color: #fff;
		border-radius: 40rpx;
		font-size: 30rpx;
	}
</style>
