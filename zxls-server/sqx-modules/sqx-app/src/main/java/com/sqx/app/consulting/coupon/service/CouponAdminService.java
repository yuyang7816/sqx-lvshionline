package com.sqx.app.consulting.coupon.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.coupon.domain.bo.CouponBatchGrantBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponGrantBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateInfoBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplatePageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateSaveBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateUpdateBo;
import com.sqx.app.consulting.coupon.domain.vo.CouponBatchGrantVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponGrantVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponUserAdminVo;
import com.sqx.app.consulting.coupon.domain.bo.CouponUserAdminPageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponUserVoidBo;

/**
 * 管理端优惠券服务（§6）
 */
public interface CouponAdminService {

    IPage<CouponTemplateVo> page(CouponTemplatePageBo bo);

    CouponTemplateVo info(CouponTemplateInfoBo bo);

    void save(CouponTemplateSaveBo bo);

    void update(CouponTemplateUpdateBo bo);

    void delete(CouponTemplateInfoBo bo);

    CouponGrantVo grant(CouponGrantBo bo);

    CouponBatchGrantVo batchGrant(CouponBatchGrantBo bo);

    IPage<CouponUserAdminVo> userCouponPage(CouponUserAdminPageBo bo);

    void voidUserCoupon(CouponUserVoidBo bo);
}
