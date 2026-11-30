import { post, resolveBusinessResponse } from '@/api/http'

/** 获取客服配置（§6 /admin/customerService/config） */
export function getCustomerServiceConfigApi() {
  return post('admin/customerService/config', {}).then(resolveBusinessResponse)
}

/** 更新客服配置（§6 /admin/customerService/config/update） */
export function updateCustomerServiceConfigApi(data) {
  return post('admin/customerService/config/update', data).then(resolveBusinessResponse)
}
