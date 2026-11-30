package com.sqx.app.consulting.prescription.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.chat.db.service.IChatMessageService;
import com.sqx.app.consulting.chat.db.service.IChatSessionService;
import com.sqx.app.consulting.chat.domain.entity.ChatMessage;
import com.sqx.app.consulting.chat.domain.entity.ChatSession;
import com.sqx.app.consulting.chat.domain.vo.ChatMessageVo;
import com.sqx.app.consulting.chat.support.ChatPushService;
import com.sqx.app.consulting.chat.support.ChatSupport;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.MessageType;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.prescription.db.service.IPrescriptionService;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionMedicineBo;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionSaveBo;
import com.sqx.app.consulting.prescription.domain.entity.Prescription;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionInfoVo;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionMedicineVo;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionSaveVo;
import com.sqx.app.consulting.prescription.service.PrescriptionBizService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 开处方业务实现（§4.12）
 */
@Service
public class PrescriptionBizServiceImpl implements PrescriptionBizService {

    private static final String PRESCRIPTION_MSG_PREFIX = "处方：";

    @Resource
    private IPrescriptionService iPrescriptionService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IConsultingProfileService iConsultingProfileService;
    @Resource
    private IChatSessionService iChatSessionService;
    @Resource
    private IChatMessageService iChatMessageService;
    @Resource
    private IUserService iUserService;
    @Resource
    private ChatPushService chatPushService;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrescriptionSaveVo save(PrescriptionSaveBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        validateSaveBo(bo);

        Indent indent = iIndentService.getById(bo.getOrderId());
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(indent.getPractitionerId(), practitioner.getId())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!OrderStatus.CONSULTING.getCode().equals(indent.getOrderStatus())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }

        long exists = iPrescriptionService.count(new QueryWrapper<Prescription>().lambda()
                .eq(Prescription::getOrderId, indent.getId()));
        if (exists > 0) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }

        List<PrescriptionMedicineBo> medicines = normalizeMedicines(bo.getMedicines());
        String medicinesJson = writeMedicinesJson(medicines);

        Prescription prescription = new Prescription();
        prescription.setOrderId(indent.getId());
        prescription.setPractitionerId(practitioner.getId());
        prescription.setDiagnosis(bo.getDiagnosis().trim());
        prescription.setMedicinesJson(medicinesJson);
        iPrescriptionService.save(prescription);

        PrescriptionInfoVo infoVo = buildInfoVo(prescription, indent, practitioner);
        insertPrescriptionMessage(indent, practitioner, userId, infoVo);

        PrescriptionSaveVo vo = new PrescriptionSaveVo();
        vo.setPrescriptionId(prescription.getId());
        return vo;
    }

    @Override
    public PrescriptionInfoVo getInfoByIndentId(Long indentId, Long userId) {
        if (indentId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Indent indent = iIndentService.getById(indentId);
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        assertOrderParticipant(indent, userId);

        Prescription prescription = iPrescriptionService.getOne(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getOrderId, indentId)
                .last("LIMIT 1"));
        if (prescription == null) {
            return null;
        }

        Practitioner practitioner = iPractitionerService.getById(prescription.getPractitionerId());
        return buildInfoVo(prescription, indent, practitioner);
    }

    private void validateSaveBo(PrescriptionSaveBo bo) {
        if (bo == null || bo.getOrderId() == null || StringUtils.isBlank(bo.getDiagnosis())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        if (CollectionUtils.isEmpty(bo.getMedicines())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        for (PrescriptionMedicineBo medicine : bo.getMedicines()) {
            if (medicine == null
                    || StringUtils.isBlank(medicine.getDrugName())
                    || StringUtils.isBlank(medicine.getUsageAdmin())
                    || StringUtils.isBlank(medicine.getDosage())) {
                throw new BizException(AppError.VALIDATE_FAILED);
            }
        }
    }

    private List<PrescriptionMedicineBo> normalizeMedicines(List<PrescriptionMedicineBo> medicines) {
        return medicines.stream()
                .filter(Objects::nonNull)
                .map(item -> {
                    PrescriptionMedicineBo normalized = new PrescriptionMedicineBo();
                    normalized.setDrugName(item.getDrugName().trim());
                    normalized.setSpec(StringUtils.trimToNull(item.getSpec()));
                    normalized.setUsageAdmin(item.getUsageAdmin().trim());
                    normalized.setDosage(item.getDosage().trim());
                    return normalized;
                })
                .collect(Collectors.toList());
    }

    private String writeMedicinesJson(List<PrescriptionMedicineBo> medicines) {
        try {
            return objectMapper.writeValueAsString(medicines);
        } catch (JsonProcessingException ex) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private List<PrescriptionMedicineBo> readMedicinesJson(String medicinesJson) {
        if (StringUtils.isBlank(medicinesJson)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(medicinesJson, new TypeReference<List<PrescriptionMedicineBo>>() {
            });
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    private PrescriptionInfoVo buildInfoVo(Prescription prescription, Indent indent, Practitioner practitioner) {
        PrescriptionInfoVo vo = new PrescriptionInfoVo();
        vo.setId(prescription.getId());
        vo.setPrescriptionId(prescription.getId());
        vo.setOrderId(indent.getId());
        vo.setIndentId(indent.getId());
        vo.setDiagnosis(prescription.getDiagnosis());
        vo.setCreateTime(prescription.getCreateTime());
        if (practitioner != null) {
            vo.setRiderUserId(practitioner.getUserId());
        }
        if (indent.getProfileId() != null) {
            ConsultingProfile profile = iConsultingProfileService.getById(indent.getProfileId());
            if (profile != null) {
                vo.setVisitorName(profile.getName());
                vo.setVisitorAge(profile.getAge());
            }
        }
        vo.setPrescriptionMedicineList(toMedicineVos(readMedicinesJson(prescription.getMedicinesJson())));
        return vo;
    }

    private List<PrescriptionMedicineVo> toMedicineVos(List<PrescriptionMedicineBo> medicines) {
        if (CollectionUtils.isEmpty(medicines)) {
            return Collections.emptyList();
        }
        List<PrescriptionMedicineVo> result = new ArrayList<>(medicines.size());
        for (PrescriptionMedicineBo medicine : medicines) {
            PrescriptionMedicineVo item = new PrescriptionMedicineVo();
            item.setDrugName(medicine.getDrugName());
            item.setName(medicine.getDrugName());
            item.setSpec(medicine.getSpec());
            item.setUsageAdmin(medicine.getUsageAdmin());
            item.setDosage(medicine.getDosage());
            result.add(item);
        }
        return result;
    }

    private void insertPrescriptionMessage(Indent indent, Practitioner practitioner, Long senderUserId,
                                           PrescriptionInfoVo infoVo) {
        ChatSession session = iChatSessionService.getOne(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getOrderId, indent.getId())
                .last("LIMIT 1"));
        if (session == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }

        String content = PRESCRIPTION_MSG_PREFIX + infoVo.getDiagnosis();
        String extraJson;
        try {
            extraJson = objectMapper.writeValueAsString(infoVo);
        } catch (JsonProcessingException ex) {
            extraJson = null;
        }

        ChatMessage message = new ChatMessage();
        message.setSessionId(session.getId());
        message.setSenderUserId(senderUserId);
        message.setMessageType(MessageType.PRESCRIPTION.getCode());
        message.setContent(ChatSupport.abbreviateContent(content));
        message.setExtraJson(extraJson);
        iChatMessageService.save(message);

        ChatSession sessionUpdate = new ChatSession();
        sessionUpdate.setId(session.getId());
        sessionUpdate.setLastMsg(ChatSupport.abbreviateContent(content));
        sessionUpdate.setLastTime(message.getCreateTime() != null ? message.getCreateTime() : LocalDateTime.now());
        sessionUpdate.setUserUnread(safeCount(session.getUserUnread()) + 1);
        sessionUpdate.setPractitionerUnread(0);
        iChatSessionService.updateById(sessionUpdate);

        UserEntity sender = iUserService.getById(senderUserId);
        ChatMessageVo pushVo = new ChatMessageVo();
        pushVo.setUserId(senderUserId);
        pushVo.setSenderUserId(senderUserId);
        pushVo.setMessageType(MessageType.PRESCRIPTION.getCode());
        pushVo.setContent(message.getContent());
        pushVo.setCreateTime(message.getCreateTime());
        if (sender != null) {
            pushVo.setAvatar(sender.getAvatar());
        }
        chatPushService.pushNewMessage(indent.getUserId(), pushVo);
    }

    private Practitioner requireApprovedPractitioner(Long userId) {
        Practitioner practitioner = iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId)
                .last("LIMIT 1"));
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(ConsultingBizError.NOT_CERTIFIED_PRACTITIONER);
        }
        return practitioner;
    }

    private void assertOrderParticipant(Indent indent, Long userId) {
        if (Objects.equals(indent.getUserId(), userId)) {
            return;
        }
        Practitioner practitioner = iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId)
                .last("LIMIT 1"));
        if (practitioner != null && Objects.equals(practitioner.getId(), indent.getPractitionerId())) {
            return;
        }
        throw new BizException(AppError.INFO_NOT_FOUND);
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : value;
    }
}
