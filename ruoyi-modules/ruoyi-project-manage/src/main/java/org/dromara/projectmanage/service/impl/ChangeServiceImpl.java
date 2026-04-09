package org.dromara.projectmanage.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.projectmanage.domain.ChangeApply;
import org.dromara.projectmanage.domain.enums.ApprovalStageEnum;
import org.dromara.projectmanage.mapper.ChangeMapper;
import org.dromara.projectmanage.service.IChangeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 变更服务实现。
 */
@RequiredArgsConstructor
@Service
public class ChangeServiceImpl implements IChangeService {

    private final ChangeMapper changeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyChange(ChangeApply apply) {
        if (apply.getApprovalStage() == null) {
            apply.setApprovalStage(ApprovalStageEnum.DRAFT.getCode());
        }
        if (apply.getId() == null) {
            return changeMapper.insert(apply) > 0;
        }
        return changeMapper.updateById(apply) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveChange(ChangeApply apply) {
        ChangeApply db = changeMapper.selectById(apply.getId());
        if (db == null) {
            throw new ServiceException("申请不存在");
        }
        if (db.getApprovalStage() == null || db.getApprovalStage().equals(ApprovalStageEnum.DRAFT.getCode())) {
            db.setApprovalStage(ApprovalStageEnum.MODEL_APPROVE.getCode());
        } else if (db.getApprovalStage().equals(ApprovalStageEnum.MODEL_APPROVE.getCode())) {
            db.setApprovalStage(ApprovalStageEnum.RESEARCH_APPROVE.getCode());
        } else {
            db.setApprovalStage(ApprovalStageEnum.APPROVED.getCode());
        }
        db.setApprovalOpinion(apply.getApprovalOpinion());
        return changeMapper.updateById(db) > 0;
    }

    @Override
    public List<ChangeApply> selectChangeList(ChangeApply query) {
        return changeMapper.selectChangeList(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteChange(Long id) {
        ChangeApply db = changeMapper.selectById(id);
        if (db == null) {
            return false;
        }
        if (!(db.getApprovalStage().equals(ApprovalStageEnum.DRAFT.getCode()) || db.getApprovalStage().equals(ApprovalStageEnum.REJECTED.getCode()))) {
            throw new ServiceException("仅草稿或驳回状态可删除");
        }
        return changeMapper.deleteById(id) > 0;
    }
}
