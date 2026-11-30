<template>
	<view class="page container safe-page-bottom" style="background-color: #F7F7F7;">
		<view class="feedback-title">
			<text>问题和意见</text>
			<text @tap="chooseMsg">快速键入</text>
		</view>
		<view class="feedback-body"><textarea placeholder="请详细描述你的问题和意见..." v-model="sendDate.opinion"
				class="feedback-textare" /></view>
		<view class="feedback-title"><text>联系方式</text></view>
		<view class="feedback-body"><input class="feedback-input" :customStyle="customStyle" v-model="sendDate.contact"
				placeholder="方便我们联系你" /></view>

		<button style="" class="feedback-submit" @tap="send">提交</button>
	</view>
</template>

<script setup>
	import {
		reactive,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad
	} from '@dcloudio/uni-app'
	const {
		proxy
	} = getCurrentInstance()
	const customStyle = reactive({
		color: '#333333'
	})
	const msgContents = reactive(['页面显示异常', '加载较慢或卡顿', '功能无法使用', '咨询过程遇到问题'])
	const sendDate = reactive({
		opinion: '', //内容
		contact: '', //联系方式
	})
	onLoad(() => {});
	const chooseMsg = () => {
		//快速输入
		uni.showActionSheet({
			itemList: msgContents,
			success: res => {
				sendDate.opinion = msgContents[res.tapIndex];
			}
		});
	};
	const send = () => {
		//发送反馈
		if (!sendDate.opinion) {
			uni.showToast({
				icon: 'none',
				title: '请输入反馈内容'
			});
			return;
		}
		if (!sendDate.contact) {
			uni.showToast({
				icon: 'none',
				title: '请填写QQ或邮箱'
			});
			return;
		}
		uni.showLoading({
			title: '加载中...'
		})
		proxy.$http.postJson('/app/feedback/save', {
			title: sendDate.contact,
			content: sendDate.opinion,
			userId: uni.getStorageSync('userId')
		}).then(res => {
			if (res.code === 0) {
				uni.showToast({
					title: '提交成功'
				});
				setTimeout(function() {
					uni.navigateBack();
				}, 1000);
			} else {
				uni.hideLoading();
				uni.showToast({
					title: res.msg,
					iocn: 'none',
					duration: 1000
				})
			}
		});
	}
</script>

<style>
	@font-face {
		font-family: uniicons;
		font-weight: normal;
		font-style: normal;
		src: url('https://img-cdn-qiniu.dcloud.net.cn/fonts/uni.ttf') format('truetype');
	}

	view {
		font-size: 28upx;
	}


	/*问题反馈*/
	.feedback-title {
		display: flex;
		flex-direction: row;
		justify-content: space-between;
		align-items: center;
		padding: 20upx;
		color: #333333;
		font-size: 28upx;
	}

	.feedback-star-view.feedback-title {
		justify-content: flex-start;
		margin: 0;
	}

	.feedback-body {
		font-size: 32upx;
		padding: 0;
		margin: 16upx 20upx 0;
		border-radius: 16upx;
		/* background: #FFFFFF; */
		color: #000000;
	}

	.feedback-textare {
		width: 100%;
		box-sizing: border-box;
		border-radius: 8rpx;
		font-size: 28rpx;
		padding: 42rpx 32rpx;
		color: #333333;
		background: #FFFFFF;
	}

	.feedback-input {
		width: 100%;
		box-sizing: border-box;
		background: #FFFFFF;
		font-size: 28rpx;
		border-radius: 8rpx;
		height: 96rpx;
		padding: 0 32rpx;
		color: #333333;
	}


	.feedback-submit {
		background: #2F6F9E;
		color: #ffffff;
		margin: 20upx;
		margin-top: 32upx;
	}
</style>
