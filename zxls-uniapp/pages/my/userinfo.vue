<template>
	<view class="userinfo-page">
		<view class="profile-hero">
			<view class="profile-hero-title">完善你的个人信息</view>
		</view>

		<view class="profile-card avatar-card">
			<view class="profile-card-label">头像</view>
			<view class="avatar-action">
					<!-- #ifdef MP-WEIXIN -->
					<button class="avatar-button" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">
						<image class="avatar-image" :src="avatar || '/static/logo.png'" mode="aspectFill">
						</image>
					</button>
					<!-- #endif -->
					<!-- #ifndef MP-WEIXIN -->
					<image class="avatar-image" @click="uploadImg()" :src="avatar || '/static/logo.png'" mode="aspectFill">
					</image>
					<!-- #endif -->
					<view class="avatar-edit">修改</view>
					<up-icon name="arrow-right" color="#A2ACBC" size="14"></up-icon>
				</view>
			</view>

		<view class="profile-section">
			<view class="section-heading">基本信息</view>
			<view class="profile-card form-card">
				<view class="form-row">
					<view class="form-label">用户名</view>
					<input class="field-input" v-model="userName" :type="nameInputType" placeholder="请输入用户名"
						placeholder-class="field-placeholder" @focus="onUserNameFocus" @blur="onUserNameBlur"
						@input="onUserNameInput" @change="onUserNamePicked" @confirm="onUserNamePicked"
						@nicknamereview="onUserNamePicked" />
				</view>
				<view class="form-row">
					<view class="form-label">年龄</view>
					<input class="field-input" v-model="age" type="number" maxlength="3" placeholder="请输入年龄"
						placeholder-class="field-placeholder" />
				</view>
				<view class="form-row">
					<view class="form-label">手机号</view>
					<input class="field-input field-input-disabled" :disabled="true" v-model="phone" placeholder="未绑定手机号"
						placeholder-class="field-placeholder" />
					<view class="bound-tag">已绑定</view>
				</view>
				<view class="form-row form-row-sex">
					<view class="form-label">性别</view>
					<view class="sex-options">
						<view class="sex-option" :class="{ 'sex-option-active': sex === 1 }" @click="sex = 1">男</view>
						<view class="sex-option" :class="{ 'sex-option-active': sex === 2 }" @click="sex = 2">女</view>
					</view>
				</view>
			</view>
		</view>

		<view class="save-bar">
			<view class="save-button" @click="messagebtn()">保存资料</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		nextTick,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app';
	import {
		uploadFilePath
	} from '../../common/upload.js'
	const {
		proxy
	} = getCurrentInstance();
	const avatar = ref(''); //头像
	const userName = ref(''); //用户名
	const age = ref(0); //年龄
	const phone = ref(''); //手机号
	const sex = ref(1); //性别
	/** 选完微信昵称后切回 text，避免底部「用微信昵称」面板残留 */
	const nameInputType = ref('nickname');

	const dismissNicknamePanel = () => {
		nameInputType.value = 'text'
		try {
			uni.hideKeyboard()
		} catch (e) {}
	}

	const onUserNameFocus = () => {
		// 再次编辑时恢复微信昵称能力
		nameInputType.value = 'nickname'
	}

	const onUserNameBlur = () => {
		dismissNicknamePanel()
	}

	const onUserNameInput = () => {
		// 点选「用微信昵称」时常先触发 input，立刻收起面板
		if (userName.value) {
			nextTick(() => dismissNicknamePanel())
		}
	}

	const onUserNamePicked = () => {
		nextTick(() => {
			dismissNicknamePanel()
			setTimeout(dismissNicknamePanel, 80)
		})
	}

	onLoad(option => {
		getUserInfo();
	});
	const toast = (title, icon = 'none') => {
		uni.showToast({
			title: title || '操作失败',
			icon
		})
	}

	const getUserInfo = () => {
		proxy.$http.getT("/app/base/user/info").then(res => {
			if (res.code == 0 && res.data) {
				uni.setStorageSync('avatar', res.data.avatar);
				uni.setStorageSync('userId', res.data.userId);
				uni.setStorageSync('userName', res.data.userName);
				uni.setStorageSync('phone', res.data.phone);
				uni.setStorageSync('age', res.data.age);
				sex.value = res.data.sex
				age.value = res.data.age
				phone.value = res.data.phone;
				avatar.value = res.data.avatar;
				userName.value = res.data.userName;
			}
			uni.hideLoading();
		}).catch(() => {
			uni.hideLoading();
		});
	};

	const messagebtn = () => {
		if (!userName.value) {
			toast('用户名不能为空')
			return
		}
		if (!phone.value) {
			toast('联系电话不能为空')
			return
		}
		uni.showModal({
			title: '温馨提示',
			content: '确定保存信息',
			success: e => {
				if (e.confirm) {
					proxy.$http.postJson("/app/base/user/update", {
						userId: uni.getStorageSync('userId'),
						userName: userName.value,
						avatar: avatar.value,
						phone: phone.value,
						sex: sex.value,
						age: age.value
					}).then(res => {
						if (res.code === 0) {
							toast('保存成功')
							setTimeout(function() {
								uni.navigateBack()
							}, 1000)
						} else {
							toast(res.msg || '保存失败')
						}
					}).catch(() => {
						toast('保存失败')
					})
				}
			}
		});
	};

	const applyAvatarUrl = (url) => {
		if (!url || typeof url !== 'string') {
			toast('上传失败，未获取到图片地址')
			return Promise.reject(new Error('empty avatar url'))
		}
		return proxy.$http.postJson('/app/user/updateUserImageUrl', {
			avatar: url
		}).then(res => {
			if (res.code === 0) {
				avatar.value = url
				uni.setStorageSync('avatar', url)
				toast('更新成功')
				getUserInfo()
				return res
			}
			toast(res.msg || '更新失败')
			return Promise.reject(res)
		})
	}

	//上传头像
	const uploadImg = () => {
		uni.showActionSheet({
			itemList: ["查看头像", "从相册选择图片"],
			success(e) {
				var index = e.tapIndex
				if (index === 0) {
					let url = avatar.value;
					if (!url) {
						toast('暂无头像')
						return
					}
					uni.previewImage({
						urls: [url]
					})
				} else if (index === 1) {
					uni.chooseImage({
						count: 1,
						sizeType: ['original', 'compressed'],
						sourceType: ['album'],
						success: function(res) {
							uni.showLoading({
								title: '上传中...'
							});
							uploadFilePath(res.tempFilePaths[0]).then((url) => {
								uni.hideLoading();
								avatar.value = url
							}).catch(() => {
								uni.hideLoading();
								toast('上传失败')
							})
						}
					});
				}
			}
		})
	};

	// 微信头像能力
	const onChooseAvatar = (e) => {
		const filePath = e && e.detail && e.detail.avatarUrl
		if (!filePath) {
			toast('未选择头像')
			return
		}
		uni.showLoading({
			title: '上传中...'
		});
		uploadFilePath(filePath).then((url) => {
			uni.hideLoading();
			applyAvatarUrl(url).catch(() => {})
		}).catch(() => {
			uni.hideLoading();
			toast('上传失败')
		})
	};
</script>

<style>
	page {
		background-color: #EAF3F8;
	}

	button {
		padding: 0 !important;
		margin: 0;
		line-height: 1;
		background: transparent;
	}

	button::after {
		border: none;
	}

	.userinfo-page {
		min-height: 100vh;
		padding: 36rpx 28rpx calc(172rpx + env(safe-area-inset-bottom));
		background: #EAF3F8;
	}

	.profile-hero {
		padding: 8rpx 12rpx 24rpx;
	}

	.profile-hero-title {
		font-size: 42rpx;
		font-weight: 700;
		line-height: 60rpx;
		color: #17233A;
	}

	.profile-card {
		background: #FFFFFF;
		border: 1rpx solid #E8EDF5;
		border-radius: 16rpx;
		box-shadow: 0 8rpx 24rpx rgba(45, 75, 120, 0.05);
	}

	.avatar-card {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 28rpx 30rpx;
	}

	.profile-card-label,
	.form-label {
		flex: 0 0 148rpx;
		font-size: 29rpx;
		font-weight: 500;
		line-height: 44rpx;
		color: #2B3548;
	}

	.avatar-action {
		display: flex;
		align-items: center;
		justify-content: flex-end;
		flex: 1;
	}

	.avatar-button {
		width: 112rpx;
		height: 112rpx;
		border-radius: 50%;
		overflow: hidden;
	}

	.avatar-image {
		width: 112rpx;
		height: 112rpx;
		border-radius: 50%;
		background: #EAF3F8;
	}

	.avatar-edit {
		margin-left: 20rpx;
		margin-right: 8rpx;
		font-size: 26rpx;
		line-height: 40rpx;
		color: #8490A3;
	}

	.profile-section {
		margin-top: 32rpx;
	}

	.section-heading {
		margin: 0 12rpx 16rpx;
		font-size: 26rpx;
		font-weight: 600;
		line-height: 40rpx;
		color: #66748A;
	}

	.form-card {
		padding: 0 30rpx;
	}

	.form-row {
		display: flex;
		align-items: center;
		min-height: 108rpx;
		border-bottom: 1rpx solid #EEF1F6;
	}

	.form-row:last-child {
		border-bottom: 0;
	}

	.field-input {
		flex: 1;
		min-width: 0;
		height: 76rpx;
		font-size: 29rpx;
		line-height: 76rpx;
		text-align: right;
		color: #273247;
	}

	.field-placeholder {
		color: #B0B9C7;
	}

	.field-input-disabled {
		color: #8C97A8;
	}

	.bound-tag {
		margin-left: 14rpx;
		padding: 4rpx 12rpx;
		font-size: 22rpx;
		line-height: 32rpx;
		color: #2F6F9E;
		background: #EAF3F8;
		border-radius: 6rpx;
	}

	.form-row-sex {
		min-height: 118rpx;
	}

	.sex-options {
		display: flex;
		justify-content: flex-end;
		flex: 1;
		gap: 16rpx;
	}

	.sex-option {
		width: 92rpx;
		height: 56rpx;
		font-size: 26rpx;
		line-height: 56rpx;
		text-align: center;
		color: #78869A;
		background: #F4F6FA;
		border: 1rpx solid #E6EAF0;
		border-radius: 6rpx;
	}

	.sex-option-active {
		font-weight: 600;
		color: #2F6F9E;
		background: #EAF3F8;
		border-color: #2F6F9E;
	}

	.save-bar {
		position: fixed;
		z-index: 10;
		right: 0;
		bottom: 0;
		left: 0;
		padding: 20rpx 28rpx calc(20rpx + env(safe-area-inset-bottom));
		background: rgba(255, 255, 255, 0.96);
		border-top: 1rpx solid #E8EDF5;
	}

	.save-button {
		height: 88rpx;
		font-size: 30rpx;
		font-weight: 600;
		line-height: 88rpx;
		text-align: center;
		color: #FFFFFF;
		background: #2F6F9E;
		border-radius: 8rpx;
		box-shadow: 0 8rpx 18rpx rgba(47, 111, 158, 0.22);
	}

	@media screen and (min-width: 768px) {
		.userinfo-page {
			box-sizing: border-box;
			width: 720px;
			max-width: 100%;
			margin: 0 auto;
		}

		.save-button {
			max-width: 664px;
			margin: 0 auto;
		}
	}
</style>
