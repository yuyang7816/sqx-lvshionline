package com.sqx.app.wallet.wallet.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 用户钱包主表 Mapper 接口
 */
public interface UserWalletMapper extends BaseMapper<UserWallet> {

    /** 增加消费零钱 */
    int incr(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /** 扣减消费零钱 */
    int decr(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /** 增加律师收益 */
    int incrIncome(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /** 扣减律师收益 */
    int decrIncome(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}
