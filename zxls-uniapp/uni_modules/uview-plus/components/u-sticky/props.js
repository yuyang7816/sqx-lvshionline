import { defineMixin } from '../../libs/vue'
import defProps from '../../libs/config/props.js'
export const props = defineMixin({
    props: {
        // 吸顶容器到顶部某个距离的时候，进行吸顶（本项目 H5 无原生导航，勿默认加 44）
        offsetTop: {
            type: [String, Number],
            default: () => defProps.sticky.offsetTop
        },
        // 自定义导航栏的高度（有自定义导航的页面自行传入，默认 0）
        customNavHeight: {
            type: [String, Number],
            default: () => defProps.sticky.customNavHeight
        },
        // 是否开启吸顶功能
        disabled: {
            type: Boolean,
            default: () => defProps.sticky.disabled
        },
        // 吸顶区域的背景颜色
        bgColor: {
            type: String,
            default: () => defProps.sticky.bgColor
        },
        // z-index值
        zIndex: {
            type: [String, Number],
            default: () => defProps.sticky.zIndex
        },
        // 列表中的索引值
        index: {
            type: [String, Number],
            default: () => defProps.sticky.index
        }
    }
})
