import { createPageApi } from '@/api/admin'
import { post, resolveBusinessResponse } from '@/api/http'

/** 帮助分类 CRUD（§6 /admin/help/category） */
export const helpCategoryApi = createPageApi('admin/help/category')

/** 帮助文章 CRUD（§6 /admin/help/article） */
export const helpArticleApi = createPageApi('admin/help/article')

/** 帮助分类全量列表（下拉） */
export function getHelpCategoryListApi() {
  return post('admin/help/category/list', {}).then(resolveBusinessResponse)
}
