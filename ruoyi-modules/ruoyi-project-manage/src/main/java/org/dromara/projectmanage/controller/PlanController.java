package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.projectmanage.domain.Plan;
import org.dromara.projectmanage.service.IPlanService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 滚动计划控制器。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/plan")
public class PlanController extends BaseController {

    private final IPlanService planService;

    @SaCheckPermission("project_manage:plan:save")
    @PostMapping("/save")
    public R<Void> save(@RequestBody Plan plan) {
        return toAjax(planService.savePlan(plan));
    }

    @SaCheckPermission("project_manage:plan:publish")
    @PostMapping("/publish")
    public R<Void> publish(@RequestParam Long projectId, @RequestParam String version) {
        return toAjax(planService.publishPlan(projectId, version));
    }

    @SaCheckPermission("project_manage:plan:milestone")
    @PostMapping("/milestone")
    public R<Void> milestone(@RequestBody Plan plan) {
        return toAjax(planService.associateMilestone(plan));
    }

    @SaCheckPermission("project_manage:plan:version")
    @GetMapping("/version")
    public R<List<Plan>> version(@RequestParam Long projectId) {
        return R.ok(planService.getPlanVersions(projectId));
    }

    @SaCheckPermission("project_manage:plan:version")
    @GetMapping("/rolling/detail")
    public R<List<Plan>> rollingDetail(@RequestParam Long projectId) {
        return R.ok(planService.getPlanVersions(projectId));
    }

    @SaCheckPermission("project_manage:plan:milestone")
    @GetMapping("/rolling/milestones")
    public R<List<Plan>> rollingMilestones(@RequestParam Long projectId) {
        return R.ok(planService.getPlanVersions(projectId));
    }

    @SaCheckPermission("project_manage:plan:save")
    @PostMapping("/rolling/save")
    public R<Void> rollingSave(@RequestBody Plan plan) {
        return toAjax(planService.savePlan(plan));
    }

    @SaCheckPermission("project_manage:plan:save")
    @PutMapping("/rolling/update")
    public R<Void> rollingUpdate(@RequestBody Plan plan) {
        return toAjax(planService.savePlan(plan));
    }

    @SaCheckPermission("project_manage:plan:publish")
    @PostMapping("/rolling/publish")
    public R<Void> rollingPublish(@RequestBody java.util.Map<String, Object> body) {
        Long projectId = Long.valueOf(String.valueOf(body.get("projectId")));
        String version = String.valueOf(body.getOrDefault("versionId", "v1"));
        return toAjax(planService.publishPlan(projectId, version));
    }

    @SaCheckPermission("project_manage:plan:version")
    @GetMapping("/rolling/version/list")
    public R<List<Plan>> rollingVersion(@RequestParam Long projectId) {
        return R.ok(planService.getPlanVersions(projectId));
    }

    @SaCheckPermission("project_manage:plan:version")
    @GetMapping("/rolling/version/compare")
    public R<java.util.Map<String, Object>> compare(@RequestParam Long currentVersionId, @RequestParam Long compareVersionId) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("currentVersionId", currentVersionId);
        result.put("compareVersionId", compareVersionId);
        result.put("diffs", java.util.Collections.emptyList());
        return R.ok(result);
    }
}
