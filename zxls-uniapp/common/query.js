/** Decode query values that may be encoded 1–2 times by uni H5 navigateTo. */
export function safeDecodeQuery(val) {
	let cur = String(val ?? '')
	for (let i = 0; i < 3; i++) {
		if (!/%[0-9A-Fa-f]{2}/.test(cur)) break
		try {
			const next = decodeURIComponent(cur)
			if (next === cur) break
			cur = next
		} catch (e) {
			break
		}
	}
	return cur
}
