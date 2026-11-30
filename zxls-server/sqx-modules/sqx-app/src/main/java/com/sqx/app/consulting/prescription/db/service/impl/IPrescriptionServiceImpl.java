package com.sqx.app.consulting.prescription.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.prescription.db.mapper.PrescriptionMapper;
import com.sqx.app.consulting.prescription.db.service.IPrescriptionService;
import com.sqx.app.consulting.prescription.domain.entity.Prescription;
import org.springframework.stereotype.Service;

/**
 * 处方 服务实现类
 */
@Service
public class IPrescriptionServiceImpl extends ServiceImpl<PrescriptionMapper, Prescription> implements IPrescriptionService {
}
