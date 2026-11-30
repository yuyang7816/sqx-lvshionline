<template>
	<view>
		<view class="userInfo flex align-center justify-center">
			<view class="userInfo-box">
				<view class="userInfo-box-title">
					基本信息
				</view>
				<view class="userInfo-box-tips">
					真实的当事人信息，是保障委托人权益的重要法律依据， 请填写您的真实信息。
				</view>
				<view class="userInfo-box-inp flex align-center justify-between">
					<text class="userInfo-box-inp-name">姓名</text>
					<up-input inputAlign="right" placeholder="请输入姓名" v-model="form.name" border="none"></up-input>
				</view>
				<view class="userInfo-box-inp flex align-center justify-between">
					<text class="userInfo-box-inp-name">性别</text>
					<view>
						<up-radio-group v-model="form.sex" placement="row">
							<up-radio :customStyle="{marginLeft: '8px'}" label="男" :name="1"></up-radio>
							<up-radio :customStyle="{marginLeft: '8px'}" label="女" :name="2"></up-radio>
						</up-radio-group>
					</view>
				</view>
				<view class="userInfo-box-inp flex align-center justify-between">
					<text class="userInfo-box-inp-name">年龄</text>
					<up-input inputAlign="right" placeholder="请输入年龄" type="number" v-model="form.age"
						border="none"></up-input>
				</view>
				<view class="userInfo-box-inp flex align-center justify-between">
					<text class="userInfo-box-inp-name">联系方式</text>
					<up-input inputAlign="right" placeholder="请输入联系方式" type="number" v-model="form.phone"
						border="none"></up-input>
				</view>
				<view style="border: none;" class="userInfo-box-inp flex align-center justify-between">
					<text class="userInfo-box-inp-name">与你的关系</text>
					<up-input inputAlign="right" placeholder="请输入与你的关系" v-model="form.relation"
						border="none"></up-input>
				</view>
			</view>
		</view>
		<view class="bottomBtn flex align-center justify-center">
			<view @click="save" class="bottomBtn-box flex align-center justify-center">
				保存
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		reactive,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()
	const form = reactive({
		id: null,
		name: '',
		sex: 1,
		age: '',
		phone: '',
		relation: ''
	})

	onLoad((option) => {
		if (option.id) {
			form.id = option.id
			proxy.$http.postJson('/app/consultingProfile/info', {
				id: option.id
			}).then(res => {
				if (res.code == 0 && res.data) {
					Object.assign(form, {
						id: res.data.id,
						name: res.data.name || '',
						sex: res.data.sex || 1,
						age: res.data.age != null ? String(res.data.age) : '',
						phone: res.data.phone || '',
						relation: res.data.relation || ''
					})
				}
			})
		}
	})

	const save = () => {
		if (!form.name) {
			uni.showToast({
				title: '请输入姓名',
				icon: 'none'
			})
			return
		}
		if (form.sex !== 1 && form.sex !== 2) {
			uni.showToast({
				title: '请选择性别',
				icon: 'none'
			})
			return
		}
		if (!form.age) {
			uni.showToast({
				title: '请输入年龄',
				icon: 'none'
			})
			return
		}
		const payload = {
			name: form.name,
			sex: Number(form.sex),
			age: Number(form.age),
			phone: form.phone || '',
			relation: form.relation || ''
		}
		uni.showLoading({
			title: '保存中...'
		})
		const req = form.id ?
			proxy.$http.postJson('/app/consultingProfile/update', {
				id: form.id,
				...payload
			}) :
			proxy.$http.postJson('/app/consultingProfile/save', payload)
		req.then(res => {
			uni.hideLoading()
			if (res.code == 0) {
				uni.showToast({
					title: '保存成功'
				})
				setTimeout(() => uni.navigateBack(), 800)
			} else {
				uni.showToast({
					title: res.msg || '保存失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.hideLoading()
			uni.showToast({
				title: '保存失败',
				icon: 'none'
			})
		})
	}
</script>

<style lang="scss">
	.userInfo {
		width: 100%;
		height: auto;
		margin-top: 25rpx;

		.userInfo-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			background-color: #ffffff;
			border-radius: 24rpx;
			padding: 40rpx 30rpx;
		}

		.userInfo-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;
		}

		.userInfo-box-tips {
			background-color: #FAFAFA;
			padding: 20rpx;
			color: #999999;
			font-size: 24rpx;
			margin-top: 26rpx;
			border-radius: 10rpx;
		}

		.userInfo-box-inp {
			border-bottom: 1px solid #F0F0F0;
			padding: 20rpx 0;
			margin-top: 20rpx;

			.userInfo-box-inp-name {
				color: #808080;
				font-size: 28rpx;
				font-weight: 500;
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
