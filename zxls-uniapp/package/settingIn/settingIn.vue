<template>
	<view class="setting-page safe-page-bottom">
		<view class="pageHeader">
			<view class="pageHeader-top flex align-center justify-between">
				<view class="pageHeading">
					<text class="pageTitle">{{ pageTitle }}</text>
				</view>
				<view class="statusBadge" :class="'statusBadge-' + auditStatus">
					<view class="statusBadge-dot"></view>
					{{ auditStatusLabel }}
				</view>
			</view>
			<text v-if="auditStatus === 0" class="pageLead">完善从业资料，提交后等待平台审核</text>
		</view>

		<view v-if="auditStatus !== 0" class="auditPanel" :class="'auditPanel-' + auditStatus">
			<view class="auditPanel-icon flex align-center justify-center">
				<up-icon :name="auditStatus === 2 ? 'checkmark-circle-fill' : (auditStatus === 3 ? 'close-circle-fill' : 'clock')"
					:color="auditStatus === 2 ? '#2E9B61' : (auditStatus === 3 ? '#D65B5B' : '#C78320')" size="22"></up-icon>
			</view>
			<view class="auditPanel-content">
				<text class="auditPanel-title">{{ auditStatusHeadline }}</text>
				<text class="auditPanel-desc">{{ auditStatusDescription }}</text>
			</view>
		</view>

		<practitionerVipBoostCard v-if="auditStatus !== 2" :audit-status="auditStatus" />

		<view class="sectionCard">
			<view class="sectionHeader flex align-center justify-between">
				<view>
					<text class="sectionTitle">基本信息</text>
					<text class="sectionDesc">身份与从业信息</text>
				</view>
				<up-icon name="account" color="#2F6F9E" size="20"></up-icon>
			</view>
			<view class="infoRows">
				<view class="infoRow avatarInfoRow flex align-center">
					<text class="infoLabel"><text v-if="canEdit" class="requiredMark">*</text>头像</text>
					<view class="infoValue avatarValue flex align-center" @click="onAvatarClick">
						<text v-if="canEdit" class="avatarAction">更换头像</text>
						<image class="basicAvatar" :src="from.avatar || '/static/logo.png'" mode="aspectFill"></image>
					</view>
				</view>
				<view class="infoRow flex align-center">
					<text class="infoLabel"><text v-if="canEdit" class="requiredMark">*</text>姓名</text>
					<view class="infoValue">
						<view v-if="isViewMode" class="fieldValueRow flex align-center"><text class="fieldValue">{{ from.name || '—' }}</text></view>
						<up-input v-else placeholder="请输入真实姓名" inputAlign="right" border="none" v-model="from.name"></up-input>
					</view>
				</view>
				<view class="infoRow flex align-center">
					<text class="infoLabel"><text v-if="canEdit" class="requiredMark">*</text>证件号</text>
					<view class="infoValue">
						<view v-if="isViewMode" class="fieldValueRow flex align-center"><text class="fieldValue">{{ from.idCardNumber || '—' }}</text></view>
						<up-input v-else placeholder="请输入身份证号" inputAlign="right" border="none" v-model="from.idCardNumber"></up-input>
					</view>
				</view>
				<view class="infoRow flex align-center">
					<text class="infoLabel"><text v-if="canEdit" class="requiredMark">*</text>性别</text>
					<view class="infoValue">
						<view v-if="isViewMode" class="fieldValueRow flex align-center"><text class="fieldValue">{{ sexLabel }}</text></view>
						<up-radio-group v-else class="sexRadio" v-model="from.sex" placement="row">
							<up-radio :customStyle="{marginRight: '20px'}" :name="1" label="男" active-color="#2F6F9E" inactive-color="#8C8C8C" :label-color="from.sex === 1 ? '#333333' : '#8C8C8C'"></up-radio>
							<up-radio :name="2" label="女" active-color="#2F6F9E" inactive-color="#8C8C8C" :label-color="from.sex === 2 ? '#333333' : '#8C8C8C'"></up-radio>
						</up-radio-group>
					</view>
				</view>
				<view class="infoRow flex align-center" @click="canEdit && openCityPicker()">
					<text class="infoLabel"><text v-if="canEdit" class="requiredMark">*</text>所在城市</text>
					<view class="infoValue">
						<view v-if="isViewMode" class="fieldValueRow flex align-center"><text class="fieldValue">{{ withCitySuffix(from.cityName) || '—' }}</text></view>
						<view v-else class="fieldValueRow cityValueRow flex align-center">
							<text class="fieldValue" :class="from.cityName ? '' : 'placeholder'">{{ withCitySuffix(from.cityName) || '请选择城市' }}</text>
							<up-icon name="arrow-right" color="#9AA6B8" size="14"></up-icon>
						</view>
					</view>
				</view>
				<view class="infoRow infoRow-last flex align-center">
					<text class="infoLabel"><text v-if="canEdit" class="requiredMark">*</text>从业年限</text>
					<view class="infoValue workYearsValue flex align-center">
						<template v-if="isViewMode">
							<view class="fieldValueRow flex align-center"><text class="fieldValue">{{ from.workYears || '—' }}</text><text v-if="from.workYears" class="fieldUnit">年</text></view>
						</template>
						<template v-else>
							<up-input type="number" inputAlign="right" border="none" v-model="from.workYears" placeholder="请输入正整数，如 8" @change="onWorkYearsInput" @blur="onWorkYearsInput"></up-input>
							<text class="fieldUnit">年</text>
						</template>
					</view>
				</view>
			</view>
		</view>

		<view class="sectionCard">
			<view class="sectionHeader flex align-center justify-between">
				<view>
					<text class="sectionTitle">服务报价</text>
					<text class="sectionDesc">每次咨询服务的参考价格</text>
				</view>
				<up-icon name="rmb-circle" color="#2F6F9E" size="20"></up-icon>
			</view>
			<view class="priceGrid">
				<view class="priceItem">
					<view class="priceItem-head flex align-center">
						<view class="priceIcon flex align-center justify-center"><image src="/package/static/image/twzx.png" mode="aspectFit"></image></view>
						<text>图文咨询</text>
					</view>
					<template v-if="!canPriceEdit">
						<view class="priceValue"><text class="priceSymbol">¥</text>{{ from.graphicPrice || '—' }}<text v-if="from.graphicPrice !== '' && from.graphicPrice != null" class="priceUnit">/次</text></view>
					</template>
					<template v-else>
						<view class="priceEditor flex align-center"><text class="priceSymbol">¥</text><up-input type="digit" border="none" v-model="from.graphicPrice" :placeholder="graphicPriceMin + '～' + graphicPriceMax"></up-input><text class="priceUnit">/次</text></view>
					</template>
				</view>
				<view class="priceItem">
					<view class="priceItem-head flex align-center">
						<view class="priceIcon priceIcon-phone flex align-center justify-center"><image src="/package/static/image/dhzx.png" mode="aspectFit"></image></view>
						<text>电话咨询</text>
					</view>
					<template v-if="!canPriceEdit">
						<view class="priceValue"><text class="priceSymbol">¥</text>{{ from.phonePrice || '—' }}<text v-if="from.phonePrice !== '' && from.phonePrice != null" class="priceUnit">/次</text></view>
					</template>
					<template v-else>
						<view class="priceEditor flex align-center"><text class="priceSymbol">¥</text><up-input type="digit" border="none" v-model="from.phonePrice" :placeholder="phonePriceMin + '～' + phonePriceMax"></up-input><text class="priceUnit">/次</text></view>
					</template>
				</view>
			</view>
			<view v-if="auditStatus === 2" class="priceHint flex align-center">
				<up-icon name="info-circle" color="#7D8BA1" size="14"></up-icon>
				<text>如需调整报价，请联系平台管理员</text>
			</view>
			<view v-else-if="canPriceEdit" class="priceHint flex align-center">
				<up-icon name="info-circle" color="#7D8BA1" size="14"></up-icon>
				<text>报价须在平台规定范围内，电话咨询通常高于图文咨询</text>
			</view>
		</view>

		<view class="sectionCard">
			<view class="sectionHeader flex align-center justify-between">
				<view>
					<text class="sectionTitle">个人资料</text>
					<text class="sectionDesc">让委托人更好地了解你的专业方向</text>
				</view>
				<up-icon name="file-text" color="#2F6F9E" size="20"></up-icon>
			</view>
			<view class="fieldBlock">
				<view class="fieldBlock-title"><text v-if="canEdit" class="requiredMark">*</text>自我介绍</view>
				<view v-if="isViewMode" class="introReadonly">{{ from.introduction || '暂无介绍' }}</view>
				<view v-else class="introEditor"><up-textarea border="none" count v-model="from.introduction" placeholder="输入您的个人简介，如学历，工作经验，工作介绍以及成就~"></up-textarea></view>
			</view>
			<view class="fieldBlock">
				<view class="fieldBlock-title flex align-center"><text v-if="canEdit" class="requiredMark">*</text>擅长方向<text v-if="canEdit" class="fieldBlock-note">请选择你擅长的法律服务领域</text></view>
				<view class="tagList flex flex-wrap">
					<view class="skillTag flex align-center" v-for="(item,index) in troubleLabelList" :key="'t'+index">
						{{ item }}
						<view v-if="canEdit" class="tagRemove" @click="removeTrouble(index)"><up-icon name="close" color="#2F6F9E" size="12"></up-icon></view>
					</view>
					<view v-if="canEdit" @click="showGood = true" class="addTag flex align-center justify-center"><up-icon name="plus" color="#2F6F9E" size="16"></up-icon><text>添加方向</text></view>
					<view v-else-if="!troubleLabelList.length" class="emptyHint">暂未设置</view>
				</view>
			</view>
			<view class="fieldBlock fieldBlock-last">
				<view class="fieldBlock-title"><text v-if="canEdit" class="requiredMark">*</text>职称</view>
				<view class="tagList flex flex-wrap">
					<view class="skillTag flex align-center" v-for="(item,index) in titleLabelList" :key="'p'+index">
						{{ item }}
						<view v-if="canEdit" class="tagRemove" @click="removeTitle(index)"><up-icon name="close" color="#2F6F9E" size="12"></up-icon></view>
					</view>
					<view v-if="canEdit" @click="showProfessional = true" class="addTag flex align-center justify-center"><up-icon name="plus" color="#2F6F9E" size="16"></up-icon><text>添加职称</text></view>
					<view v-else-if="!titleLabelList.length" class="emptyHint">暂未设置</view>
				</view>
			</view>
		</view>

		<view class="sectionCard materialCard">
			<view class="sectionHeader flex align-center justify-between">
				<view>
					<text class="sectionTitle">认证材料</text>
					<text class="sectionDesc">平台审核所需的身份与资质证明</text>
				</view>
			</view>
			<view class="fieldBlock">
				<view class="fieldBlock-title"><text v-if="canEdit" class="requiredMark">*</text>身份证照片</view>
				<view class="materialGrid materialGrid-idcard">
					<view class="materialTile" @click="onIdCardClick('front')">
						<image :src="from.idCardFrontUrl || '/package/static/image/cardZ.png'" mode="aspectFill"></image>
						<view class="materialTile-label flex align-center justify-between"><text>身份证正面</text><up-icon v-if="!canEdit && from.idCardFrontUrl" name="search" color="#7D8BA1" size="14"></up-icon></view>
					</view>
					<view class="materialTile" @click="onIdCardClick('back')">
						<image :src="from.idCardBackUrl || '/package/static/image/cardF.png'" mode="aspectFill"></image>
						<view class="materialTile-label flex align-center justify-between"><text>身份证反面</text><up-icon v-if="!canEdit && from.idCardBackUrl" name="search" color="#7D8BA1" size="14"></up-icon></view>
					</view>
				</view>
			</view>
			<view class="fieldBlock fieldBlock-last">
				<view class="fieldBlock-title"><text v-if="canEdit" class="requiredMark">*</text>{{ canEdit ? '请上传对应证书' : '资质证书' }}</view>
				<view class="certificateGrid flex flex-wrap">
					<view class="certificateTile" v-for="(item,index) in certificateUrls" :key="index" @click="previewCertificate(index)">
						<image :src="item" mode="aspectFill"></image>
						<view v-if="canEdit" class="certificateRemove flex align-center justify-center" @click.stop="removeCert(index)"><up-icon name="close" color="#FFFFFF" size="12"></up-icon></view>
						<view v-else class="certificatePreview flex align-center justify-center"><up-icon name="search" color="#FFFFFF" size="12"></up-icon><text>查看</text></view>
					</view>
					<view class="certificateTile certificateUpload flex align-center justify-center" @click="uploadCert" v-if="canEdit && certificateUrls.length < 5"><up-icon name="photo" color="#2F6F9E" size="24"></up-icon><text>上传证书</text></view>
					<view v-else-if="!certificateUrls.length" class="emptyHint">暂无证书</view>
				</view>
				<view v-if="canEdit" class="materialTip flex align-start"><up-icon name="info-circle" color="#2F6F9E" size="14"></up-icon><text>须上传与职称对应的证书，并确保编码和发证时间清晰可见</text></view>
			</view>
		</view>

		<view v-if="canEdit" class="agreementBar flex align-center justify-center">
			<up-checkbox activeColor="#2F6F9E" shape="circle" name="agree" usedAlone v-model:checked="agreeChecked"></up-checkbox>
			<view class="agreementText flex align-center" @click="agreeChecked = !agreeChecked">我已阅读并接受 <text @click.stop="openAgreementPage">{{ agreementTitle(practitionerAgreementName) }}</text></view>
		</view>
		<view v-else-if="auditStatus === 2" class="agreementLink flex align-center justify-center" @click="openAgreementPage">查看{{ agreementTitle(practitionerAgreementName) }}<up-icon name="arrow-right" color="#2F6F9E" size="14"></up-icon></view>
		<view v-if="canEdit" class="bottomBtn flex align-center justify-center">
			<view class="bottomBtn-box flex align-center justify-center" @click="submitForm">{{ auditStatus === 3 ? '重新提交审核' : '提交审核' }}</view>
		</view>
		<!-- 擅长解决弹窗 -->
		<up-popup :show="showGood" @close="closeGood" closeable>
			<view class="isGood flex align-center justify-center">
				<view class="isGood-list flex flex-wrap">
					<view :class="isTroubleSelected(item)?'isGood-list-active':''"
						class="isGood-list-i flex align-center justify-center" v-for="(item,index) in troubleOptions"
						:key="index" @click="toggleTrouble(item)">
						{{item.name}}
					</view>
				</view>
			</view>
		</up-popup>
		<!-- 职称 -->
		<up-popup :show="showProfessional" @close="closeProfessional" closeable>
			<view class="isProfessional flex align-center justify-center">
				<view class="isProfessional-box">
					<view class="isProfessional-box-i" v-for="(item,index) in professionalList" :key="index">
						<view class="isProfessional-box-i-title">
							{{item.title}}
						</view>
						<view class="isProfessional-box-i-list flex flex-wrap">
							<view :class="isTitleSelected(ite)?'isProfessional-box-active':''"
								class="isProfessional-box-i-list-i flex align-center justify-center"
								v-for="(ite,ind) in item.items" :key="ind" @click="toggleTitle(ite)">
								{{ite.name}}
							</view>
						</view>
					</view>
				</view>
			</view>
		</up-popup>
		<!-- 城市选择 -->
		<cityPickerPanel :show="showCityPicker" :cities="cityList" :selected-name="from.cityName"
			:selected-code="from.cityCode" :locate-city-name="from.cityName" :show-locate="false"
			@close="closeCityPicker" @select="pickCity" />
	</view>
</template>
<script setup>
	import {
		reactive,
		ref,
		computed,
		getCurrentInstance
	} from 'vue';
	import {
		onShow
	} from '@dcloudio/uni-app';
	import {
		uploadFilePath
	} from '@/common/upload.js';
	import {
		fetchPractitionerStatus
	} from '@/common/practitioner.js';
	import practitionerVipBoostCard from '@/components/practitionerVipBoostCard/practitionerVipBoostCard.vue';
	import cityPickerPanel from '@/components/cityPickerPanel/cityPickerPanel.vue';
	import {
		withCitySuffix
	} from '@/common/cityLocate.js';
	import {
		AGREEMENT_TYPE,
		agreementTitle,
		fetchAgreementMeta,
		openAgreement
	} from '@/common/agreements.js';

	const {
		proxy
	} = getCurrentInstance();

	const practitionerAgreementName = ref('协议')
	const loadPractitionerAgreement = () => {
		fetchAgreementMeta(proxy.$http, AGREEMENT_TYPE.PRACTITIONER_SERVICE).then((meta) => {
			if (meta && meta.name) practitionerAgreementName.value = meta.name
		})
	}
	const from = reactive({
		avatar: '',
		name: '',
		idCardNumber: '',
		sex: 1,
		workYears: '',
		cityCode: '',
		cityName: '',
		introduction: '',
		idCardFrontUrl: '',
		idCardBackUrl: '',
		graphicPrice: '',
		phonePrice: ''
	});
	const cityList = reactive([]);
	const showCityPicker = ref(false);
	const closeCityPicker = () => {
		showCityPicker.value = false
	}
	/** 仅保留正整数（1～50），过滤小数/符号/字母 */
	const sanitizeWorkYears = (raw) => {
		const digits = String(raw == null ? '' : raw).replace(/\D/g, '')
		if (!digits) return ''
		let n = parseInt(digits, 10)
		if (Number.isNaN(n) || n < 1) return ''
		if (n > 50) n = 50
		return String(n)
	}
	const onWorkYearsInput = () => {
		from.workYears = sanitizeWorkYears(from.workYears)
	}
	const troubleOptions = reactive([]);
	const selectedTroubleIds = reactive([]);
	const selectedTitleCodes = reactive([]);
	const selectedTitleNames = reactive([]);
	const showGood = ref(false);
	const showProfessional = ref(false);
	const professionalList = reactive([]);
	const certificateUrls = reactive([]);
	const agreeChecked = ref(false);
	const submitting = ref(false);
	const auditStatus = ref(0);
	const rejectReason = ref('');

	/** 未申请 / 已拒绝 可编辑；审核中、已通过只读回填 */
	const canEdit = computed(() => auditStatus.value === 0 || auditStatus.value === 3);
	/** 审核中 / 已通过：展示态（非编辑表单） */
	const isViewMode = computed(() => !canEdit.value);
	/** 仅入驻申请/驳回重提时可改报价；通过后只读，需联系管理端调整 */
	const canPriceEdit = computed(() => canEdit.value);
	const sexLabel = computed(() => (from.sex === 2 ? '女' : '男'));
	const pageTitle = computed(() => {
		if (auditStatus.value === 2) return '律师资料';
		if (auditStatus.value === 1) return '入驻审核中';
		return '律师入驻';
	});
	const auditStatusLabel = computed(() => {
		if (auditStatus.value === 1) return '审核中';
		if (auditStatus.value === 2) return '已认证';
		if (auditStatus.value === 3) return '待重新提交';
		return '待完善';
	});
	const auditStatusHeadline = computed(() => {
		if (auditStatus.value === 1) return '资料正在审核';
		if (auditStatus.value === 2) return '入驻审核已通过';
		return '资料需要重新提交';
	});
	const auditStatusDescription = computed(() => {
		if (auditStatus.value === 1) return '平台会尽快完成审核，请耐心等待结果';
		if (auditStatus.value === 2) return '资料与报价均已锁定，如需变更请联系平台管理员';
		return rejectReason.value || '请根据提示完善资料后重新提交审核';
	});
	const syncNavTitle = () => {
		uni.setNavigationBarTitle({
			title: pageTitle.value
		});
	};
	const graphicPriceMin = ref(9.9);
	const graphicPriceMax = ref(999);
	const phonePriceMin = ref(29);
	const phonePriceMax = ref(1999);

	const troubleLabelList = computed(() => {
		return selectedTroubleIds.map(id => {
			const t = troubleOptions.find(o => toTroubleId(o.id) === toTroubleId(id));
			return t ? t.name : '';
		}).filter(Boolean);
	});
	const titleLabelList = computed(() => [...selectedTitleNames]);

	/** 选图取消 / 上传中止，不当作上传失败 */
	const isUploadUserCancel = (err) => {
		const msg = (err && (err.errMsg || err.message || String(err))) || '';
		return /cancel|abort|取消/i.test(msg);
	};

	const toastUploadFail = (err) => {
		if (isUploadUserCancel(err)) return;
		uni.showToast({
			title: '上传失败',
			icon: 'none'
		});
	};

	const uploadImage = () => {
		return new Promise((resolve, reject) => {
			uni.chooseImage({
				count: 1,
				success: (res) => {
					const filePath = res.tempFilePaths && res.tempFilePaths[0];
					if (!filePath) {
						reject({ errMsg: 'chooseImage:fail cancel' });
						return;
					}
					uni.showLoading({
						title: '上传中...'
					});
					uploadFilePath(filePath).then((url) => {
						uni.hideLoading();
						resolve(url);
					}).catch((err) => {
						uni.hideLoading();
						reject(err);
					});
				},
				fail: reject
			});
		});
	};

	const onAvatarClick = () => {
		if (!canEdit.value) return;
		uploadAvatar();
	};

	const uploadAvatar = () => {
		if (!canEdit.value) return;
		uploadImage().then(url => {
			from.avatar = url;
		}).catch(toastUploadFail);
	};

	const uploadIdCard = (side) => {
		if (!canEdit.value) return;
		uploadImage().then(url => {
			if (side === 'front') from.idCardFrontUrl = url;
			else from.idCardBackUrl = url;
		}).catch(toastUploadFail);
	};

	const previewImage = (url, urls = [url]) => {
		if (!url) return;
		uni.previewImage({
			current: url,
			urls: urls.filter(Boolean)
		});
	};

	const onIdCardClick = (side) => {
		if (canEdit.value) {
			uploadIdCard(side);
			return;
		}
		const url = side === 'front' ? from.idCardFrontUrl : from.idCardBackUrl;
		previewImage(url, [from.idCardFrontUrl, from.idCardBackUrl]);
	};

	const uploadCert = () => {
		if (!canEdit.value) return;
		uploadImage().then(url => {
			if (certificateUrls.length < 5) certificateUrls.push(url);
		}).catch(toastUploadFail);
	};

	const removeCert = (index) => {
		certificateUrls.splice(index, 1);
	};

	const previewCertificate = (index) => {
		const urls = certificateUrls.filter(Boolean);
		previewImage(urls[index], urls);
	};

	const loadTroubleList = () => {
		proxy.$http.get('/app/trouble/list').then(res => {
			if (res.code == 0 && Array.isArray(res.data)) {
				troubleOptions.splice(0, troubleOptions.length, ...res.data);
			}
		}).catch(() => {});
	};

	const loadTitleDict = () => {
		proxy.$http.getT('/app/practitioner/titleDict').then(res => {
			if (res.code == 0 && Array.isArray(res.data)) {
				professionalList.splice(0, professionalList.length, ...res.data);
			}
		}).catch(() => {});
	};

	const fillApplyForm = (d) => {
		if (!d) return;
		auditStatus.value = d.auditStatus ?? 0;
		rejectReason.value = d.rejectReason || '';
		if (d.avatar) from.avatar = d.avatar;
		if (d.name) from.name = d.name;
		if (d.idCardNumber) from.idCardNumber = d.idCardNumber;
		if (d.sex === 1 || d.sex === 2) from.sex = d.sex;
		if (d.workYears != null && d.workYears !== '') from.workYears = sanitizeWorkYears(d.workYears);
		if (d.cityCode) from.cityCode = d.cityCode;
		if (d.cityName) from.cityName = withCitySuffix(d.cityName);
		if (d.introduction) from.introduction = d.introduction;
		if (d.idCardFrontUrl) from.idCardFrontUrl = d.idCardFrontUrl;
		if (d.idCardBackUrl) from.idCardBackUrl = d.idCardBackUrl;
		if (d.graphicPrice != null && d.graphicPrice !== '') from.graphicPrice = String(d.graphicPrice);
		if (d.phonePrice != null && d.phonePrice !== '') from.phonePrice = String(d.phonePrice);
		if (d.graphicPriceMin != null) graphicPriceMin.value = Number(d.graphicPriceMin);
		if (d.graphicPriceMax != null) graphicPriceMax.value = Number(d.graphicPriceMax);
		if (d.phonePriceMin != null) phonePriceMin.value = Number(d.phonePriceMin);
		if (d.phonePriceMax != null) phonePriceMax.value = Number(d.phonePriceMax);

		const nextTroubleIds = uniqueTroubleIds(d.troubleIds);
		if (nextTroubleIds.length) {
			selectedTroubleIds.splice(0, selectedTroubleIds.length, ...nextTroubleIds);
		}
		selectedTitleCodes.splice(0, selectedTitleCodes.length, ...(d.titleCodes || []));
		selectedTitleNames.splice(0, selectedTitleNames.length, ...(d.titleNames || []));
		certificateUrls.splice(0, certificateUrls.length, ...(d.certificateUrls || []));

		fetchPractitionerStatus(proxy.$http);
		syncNavTitle();
	};

	/** 拉取已提交入驻资料并回填表单 */
	const loadMyApply = () => {
		return proxy.$http.getT('/app/practitioner/myApply').then(res => {
			if (res.code == 0 && res.data) {
				fillApplyForm(res.data);
				return res.data;
			}
			return null;
		}).catch(() => null);
	};

	/** 用当前登录用户头像预填（与「我的」页同源：/app/base/user/info） */
	const loadUserAvatar = () => {
		return proxy.$http.getT('/app/base/user/info').then(res => {
			if (res.code == 0 && res.data) {
				const av = res.data.avatar || '';
				if (av) {
					uni.setStorageSync('avatar', av);
					if (!from.avatar) from.avatar = av;
				}
				if (!from.name && res.data.userName) {
					from.name = res.data.userName;
				}
			}
		}).catch(() => {});
	};

	onShow(() => {
		syncNavTitle();
		loadPractitionerAgreement();
		loadTroubleList();
		loadTitleDict();
		loadCityList();
		loadMyApply().then((d) => {
			syncNavTitle();
			// 未申请时用用户资料预填头像/姓名
			if (!d || d.auditStatus === 0) {
				if (!from.avatar) {
					const cached = uni.getStorageSync('avatar') || '';
					if (cached) from.avatar = cached;
				}
				if (!from.avatar || !from.name) {
					loadUserAvatar();
				}
			}
		});
	});

	const loadCityList = () => {
		proxy.$http.getT('/app/region/cityList').then(res => {
			if (res.code == 0) {
				const cities = Array.isArray(res.data) ? res.data : (res.data.records || [])
				cityList.splice(0, cityList.length, ...cities)
			}
		}).catch(() => {})
	};
	const openCityPicker = () => {
		showCityPicker.value = true
		if (!cityList.length) loadCityList()
	};
	const pickCity = (c) => {
		from.cityCode = c.cityCode || ''
		from.cityName = withCitySuffix(c.cityName || c.name || '')
		closeCityPicker()
	};

	const closeGood = () => {
		showGood.value = false;
	};
	const closeProfessional = () => {
		showProfessional.value = false;
	};

	const toTroubleId = (id) => {
		const n = Number(id);
		return Number.isFinite(n) ? n : null;
	};

	const uniqueTroubleIds = (ids) => {
		const seen = new Set();
		const result = [];
		(ids || []).forEach((id) => {
			const n = toTroubleId(id);
			if (n == null || seen.has(n)) return;
			seen.add(n);
			result.push(n);
		});
		return result;
	};

	const isTroubleSelected = (item) => selectedTroubleIds.includes(toTroubleId(item && item.id));

	const toggleTrouble = (item) => {
		const id = toTroubleId(item && item.id);
		if (id == null) return;
		const idx = selectedTroubleIds.indexOf(id);
		if (idx >= 0) {
			selectedTroubleIds.splice(idx, 1);
		} else {
			selectedTroubleIds.push(id);
		}
	};

	const removeTrouble = (index) => {
		selectedTroubleIds.splice(index, 1);
	};

	const isTitleSelected = (item) => selectedTitleCodes.includes(item.code);

	const toggleTitle = (item) => {
		const idx = selectedTitleCodes.indexOf(item.code);
		if (idx >= 0) {
			selectedTitleCodes.splice(idx, 1);
			selectedTitleNames.splice(idx, 1);
		} else {
			selectedTitleCodes.push(item.code);
			selectedTitleNames.push(item.name);
		}
	};

	const removeTitle = (index) => {
		selectedTitleCodes.splice(index, 1);
		selectedTitleNames.splice(index, 1);
	};


	const openAgreementPage = () => {
		openAgreement(AGREEMENT_TYPE.PRACTITIONER_SERVICE, practitionerAgreementName.value)
	};

	const submitForm = () => {
		if (submitting.value) return;
		if (!canEdit.value) {
			uni.showToast({
				title: auditStatus.value === 1 ? '审核中，请勿重复提交' : '当前状态不可提交',
				icon: 'none'
			});
			return;
		}
		if (!from.avatar) {
			uni.showToast({
				title: '请上传头像',
				icon: 'none'
			});
			return;
		}
		if (!from.name) {
			uni.showToast({
				title: '请输入真实姓名',
				icon: 'none'
			});
			return;
		}
		if (!from.idCardNumber) {
			uni.showToast({
				title: '请输入身份证号',
				icon: 'none'
			});
			return;
		}
		const workYears = Number(sanitizeWorkYears(from.workYears))
		if (!workYears || workYears < 1) {
			uni.showToast({
				title: '请填写从业年限（正整数，如 8）',
				icon: 'none'
			});
			return;
		}
		if (!from.cityCode || !from.cityName) {
			uni.showToast({
				title: '请选择所在城市',
				icon: 'none'
			});
			return;
		}
		const prices = readQuotedPrices();
		if (!prices) return;
		if (!from.introduction) {
			uni.showToast({
				title: '请填写自我介绍',
				icon: 'none'
			});
			return;
		}
		if (!selectedTroubleIds.length) {
			uni.showToast({
				title: '请选择擅长领域',
				icon: 'none'
			});
			return;
		}
		if (!from.idCardFrontUrl || !from.idCardBackUrl) {
			uni.showToast({
				title: '请上传身份证照片',
				icon: 'none'
			});
			return;
		}
		if (!selectedTitleCodes.length) {
			uni.showToast({
				title: '请选择职称',
				icon: 'none'
			});
			return;
		}
		if (!certificateUrls.length) {
			uni.showToast({
				title: '请上传证书',
				icon: 'none'
			});
			return;
		}
		if (!agreeChecked.value) {
			uni.showToast({
				title: '请先阅读并接受协议',
				icon: 'none'
			});
			return;
		}
		submitting.value = true;
		uni.showLoading({
			title: '提交中'
		});
		proxy.$http.postJson('/app/practitioner/apply', {
			avatar: from.avatar,
			name: from.name,
			idCardNumber: from.idCardNumber,
			sex: from.sex,
			workYears: workYears,
			cityCode: from.cityCode,
			cityName: from.cityName,
			introduction: from.introduction,
			troubleIds: uniqueTroubleIds(selectedTroubleIds),
			idCardFrontUrl: from.idCardFrontUrl,
			idCardBackUrl: from.idCardBackUrl,
			titleCodes: [...selectedTitleCodes],
			titleNames: [...selectedTitleNames],
			certificateUrls: [...certificateUrls],
			agreeFlag: true,
			graphicPrice: prices.graphicPrice,
			phonePrice: prices.phonePrice
		}).then(res => {
			uni.hideLoading();
			submitting.value = false;
			if (res.code == 0) {
				fetchPractitionerStatus(proxy.$http);
				uni.showToast({
					title: '提交成功',
					icon: 'success'
				});
				setTimeout(() => {
					uni.switchTab({
						url: '/pages/my/my'
					});
				}, 800);
			} else {
				uni.showToast({
					title: res.msg || '提交失败',
					icon: 'none'
				});
			}
		}).catch(() => {
			uni.hideLoading();
			submitting.value = false;
			uni.showToast({
				title: '提交失败',
				icon: 'none'
			});
		});
	};

	const parsePrice = (val) => {
		if (val === '' || val == null) return null;
		const n = Number(val);
		return Number.isFinite(n) ? n : null;
	};

	const readQuotedPrices = () => {
		const graphicPrice = parsePrice(from.graphicPrice);
		const phonePrice = parsePrice(from.phonePrice);
		if (graphicPrice == null) {
			uni.showToast({
				title: '请填写图文咨询价格',
				icon: 'none'
			});
			return null;
		}
		if (graphicPrice < graphicPriceMin.value || graphicPrice > graphicPriceMax.value) {
			uni.showToast({
				title: '图文价格须在 ' + graphicPriceMin.value + '～' + graphicPriceMax.value + ' 元之间',
				icon: 'none'
			});
			return null;
		}
		if (phonePrice == null) {
			uni.showToast({
				title: '请填写电话咨询价格',
				icon: 'none'
			});
			return null;
		}
		if (phonePrice < phonePriceMin.value || phonePrice > phonePriceMax.value) {
			uni.showToast({
				title: '电话价格须在 ' + phonePriceMin.value + '～' + phonePriceMax.value + ' 元之间',
				icon: 'none'
			});
			return null;
		}
		return {
			graphicPrice,
			phonePrice
		};
	};

	const savePrice = () => {
		if (submitting.value) return;
		if (auditStatus.value !== 2) return;
		const prices = readQuotedPrices();
		if (!prices) return;
		submitting.value = true;
		uni.showLoading({
			title: '保存中'
		});
		proxy.$http.postJson('/app/practitioner/updatePrice', prices).then(res => {
			uni.hideLoading();
			submitting.value = false;
			if (res.code == 0) {
				uni.showToast({
					title: '报价已保存',
					icon: 'success'
				});
			} else {
				uni.showToast({
					title: res.msg || '保存失败',
					icon: 'none'
				});
			}
		}).catch(() => {
			uni.hideLoading();
			submitting.value = false;
			uni.showToast({
				title: '保存失败',
				icon: 'none'
			});
		});
	};
</script>

<style lang="scss" scoped>
	.auditBanner {
		margin: 20rpx 32rpx 0;
		padding: 20rpx 24rpx;
		border-radius: 12rpx;
		font-size: 26rpx;
		line-height: 1.5;
	}

	.auditBanner-pending {
		background: #FFF7E6;
		color: #D48806;
	}

	.auditBanner-ok {
		background: #F6FFED;
		color: #389E0D;
	}

	.lockHint {
		margin: 16rpx 32rpx 0;
		padding: 0 8rpx;
		font-size: 24rpx;
		line-height: 1.5;
		color: #8C8C8C;
	}

	.auditBanner-reject {
		background: #FFF1F0;
		color: #CF1322;
	}

	.topUserInfo {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.topUserInfo-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			background-color: #ffffff;
			border-radius: 24rpx;
			padding: 30rpx;
		}

		.topUserInfo-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;
		}

		.priceHint {
			margin-top: 12rpx;
			font-size: 24rpx;
			color: #999999;
			line-height: 1.5;
		}

		.topUserInfo-box-i {
			padding: 20rpx 0;
			border-bottom: 1px solid #F0F0F0;

			.topUserInfo-box-i-l {
				width: 180rpx;
				flex-shrink: 0;
				margin-right: 24rpx;
				font-size: 32rpx;
				font-weight: 500;
				color: #333333;

				text {
					color: #FF0000;
					font-size: 28rpx;
				}
			}

			.topUserInfo-box-i-content {
				flex: 1;
				min-width: 0;

				::v-deep .u-input {
					flex: 1;
					padding: 0 !important;
				}

				::v-deep .u-input__content__field-wrapper__field {
					font-size: 30rpx;
					color: #333333;
				}
			}

			.fieldValueRow {
				flex: 1;
				min-width: 0;
				justify-content: flex-end;
			}

			.fieldValue {
				font-size: 30rpx;
				color: #333333;
				text-align: right;
				line-height: 1.4;
				word-break: break-all;
			}

			.fieldUnit {
				flex-shrink: 0;
				margin-left: 12rpx;
				font-size: 30rpx;
				color: #666666;
			}

			.topUserInfo-box-i-img {
				flex-direction: column;

				.topUserInfo-box-i-img-avatar {
					width: 80rpx;
					height: 80rpx;
					border-radius: 50%;
					background-color: #F5F5F5;
				}

				text {
					font-size: 24rpx;
					color: #666666;
					margin-top: 4rpx;
				}

				.avatarCertified {
					color: #389E0D;
				}
			}
		}
	}

	.peopleUserInfo {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.peopleUserInfo-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			background-color: #ffffff;
			padding: 30rpx;
			border-radius: 24rpx;
		}

		.peopleUserInfo-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;
		}

		.peopleUserInfo-box-name {
			color: #333333;
			font-size: 28rpx;
			margin-top: 40rpx;

			text:nth-of-type(1) {
				color: #FF0000;
			}

			text:nth-of-type(2) {
				color: #999999;
				font-size: 24rpx;
				margin-left: 10rpx;
			}
		}

		.peopleUserInfo-box-text {
			margin-top: 20rpx;
			background-color: #EAF3F8;
			border-radius: 24rpx;

			::v-deep .u-textarea {
				background-color: #EAF3F8 !important;
			}

			::v-deep .u-textarea__count {
				background-color: #EAF3F8 !important;
			}
		}

		.peopleUserInfo-box-text-readonly {
			padding: 24rpx;
			font-size: 28rpx;
			line-height: 1.6;
			color: #333333;
			white-space: pre-wrap;
			word-break: break-word;
		}

		.emptyHint {
			margin-top: 16rpx;
			font-size: 26rpx;
			color: #BFBFBF;
		}

		.peopleUserInfo-box-list {
			.peopleUserInfo-box-list-i {
				min-width: 180rpx;
				height: 78rpx;
				background: #EAF3F8;
				border-radius: 10rpx;
				margin-right: 20rpx;
				margin-top: 20rpx;
				color: #2F6F9E;
				font-size: 26rpx;
				position: relative;

				.peopleUserInfo-box-list-iclose {
					position: absolute;
					top: -5rpx;
					right: -5rpx;
				}
			}
		}

		.peopleUserInfo-box-idCard {
			.peopleUserInfo-box-idCard-i {
				width: 306rpx;

				image {
					width: 306rpx;
					height: 234rpx;
					border-radius: 12rpx 12rpx 0 0;
				}

				.peopleUserInfo-box-idCard-i-txt {
					width: 100%;
					height: 46rpx;
					background-color: #2F6F9E;
					border-radius: 0 0 12rpx 12rpx;
					display: flex;
					align-items: center;
					justify-content: center;
					color: #FFFFFF;
					font-size: 24rpx;
					font-weight: 500;
				}
			}
		}
	}

	.isGood {
		width: 100%;
		height: auto;
		padding: 40rpx 0;

		.isGood-list {
			width: 686rpx;
			height: 100%;
		}

		.isGood-list-active {
			background-color: #2F6F9E !important;
			color: #ffffff !important;
		}

		.isGood-list-i {
			min-width: 144rpx;
			height: 60rpx;
			background: #EAF3F8;
			border-radius: 12rpx;
			font-size: 26rpx;
			color: #666666;
			margin-right: 20rpx;
			margin-top: 20rpx;
		}
	}

	.isProfessional {
		width: 100%;
		height: auto;
		padding: 40rpx 0;

		.isProfessional-box {
			width: 686rpx;
			height: 100%;
		}

		.isProfessional-box-active {
			background-color: #2F6F9E !important;
			color: #ffffff !important;
		}

		.isProfessional-box-i {
			margin-top: 20rpx;

			.isProfessional-box-i-title {
				color: #333333;
				font-size: 30rpx;
				font-weight: bold;
			}
		}

		.isProfessional-box-i-list {
			.isProfessional-box-i-list-i {
				padding: 0 10rpx;
				height: 60rpx;
				background: #EAF3F8;
				border-radius: 12rpx;
				font-size: 26rpx;
				color: #666666;
				margin-right: 20rpx;
				margin-top: 20rpx;
			}
		}


	}

	.peopleUserInfo-box-uploud {
		.peopleUserInfo-box-uploud-i {
			width: 180rpx;
			height: 180rpx;
			background-color: #EAF3F8;
			border-radius: 18rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			flex-direction: column;
			color: #999999;
			font-size: 24rpx;
			margin-top: 20rpx;
			margin-right: 20rpx;
			position: relative;

			image {
				width: 100%;
				height: 100%;
				border-radius: 18rpx;
			}

			text {
				margin-top: 10rpx;
			}

			.peopleUserInfo-box-uploud-i-close {
				position: absolute;
				top: -5rpx;
				right: -5rpx;
			}
		}
	}

	.peopleUserInfo-box-tips {
		color: #2F6F9E;
		font-size: 24rpx;
		margin-top: 20rpx;

		// .peopleUserInfo-box-tips-title {}

		.peopleUserInfo-box-tips-contont {
			margin-top: 4rpx;
		}
	}

	.xieyi {
		width: 100%;
		height: auto;
		margin-top: 40rpx;

		.xieyi-box {
			width: 686rpx;
			height: 100%;
			color: #666666;
			font-size: 24rpx;

			text {
				color: #2F6F9E;
			}
		}
	}

	.bottomBtn {
		width: 100%;
		height: auto;
		margin-top: 20rpx;
		padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;

		.bottomBtn-box {
			width: 686rpx;
			height: 88rpx;
			background: #2F6F9E;
			border-radius: 44rpx;
			font-weight: bold;
			font-size: 28rpx;
			color: #FFFFFF;
		}
	}

	.placeholder {
		color: #AAAAAA !important;
	}
</style>

<style lang="scss" scoped>
	.setting-page {
		min-height: 100vh;
		padding: 24rpx 32rpx calc(32rpx + env(safe-area-inset-bottom));
		background: #EAF3F8;
		color: #1E2C43;
	}

	.pageHeader {
		padding: 4rpx 4rpx 2rpx;
	}

	.pageHeader-top {
		min-height: 68rpx;
	}

	.pageHeading,
	.profileIdentity,
	.sectionHeader > view:first-child,
	.auditPanel-content {
		min-width: 0;
	}

	.pageEyebrow,
	.sectionEyebrow {
		display: block;
		color: #7D8BA1;
		font-size: 22rpx;
		line-height: 1.4;
	}

	.pageTitle {
		display: block;
		margin-top: 4rpx;
		color: #172033;
		font-size: 40rpx;
		font-weight: 700;
		line-height: 1.25;
	}

	.pageLead {
		display: block;
		margin-top: 10rpx;
		color: #6D7A90;
		font-size: 24rpx;
		line-height: 1.5;
	}

	.statusBadge {
		display: flex;
		align-items: center;
		flex-shrink: 0;
		padding: 10rpx 16rpx;
		border-radius: 8rpx;
		font-size: 22rpx;
		font-weight: 600;
	}

	.statusBadge-dot {
		width: 10rpx;
		height: 10rpx;
		margin-right: 8rpx;
		border-radius: 50%;
		background: currentColor;
	}

	.statusBadge-0 {
		background: #EAF3F8;
		color: #2F6F9E;
	}

	.statusBadge-1 {
		background: #FFF6E5;
		color: #A86A18;
	}

	.statusBadge-2 {
		background: #EAF8F0;
		color: #2E9B61;
	}

	.statusBadge-3 {
		background: #FFF0F0;
		color: #C65050;
	}

	.auditPanel {
		display: flex;
		align-items: center;
		margin-top: 20rpx;
		padding: 20rpx 24rpx;
		border: 1px solid transparent;
		border-radius: 12rpx;
	}

	.auditPanel-icon {
		width: 44rpx;
		height: 44rpx;
		flex-shrink: 0;
		margin-right: 16rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, .72);
	}

	.auditPanel-content {
		flex: 1;
	}

	.auditPanel-title,
	.auditPanel-desc {
		display: block;
	}

	.auditPanel-title {
		font-size: 27rpx;
		font-weight: 600;
		line-height: 1.4;
	}

	.auditPanel-desc {
		margin-top: 4rpx;
		font-size: 23rpx;
		line-height: 1.5;
	}

	.auditPanel-1 {
		border-color: #F3D9A4;
		background: #FFF9ED;
		color: #9B671F;
	}

	.auditPanel-2 {
		border-color: #BCE5CB;
		background: #F1FBF5;
		color: #2E7F52;
	}

	.auditPanel-3 {
		border-color: #F2C7C7;
		background: #FFF5F5;
		color: #B24B4B;
	}

	.profileCard,
	.sectionCard {
		margin-top: 20rpx;
		padding: 30rpx;
		border: 1px solid #E8EEF7;
		border-radius: 12rpx;
		background: #FFFFFF;
		box-shadow: 0 8rpx 24rpx rgba(40, 76, 128, .04);
	}

	.sectionEyebrow {
		margin-bottom: 18rpx;
		color: #2F6F9E;
		font-weight: 600;
	}

	.profileMain {
		min-width: 0;
	}

	.profileAvatar {
		position: relative;
		width: 132rpx;
		height: 132rpx;
		flex-shrink: 0;
		overflow: hidden;
		border: 4rpx solid #EAF3F8;
		border-radius: 50%;
		background: #F3F7FC;
	}

	.profileAvatar image {
		width: 100%;
		height: 100%;
		border-radius: 50%;
	}

	.profileAvatar-editable {
		border-color: #BFD9FF;
	}

	.avatarEditBadge {
		position: absolute;
		right: 2rpx;
		bottom: 2rpx;
		width: 34rpx;
		height: 34rpx;
		border: 2rpx solid #FFFFFF;
		border-radius: 50%;
		background: #2F6F9E;
	}

	.profileIdentity {
		flex: 1;
		margin-left: 22rpx;
	}

	.profileNameLine {
		min-width: 0;
	}

	.profileName {
		max-width: 250rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #172033;
		font-size: 38rpx;
		font-weight: 700;
	}

	.certifiedMark {
		flex-shrink: 0;
		margin-left: 12rpx;
		color: #2E9B61;
		font-size: 21rpx;
	}

	.certifiedMark text {
		margin-left: 4rpx;
	}

	.profileTitle {
		display: block;
		margin-top: 8rpx;
		color: #5F6E84;
		font-size: 25rpx;
		line-height: 1.5;
		word-break: break-all;
	}

	.profileMeta {
		margin-top: 8rpx;
		color: #7D8BA1;
		font-size: 23rpx;
	}

	.profileMeta text {
		margin-left: 5rpx;
	}

	.profileEditHint {
		margin-top: 8rpx;
		color: #2F6F9E;
		font-size: 21rpx;
	}

	.profileTags {
		margin-top: 20rpx;
		padding-top: 20rpx;
		border-top: 1px solid #EAF3F8;
	}

	.profileTag,
	.skillTag {
		max-width: 100%;
		margin: 0 12rpx 10rpx 0;
		padding: 8rpx 14rpx;
		border-radius: 6rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 22rpx;
		line-height: 1.35;
	}

	.sectionHeader {
		min-width: 0;
		padding-bottom: 22rpx;
		border-bottom: 1px solid #EAF3F8;
	}

	.sectionTitle,
	.sectionDesc {
		display: block;
	}

	.sectionTitle {
		color: #172033;
		font-size: 31rpx;
		font-weight: 700;
		line-height: 1.35;
	}

	.sectionDesc {
		margin-top: 5rpx;
		color: #8A96A8;
		font-size: 22rpx;
		line-height: 1.4;
	}

	.infoRows {
		margin-top: 2rpx;
	}

	.infoRow {
		min-height: 86rpx;
		border-bottom: 1px solid #EAF3F8;
	}

	.infoRow-last {
		border-bottom: none;
	}

	.avatarInfoRow {
		min-height: 112rpx;
	}

	.infoLabel {
		width: 170rpx;
		flex-shrink: 0;
		color: #536176;
		font-size: 27rpx;
	}

	.requiredMark {
		margin-right: 4rpx;
		color: #E45858;
	}

	.infoValue {
		flex: 1;
		min-width: 0;
		text-align: right;
	}

	.avatarValue {
		justify-content: flex-end;
	}

	.avatarAction {
		margin-right: 14rpx;
		color: #2F6F9E;
		font-size: 23rpx;
	}

	.basicAvatar {
		width: 72rpx;
		height: 72rpx;
		flex-shrink: 0;
		border: 2rpx solid #E0EAF7;
		border-radius: 50%;
		background: #F3F7FC;
	}

	.workYearsValue {
		justify-content: flex-end;
	}

	.infoValue ::v-deep .u-input {
		flex: 1;
		padding: 0 !important;
		text-align: right;
	}

	.infoValue ::v-deep .u-input__content__field-wrapper__field {
		font-size: 27rpx;
		color: #1E2C43;
		text-align: right;
	}

	.fieldValueRow {
		width: 100%;
		justify-content: flex-end;
		min-width: 0;
	}

	.cityValueRow .u-icon {
		margin-left: 8rpx;
	}

	.fieldValue {
		max-width: 100%;
		color: #1E2C43;
		font-size: 27rpx;
		line-height: 1.4;
		word-break: break-all;
	}

	.fieldUnit {
		flex-shrink: 0;
		margin-left: 8rpx;
		color: #6D7A90;
		font-size: 26rpx;
	}

	.sexRadio {
		width: 100%;
		justify-content: flex-end;
	}

	.priceGrid {
		display: flex;
		gap: 16rpx;
		margin-top: 24rpx;
	}

	.priceItem {
		min-width: 0;
		flex: 1;
		padding: 20rpx;
		border: 1px solid #E2ECFB;
		border-radius: 10rpx;
		background: #F7FAFF;
	}

	.priceItem-head {
		color: #536176;
		font-size: 24rpx;
		font-weight: 600;
		white-space: nowrap;
	}

	.priceIcon {
		width: 42rpx;
		height: 42rpx;
		margin-right: 10rpx;
		border-radius: 8rpx;
		background: #E6F0FF;
	}

	.priceIcon image {
		width: 26rpx;
		height: 26rpx;
	}

	.priceIcon-phone {
		background: #E8F7F1;
	}

	.priceValue,
	.priceEditor {
		margin-top: 20rpx;
		color: #172033;
		font-size: 37rpx;
		font-weight: 700;
		line-height: 1.25;
	}

	.priceSymbol {
		margin-right: 4rpx;
		color: #2F6F9E;
		font-size: 24rpx;
		font-weight: 600;
	}

	.priceUnit {
		margin-left: 4rpx;
		color: #7D8BA1;
		font-size: 22rpx;
		font-weight: 400;
	}

	.priceEditor ::v-deep .u-input {
		flex: 1;
		padding: 0 !important;
	}

	.priceEditor ::v-deep .u-input__content__field-wrapper__field {
		font-size: 34rpx;
		font-weight: 700;
		color: #172033;
	}

	.priceHint {
		margin-top: 18rpx;
		color: #7D8BA1;
		font-size: 22rpx;
		line-height: 1.5;
	}

	.priceHint text {
		margin-left: 6rpx;
	}

	.fieldBlock {
		padding: 26rpx 0;
		border-bottom: 1px solid #EAF3F8;
	}

	.fieldBlock-last {
		padding-bottom: 0;
		border-bottom: none;
	}

	.fieldBlock-title {
		color: #536176;
		font-size: 27rpx;
		line-height: 1.4;
	}

	.fieldBlock-note {
		margin-left: 10rpx;
		color: #9AA6B8;
		font-size: 21rpx;
		font-weight: 400;
	}

	.introReadonly,
	.introEditor {
		margin-top: 16rpx;
		border-radius: 10rpx;
		background: #EAF3F8;
	}

	.introReadonly {
		padding: 22rpx;
		color: #4D5A70;
		font-size: 26rpx;
		line-height: 1.75;
		white-space: pre-wrap;
		word-break: break-word;
	}

	.introEditor ::v-deep .u-textarea,
	.introEditor ::v-deep .u-textarea__count {
		background: #EAF3F8 !important;
	}

	.tagList {
		margin-top: 16rpx;
	}

	.skillTag {
		margin-bottom: 12rpx;
		background: #EAF3F8;
		color: #2F6F9E;
	}

	.tagRemove {
		margin-left: 8rpx;
	}

	.addTag {
		min-height: 50rpx;
		margin: 0 12rpx 12rpx 0;
		padding: 0 14rpx;
		border: 1px dashed #AFCFFF;
		border-radius: 6rpx;
		color: #2F6F9E;
		font-size: 22rpx;
	}

	.addTag text {
		margin-left: 4rpx;
	}

	.emptyHint {
		color: #AEB8C6;
		font-size: 24rpx;
	}

	.materialGrid {
		display: flex;
		gap: 16rpx;
		margin-top: 16rpx;
	}

	.materialTile {
		min-width: 0;
		flex: 1;
		overflow: hidden;
		border: 1px solid #E0E9F5;
		border-radius: 10rpx;
		background: #EAF3F8;
	}

	.materialTile image {
		display: block;
		width: 100%;
		height: 190rpx;
	}

	.materialTile-label {
		min-height: 54rpx;
		padding: 0 14rpx;
		color: #536176;
		font-size: 22rpx;
	}

	.certificateGrid {
		gap: 14rpx;
		margin-top: 16rpx;
	}

	.certificateTile {
		position: relative;
		width: calc((100% - 28rpx) / 3);
		height: 184rpx;
		overflow: hidden;
		border: 1px solid #E0E9F5;
		border-radius: 10rpx;
		background: #EAF3F8;
	}

	.certificateTile image {
		width: 100%;
		height: 100%;
	}

	.certificateUpload {
		flex-direction: column;
		border: 1px dashed #AFCFFF;
		color: #2F6F9E;
		font-size: 22rpx;
	}

	.certificateUpload text {
		margin-top: 8rpx;
	}

	.certificateRemove {
		position: absolute;
		top: 8rpx;
		right: 8rpx;
		width: 30rpx;
		height: 30rpx;
		border-radius: 50%;
		background: rgba(23, 32, 51, .68);
	}

	.certificatePreview {
		position: absolute;
		right: 0;
		bottom: 0;
		left: 0;
		padding: 8rpx 0;
		background: rgba(23, 32, 51, .58);
		color: #FFFFFF;
		font-size: 20rpx;
	}

	.certificatePreview text {
		margin-left: 4rpx;
	}

	.materialTip {
		margin-top: 18rpx;
		color: #2F6F9E;
		font-size: 22rpx;
		line-height: 1.5;
	}

	.materialTip text {
		flex: 1;
		margin-left: 6rpx;
	}

	.agreementBar {
		margin-top: 24rpx;
		color: #6D7A90;
		font-size: 23rpx;
	}

	.agreementText text {
		margin-left: 4rpx;
		color: #2F6F9E;
	}

	.agreementLink {
		margin-top: 24rpx;
		color: #2F6F9E;
		font-size: 23rpx;
	}

	.agreementLink .u-icon {
		margin-left: 4rpx;
	}

	.bottomBtn {
		padding: 24rpx 0 0;
	}

	.bottomBtn-box {
		width: 100%;
		height: 88rpx;
		border-radius: 12rpx;
		background: #2F6F9E;
		box-shadow: 0 8rpx 18rpx rgba(47, 111, 158, .2);
		color: #FFFFFF;
		font-size: 28rpx;
		font-weight: 600;
	}

	.placeholder {
		color: #AEB8C6 !important;
	}

	@media screen and (min-width: 768px) {
		.setting-page {
			max-width: 750px;
			margin: 0 auto;
		}
	}
</style>
