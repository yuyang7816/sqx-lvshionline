<template>
	<up-popup :show="show" mode="bottom" :round="0" :safeAreaInsetBottom="false"
		:closeOnClickOverlay="true" :customStyle="{ height: '100vh', flex: '0 0 100vh', width: '100%' }"
		@close="emitClose">
		<view class="cityPicker" :style="pickerPageStyle">
			<view class="cityPicker-nav flex align-center" :style="pickerNavStyle">
				<view class="cityPicker-back" @tap="emitClose">
					<up-icon name="arrow-left" color="#333" size="18"></up-icon>
				</view>
				<text class="cityPicker-title">选择城市</text>
				<view class="cityPicker-back cityPicker-back-spacer"></view>
			</view>

			<view class="cityPicker-search">
				<input class="cityPicker-search-input" type="text" confirm-type="search"
					:value="keyword" placeholder="请输入城市名称" placeholder-class="cityPicker-ph"
					@input="onKeywordInput" />
			</view>

			<view v-if="showLocate" class="cityPicker-locate">
				<text class="cityPicker-locate-label">当前定位城市</text>
				<view class="cityPicker-locate-row flex align-center">
					<view class="cityPicker-locate-chip" @tap="onTapLocateCity">
						{{ locating ? '定位中...' : (locateDisplay || '定位失败') }}
					</view>
					<text class="cityPicker-relocate" @tap.stop="emit('relocate')">重新定位</text>
				</view>
			</view>

			<view class="cityPicker-body">
				<scroll-view :key="scrollVersion" scroll-y class="cityPicker-scroll" :scroll-top="scrollTop"
					:scroll-into-view="scrollIntoView"
					:scroll-with-animation="true">
					<template v-if="keyword.trim()">
						<view class="cityPicker-item" :class="isActive(c) ? 'active' : ''"
							v-for="(c, idx) in filteredList" :key="'s-' + (c.cityCode || idx)" @tap="emitSelect(c)">
							{{ displayName(c) }}
						</view>
						<view v-if="!filteredList.length" class="cityPicker-empty">暂无匹配城市</view>
					</template>
					<template v-else>
						<view v-for="g in letterGroups" :key="'sec-' + g.letter" :id="sectionIdOf(g.letter)">
							<view class="cityPicker-letter">{{ g.letter === '热门' ? '热门城市' : g.letter }}</view>
							<view class="cityPicker-item" :class="isActive(c) ? 'active' : ''"
								v-for="(c, idx) in g.cities" :key="g.letter + '-' + (c.cityCode || idx)"
								@tap="emitSelect(c)">
								{{ displayName(c) }}
							</view>
						</view>
						<view v-if="!letterGroups.length" class="cityPicker-empty">暂无匹配城市</view>
					</template>
				</scroll-view>

				<view v-if="!keyword.trim() && indexLetters.length" class="cityPicker-index" id="cityPickerIndexBar"
					@touchstart.stop.prevent="onIndexTouch" @touchmove.stop.prevent="onIndexTouch"
					@touchend.stop.prevent>
					<view class="cityPicker-index-item" :class="activeLetter === L ? 'on' : ''"
						v-for="L in indexLetters" :key="'idx-' + L" :data-letter="L" @tap.stop="jumpToLetter(L)">
						{{ indexLabel(L) }}
					</view>
				</view>

				<view v-if="indexTip" class="cityPicker-tip">{{ indexTip }}</view>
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
	} from 'vue'
	import {
		cityFirstLetter,
		groupCitiesByLetter
	} from '@/common/cityLetter.js'
	import {
		normalizeCityName,
		withCitySuffix
	} from '@/common/cityLocate.js'
	import {
		buildFullscreenPageStyle,
		buildFullscreenNavRowStyle
	} from '@/common/navSafe.js'

	const instance = getCurrentInstance()
	const pickerPageStyle = buildFullscreenPageStyle()
	const pickerNavStyle = buildFullscreenNavRowStyle()

	const props = defineProps({
		show: {
			type: Boolean,
			default: false
		},
		cities: {
			type: Array,
			default: () => []
		},
		selectedName: {
			type: String,
			default: ''
		},
		selectedCode: {
			type: String,
			default: ''
		},
		/** 当前定位到的开城城市名（展示用） */
		locateCityName: {
			type: String,
			default: ''
		},
		locating: {
			type: Boolean,
			default: false
		},
		showLocate: {
			type: Boolean,
			default: true
		}
	})

	const emit = defineEmits(['close', 'select', 'relocate'])

	const keyword = ref('')
	const scrollIntoView = ref('')
	const scrollTop = ref(0)
	const scrollVersion = ref(0)
	const activeLetter = ref('')
	const indexTip = ref('')
	let tipTimer = null
	let indexRect = null

	watch(() => props.show, (v) => {
		if (v) {
			keyword.value = ''
			scrollIntoView.value = ''
			scrollTop.value = 0
			// scroll-view 会保留上次的滚动位置，重建后确保每次从热门城市开始。
			scrollVersion.value += 1
			activeLetter.value = ''
			indexTip.value = ''
		} else {
			indexRect = null
		}
	})

	const rawName = (c) => String((c && (c.cityName || c.name)) || '').trim()

	const locateDisplay = computed(() => {
		return withCitySuffix(String(props.locateCityName || props.selectedName || '').trim())
	})

	const letterGroups = computed(() => groupCitiesByLetter(props.cities, {
		withHot: true
	}))

	const indexLetters = computed(() => letterGroups.value.map((g) => g.letter))

	const indexLabel = (L) => (L === '热门' ? '热' : L)

	/** scroll-into-view 的 id 不能含中文，否则点「热」无法跳转 */
	const sectionIdOf = (letter) => 'city-sec-' + (letter === '热门' ? 'hot' : letter)

	const filteredList = computed(() => {
		const kw = String(keyword.value || '').trim().toLowerCase()
		const list = Array.isArray(props.cities) ? props.cities : []
		if (!kw) return list
		return list.filter((c) => {
			const name = rawName(c).toLowerCase()
			const shown = withCitySuffix(name).toLowerCase()
			const code = String(c.cityCode || '')
			const letter = cityFirstLetter(c).toLowerCase()
			return name.indexOf(kw) !== -1 || shown.indexOf(kw) !== -1 || code.indexOf(kw) !== -1 || letter === kw
		})
	})

	const displayName = (c) => withCitySuffix(rawName(c))

	const isActive = (c) => {
		const code = String((c && c.cityCode) || '')
		const name = rawName(c)
		if (props.selectedCode && code) return props.selectedCode === code
		return !!(props.selectedName && name && normalizeCityName(props.selectedName) === normalizeCityName(name))
	}

	const onKeywordInput = (e) => {
		keyword.value = (e && e.detail && e.detail.value != null) ? e.detail.value : ''
	}

	const emitClose = () => {
		keyword.value = ''
		emit('close')
	}

	const emitSelect = (c) => {
		emit('select', c)
	}

	const onTapLocateCity = () => {
		if (props.locating) return
		const name = String(props.locateCityName || props.selectedName || '').trim()
		if (!name) {
			emit('relocate')
			return
		}
		const list = Array.isArray(props.cities) ? props.cities : []
		const matched = list.find((c) => rawName(c) === name) || {
			cityName: name,
			name
		}
		emitSelect(matched)
	}

	const showTip = (letter) => {
		indexTip.value = indexLabel(letter)
		if (tipTimer) clearTimeout(tipTimer)
		tipTimer = setTimeout(() => {
			indexTip.value = ''
		}, 500)
	}

	const jumpToLetter = (letter) => {
		if (!letter) return
		activeLetter.value = letter
		// 先清空再赋值，确保重复点击同一字母也能触发
		scrollIntoView.value = ''
		setTimeout(() => {
			scrollIntoView.value = sectionIdOf(letter)
		}, 16)
		showTip(letter)
	}

	const letterFromTouch = (e, rect) => {
		const letters = indexLetters.value
		if (!letters.length) return ''
		const touch = (e.touches && e.touches[0]) || (e.changedTouches && e.changedTouches[0])
		if (!touch || !rect || !rect.height) return ''
		const y = touch.clientY - rect.top
		let idx = Math.floor((y / rect.height) * letters.length)
		if (idx < 0) idx = 0
		if (idx >= letters.length) idx = letters.length - 1
		return letters[idx] || ''
	}

	const ensureIndexRect = () => new Promise((resolve) => {
		if (indexRect) {
			resolve(indexRect)
			return
		}
		uni.createSelectorQuery()
			.in(instance && instance.proxy)
			.select('#cityPickerIndexBar')
			.boundingClientRect((rect) => {
				indexRect = rect
				resolve(rect)
			})
			.exec()
	})

	const onIndexTouch = async (e) => {
		const rect = await ensureIndexRect()
		const letter = letterFromTouch(e, rect)
		if (!letter) return
		if (letter !== activeLetter.value) {
			jumpToLetter(letter)
		} else {
			showTip(letter)
		}
	}
</script>

<style lang="scss" scoped>
	.cityPicker {
		height: 100%;
		background: #fff;
		display: flex;
		flex-direction: column;
		box-sizing: border-box;
	}

	.cityPicker-nav {
		flex-shrink: 0;
		padding-left: 24rpx;
		justify-content: space-between;
		box-sizing: border-box;
	}

	.cityPicker-back {
		width: 64rpx;
		height: 64rpx;
		display: flex;
		align-items: center;
		justify-content: flex-start;
		flex-shrink: 0;
	}

	.cityPicker-back-spacer {
		width: 64rpx;
	}

	.cityPicker-title {
		flex: 1;
		min-width: 0;
		text-align: center;
		font-size: 34rpx;
		font-weight: 600;
		color: #222;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.cityPicker-search {
		padding: 8rpx 32rpx 20rpx;
	}

	.cityPicker-search-input {
		height: 72rpx;
		line-height: 72rpx;
		padding: 0 28rpx;
		border: 1px solid #D8D8D8;
		border-radius: 8rpx;
		font-size: 28rpx;
		color: #333;
		background: #fff;
	}

	.cityPicker-ph {
		color: #BBBBBB;
	}

	.cityPicker-locate {
		padding: 8rpx 32rpx 24rpx;
	}

	.cityPicker-locate-label {
		font-size: 26rpx;
		color: #666;
		font-weight: 500;
	}

	.cityPicker-locate-row {
		margin-top: 16rpx;
	}

	.cityPicker-locate-chip {
		min-width: 140rpx;
		padding: 12rpx 28rpx;
		border: 1px solid #E5E5E5;
		border-radius: 8rpx;
		font-size: 26rpx;
		color: #333;
		background: #fff;
		text-align: center;
	}

	.cityPicker-relocate {
		margin-left: 24rpx;
		font-size: 24rpx;
		color: #2F6F9E;
	}

	.cityPicker-body {
		flex: 1;
		min-height: 0;
		position: relative;
	}

	.cityPicker-scroll {
		height: 100%;
		padding-right: 48rpx;
		padding-bottom: calc(24rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.cityPicker-letter {
		padding: 18rpx 32rpx 10rpx;
		font-size: 40rpx;
		font-weight: 700;
		color: #222;
		line-height: 1.2;
	}

	.cityPicker-item {
		padding: 28rpx 32rpx;
		margin: 0 32rpx;
		border-bottom: 1px solid #EEEEEE;
		font-size: 28rpx;
		color: #333;

		&.active {
			color: #2F6F9E;
			font-weight: 600;
		}
	}

	.cityPicker-empty {
		padding: 80rpx 0;
		text-align: center;
		font-size: 26rpx;
		color: #999;
	}

	.cityPicker-index {
		position: absolute;
		right: 4rpx;
		top: 50%;
		transform: translateY(-50%);
		z-index: 5;
		padding: 8rpx 6rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.cityPicker-index-item {
		font-size: 28rpx;
		line-height: 1.4;
		color: #666;
		padding: 2rpx 4rpx;

		&.on {
			color: #2F6F9E;
			font-weight: 700;
		}
	}

	.cityPicker-tip {
		position: absolute;
		left: 50%;
		top: 40%;
		transform: translate(-50%, -50%);
		width: 100rpx;
		height: 100rpx;
		border-radius: 16rpx;
		background: rgba(0, 0, 0, 0.55);
		color: #fff;
		font-size: 40rpx;
		font-weight: 700;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 6;
		pointer-events: none;
	}
</style>
