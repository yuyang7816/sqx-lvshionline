<template>
	<view style="padding-bottom: 180rpx;">
		<view class="list flex align-center justify-center">
			<view class="list-box">
				<view class="list-box-i" v-for="(item,index) in list" :key="item.id || index" @click="selectProfile(item)">
					<view class="list-box-i-name">
						{{ item.name || '未命名' }}
					</view>
					<view class="list-box-i-txt">
						<text v-if="item.sex === 1 || item.sex === 2">{{ item.sex === 1 ? '男' : '女' }}</text>
						<text v-if="(item.sex === 1 || item.sex === 2) && item.age"> · </text>
						<text v-if="item.age">{{ item.age }}岁</text>
						<text v-if="item.relation && (item.sex === 1 || item.sex === 2 || item.age)"> · </text>
						<text v-if="item.relation">{{ item.relation }}</text>
					</view>
					<view class="list-box-i-tool flex align-center justify-end">
						<view class="list-box-i-tool-i" @click="goNav('/package/consulting/add?id=' + item.id)">
							<up-icon name="share-square" color="#2F6F9E" size="26"></up-icon>
						</view>
						<view class="list-box-i-tool-i" @click="removeItem(item)">
							<up-icon name="trash" color="#999999" size="26"></up-icon>
						</view>
					</view>
				</view>
			</view>
		</view>
		<empty v-if="list.length === 0" />
		<view class="bottomBtn flex align-center justify-center">
			<view @click="goNav('/package/consulting/add')" class="bottomBtn-box flex align-center justify-center">
				新增
			</view>
		</view>
	</view>
</template>

<script setup>
	import empty from '@/components/empty/empty'
	import {
		reactive,
		getCurrentInstance
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()
	const list = reactive([])

	onShow(() => {
		loadList()
	})

	const loadList = () => {
		proxy.$http.postJson('/app/consultingProfile/page', {
			page: 1,
			limit: 10
		}).then(res => {
			if (res.code == 0 && res.data) {
				list.splice(0, list.length, ...(res.data.records || []))
			} else {
				list.splice(0, list.length)
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			list.splice(0, list.length)
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	const removeItem = (item) => {
		uni.showModal({
			title: '提示',
			content: '确认删除该当事人吗？',
			success: (ret) => {
				if (!ret.confirm) return
				proxy.$http.postJson('/app/consultingProfile/delete', {
					id: item.id
				}).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title: '已删除'
						})
						loadList()
					} else {
						uni.showToast({
							title: res.msg || '删除失败',
							icon: 'none'
						})
					}
				})
			}
		})
	}

	const selectProfile = (item) => {
		uni.setStorageSync('selectedConsultingProfile', item)
		uni.navigateBack()
	}

	const goNav = (url) => {
		uni.navigateTo({
			url
		})
	}
</script>

<style lang="scss">
	.list {
		width: 100%;
		height: auto;

		.list-box {
			width: 686rpx;
			height: 100%;
		}

		.list-box-i {
			width: calc(100% - 60rpx);
			height: auto;
			padding: 30rpx;
			background-color: #ffffff;
			border-radius: 24rpx;
			margin-top: 20rpx;

			.list-box-i-name {
				color: #333333;
				font-size: 30rpx;
				font-weight: bold;
			}

			.list-box-i-txt {
				margin-top: 10rpx;
				color: #999999;
				font-size: 26rpx;

				text {
					margin-right: 10rpx;
				}
			}

			.list-box-i-tool {
				margin-top: 10rpx;

				.list-box-i-tool-i {
					margin-left: 10rpx;
				}
			}
		}
	}

	.bottomBtn {
		width: 100%;
		padding: 20rpx 0;
		padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
		position: fixed;
		bottom: 0;
		left: 0;
		background-color: #ffffff;

		.bottomBtn-box {
			width: 686rpx;
			height: 80rpx;
			border-radius: 40rpx;
			background-color: #2F6F9E;
			color: #ffffff;
			font-size: 30rpx;
			font-weight: 500;
		}
	}
</style>
