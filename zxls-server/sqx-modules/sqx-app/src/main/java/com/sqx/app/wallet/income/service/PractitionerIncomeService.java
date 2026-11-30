package com.sqx.app.wallet.income.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.wallet.income.domain.bo.PractitionerIncomePageBo;
import com.sqx.app.wallet.income.domain.vo.PractitionerIncomeVo;

/**
 * 律师订单收入明细
 */
public interface PractitionerIncomeService {

    IPage<PractitionerIncomeVo> page(PractitionerIncomePageBo bo, Long userId);
}
