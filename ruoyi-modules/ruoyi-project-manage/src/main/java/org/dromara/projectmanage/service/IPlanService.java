package org.dromara.projectmanage.service;

import org.dromara.projectmanage.domain.Plan;

import java.util.List;

public interface IPlanService {

    boolean savePlan(Plan plan);

    boolean publishPlan(Long projectId, String version);

    boolean associateMilestone(Plan plan);

    List<Plan> getPlanVersions(Long projectId);
}
