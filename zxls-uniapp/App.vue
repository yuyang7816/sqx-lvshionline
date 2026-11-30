<script setup>
	import {
		getCurrentInstance
	} from 'vue';
	const inst = getCurrentInstance();
	const proxy = inst && inst.proxy;
	import {
		onLaunch,
		onShow,
		onHide
	} from '@dcloudio/uni-app';
	import {
		syncHomeTabBar
	} from '@/common/tabRole.js';
	import {
		syncMsgTabBadge
	} from '@/common/tabBadge.js';
	import {
		captureInviteCode
	} from '@/common/inviteShare.js';

	onLaunch((options) => {
		captureInviteCode(options || {})
	});
	onShow((options) => {
		captureInviteCode(options || {})
		try {
			syncHomeTabBar()
		} catch (e) {}
		if (proxy && proxy.$http) {
			syncMsgTabBadge(proxy.$http)
		}
	});
	onHide(() => {});
</script>

<style lang="scss">
	/*每个页面公共css */
	//uview-plus公共样式
	@import "@/uni_modules/uview-plus/index.scss";
	//自定义公共样式
	@import "@/static/css/main.css";

	page {
		background-color: #FFFFFF;
	}

	/* H5 全局隐藏导航后，清掉可能残留的顶栏占位，避免各页顶部莫名空白 */
	/* #ifdef H5 */
	uni-page-head,
	.uni-page-head {
		display: none !important;
	}

	.uni-placeholder {
		display: none !important;
		height: 0 !important;
		padding: 0 !important;
		margin: 0 !important;
	}
	/* #endif */
</style>
