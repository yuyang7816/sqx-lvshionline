package com.sqx.app.base.pay.record.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.base.pay.record.db.mapper.PayRecordMapper;
import com.sqx.app.base.pay.record.db.service.IPayRecordService;
import com.sqx.app.base.pay.record.domain.entity.PayRecord;
import org.springframework.stereotype.Service;

@Service
public class IPayRecordServiceImpl extends ServiceImpl<PayRecordMapper, PayRecord> implements IPayRecordService {
}
