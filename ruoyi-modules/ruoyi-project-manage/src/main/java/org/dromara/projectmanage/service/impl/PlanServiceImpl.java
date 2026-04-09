package org.dromara.projectmanage.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.projectmanage.domain.Plan;
import org.dromara.projectmanage.mapper.PlanMapper;
import org.dromara.projectmanage.service.IPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 滚动计划服务实现。
 */
@RequiredArgsConstructor
@Service
public class PlanServiceImpl implements IPlanService {

    private final PlanMapper planMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean savePlan(Plan plan) {
        if (plan.getId() == null) {
            return planMapper.insert(plan) > 0;
        }
        return planMapper.updateById(plan) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publishPlan(Long projectId, String version) {
        List<Plan> plans = planMapper.selectPlanByVersion(projectId, version);
        if (plans.isEmpty()) {
            throw new ServiceException("未找到对应版本计划");
        }
        plans.forEach(plan -> {
            plan.setStatus(1);
            planMapper.updateById(plan);
        });
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean associateMilestone(Plan plan) {
        return planMapper.insert(plan) > 0;
    }

    @Override
    public List<Plan> getPlanVersions(Long projectId) {
        Plan query = new Plan();
        query.setProjectId(projectId);
        return planMapper.selectPlanList(query);
    }
}
