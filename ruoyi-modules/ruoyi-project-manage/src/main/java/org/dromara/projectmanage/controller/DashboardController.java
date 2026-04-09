package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.projectmanage.domain.DashboardData;
import org.dromara.projectmanage.domain.Task;
import org.dromara.projectmanage.service.IDashboardService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 看板控制器。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final IDashboardService dashboardService;

    @SaCheckPermission("project_manage:dashboard:core")
    @GetMapping("/core")
    public R<DashboardData> core(@RequestParam(required = false) Long projectId) {
        return R.ok(dashboardService.getCoreMetrics(projectId));
    }

    @SaCheckPermission("project_manage:dashboard:chart")
    @GetMapping("/chart")
    public R<DashboardData> chart(@RequestParam(required = false) Long projectId) {
        return R.ok(dashboardService.getCoreMetrics(projectId));
    }

    @SaCheckPermission("project_manage:dashboard:warning")
    @GetMapping("/warning")
    public R<List<Task>> warning(@RequestParam(required = false) Long projectId) {
        return R.ok(dashboardService.getWarningTasks(projectId));
    }

    @SaCheckPermission("project_manage:dashboard:deviation")
    @GetMapping("/deviation")
    public R<String> deviation(@RequestParam Long taskId) {
        return R.ok(dashboardService.analyzeDeviation(taskId));
    }

    @SaCheckPermission("project_manage:dashboard:core")
    @GetMapping("/summary")
    public R<DashboardData> summary(@RequestParam(required = false) Long projectId) {
        return R.ok(dashboardService.getCoreMetrics(projectId));
    }

    @SaCheckPermission("project_manage:dashboard:chart")
    @GetMapping("/gantt")
    public R<List<Task>> gantt(@RequestParam(required = false) Long projectId) {
        return R.ok(dashboardService.getWarningTasks(projectId));
    }

    @SaCheckPermission("project_manage:dashboard:chart")
    @GetMapping("/task/statusDistribution")
    public R<List<java.util.Map<String, Object>>> statusDistribution(@RequestParam(required = false) Long projectId) {
        java.util.Map<String, Object> item = new java.util.HashMap<>();
        item.put("name", "进行中");
        item.put("value", 0);
        return R.ok(java.util.Collections.singletonList(item));
    }

    @SaCheckPermission("project_manage:dashboard:chart")
    @GetMapping("/milestone/completion")
    public R<List<java.util.Map<String, Object>>> milestoneCompletion(@RequestParam(required = false) Long projectId) {
        java.util.Map<String, Object> item = new java.util.HashMap<>();
        item.put("name", "里程碑");
        item.put("value", 0);
        return R.ok(java.util.Collections.singletonList(item));
    }

    @SaCheckPermission("project_manage:dashboard:warning")
    @GetMapping("/warning/list")
    public R<List<Task>> warningList(@RequestParam(required = false) Long projectId) {
        return R.ok(dashboardService.getWarningTasks(projectId));
    }

    @SaCheckPermission("project_manage:dashboard:chart")
    @GetMapping("/exportPdf")
    public ResponseEntity<byte[]> exportPdf(@RequestParam(required = false) Long projectId) {
        byte[] bytes = "dashboard pdf placeholder".getBytes();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dashboard.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(bytes);
    }
}
