/** 协议 / 关于类 sys_config（正文为 HTML 富文本） */
const RICH_TEXT_KEY_RE = /(agreement|privacy_policy|informed_consent|about_content)/i

/**
 * 是否应按富文本编辑（协议分组或 key 命中）
 * @param {{ paramType?: string, paramKey?: string, key?: string }} row
 */
export function isRichTextConfig(row = {}) {
  const type = String(row.paramType || '').toLowerCase()
  if (type === 'agreement') return true
  const key = row.paramKey || row.key || ''
  return RICH_TEXT_KEY_RE.test(key)
}

/** 去掉 HTML 标签，列表摘要用 */
export function stripHtml(html) {
  if (!html) return ''
  return String(html)
    .replace(/<style[\s\S]*?>[\s\S]*?<\/style>/gi, '')
    .replace(/<script[\s\S]*?>[\s\S]*?<\/script>/gi, '')
    .replace(/<[^>]+>/g, ' ')
    .replace(/&nbsp;/gi, ' ')
    .replace(/&lt;/gi, '<')
    .replace(/&gt;/gi, '>')
    .replace(/&amp;/gi, '&')
    .replace(/\s+/g, ' ')
    .trim()
}
