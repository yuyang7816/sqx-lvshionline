/**
 * 按当前 App 视角同步底部 Tab 文案/图标（用户端 ↔ 律师端）
 * 律师端：已入驻通过且视角为 practitioner
 *
 * 注意：uni.setTabBarItem 的图标路径在 H5 下必须用绝对路径（以 / 开头），
 * 否则会相对当前路由解析，导致图标全部裂图。
 */
import {
	isPractitionerMode
} from '@/common/practitioner.js'
import {
	restoreMsgTabBadge
} from '@/common/tabBadge.js'
import {
	isCurrentTabBarPage
} from '@/common/tabBarPage.js'

const USER_TABS = [{
	index: 0,
	text: '首页',
	iconPath: '/static/image/tabbar/index.png',
	selectedIconPath: '/static/image/tabbar/index_.png'
}, {
	index: 1,
	text: '消息',
	iconPath: '/static/image/tabbar/msg.png',
	selectedIconPath: '/static/image/tabbar/msg_.png'
}, {
	index: 2,
	text: '我的',
	iconPath: '/static/image/tabbar/my.png',
	selectedIconPath: '/static/image/tabbar/my_.png'
}]

const DOCTOR_TABS = [{
	index: 0,
	text: '工作台',
	iconPath: '/static/image/tabbar/workbench.png',
	selectedIconPath: '/static/image/tabbar/workbench_.png'
}, {
	index: 1,
	text: '消息',
	iconPath: '/static/image/tabbar/msg_doctor.png',
	selectedIconPath: '/static/image/tabbar/msg_doctor_.png'
}, {
	index: 2,
	text: '我的',
	iconPath: '/static/image/tabbar/my_doctor.png',
	selectedIconPath: '/static/image/tabbar/my_doctor_.png'
}]

export function syncHomeTabBar() {
	if (!isCurrentTabBarPage()) {
		return
	}
	const tabs = isPractitionerMode() ? DOCTOR_TABS : USER_TABS
	tabs.forEach((item) => {
		try {
			uni.setTabBarItem({
				index: item.index,
				text: item.text,
				iconPath: item.iconPath,
				selectedIconPath: item.selectedIconPath
			})
		} catch (e) {
			// 非 Tab 页调用时可能失败，忽略
		}
	})
	// setTabBarItem 会冲掉 badge，立刻用本地缓存数恢复；随后各页 syncMsgTabBadge 会再拉最新
	restoreMsgTabBadge()
}
