import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'

/** 验证码发送记录分页（/admin/verifyCode/page） */
export function getVerifyCodePage(params = {}) {
  return post('admin/verifyCode/page', params, { silentError: true })
    .then(resolveBusinessResponse)
    .then(resolvePageData)
}
