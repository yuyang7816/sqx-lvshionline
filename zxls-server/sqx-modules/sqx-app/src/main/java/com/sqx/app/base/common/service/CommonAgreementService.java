package com.sqx.app.base.common.service;

import com.sqx.app.base.common.domain.vo.AboutVo;
import com.sqx.app.base.common.domain.vo.AgreementVo;
import com.sqx.app.base.common.domain.vo.VipAssetVo;

import java.util.List;

/**
 * 协议/通用内容服务（内容来自 sys_config）
 */
public interface CommonAgreementService {

    AgreementVo getByType(String type);

    /** 协议列表（标题+type，不含正文） */
    List<AgreementVo> listAgreements();

    AboutVo getAbout();

    /** 会员品牌图（皇冠/角标/卡片背景） */
    VipAssetVo getVipAssets();

    /** 邀请好友封面图 URL（sys_config.invite_friends_cover） */
    String getInviteFriendsCoverUrl();
}
