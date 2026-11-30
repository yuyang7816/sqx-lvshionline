<template>
	<view class="filterComp">
		<up-dropdown ref="uDropdownRef" active-color="#2F6F9E">
			<up-dropdown-item title="推荐" :options="recommendOptions" v-model="recommend"
				@change="onRecommend"></up-dropdown-item>

			<up-dropdown-item title="法律问题">
				<view class="panel flex align-center justify-center">
					<view class="panel-box">
						<scroll-view scroll-y class="panel-scroll">
							<view class="group" v-for="(item, index) in troubleList" :key="item.id || index">
								<view class="group-title">{{ item.troubleTypeName || item.name }}</view>
								<view class="group-tags flex flex-wrap">
									<view @click="toggleAll(item)"
										:class="isParentSelected(item) ? 'tag tag-active' : 'tag'">
										全部
									</view>
									<view @click="toggleChild(item, ite)"
										:class="isChildSelected(ite) ? 'tag tag-active' : 'tag'"
										v-for="(ite, ind) in (item.troubles || [])" :key="ite.id || ind">
										{{ ite.name }}
									</view>
								</view>
							</view>
							<view v-if="!troubleList.length" class="empty">暂无法律分类</view>
						</scroll-view>
						<view class="panel-btn flex align-center justify-between">
							<view @click="resetTrouble" class="btn ghost flex align-center justify-center">重置</view>
							<view @click="submitTrouble" class="btn primary flex align-center justify-center">确定</view>
						</view>
					</view>
				</view>
			</up-dropdown-item>

			<up-dropdown-item title="价格">
				<view class="panel flex align-center justify-center">
					<view class="panel-box panel-box-sm">
						<view class="sort-list">
							<view @click="draftPrice = 'asc'"
								:class="draftPrice === 'asc' ? 'sort-i sort-active' : 'sort-i'">价格从低到高</view>
							<view @click="draftPrice = 'desc'"
								:class="draftPrice === 'desc' ? 'sort-i sort-active' : 'sort-i'">价格从高到低</view>
						</view>
						<view class="panel-btn flex align-center justify-between">
							<view @click="resetPrice" class="btn ghost flex align-center justify-center">重置</view>
							<view @click="submitPrice" class="btn primary flex align-center justify-center">确定</view>
						</view>
					</view>
				</view>
			</up-dropdown-item>

			<up-dropdown-item title="评价">
				<view class="panel flex align-center justify-center">
					<view class="panel-box panel-box-sm">
						<view class="sort-list">
							<view @click="draftComment = 'desc'"
								:class="draftComment === 'desc' ? 'sort-i sort-active' : 'sort-i'">评价从高到低</view>
							<view @click="draftComment = 'asc'"
								:class="draftComment === 'asc' ? 'sort-i sort-active' : 'sort-i'">评价从低到高</view>
						</view>
						<view class="panel-btn flex align-center justify-between">
							<view @click="resetComment" class="btn ghost flex align-center justify-center">重置</view>
							<view @click="submitComment" class="btn primary flex align-center justify-center">确定</view>
						</view>
					</view>
				</view>
			</up-dropdown-item>
		</up-dropdown>
	</view>
</template>

<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance,
		onMounted,
		watch
	} from 'vue';

	const {
		proxy
	} = getCurrentInstance() || {};
	const uDropdownRef = ref(null);
	const props = defineProps({
		troubleIds: {
			type: Array,
			default: () => []
		}
	})
	const emit = defineEmits(['setSelectList', 'setSelectPrice', 'setSelectComment', 'setRecommend'])

	const recommend = ref('')
	const recommendOptions = ref([{
		label: '推荐',
		value: ''
	}])

	const troubleList = reactive([])
	const selectedIds = reactive([])
	const draftPrice = ref('')
	const draftComment = ref('')
	const appliedPrice = ref('')
	const appliedComment = ref('')

	const syncSelectedFromProps = () => {
		const next = Array.isArray(props.troubleIds) ? props.troubleIds.map(Number).filter(n => !Number.isNaN(n)) : []
		selectedIds.splice(0, selectedIds.length, ...next)
	}

	watch(() => props.troubleIds, () => {
		syncSelectedFromProps()
	}, {
		deep: true,
		immediate: true
	})

	onMounted(() => {
		getTroubleList()
	})

	const onRecommend = () => {
		draftPrice.value = ''
		draftComment.value = ''
		appliedPrice.value = ''
		appliedComment.value = ''
		emit('setRecommend')
		uDropdownRef.value && uDropdownRef.value.close()
	}

	const childId = (ite) => ite.id || ite.troubleId

	const isParentSelected = (item) => {
		const pid = item.id || item.troubleId
		return selectedIds.includes(pid)
	}

	const isChildSelected = (ite) => selectedIds.includes(childId(ite))

	const toggleAll = (item) => {
		const pid = item.id || item.troubleId
		const childIds = (item.troubles || []).map(childId)
		const idx = selectedIds.indexOf(pid)
		childIds.forEach(id => {
			const i = selectedIds.indexOf(id)
			if (i >= 0) selectedIds.splice(i, 1)
		})
		if (idx >= 0) {
			selectedIds.splice(idx, 1)
		} else {
			selectedIds.push(pid)
		}
	}

	const toggleChild = (item, ite) => {
		const pid = item.id || item.troubleId
		const tid = childId(ite)
		const pIdx = selectedIds.indexOf(pid)
		if (pIdx >= 0) selectedIds.splice(pIdx, 1)
		const idx = selectedIds.indexOf(tid)
		if (idx >= 0) {
			selectedIds.splice(idx, 1)
		} else {
			selectedIds.push(tid)
		}
	}

	const submitTrouble = () => {
		// 选法律分类后回到综合推荐态，交给父页以 default 排序（VIP 优先）
		draftPrice.value = ''
		draftComment.value = ''
		appliedPrice.value = ''
		appliedComment.value = ''
		emit('setSelectList', [...selectedIds])
		uDropdownRef.value && uDropdownRef.value.close()
	}

	const resetTrouble = () => {
		selectedIds.splice(0, selectedIds.length)
		draftPrice.value = ''
		draftComment.value = ''
		appliedPrice.value = ''
		appliedComment.value = ''
		emit('setSelectList', [])
		uDropdownRef.value && uDropdownRef.value.close()
	}

	const submitPrice = () => {
		appliedPrice.value = draftPrice.value
		draftComment.value = ''
		appliedComment.value = ''
		emit('setSelectPrice', draftPrice.value)
		uDropdownRef.value && uDropdownRef.value.close()
	}

	const resetPrice = () => {
		draftPrice.value = ''
		appliedPrice.value = ''
		emit('setSelectPrice', '')
		uDropdownRef.value && uDropdownRef.value.close()
	}

	const submitComment = () => {
		appliedComment.value = draftComment.value
		draftPrice.value = ''
		appliedPrice.value = ''
		emit('setSelectComment', draftComment.value)
		uDropdownRef.value && uDropdownRef.value.close()
	}

	const resetComment = () => {
		draftComment.value = ''
		appliedComment.value = ''
		emit('setSelectComment', '')
		uDropdownRef.value && uDropdownRef.value.close()
	}

	const getTroubleList = () => {
		const http = proxy && proxy.$http
		if (!http) return
		http.get('/app/trouble/groupList').then(res => {
			if (res.code == 0) {
				const rows = res.data || []
				troubleList.splice(0, troubleList.length, ...rows)
			} else {
				fallbackFlatList()
			}
		}).catch(() => {
			fallbackFlatList()
		})
	}

	const fallbackFlatList = () => {
		const http = proxy && proxy.$http
		if (!http) return
		http.get('/app/trouble/list').then(res => {
			if (res.code == 0) {
				const rows = res.data || []
				troubleList.splice(0, troubleList.length, [{
					id: 0,
					troubleId: 0,
					troubleTypeName: '全部法律问题',
					troubles: rows
				}])
			} else {
				troubleList.splice(0, troubleList.length)
			}
		}).catch(() => {
			troubleList.splice(0, troubleList.length)
		})
	}
</script>

<style lang="scss" scoped>
	.filterComp {
		width: 100%;
	}

	.panel {
		width: 100%;
		background: #ffffff;
		padding: 8rpx 0 32rpx;
	}

	.panel-box {
		width: 686rpx;
	}

	.panel-box-sm {
		padding-top: 10rpx;
	}

	.panel-scroll {
		max-height: 620rpx;
	}

	.group {
		margin-top: 24rpx;

		.group-title {
			color: #333333;
			font-size: 28rpx;
			font-weight: 700;
			margin-bottom: 8rpx;
		}
	}

	.tag {
		background: #F5F5F5;
		border-radius: 10rpx;
		padding: 12rpx 22rpx;
		font-size: 26rpx;
		color: #555555;
		margin-top: 16rpx;
		margin-right: 16rpx;
	}

	.tag-active {
		color: #2F6F9E !important;
	}

	.empty {
		padding: 48rpx 0;
		text-align: center;
		color: #999;
		font-size: 26rpx;
	}

	.sort-list {
		padding: 10rpx 0 20rpx;
	}

	.sort-i {
		padding: 28rpx 8rpx;
		font-size: 28rpx;
		color: #333333;
	}

	.sort-active {
		color: #2F6F9E;
		font-weight: 600;
	}

	.panel-btn {
		width: 100%;
		margin-top: 24rpx;
	}

	.btn {
		width: 320rpx;
		height: 88rpx;
		border-radius: 44rpx;
		font-weight: 700;
		font-size: 28rpx;
	}

	.ghost {
		background: #F5F5F5;
		color: #333333;
	}

	.primary {
		background: #2F6F9E;
		color: #ffffff;
	}
</style>
