/**
 * 接口根地址。
 * 微信开发者工具本地联调：用本机局域网 IP（勿用 localhost，微信会拦截）。
 * 详情 → 本地设置 → 勾选「不校验合法域名、web-view、TLS、HTTPS 证书」。
 * 正式发布前再改回已备案的 https / wss 域名。
 */
// const ROOTPATH = "http://192.168.0.127:9141/sqx_fast";
// const ROOTPATH3 = "ws://192.168.0.127:9141/sqx_fast/"; // 聊天

// 正式环境示例（本仓库后端尚未部署到该域名，切过去会 404）：
const ROOTPATH = "https://zxls.xianmaxiong.com/sqx_fast";
const ROOTPATH3 = "wss://zxls.xianmaxiong.com/sqx_fast/";

const config = {
	APIHOST: ROOTPATH,
	WSHOST1: ROOTPATH3,
	/** 全端统一上传路径（用户端 / 律师端 / 管理端一致）：{APIHOST}/alioss/upload */
	UPLOAD_PATH: '/alioss/upload',
	/**
	 * H5 落地页根地址（不含末尾 /）。
	 * 邀请海报二维码、外链分享依赖此地址；扫码后打开登录页并带上 invite 参数。
	 * 例：https://your-domain.com 或 https://your-domain.com/h5
	 * 为空时：H5 端自动取当前站点；小程序/App 请务必配置，否则二维码仅为相对路径。
	 */
	SHARE_H5_BASE: ""
};
export default config;
