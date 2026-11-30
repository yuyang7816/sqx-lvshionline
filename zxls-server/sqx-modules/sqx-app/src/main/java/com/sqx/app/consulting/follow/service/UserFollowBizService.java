package com.sqx.app.consulting.follow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.follow.domain.bo.FollowSaveFollowBo;
import com.sqx.app.consulting.follow.domain.bo.MyFollowListBo;
import com.sqx.app.consulting.follow.domain.bo.PractitionerFansPageBo;
import com.sqx.app.consulting.follow.domain.bo.UserFollowSaveBo;
import com.sqx.app.consulting.follow.domain.vo.MyFollowListVo;
import com.sqx.app.consulting.follow.domain.vo.PractitionerFanVo;
import com.sqx.app.consulting.follow.domain.vo.UserFollowToggleVo;

/**
 * 关注/粉丝业务服务（§4.4）
 */
public interface UserFollowBizService {

    /**
     * 切换关注（详情页 practitionerId / targetUserId）
     */
    UserFollowToggleVo toggleFollow(UserFollowSaveBo bo, Long userId);

    /**
     * 切换关注（会话页 byUserId，与 toggleFollow 等价）
     */
    UserFollowToggleVo toggleFollowByUserId(FollowSaveFollowBo bo, Long userId);

    /**
     * 我的关注列表
     */
    IPage<MyFollowListVo> myFollowList(MyFollowListBo bo, Long userId);

    /**
     * 律师我的粉丝列表
     */
    IPage<PractitionerFanVo> fansPage(PractitionerFansPageBo bo, Long userId);
}
