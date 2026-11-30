<template>
	<view>
		<!-- 律师视角：委托人信息 + 情况描述 -->
		<view v-if="isPractitionerView" class="visitorCard flex align-center justify-center">
			<view class="visitorCard-box">
				<view class="visitorCard-user flex align-center">
					<image :src="orderInfoObj.patientAvatar || '/static/logo.png'" mode="aspectFill"></image>
					<view>
						<view class="visitorCard-name">
							{{ orderInfoObj.patientName || '委托人' }}
							<text class="meta">{{ patientSexText }} {{ orderInfoObj.patientAge || '' }}</text>
						</view>
						<view class="visitorCard-type" v-if="orderInfoObj.consultTypeText">
							{{ orderInfoObj.consultTypeText }}
						</view>
					</view>
					<view v-if="orderInfoObj.phoneNumber" class="callBtn" @click="callPhone">拨打</view>
				</view>
				<view class="visitorCard-desc" v-if="orderInfoObj.description">
					情况描述：{{ orderInfoObj.description }}
					<text class="link" v-if="(orderInfoObj.images || []).length" @click="previewCaseImgs">查看图片</text>
				</view>
			</view>
		</view>
		<!-- 用户视角：律师卡片信息 -->
		<view v-else class="infoCard flex align-center justify-center">
			<view class="infoCard-box flex align-center justify-between">
				<view @click="goNavInfo()" class="infoCard-box-info flex align-center">
					<view class="infoCard-box-info-avatar">
						<view class="infoCard-box-info-avatars flex align-center justify-center">
							<image :src="orderInfoObj.realAvatar?orderInfoObj.realAvatar:'/static/logo.png'"
								mode="aspectFill"></image>
						</view>
						<view class="infoCard-box-info-avatart flex align-center">
							<view></view>
							{{orderInfoObj.shopState==1?'在线':'离线'}}
						</view>
					</view>
					<view class="infoCard-box-info-info">
						<view class="infoCard-box-info-info-title flex align-center">
							<text class="nameText">
								{{orderInfoObj.doctorName?orderInfoObj.doctorName:'匿名'}}
							</text>
							<template v-if="titleText">
								<up-line direction="col" margin="0 10rpx" color="#DFE6E1" length="22rpx"></up-line>
								<text class="titleClamp">{{ titleText }}</text>
							</template>
						</view>
						<view class="infoCard-box-info-info-yy flex align-center" v-if="orderInfoObj.hospitalLevel || orderInfoObj.hospitalName">
							<view class="infoCard-box-info-info-yydj" v-if="orderInfoObj.hospitalLevel">
								{{orderInfoObj.hospitalLevel}}
							</view>
							<text v-if="orderInfoObj.hospitalName">{{orderInfoObj.hospitalName}}</text>
						</view>
						<view class="infoCard-box-info-info-num flex align-center">
							<image src="/static/image/index/rateIcon.png" mode=""></image>
							<text>{{orderInfoObj.finalScore?orderInfoObj.finalScore:'5.0'}}分</text>
							<text class="dot">·</text>
							<text>{{orderInfoObj.serviceCount?orderInfoObj.serviceCount:0}}人咨询</text>
						</view>
					</view>
				</view>
				<view class="infoCard-actions flex align-center">
					<view v-if="orderInfoObj.phoneNumber" @click.stop.prevent="callPhone()"
						class="infoCard-call flex align-center justify-center">
						拨打
					</view>
					<view @click.stop.prevent="setFollow()"
						class="infoCard-follow flex align-center justify-center"
						:class="{ isFollowed: !!orderInfoObj.follow }">
						{{ orderInfoObj.follow ? '已关注' : '关注' }}
					</view>
				</view>
			</view>
		</view>
		<view class="msgList flex align-center justify-center" :style="{height:msgListHeight+'px'}">
			<view class="msgList-box">
				<scroll-view scroll-y="true" class="msgList-box" :scroll-top="scrollTop" @scroll="scroll">
					<view v-if="orderInfoObj.effectiveTime" class="msgList-box-tips">
						会话持续{{orderInfoObj.effectiveTime}}小时，{{orderInfoObj.effectiveTime}}小时以后将自动关闭服务
					</view>
					<view v-if="peerHistory.length > 1" class="msgList-box-tips historyTip" @click="showHistory = true">
						与对方共有{{ peerHistory.length }}次咨询，点此查看往期记录
					</view>
					<view class="msgList-box-item" v-for="(item,index) in msgList" :key="index">
						<view class="msgList-box-item-time">
							{{item.createTime}}
						</view>
						<view class="msgList-box-item-msg flex" v-if="item.userId != userId">
							<image :src="item.avatar" mode="aspectFill"></image>
							<!-- 文字消息 -->
							<view class="msgList-box-item-msg-cont" v-if="item.messageType === 1">
								{{ formatMessageContent(item.content) }}
							</view>
							<!-- 图片消息 -->
							<view class="msgList-box-item-msg-cont" v-if="item.messageType === 2 && !isVideoMsg(item.content)">
								<image @click="prewImgs(item.content)" style="width: 300rpx;border-radius: 0;margin: 0;"
									:src="item.content" mode="widthFix"></image>
							</view>
							<!-- 视频 -->
							<view class="msgList-box-item-msg-cont mediaBubble" v-if="item.messageType === 2 && isVideoMsg(item.content)">
								<video :src="item.content" style="width: 300rpx;" controls></video>
							</view>
							<!-- 语音 -->
							<view class="msgList-box-item-msg-cont voiceBubble" v-if="item.messageType === 3" @click="playVoice(item.content)">
								{{ playingVoiceUrl === item.content ? '播放中，点击停止' : '点击播放语音' }}
							</view>
						</view>
						<view class="msgList-box-item-msg flex justify-end" v-else>
							<!-- 文字消息 -->
							<view v-if="item.messageType === 1" class="msgList-box-item-msg-cont"
								style="background-color: #01C3C5;border-radius: 12rpx 0rpx 12rpx 12rpx;color: #ffffff;">
								{{ formatMessageContent(item.content) }}
							</view>
							<!-- 图片消息 -->
							<view v-if="item.messageType === 2 && !isVideoMsg(item.content)" class="msgList-box-item-msg-cont"
								style="background-color: #01C3C5;border-radius: 12rpx 0rpx 12rpx 12rpx;color: #ffffff;">
								<image @click="prewImgs(item.content)" style="width: 300rpx;border-radius: 0;margin: 0;"
									:src="item.content" mode="widthFix"></image>
							</view>
							<view v-if="item.messageType === 2 && isVideoMsg(item.content)" class="msgList-box-item-msg-cont mediaBubble"
								style="background-color: #01C3C5;border-radius: 12rpx 0rpx 12rpx 12rpx;">
								<video :src="item.content" style="width: 300rpx;" controls></video>
							</view>
							<view v-if="item.messageType === 3" class="msgList-box-item-msg-cont voiceBubble"
								style="background-color: #01C3C5;border-radius: 12rpx 0rpx 12rpx 12rpx;color: #ffffff;"
								@click="playVoice(item.content)">
								{{ playingVoiceUrl === item.content ? '播放中，点击停止' : '点击播放语音' }}
							</view>
							<image style="margin: 0;margin-left: 20rpx;" :src="item.avatar" mode="aspectFill">
							</image>
						</view>
					</view>
					<view v-if="isEndServer == true && getEvaluateObj == false" class="msgList-box-pj">
						<view class="msgList-box-pj-title">
							委托人评价
						</view>
						<view class="msgList-box-pj-rate flex align-center">
							<up-rate :count="5" size="16" activeColor="#01C3C5" inactiveColor="#E2E2E2"
								inactiveIcon="star-fill" v-model="evaluateObj.satisfactionFlag"></up-rate>
							<text style="margin-left: 20rpx;">
								{{evaluateObj.satisfactionFlag == 1?'非常差':(evaluateObj.satisfactionFlag == 2?'差':(evaluateObj.satisfactionFlag == 3?'一般':(evaluateObj.satisfactionFlag == 4?'满意':'非常满意')))}}
							</text>
						</view>
						<view v-if="evaluateObj.evaluateTags" class="msgList-box-pj-list flex align-center flex-wrap">
							<view class="msgList-box-pj-list-i"
								v-for="(item,index) in evaluateObj.evaluateTags.split(',')" :key="index">
								{{item}}
							</view>
						</view>
						<view class="msgList-box-pj-contong" v-if="evaluateObj.evaluateMessage">
							{{evaluateObj.evaluateMessage}}
						</view>
					</view>
					<!-- 给底部固定栏留空，避免最后一条消息被挡住 -->
					<view class="msgList-box-spacer"></view>
				</scroll-view>
			</view>
		</view>
		<!-- 底部操作区：结束服务在输入框上方，避免被遮挡 -->
		<view class="chatFooter">
			<view v-if="isEndServer == false" class="chatFooter-action flex align-center justify-center">
				<view @click="endServer()" class="msgList-box-btns flex align-center justify-center">
					结束服务
				</view>
			</view>
			<view v-else-if="getEvaluateObj && !isPractitionerView" class="chatFooter-action flex align-center justify-center">
				<view @click="isEvaluate = true" class="msgList-box-btns flex align-center justify-center">
					评价服务
				</view>
			</view>
			<view v-if="isEndServer == false" class="sendMsg flex align-center justify-center">
				<view class="sendMsg-wrap">
					<view v-if="pendingMedia" class="pendingMedia flex align-center justify-between">
						<view class="pendingMedia-info flex align-center">
							<image v-if="pendingMedia.kind === 'image'" class="pendingMedia-thumb" :src="pendingMedia.path" mode="aspectFill"></image>
							<view v-else class="pendingMedia-tag">{{ pendingMedia.kind === 'video' ? '视频' : '语音' }}</view>
							<text>待发送，点右侧发送</text>
						</view>
						<text class="pendingMedia-del" @click="clearPendingMedia">删除</text>
					</view>
					<view class="sendMsg-box flex align-center justify-between">
						<image @click="toggleVoiceMode" src="/static/image/msg/audio.png" mode=""></image>
						<view v-if="!voiceMode" class="sendMsg-box-inp flex align-center">
							<!-- fixed：微信小程序中输入框位于 position:fixed 底栏内必须声明 -->
							<up-input :fixed="true" @confirm="sendMsg()" placeholder="请描述你的法律问题和期望获得的帮助"
								border="none" v-model="contont"></up-input>
						</view>
						<view v-else class="voiceHold flex align-center justify-center"
							@touchstart.prevent="onVoiceStart"
							@touchend.prevent="onVoiceEnd"
							@mousedown.prevent="onVoiceStart"
							@mouseup.prevent="onVoiceEnd"
							@mouseleave="onVoiceCancel">
							{{ recording ? '松开 发送' : '按住 说话' }}
						</view>
						<image @click="pickMedia()" src="/static/image/msg/img.png" mode=""></image>
						<image @click="sendMsg()" src="/static/image/msg/send.png" mode=""></image>
					</view>
				</view>
			</view>
			<view v-else class="sendMsg flex align-center justify-center">
				<view class="sendMsg-box" style="height: auto;background-color: #ffffff;">
					<view class="sendMsg-box-title">
						会话已结束
					</view>
					<view class="sendMsg-box-btn flex align-center justify-between">
						<view @click="deleteChatMsg()" class="sendMsg-box-btn-i flex align-center justify-center">
							删除记录
						</view>
						<view v-if="!isPractitionerView" @click="goNavInfo()"
							class="sendMsg-box-btn-i sendMsg-box-btn-is flex align-center justify-center">
							再次咨询
						</view>
					</view>
				</view>
			</view>
		</view>
		<evaluate :indentNumber="indentNumber" @close="close" v-if="isEvaluate && !isPractitionerView" :show="isEvaluate" />
		<view v-if="showHistory" class="historyMask" @click="showHistory = false">
			<view class="historySheet" @click.stop>
				<view class="historySheet-title">往期咨询</view>
				<view class="historySheet-item" v-for="(item, index) in peerHistory" :key="item.sessionId || index"
					@click="openPeerHistory(item)">
					<view class="historySheet-item-t">
						{{ item.consultTypeText || '咨询' }}
						<text v-if="String(item.orderId) === String(indentId)">（当前）</text>
					</view>
					<view class="historySheet-item-d">{{ item.lastTime || '' }}</view>
					<view class="historySheet-item-c">{{ item.lastContent || '暂无消息' }}</view>
				</view>
				<view class="historySheet-cancel" @click="showHistory = false">取消</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import config from '../../common/config.js'
	import {
		uploadAny,
		uploadBlobFile
	} from '../../common/upload.js'
	import {
		syncMsgTabBadge
	} from '@/common/tabBadge.js'
	import {
		ref,
		reactive,
		nextTick,
		getCurrentInstance,
		computed
	} from 'vue';
	import {
		onLoad,
		onUnload
	} from '@dcloudio/uni-app'
	import evaluate from '@/components/evaluate/evaluate.vue';
	import {
		isPractitionerMode
	} from '@/common/practitioner.js'
	// import prescriptionComp from '@/components/prescription/prescription.vue';
	const RECONNECT_INTERVAL = 3000; // 延迟3秒后进行重连
	const HEARTBEAT_INTERVAL = 20000; // 每20秒发送一次心跳
	const socketBound = ref(false); // 避免重复绑定 onSocket* 监听
	const reconnecting = ref(false);
	const allowReconnect = ref(true);
	const {
		proxy
	} = getCurrentInstance();
	//是否显示评价组件
	const isEvaluate = ref(false)
	//是否结束服务
	const isEndServer = ref(false)
	//输入文字
	const contont = ref('')
	//中间聊天列表高度
	const msgListHeight = ref(0);
	const scrollTop = ref(0);
	const old = reactive({
		scrollTop: 0
	});
	//消息列表
	const msgList = reactive([]);
	//订单id
	const indentId = ref('');
	//会话id（与订单 id 分离，避免互相覆盖）
	const sessionIdRef = ref('');
	const conversationId = () => indentId.value || sessionIdRef.value;
	//订单详情
	const orderInfoObj = reactive({});
	//scoket是否链接
	const isOpen = ref(false);
	/** 当前 SocketTask，避免全局 closeSocket 误带非法 close code */
	let socketTask = null;
	const connecting = ref(false);
	//心跳定时器
	const heartbeatTimer = ref(null);
	//重连定时器
	const reconnectTimer = ref(null);
	//收消息轮询兜底（WS 未连上时仍能刷新）
	const pollTimer = ref(null);
	const POLL_INTERVAL = 3000;
	const lastMsgKey = ref('');
	//我的userid
	const userId = ref('');
	//服务评价
	const evaluateObj = reactive({});
	//订单号
	const indentNumber = ref('');
	const peerHistory = reactive([]);
	const showHistory = ref(false);
	const peerAll = ref(true);
	const voiceMode = ref(false);
	const recording = ref(false);
	const pendingMedia = ref(null);
	let recorderManager = null;
	let h5MediaRecorder = null;
	let h5AudioChunks = [];
	let h5AudioStream = null;
	let voiceStartAt = 0;
	let audioPlayer = null;
	const playingVoiceUrl = ref('');
	const isPractitionerView = computed(() => {
		if (orderInfoObj.viewRole === 'practitioner') return true
		if (orderInfoObj.viewRole === 'user') return false
		return isPractitionerMode()
	});
	const patientSexText = computed(() => {
		const sex = orderInfoObj.patientSex
		if (sex === 1 || sex === '男') return '男'
		if (sex === 2 || sex === '女') return '女'
		return ''
	});
	const titleText = computed(() => {
		const title = (orderInfoObj.doctorTitle || '').trim()
		const dept = (orderInfoObj.departmentName || '').trim()
		if (title && dept && title === dept) return title
		if (title && dept) return title
		return title || dept || ''
	});
	const formatMessageContent = (content) => String(content == null ? '' : content).trim()
	const callPhone = () => {
		const phone = orderInfoObj.phoneNumber
		if (!phone) {
			uni.showToast({
				title: '暂无可拨打号码',
				icon: 'none'
			})
			return
		}
		uni.makePhoneCall({
			phoneNumber: String(phone)
		})
	};
	const previewCaseImgs = () => {
		const imgs = orderInfoObj.images || []
		if (!imgs.length) {
			uni.showToast({
				title: '暂无图片',
				icon: 'none'
			})
			return
		}
		uni.previewImage({
			urls: imgs
		})
	};
	onLoad(option => {
		userId.value = uni.getStorageSync('userId');
		getMsgListHeight()
		if (option.sessionId) {
			sessionIdRef.value = option.sessionId
		}
		if (option.indentId || option.orderId) {
			// 现网入口多用 orderId；历史字段为 indentId（均指向订单ID）
			indentId.value = option.indentId || option.orderId
		}
		if (option.peerAll === '0' || option.peerAll === 'false') {
			peerAll.value = false
		}
		if (indentId.value) {
			getOrderInfo();
		} else if (sessionIdRef.value) {
			resolveOrderFromSession();
		}
		if (conversationId()) {
			getChatStatus();
			getMsgHistoryList();
			loadPeerHistory();
		}
	});
	onUnload(() => {
		allowReconnect.value = false
		stopMsgPoll()
		closeScoket();
		onVoiceCancel();
		if (audioPlayer) {
			try {
				audioPlayer.stop()
				audioPlayer.destroy()
			} catch (e) {}
			audioPlayer = null
		}
		playingVoiceUrl.value = ''
	});
	//使用计算属性判断评价是否为空
	const getEvaluateObj = computed(() => {
		return Object.keys(evaluateObj).length === 0;
	});
	const closeScoket = () => {
		isOpen.value = false
		reconnecting.value = false
		connecting.value = false
		if (heartbeatTimer.value) {
			clearInterval(heartbeatTimer.value)
			heartbeatTimer.value = null
		}
		if (reconnectTimer.value) {
			clearTimeout(reconnectTimer.value)
			reconnectTimer.value = null
		}
		const task = socketTask
		socketTask = null
		// 必须显式传 1000：异常断开时底层可能带着 1006，再 close 会抛
		// SystemError: close code must be 1000 or 3000-4999
		const closeOpts = {
			code: 1000,
			reason: 'client close',
			fail: () => {},
			complete: () => {}
		}
		try {
			if (task && typeof task.close === 'function') {
				task.close(closeOpts)
			} else {
				uni.closeSocket(closeOpts)
			}
		} catch (e) {}
	};
	const stopMsgPoll = () => {
		if (pollTimer.value) {
			clearInterval(pollTimer.value)
			pollTimer.value = null
		}
	};
	const startMsgPoll = () => {
		stopMsgPoll()
		if (isEndServer.value) {
			return
		}
		pollTimer.value = setInterval(() => {
			if (isEndServer.value || !conversationId()) {
				return
			}
			// WS 已连通时降低打扰，仍低频对齐，防止漏推
			getMsgHistoryList(true)
		}, isOpen.value ? POLL_INTERVAL * 2 : POLL_INTERVAL)
	};
	// 处理对端推送：刷新当前会话消息
	const handleSocketPayload = (raw) => {
		if (!raw || raw === 'HeartBeat') {
			return
		}
		let packet = null
		try {
			packet = typeof raw === 'string' ? JSON.parse(raw) : raw
		} catch (e) {
			console.warn('socket 消息解析失败', raw)
			return
		}
		const event = packet.event || ''
		if (event === 'NEW_MESSAGE' || !event) {
			getMsgHistoryList()
			return
		}
		if (event === 'SESSION_CLOSED' || event === 'ORDER_STATUS_CHANGED') {
			getChatStatus()
			getMsgHistoryList()
			getOrderInfo()
		}
	};
	//关注/取消关注
	const setFollow = () => {
		const targetUserId = orderInfoObj.riderUserId || orderInfoObj.practitionerUserId
		if (!targetUserId) {
			uni.showToast({
				title: '暂无法关注',
				icon: 'none'
			})
			return
		}
		if (String(targetUserId) === String(userId.value)) {
			uni.showToast({
				title: '不能关注自己',
				icon: 'none'
			})
			return
		}
		let data = {
			byUserId: targetUserId
		}
		proxy.$http.postJson('/app/follow/saveFollow', data).then(res => {
			if (res.code == 0) {
				uni.showToast({
					title: orderInfoObj.follow ? '已取消' : '已关注',
					icon: 'none'
				})
				getOrderInfo();
			} else {
				uni.showToast({
					title: res.msg || '操作失败',
					icon: 'none'
				})
			}
		})
	};
	//去律师详情页
	const goNavInfo = () => {
		const pid = orderInfoObj.practitionerId
		if (pid) {
			uni.navigateTo({
				url: '/package/Info/Info?id=' + pid
			})
			return
		}
		uni.showToast({
			title: '暂无法打开律师详情',
			icon: 'none'
		})
	};
	//删除咨询记录
	const deleteChatMsg = () => {
		uni.showModal({
			title: '提示',
			content: '确认删除咨询记录吗？',
			confirmColor: '#01C3C5',
			complete(ret) {
				if (ret.confirm) {
					let data = {
						chatConversationId: conversationId(),
						indentId: indentId.value || undefined,
						sessionId: sessionIdRef.value || undefined
					}
					proxy.$http.getT('/app/chat/delete', data).then(res => {
						if (res.code == 0) {
							uni.showToast({
								title: '已删除',
								icon: 'none'
							})
							uni.navigateBack();
						} else {
							uni.showToast({
								title: res.msg,
								icon: 'none'
							})
						}
					})
				}
			}
		})
	};
	//查询服务状态
	const getChatStatus = () => {
		let data = {
			chatConversationId: conversationId(),
			indentId: indentId.value || undefined,
			sessionId: sessionIdRef.value || undefined
		}
		proxy.$http.getT('/app/chat/getChatStatus', data).then(res => {
			if (res.code == 0) {
				if (res.data === 1) { //进行中
					isEndServer.value = false
					allowReconnect.value = true
					connect();
					startMsgPoll();
				} else { //已结束
					isEndServer.value = true
					allowReconnect.value = false
					stopMsgPoll();
					closeScoket();
				}
			}
		})
	};
	//结束服务
	const endServer = () => {
		uni.showModal({
			title: '提示',
			content: '结束服务后将无法继续咨询，确认结束服务吗？',
			confirmColor: '#01C3C5',
			complete(ret) {
				if (ret.confirm) {
					let data = {
						indentId: indentId.value,
						orderId: indentId.value
					}
					proxy.$http.postJson('/app/indent/finishIndent', data).then(res => {
						if (res.code == 0) {
							uni.showToast({
								title: '已结束',
								icon: 'none'
							})
							getChatStatus();
						} else {
							uni.showToast({
								title: res.msg,
								icon: 'none'
							})
						}
					})
				}
			}
		})
	};
	//发送图片/视频：先选中预览，再点发送
	const pickMedia = () => {
		uni.showActionSheet({
			itemList: ['图片', '视频'],
			success(sheet) {
				if (sheet.tapIndex === 0) {
					uni.chooseImage({
						count: 1,
						success(ret) {
							pendingMedia.value = {
								kind: 'image',
								path: ret.tempFilePaths[0],
								messageType: 2
							}
							uni.showToast({
								title: '已选择图片，点发送',
								icon: 'none'
							})
						},
						fail() {
							uni.showToast({
								title: '未选择图片',
								icon: 'none'
							})
						}
					})
				} else if (sheet.tapIndex === 1) {
					uni.chooseVideo({
						sourceType: ['album', 'camera'],
						maxDuration: 60,
						success(ret) {
							pendingMedia.value = {
								kind: 'video',
								path: ret.tempFilePath,
								messageType: 2
							}
							uni.showToast({
								title: '已选择视频，点发送',
								icon: 'none'
							})
						},
						fail() {
							uni.showToast({
								title: '未选择视频',
								icon: 'none'
							})
						}
					})
				}
			}
		})
	};
	const clearPendingMedia = () => {
		pendingMedia.value = null
	};
	const isVideoMsg = (url) => {
		if (!url) return false
		const u = String(url).toLowerCase()
		return u.includes('.mp4') || u.includes('.mov') || u.includes('.webm') || u.includes('.m4v')
	};
	const uploadFilePath = (filePath) => {
		const path = String(filePath || '')
		const name = path.indexOf('video') >= 0 ? 'video.mp4' : 'image.jpg'
		return uploadAny(filePath, name)
	};
	const dispatchChatPayload = (payload) => {
		return new Promise((resolve, reject) => {
			uni.sendSocketMessage({
				data: JSON.stringify(payload),
				success() {
					resolve()
				},
				fail() {
					proxy.$http.postJson('/app/chat/send', payload).then(res => {
						if (res.code == 0) {
							resolve()
						} else {
							reject(new Error(res.msg || '发送失败'))
						}
					}).catch(reject)
				}
			})
		})
	};
	const buildPayload = (content, messageType) => ({
		content: typeof content === 'string' ? content : String(content || ''),
		messageType,
		chatConversationId: conversationId(),
		indentId: indentId.value || undefined,
		sessionId: sessionIdRef.value || undefined,
		userId: uni.getStorageSync('userId')
	});
	const toggleVoiceMode = () => {
		voiceMode.value = !voiceMode.value
		if (voiceMode.value) {
			uni.showToast({
				title: '按住说话发送语音',
				icon: 'none'
			})
		}
	};
	const onVoiceStart = () => {
		if (recording.value) return
		recording.value = true
		voiceStartAt = Date.now()
		// #ifdef H5
		startH5Record()
		// #endif
		// #ifndef H5
		startAppRecord()
		// #endif
	};
	const onVoiceEnd = () => {
		if (!recording.value) return
		const lasted = Date.now() - voiceStartAt
		recording.value = false
		// #ifdef H5
		stopH5Record(lasted)
		// #endif
		// #ifndef H5
		stopAppRecord(lasted)
		// #endif
	};
	const onVoiceCancel = () => {
		if (!recording.value) return
		recording.value = false
		// #ifdef H5
		cancelH5Record()
		// #endif
		// #ifndef H5
		try {
			if (recorderManager) recorderManager.stop()
		} catch (e) {}
		// #endif
	};
	const startAppRecord = () => {
		try {
			if (!recorderManager) {
				recorderManager = uni.getRecorderManager()
				recorderManager.onStop(async (res) => {
					if (!res || !res.tempFilePath) return
					try {
						uni.showLoading({
							title: '发送中'
						})
						const url = await uploadFilePath(res.tempFilePath)
						await dispatchChatPayload(buildPayload(url, 3))
						getMsgHistoryList()
					} catch (e) {
						uni.showToast({
							title: e.message || '语音发送失败',
							icon: 'none'
						})
					} finally {
						uni.hideLoading()
					}
				})
				recorderManager.onError(() => {
					uni.showToast({
						title: '录音失败',
						icon: 'none'
					})
				})
			}
			recorderManager.start({
				format: 'mp3',
				duration: 60000
			})
		} catch (e) {
			recording.value = false
			uni.showToast({
				title: '当前环境不支持录音',
				icon: 'none'
			})
		}
	};
	const stopAppRecord = (lasted) => {
		if (lasted < 800) {
			uni.showToast({
				title: '说话时间太短',
				icon: 'none'
			})
			try {
				if (recorderManager) recorderManager.stop()
			} catch (e) {}
			return
		}
		try {
			if (recorderManager) recorderManager.stop()
		} catch (e) {}
	};
	const startH5Record = async () => {
		try {
			if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
				recording.value = false
				uni.showToast({
					title: '浏览器不支持录音，请用小程序或App',
					icon: 'none'
				})
				return
			}
			h5AudioStream = await navigator.mediaDevices.getUserMedia({
				audio: true
			})
			h5AudioChunks = []
			h5MediaRecorder = new MediaRecorder(h5AudioStream)
			h5MediaRecorder.ondataavailable = (e) => {
				if (e.data && e.data.size > 0) h5AudioChunks.push(e.data)
			}
			h5MediaRecorder.start()
		} catch (e) {
			recording.value = false
			uni.showToast({
				title: '请允许麦克风权限',
				icon: 'none'
			})
		}
	};
	const cancelH5Record = () => {
		try {
			if (h5MediaRecorder && h5MediaRecorder.state !== 'inactive') {
				h5MediaRecorder.onstop = null
				h5MediaRecorder.stop()
			}
		} catch (e) {}
		if (h5AudioStream) {
			h5AudioStream.getTracks().forEach(t => t.stop())
			h5AudioStream = null
		}
	};
	const stopH5Record = (lasted) => {
		if (!h5MediaRecorder) return
		if (lasted < 800) {
			cancelH5Record()
			uni.showToast({
				title: '说话时间太短',
				icon: 'none'
			})
			return
		}
		h5MediaRecorder.onstop = async () => {
			try {
				const blob = new Blob(h5AudioChunks, {
					type: 'audio/webm'
				})
				uni.showLoading({
					title: '发送中'
				})
				const url = await uploadBlobFile(blob, 'voice.webm')
				await dispatchChatPayload(buildPayload(url, 3))
				getMsgHistoryList()
			} catch (e) {
				uni.showToast({
					title: e.message || '语音发送失败',
					icon: 'none'
				})
			} finally {
				uni.hideLoading()
				if (h5AudioStream) {
					h5AudioStream.getTracks().forEach(t => t.stop())
					h5AudioStream = null
				}
			}
		}
		h5MediaRecorder.stop()
	};
	const playVoice = (url) => {
		if (!url) {
			uni.showToast({
				title: '语音地址无效',
				icon: 'none'
			})
			return
		}
		if (playingVoiceUrl.value === url && audioPlayer) {
			try {
				audioPlayer.stop()
			} catch (e) {}
			playingVoiceUrl.value = ''
			return
		}
		if (!audioPlayer) {
			audioPlayer = uni.createInnerAudioContext()
			audioPlayer.onEnded(() => {
				playingVoiceUrl.value = ''
			})
			audioPlayer.onStop(() => {
				playingVoiceUrl.value = ''
			})
			audioPlayer.onError(() => {
				playingVoiceUrl.value = ''
				uni.showToast({
					title: '语音播放失败',
					icon: 'none'
				})
			})
		} else {
			try {
				audioPlayer.stop()
			} catch (e) {}
		}
		playingVoiceUrl.value = url
		audioPlayer.src = url
		audioPlayer.play()
	};
	const startHeartbeat = () => {
		if (heartbeatTimer.value) {
			clearInterval(heartbeatTimer.value)
			heartbeatTimer.value = null
		}
		const heartbeatMsg = 'HeartBeat';
		const sendHeartbeat = () => {
			if (isOpen.value) {
				uni.sendSocketMessage({
					data: heartbeatMsg,
				}).catch(() => {
					isOpen.value = false
					reconnect();
				});
			}
		};
		heartbeatTimer.value = setInterval(sendHeartbeat, HEARTBEAT_INTERVAL);
	};
	const reconnect = () => {
		if (!allowReconnect.value || reconnecting.value || isOpen.value) {
			return
		}
		reconnecting.value = true
		if (reconnectTimer.value) {
			clearTimeout(reconnectTimer.value)
		}
		reconnectTimer.value = setTimeout(() => {
			reconnecting.value = false
			reconnectTimer.value = null
			if (!allowReconnect.value) {
				return
			}
			connect()
		}, RECONNECT_INTERVAL)
	};
	const connect = () => {
		const uid = uni.getStorageSync('userId')
		const token = uni.getStorageSync('token')
		if (!uid || !token || !allowReconnect.value) {
			return
		}
		if (isOpen.value || connecting.value) {
			return
		}
		allowReconnect.value = true
		connecting.value = true
		// 先安全关掉旧连接，避免刷新/重连时带着 1006 再 close
		if (socketTask) {
			const prev = socketTask
			socketTask = null
			try {
				prev.close({
					code: 1000,
					reason: 'reconnect',
					fail: () => {},
					complete: () => {}
				})
			} catch (e) {}
		}
		const wsUrl = `${config.WSHOST1}chatSocket/${uid}?token=${encodeURIComponent(token)}`
		socketTask = uni.connectSocket({
			url: wsUrl,
			header: {
				'content-type': 'application/json',
				token: token
			},
			method: 'GET',
			fail(err) {
				console.warn('chat socket connect fail', err)
				connecting.value = false
				isOpen.value = false
				socketTask = null
				reconnect()
			}
		})
		bindSocketEvents()
	};
	const bindSocketEvents = () => {
		if (socketBound.value) {
			return
		}
		socketBound.value = true
		uni.onSocketOpen(() => {
			connecting.value = false
			isOpen.value = true
			reconnecting.value = false
			startHeartbeat()
		})
		uni.onSocketError(() => {
			connecting.value = false
			isOpen.value = false
			reconnect()
		})
		uni.onSocketClose(() => {
			connecting.value = false
			isOpen.value = false
			socketTask = null
			reconnect()
		})
		uni.onSocketMessage((res) => {
			handleSocketPayload(res && res.data)
		})
	};
	//预览图片
	const prewImgs = (img) => {
		uni.previewImage({
			urls: [img],
			current: 0
		})
	};
	//获取聊天记录列表；quiet=true 时仅在内容变化时滚到底部（轮询用）
	const getMsgHistoryList = (quiet = false) => {
		let data = {
			page: 1,
			limit: 9999999,
			chatConversationId: conversationId(),
			indentId: indentId.value || undefined,
			userId: uni.getStorageSync('userId'),
			peerAll: peerAll.value ? 1 : 0
		}
		proxy.$http.getT('/app/chat/selectChatContent', data).then(res => {
			if (res.code == 0) {
				const list = (res.data.list || []).slice().reverse()
				const key = list.length
					? `${list.length}|${list[list.length - 1].createTime || ''}|${list[list.length - 1].content || ''}`
					: '0'
				const changed = key !== lastMsgKey.value
				lastMsgKey.value = key
				if (changed || !quiet) {
					msgList.splice(0, msgList.length, ...list);
					nextTick(() => {
						setTimeout(() => {
							goBottom();
						}, 100)
					})
				}
			}
			if (!quiet) {
				syncMsgTabBadge(proxy.$http)
			}
		})
	};
	//获取订单详情
	const getOrderInfo = () => {
		if (!indentId.value) return
		let data = {
			indentId: indentId.value
		}
		proxy.$http.getT('/app/indent/getIndentInfo', data).then(res => {
			uni.stopPullDownRefresh()
			if (res.code == 0) {
				indentNumber.value = res.data.indentNumber;
				Object.assign(orderInfoObj, res.data);
				if (res.data.sessionId && !sessionIdRef.value) {
					sessionIdRef.value = String(res.data.sessionId)
				}
				if (res.data.evaluate) {
					Object.assign(evaluateObj, res.data.evaluate);
				}
				loadPeerHistory();
			}
		})
	};
	// 仅有 sessionId 时先换订单号再拉订单详情
	const resolveOrderFromSession = () => {
		proxy.$http.postJson('/app/chat/sessionInfo', {
			sessionId: Number(sessionIdRef.value)
		}).then(res => {
			if (res.code == 0 && res.data && res.data.orderId) {
				indentId.value = String(res.data.orderId)
				getOrderInfo()
			}
		})
	};
	const loadPeerHistory = () => {
		if (!conversationId()) return
		proxy.$http.getT('/app/chat/peerSessionList', {
			chatConversationId: conversationId(),
			indentId: indentId.value || undefined,
			sessionId: sessionIdRef.value || undefined
		}).then(res => {
			if (res.code == 0 && Array.isArray(res.data)) {
				peerHistory.splice(0, peerHistory.length, ...res.data)
			}
		}).catch(() => {})
	};
	const openPeerHistory = (item) => {
		showHistory.value = false
		if (!item) return
		indentId.value = String(item.orderId || '')
		sessionIdRef.value = String(item.sessionId || '')
		peerAll.value = false
		getOrderInfo()
		getChatStatus()
		getMsgHistoryList()
	};
	//关闭评价弹窗
	const close = (res) => {
		isEvaluate.value = res
		//获取一下评论详情
		getOrderInfo();
	};
	//发送消息：优先待发媒体，其次文本
	function sendMsg() {
		if (pendingMedia.value) {
			const media = pendingMedia.value
			uni.showLoading({
				title: '发送中'
			})
			uploadFilePath(media.path).then(url => {
				return dispatchChatPayload(buildPayload(url, media.messageType || 2))
			}).then(() => {
				pendingMedia.value = null
				getMsgHistoryList()
			}).catch(e => {
				uni.showToast({
					title: (e && e.message) || '发送失败',
					icon: 'none'
				})
			}).finally(() => {
				uni.hideLoading()
			})
			return
		}
		if (!contont.value) {
			uni.showToast({
				title: '请输入内容，或先选择图片/视频',
				icon: 'none'
			})
			return
		}
		const payload = buildPayload(contont.value, 1)
		const text = contont.value
		contont.value = ''
		dispatchChatPayload(payload).then(() => {
			getMsgHistoryList()
		}).catch(e => {
			contont.value = text
			uni.showToast({
				title: (e && e.message) || '发送失败',
				icon: 'none'
			})
		})
	};

	function scroll(e) {
		old.scrollTop = e.detail.scrollTop
	};
	//滚动到最底部
	function goBottom() {
		scrollTop.value = old.scrollTop
		nextTick(function() {
			scrollTop.value = 999999
		});
	};
	//获取聊天列表高度（预留顶部卡片 + 底部操作区）
	// windowHeight：各端可用内容区高度；本页为原生导航，勿再减 statusBar+44（小程序会重复扣除）
	function getMsgListHeight() {
		const sys = uni.getSystemInfoSync()
		const screenHeight = sys.windowHeight || sys.screenHeight
		const topCard = uni.upx2px(isPractitionerView.value ? 280 : 174)
		const footer = uni.upx2px(320)
		const safeBottom = Number(sys.safeAreaInsets && sys.safeAreaInsets.bottom) || 0
		msgListHeight.value = Math.max(240, screenHeight - topCard - footer - safeBottom)
		goBottom()
	};
</script>

<style lang="scss">
	.visitorCard {
		width: 100%;
		background-color: #ffffff;
		padding: 24rpx 0;

		.visitorCard-box {
			width: 686rpx;
		}

		.visitorCard-user {
			image {
				width: 96rpx;
				height: 96rpx;
				border-radius: 50%;
				margin-right: 20rpx;
			}
		}

		.callBtn {
			margin-left: auto;
			padding: 8rpx 24rpx;
			border-radius: 28rpx;
			background: #2F6F9E;
			color: #fff;
			font-size: 24rpx;
		}

		.visitorCard-name {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;

			.meta {
				margin-left: 12rpx;
				font-size: 24rpx;
				font-weight: 500;
				color: #666666;
			}
		}

		.visitorCard-type {
			margin-top: 8rpx;
			color: #999999;
			font-size: 24rpx;
		}

		.visitorCard-desc {
			margin-top: 20rpx;
			color: #666666;
			font-size: 26rpx;
			line-height: 1.5;

			.link {
				color: #2F6F9E;
				margin-left: 8rpx;
			}
		}
	}

	.infoCard {
		width: 100%;
		min-height: 164rpx;
		height: auto;
		background-color: #ffffff;
		padding: 20rpx 0;
		box-sizing: border-box;

		.infoCard-box {
			width: 686rpx;
			height: auto;
			align-items: center;
		}

		.infoCard-box-info {
			flex: 1;
			min-width: 0;

			.infoCard-box-info-avatar {
				position: relative;
			}

			.infoCard-box-info-avatars {
				width: 118rpx;
				height: 118rpx;
				border-radius: 50%;
				border: 1px solid #01C3C5;

				image {
					width: 114rpx;
					height: 114rpx;
					border-radius: 50%;
				}
			}

			.infoCard-box-info-avatart {
				width: 82rpx;
				height: 42rpx;
				background-color: #01C3C5;
				position: absolute;
				color: #ffffff;
				font-size: 24rpx;
				bottom: -10rpx;
				left: 50%;
				transform: translate(-50%, 0);
				padding: 0;
				border-radius: 6rpx;
				font-size: 25rpx;
				font-weight: 600;
				line-height: 42rpx;
				justify-content: center;
				white-space: nowrap;

				view {
					position: absolute;
					left: 10rpx;
					width: 8rpx;
					height: 8rpx;
					border-radius: 50%;
					background-color: #ffffff;
				}
			}
		}

		.infoCard-box-info-info {
			margin-left: 16rpx;
			flex: 1;
			min-width: 0;

			.infoCard-box-info-info-title {
				color: #333333;
				font-size: 28rpx;
				flex-wrap: nowrap;
				width: 100%;

				.nameText {
					flex-shrink: 0;
					color: #333333;
					font-size: 32rpx;
					font-weight: bold;
				}

				.titleClamp {
					flex: 1;
					min-width: 0;
					overflow: hidden;
					text-overflow: ellipsis;
					white-space: nowrap;
					color: #666666;
					font-size: 24rpx;
					font-weight: normal;
				}
			}

			.infoCard-box-info-info-yy {
				margin-top: 10rpx;

				.infoCard-box-info-info-yydj {
					background-color: #01C3C5;
					color: #ffffff;
					font-size: 26rpx;
					border-radius: 8rpx;
					padding: 2rpx 10rpx;
				}

				text {
					color: #333333;
					font-size: 28rpx;
					margin-left: 14rpx;
				}
			}

			.infoCard-box-info-info-num {
				color: #8A8F99;
				font-size: 24rpx;
				margin-top: 10rpx;

				image {
					width: 28rpx;
					height: 28rpx;
					margin-right: 6rpx;
				}

				.dot {
					margin: 0 10rpx;
					color: #D0D3D9;
				}
			}
		}

		.infoCard-actions {
			flex-shrink: 0;
			margin-left: 16rpx;
		}

		.infoCard-call {
			height: 52rpx;
			padding: 0 22rpx;
			margin-right: 12rpx;
			border-radius: 26rpx;
			border: 1px solid #E6E8EE;
			color: #666666;
			font-size: 24rpx;
			line-height: 52rpx;
		}

		.infoCard-follow {
			width: 128rpx;
			height: 52rpx;
			padding: 0;
			border-radius: 26rpx;
			font-size: 24rpx;
			font-weight: 500;
			line-height: 50rpx;
			text-align: center;
			box-sizing: border-box;
			flex-shrink: 0;
			white-space: nowrap;
			border: 1px solid #01C3C5;
			background: #01C3C5;
			color: #ffffff;
		}

		.infoCard-follow.isFollowed {
			border-color: #E8EAEF;
			background: #F5F6FA;
			color: #8A8F99;
		}
	}

	.msgList {
		width: 100%;
		margin-top: 20rpx;

		.msgList-box {
			width: 686rpx;
			height: 100%;
		}

		.msgList-box-tips {
			width: 100%;
			color: #01C3C5;
			font-size: 26rpx;
			text-align: center;
		}

		.historyTip {
			margin-top: 16rpx;
			color: #2F6F9E;
			text-decoration: underline;
		}

		.msgList-box-item {
			width: 100%;
			margin-top: 50rpx;

			.msgList-box-item-time {
				text-align: center;
				color: #999999;
				font-size: 24rpx;
			}

			.msgList-box-item-msg {
				margin-top: 20rpx;
				align-items: flex-start;

				image {
					width: 88rpx;
					height: 88rpx;
					border-radius: 50%;
					margin-right: 20rpx;
				}

				.msgList-box-item-msg-cont {
					max-width: 410rpx;
					background-color: #EAFBFC;
					border-radius: 0rpx 12rpx 12rpx 12rpx;
					padding: 8rpx 20rpx;
					color: #333333;
					font-size: 30rpx;
					line-height: 1.3;
					word-break: break-all;
				}

				.voiceBubble {
					min-width: 220rpx;
				}

				.mediaBubble {
					padding: 10rpx;
				}
			}
		}

		.msgList-box-btn {
			width: 100%;
			margin-top: 50rpx;

			.msgList-box-btns {
				width: 220rpx;
				height: 80rpx;
				border-radius: 40rpx;
				border: 1px solid #CCCCCC;
				color: #333333;
				font-size: 28rpx;
			}
		}

		.msgList-box-spacer {
			width: 100%;
			height: 40rpx;
		}

		.msgList-box-pj {
			width: 100%;
			background-color: #ffffff;
			border-radius: 18rpx;
			margin-top: 50rpx;
			padding: 30rpx;

			.msgList-box-pj-title {
				color: #333333;
				font-size: 28rpx;
				font-weight: bold;
			}

			.msgList-box-pj-rate {
				margin-top: 20rpx;

				text:nth-of-type(1) {
					color: #333333;
					font-size: 28rpx;
					font-weight: 500;
				}

				text:nth-of-type(2) {
					color: #01C3C5;
					font-size: 28rpx;
					font-weight: 500;
				}
			}

			.msgList-box-pj-list {
				width: 100%;

				.msgList-box-pj-list-i {
					padding: 20rpx 30rpx;
					background-color: #F5F6F9;
					border-radius: 44rpx;
					color: #0C0C0C;
					font-size: 26rpx;
					margin-top: 30rpx;
					margin-right: 30rpx;
				}
			}

			.msgList-box-pj-contong {
				width: calc(100% - 60rpx);
				margin-top: 20rpx;
				color: #0C0C0C;
				font-size: 26rpx;
				word-break: break-all;
			}
		}
	}



	.msgList-box-btns {
		width: 220rpx;
		height: 80rpx;
		border-radius: 40rpx;
		border: 1px solid #CCCCCC;
		color: #333333;
		font-size: 28rpx;
		background: #ffffff;
	}

	.chatFooter {
		width: 100%;
		position: fixed;
		bottom: 0;
		left: 0;
		z-index: 20;
		background-color: #ffffff;
		padding-bottom: constant(safe-area-inset-bottom);
		padding-bottom: env(safe-area-inset-bottom);
	}

	.chatFooter-action {
		width: 100%;
		padding: 16rpx 0 8rpx;
		background: #EAF3F8;
	}

	.sendMsg {
		width: 100%;
		height: auto;
		min-height: 160rpx;
		position: relative;
		bottom: auto;
		left: auto;
		background-color: #ffffff;
		padding-bottom: 20rpx;

		.sendMsg-wrap {
			width: 686rpx;
		}

		.pendingMedia {
			width: 100%;
			margin-bottom: 12rpx;
			padding: 16rpx 24rpx;
			background: #EAF3F8;
			border-radius: 16rpx;
			box-sizing: border-box;
		}

		.pendingMedia-info {
			color: #666666;
			font-size: 24rpx;
		}

		.pendingMedia-thumb {
			width: 56rpx;
			height: 56rpx;
			border-radius: 8rpx;
			margin-right: 12rpx;
		}

		.pendingMedia-tag {
			margin-right: 12rpx;
			padding: 4rpx 12rpx;
			border-radius: 8rpx;
			background: #01C3C5;
			color: #ffffff;
			font-size: 22rpx;
		}

		.pendingMedia-del {
			color: #999999;
			font-size: 24rpx;
		}

		.voiceHold {
			width: 400rpx;
			height: 70rpx;
			border-radius: 35rpx;
			background: #EAFBFC;
			color: #01C3C5;
			font-size: 28rpx;
			font-weight: 500;
		}

		.sendMsg-box {
			width: calc(686rpx - 60rpx);
			height: 116rpx;
			background-color: #F5F5F5;
			border-radius: 58rpx;
			padding: 0 30rpx;

			image {
				width: 56rpx;
				height: 56rpx;
			}

			.sendMsg-box-inp {
				width: 400rpx;
				height: 70rpx;
			}

			image:nth-of-type(3) {
				width: 70rpx;
				height: 70rpx;
			}

			.sendMsg-box-title {
				color: #333333;
				font-size: 28rpx;
				font-weight: bold;
			}

			.sendMsg-box-btn {
				width: 100%;
				margin-top: 20rpx;
			}

			.sendMsg-box-btn-i {
				width: 300rpx;
				height: 80rpx;
				border-radius: 40rpx;
				background-color: #EBEBEB;
				color: #999999;
				font-weight: bold;
				font-size: 28rpx;
			}

			.sendMsg-box-btn-is {
				background-color: #01C3C5;
				color: #ffffff;
			}
		}
	}

	.historyMask {
		position: fixed;
		left: 0;
		right: 0;
		top: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.45);
		z-index: 40;
		display: flex;
		align-items: flex-end;
		justify-content: center;
	}

	.historySheet {
		width: 100%;
		max-height: 70vh;
		background: #ffffff;
		border-radius: 24rpx 24rpx 0 0;
		padding: 32rpx 32rpx calc(32rpx + constant(safe-area-inset-bottom));
		padding: 32rpx 32rpx calc(32rpx + env(safe-area-inset-bottom));
		overflow-y: auto;
	}

	.historySheet-title {
		text-align: center;
		font-size: 32rpx;
		font-weight: bold;
		color: #333333;
		margin-bottom: 24rpx;
	}

	.historySheet-item {
		padding: 24rpx 0;
		border-bottom: 1px solid #F0F0F0;
	}

	.historySheet-item-t {
		color: #333333;
		font-size: 28rpx;
		font-weight: 500;
	}

	.historySheet-item-d {
		margin-top: 8rpx;
		color: #999999;
		font-size: 24rpx;
	}

	.historySheet-item-c {
		margin-top: 8rpx;
		color: #666666;
		font-size: 26rpx;
		overflow: hidden;
		white-space: nowrap;
		text-overflow: ellipsis;
	}

	.historySheet-cancel {
		margin-top: 16rpx;
		height: 80rpx;
		line-height: 80rpx;
		text-align: center;
		color: #999999;
		font-size: 28rpx;
	}
</style>
