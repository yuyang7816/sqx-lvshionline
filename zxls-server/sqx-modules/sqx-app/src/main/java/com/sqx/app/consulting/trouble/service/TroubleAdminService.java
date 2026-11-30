package com.sqx.app.consulting.trouble.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.trouble.domain.bo.TroubleInfoBo;
import com.sqx.app.consulting.trouble.domain.bo.TroublePageBo;
import com.sqx.app.consulting.trouble.domain.bo.TroubleSaveBo;
import com.sqx.app.consulting.trouble.domain.bo.TroubleUpdateBo;
import com.sqx.app.consulting.trouble.domain.vo.TroubleVo;

/**
 * 管理端法律分类服务（§6）
 */
public interface TroubleAdminService {

    IPage<TroubleVo> page(TroublePageBo bo);

    TroubleVo info(TroubleInfoBo bo);

    void save(TroubleSaveBo bo);

    void update(TroubleUpdateBo bo);

    void delete(TroubleInfoBo bo);
}
