<template>
	<view class="container">
		<view class="icon flex align-center justify-center">
			<u-icon name="info-circle-fill" color="#2F6F9E" size="100"></u-icon>
		</view>
		<view class="title filter">
			注销在线律师服务
		</view>
		<view class="shuoming filter">
			在线律师账号注销后，您将放弃以下权益且无法找回
		</view>
		<view class="list flex align-center justify-center">
			<view class="list-box">
				<view class="list-box-item">
					·<text style="margin-left: 10rpx;">您将无法通过该账号登录、使用本在线律师平台；</text>
				</view>
				<view class="list-box-item">
					·<text style="margin-left: 10rpx;">您将无法访问账号的个人信息（包括账号名称、昵称、头像等）；</text>
				</view>
				<view class="list-box-item">
					·<text style="margin-left: 10rpx;">您账号的订单、咨询记录及相关权益，将视为主动放弃</text>
				</view>
			</view>
		</view>
		<view class="tishi">
			点击【确认注销】即代表您已同意<text @click="goXieOff()">{{ agreementTitle(cancelAgreementName) }}</text>
		</view>
		<view class="submit flex align-center justify-center">
			<view class="submit-box flex align-center justify-center" @click="submit()">
				确认注销
			</view>
		</view>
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
	import {
		AGREEMENT_TYPE,
		agreementTitle,
		fetchAgreementMeta,
		openAgreement
	} from '@/common/agreements.js'
	const {
		proxy
	} = getCurrentInstance()
	const cancelAgreementName = ref('协议')
	onLoad(() => {
		fetchAgreementMeta(proxy.$http, AGREEMENT_TYPE.USER_CANCEL).then((meta) => {
			if (meta && meta.name) cancelAgreementName.value = meta.name
		})
	})
	//用户注销协议
	const goXieOff = () => {
		openAgreement(AGREEMENT_TYPE.USER_CANCEL, cancelAgreementName.value)
	};
	//确认注销
	const submit = () => {
		let userId = uni.getStorageSync('userId');
		let phone = uni.getStorageSync('phone') ? uni.getStorageSync('phone') : '';
		uni.showModal({
			title: '温馨提示',
			content: '注销后您的账号信息将会永久清除且无法恢复，继续注销将在三日内清除完毕，确认继续注销吗？',
			showCancel: true,
			cancelText: '暂不注销',
			confirmText: '继续注销',
			confirmColor: '#2F6F9E',
			success: res => {
				if (res.confirm) {
					uni.showLoading({
						title: '注销中...'
					})
					proxy.$http.postJson('/app/message/insertMessage', {
							state: 4,
							title: phone ? phone : '注销账号',
							content: '我要注销账号！',
							phone: phone,
							userId: userId
						})
						.then(res => {
							if (res.code === 0) {
								uni.showToast({
									title: '注销申请已提交，请等待审核'
								});
								logout();
								setTimeout(function() {
									uni.switchTab({
										url: '/pages/index/index'
									})
								}, 1000);
							} else {
								uni.hideLoading();
								uni.showModal({
									showCancel: false,
									title: '注销失败',
									content: res.msg,
									confirmColor: '#2F6F9E',
								});
							}
						});
				}
			}
		});
	};
	const logout = () => {
		['token', 'avatar', 'openId', 'unionId', 'userName', 'phone', 'invitationCode', 'sex', 'userId', 'weixinPhone', 'msgCount', 'practitionerStatus', 'appViewRole', 'mobile', 'openid', 'nickName'].forEach(remove)
	};
	const remove = (key) => {
		try {
			uni.removeStorageSync(key);
		} catch (error) {
			//TODO handle the exception
		}
	};
</script>

<style lang="scss">
	.icon {
		width: 100%;
		padding-top: 100rpx;
	}

	.title {
		width: 100%;
		text-align: center;
		margin-top: 20rpx;
		font-weight: bold;
		font-size: 40rpx;
		color: #333333;
	}

	.shuoming {
		font-size: 26rpx;
		color: #333333;
		margin-top: 20rpx;
		text-align: center;
	}

	.list {
		width: 100%;
		// height: 100rpx;
		margin-top: 20rpx;

		.list-box {
			padding: 20rpx;
			width: 686rpx;
			height: 100%;
			border-radius: 24rpx;
			background: #ffffff;

			.list-box-item {
				margin-top: 10rpx;
				font-size: 24rpx;
				color: #333333;
			}
		}
	}

	.tishi {
		width: 100%;
		text-align: center;
		color: #999999;
		margin-top: 40rpx;
		font-size: 26rpx;

		text {
			color: #2F6F9E;
		}
	}

	.submit {
		width: 100%;
		height: 88rpx;
		margin-top: 60rpx;

		.submit-box {
			width: 686rpx;
			height: 88rpx;
			border-radius: 16rpx;
			color: #ffffff;
			background: #2F6F9E;
		}
	}
</style>