package com.sqx.app.base.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.common.domain.vo.AboutVo;
import com.sqx.app.base.common.domain.vo.AgreementVo;
import com.sqx.app.base.common.domain.vo.VipAssetVo;
import com.sqx.app.base.common.service.CommonAgreementService;
import com.sqx.app.base.common.support.AgreementKeys;
import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.entity.SysDictEntity;
import com.sqx.system.db.service.ISysConfigService;
import com.sqx.system.db.service.ISysDictService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 协议内容：仅从 sys_config 读取（remark=标题，param_value=富文本）；
 * 兼容历史 sys_dict.id；不再使用代码内写死文案。
 */
@Service
public class CommonAgreementServiceImpl implements CommonAgreementService {

    @Resource
    private ISysDictService iSysDictService;
    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public AgreementVo getByType(String type) {
        if (StringUtils.isBlank(type)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        String key = AgreementKeys.resolveKey(type.trim());
        SysConfigEntity config = iSysConfigService.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, key)
                .last("LIMIT 1"));
        if (config != null && StringUtils.isNotBlank(config.getParamValue())) {
            return toVo(key, config);
        }

        // 数字 type：兼容历史 sys_dict.id
        if (StringUtils.isNumeric(type)) {
            Long dictId = Long.valueOf(type);
            SysDictEntity dict = iSysDictService.getById(dictId);
            if (dict != null && StringUtils.isNotBlank(dict.getValue())) {
                AgreementVo vo = new AgreementVo();
                vo.setType(type);
                vo.setValue(dict.getValue());
                vo.setName(dict.getName());
                return vo;
            }
        }

        throw new BizException(AppError.AGREEMENT_NOT_FOUND);
    }

    @Override
    public List<AgreementVo> listAgreements() {
        List<SysConfigEntity> list = iSysConfigService.list(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamType, AgreementKeys.PARAM_TYPE)
                .ne(SysConfigEntity::getParamKey, AgreementKeys.ABOUT_KEY)
                .orderByAsc(SysConfigEntity::getId));
        List<AgreementVo> result = new ArrayList<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (SysConfigEntity config : list) {
            if (config == null || StringUtils.isBlank(config.getParamKey())) {
                continue;
            }
            AgreementVo vo = new AgreementVo();
            vo.setType(config.getParamKey());
            vo.setName(StringUtils.defaultIfBlank(config.getRemark(), config.getParamKey()));
            // 列表不返回正文，减小包体
            vo.setValue(null);
            result.add(vo);
        }
        return result;
    }

    @Override
    public AboutVo getAbout() {
        AboutVo vo = new AboutVo();
        SysConfigEntity config = iSysConfigService.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, AgreementKeys.ABOUT_KEY)
                .last("LIMIT 1"));
        if (config != null && StringUtils.isNotBlank(config.getParamValue())) {
            vo.setContent(config.getParamValue());
            return vo;
        }
        throw new BizException(AppError.AGREEMENT_NOT_FOUND);
    }

    @Override
    public VipAssetVo getVipAssets() {
        VipAssetVo vo = new VipAssetVo();
        vo.setBrandIcon(readConfigValue(SysConfigConstant.VipAsset.BRAND_ICON));
        vo.setBadgeIcon(readConfigValue(SysConfigConstant.VipAsset.BADGE_ICON));
        vo.setCardBg(readConfigValue(SysConfigConstant.VipAsset.CARD_BG));
        return vo;
    }

    @Override
    public String getInviteFriendsCoverUrl() {
        return readConfigValue(SysConfigConstant.InviteAsset.FRIENDS_COVER);
    }

    private String readConfigValue(String paramKey) {
        SysConfigEntity config = iSysConfigService.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, paramKey)
                .last("LIMIT 1"));
        if (config == null || StringUtils.isBlank(config.getParamValue())) {
            return "";
        }
        return config.getParamValue().trim();
    }

    private static AgreementVo toVo(String key, SysConfigEntity config) {
        AgreementVo vo = new AgreementVo();
        vo.setType(key);
        vo.setValue(config.getParamValue());
        vo.setName(StringUtils.defaultIfBlank(config.getRemark(), "协议"));
        return vo;
    }
}
