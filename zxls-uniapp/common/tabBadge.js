/**
 * 底部「消息」Tab 未读红点（用户端 / 律师端同一 index=1）
 * 注意：uni.setTabBarItem 后角标可能被清掉，需 restoreMsgTabBadge
 * 未读按当前 App 视角拆分：会话未读 + 系统通知未读
 */
import {
	isCurrentTabBarPage
} from '@/common/tabBarPage.js'
import {
	isPractitionerMode
} from '@/common/practitioner.js'

const MSG_TAB_INDEX = 1
let lastBadgeCount = 0

export function applyMsgTabBadge(count) {
	const n = Math.max(0, Number(count) || 0)
	lastBadgeCount = n
	if (!isCurrentTabBarPage()) {
		return
	}
	try {
		if (n > 0) {
			uni.setTabBarBadge({
				index: MSG_TAB_INDEX,
				text: n > 99 ? '99+' : String(n)
			})
		} else {
			uni.removeTabBarBadge({
				index: MSG_TAB_INDEX
			})
		}
	} catch (e) {}
}

/** setTabBarItem 之后立刻恢复上次未读数，避免角标被冲掉 */
export function restoreMsgTabBadge() {
	applyMsgTabBadge(lastBadgeCount)
}

/** 从 unreadCount 接口数据解析当前视角 Tab 应显示的总数 */
export function resolveUnreadTotal(data) {
	if (!data) return 0
	const practitioner = isPractitionerMode()
	const chat = practitioner
		? Number(data.practitionerUnread || 0)
		: Number(data.userUnread || 0)
	const notice = practitioner
		? Number(data.practitionerNoticeUnread != null ? data.practitionerNoticeUnread : data.noticeUnread || 0)
		: Number(data.userNoticeUnread != null ? data.userNoticeUnread : data.noticeUnread || 0)
	return chat + notice
}

/** 当前视角下的系统通知未读 */
export function resolveNoticeUnread(data) {
	if (!data) return 0
	if (isPractitionerMode()) {
		return Number(data.practitionerNoticeUnread != null ? data.practitionerNoticeUnread : data.noticeUnread || 0)
	}
	return Number(data.userNoticeUnread != null ? data.userNoticeUnread : data.noticeUnread || 0)
}

export function syncMsgTabBadge(http) {
	if (!http || !uni.getStorageSync('token')) {
		applyMsgTabBadge(0)
		return Promise.resolve(0)
	}
	return http.getT('/app/chat/unreadCount').then(res => {
		if (res.code != 0 || !res.data) {
			applyMsgTabBadge(0)
			return 0
		}
		const total = resolveUnreadTotal(res.data)
		applyMsgTabBadge(total)
		return total
	}).catch(() => {
		restoreMsgTabBadge()
		return lastBadgeCount
	})
}
