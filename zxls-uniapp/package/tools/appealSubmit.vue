<template>
	<view class="page">
		<view class="card">
			<view class="label">投诉原因</view>
			<view class="reason">{{ reasonText || '-' }}</view>
		</view>
		<view class="card">
			<view class="label">申诉说明 <text class="req">*</text></view>
			<textarea class="textarea" v-model="content" maxlength="500" placeholder="请说明情况并提供必要证据" />
			<view class="count">{{ content.length }}/500</view>
		</view>
		<view class="card">
			<view class="label">上传图片/视频（选填）</view>
			<view class="tip">最多 6 个文件</view>
			<view class="media flex align-center flex-wrap">
				<view class="media-i" v-for="(item, index) in mediaList" :key="index">
					<video v-if="item.type === 'video'" :src="item.url" class="media-preview" />
					<image v-else :src="item.url" mode="aspectFill" class="media-preview"></image>
					<view class="media-close" @click="removeMedia(index)">
						<up-icon name="close-circle" color="red" size="20"></up-icon>
					</view>
				</view>
				<view v-if="mediaList.length < 6" class="media-add flex align-center justify-center" @click="chooseMedia">
					<up-icon name="plus" color="#333" size="22"></up-icon>
				</view>
			</view>
		</view>
		<view class="submit" @click="submit">提交申诉</view>
	</view>
</template>

<script setup>
	import {
		uploadFilePath
	} from '@/common/upload.js'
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
	const reportId = ref('')
	const reasonText = ref('')
	const content = ref('')
	const mediaList = ref([])
	const submitting = ref(false)

	onLoad((option) => {
		reportId.value = option.id || ''
		reasonText.value = option.reasonText ? decodeURIComponent(option.reasonText) : ''
	})

	const removeMedia = (index) => {
		mediaList.value.splice(index, 1)
	}

	const uploadFile = (filePath) => uploadFilePath(filePath)

	const chooseMedia = () => {
		uni.showActionSheet({
			itemList: ['图片', '视频'],
			success: (ret) => {
				if (ret.tapIndex === 0) {
					uni.chooseImage({
						count: 6 - mediaList.value.length,
						success: async (res) => {
							for (const path of (res.tempFilePaths || [])) {
								uni.showLoading({
									title: '上传中...'
								})
								try {
									const url = await uploadFile(path)
									mediaList.value.push({
										type: 'image',
										url
									})
								} catch (e) {
									uni.showToast({
										title: '上传失败',
										icon: 'none'
									})
								} finally {
									uni.hideLoading()
								}
							}
						}
					})
				} else {
					uni.chooseVideo({
						maxDuration: 60,
						success: async (res) => {
							uni.showLoading({
								title: '上传中...'
							})
							try {
								const url = await uploadFile(res.tempFilePath)
								mediaList.value.push({
									type: 'video',
									url
								})
							} catch (e) {
								uni.showToast({
									title: '上传失败',
									icon: 'none'
								})
							} finally {
								uni.hideLoading()
							}
						}
					})
				}
			}
		})
	}

	const submit = () => {
		if (!content.value.trim()) {
			uni.showToast({
				title: '请填写申诉说明',
				icon: 'none'
			})
			return
		}
		if (!reportId.value || submitting.value) return
		submitting.value = true
		uni.showLoading({
			title: '提交中...'
		})
		proxy.$http.postJson('/app/report/appeal', {
			id: Number(reportId.value),
			content: content.value.trim(),
			imageUrls: mediaList.value.map(i => i.url)
		}).then(res => {
			uni.hideLoading()
			submitting.value = false
			if (res.code === 0) {
				uni.showToast({
					title: '申诉已提交',
					icon: 'success'
				})
				setTimeout(() => uni.navigateBack(), 800)
			} else if (res.code !== 401) {
				uni.showToast({
					title: res.msg || '提交失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.hideLoading()
			submitting.value = false
			uni.showToast({
				title: '提交失败',
				icon: 'none'
			})
		})
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 24rpx 32rpx 80rpx;
	}

	.card {
		background: #fff;
		border-radius: 24rpx;
		padding: 28rpx;
		margin-bottom: 20rpx;
	}

	.label {
		font-size: 28rpx;
		color: #333;
		font-weight: 500;
		margin-bottom: 16rpx;
	}

	.req {
		color: #F56C6C;
	}

	.reason {
		font-size: 28rpx;
		color: #2F6F9E;
	}

	.textarea {
		width: 100%;
		min-height: 220rpx;
		font-size: 28rpx;
		color: #333;
		line-height: 1.6;
	}

	.count {
		text-align: right;
		color: #999;
		font-size: 24rpx;
	}

	.tip {
		color: #999;
		font-size: 24rpx;
		margin-bottom: 20rpx;
	}

	.media-i,
	.media-add {
		width: 160rpx;
		height: 160rpx;
		border-radius: 16rpx;
		margin-right: 16rpx;
		margin-bottom: 16rpx;
		position: relative;
		overflow: hidden;
	}

	.media-add {
		border: 2rpx dashed #ccc;
		background: #FAFAFA;
	}

	.media-preview {
		width: 100%;
		height: 100%;
	}

	.media-close {
		position: absolute;
		top: 4rpx;
		right: 4rpx;
	}

	.submit {
		margin-top: 40rpx;
		height: 88rpx;
		line-height: 88rpx;
		text-align: center;
		background: #2F6F9E;
		color: #fff;
		border-radius: 44rpx;
		font-size: 30rpx;
	}
</style>
