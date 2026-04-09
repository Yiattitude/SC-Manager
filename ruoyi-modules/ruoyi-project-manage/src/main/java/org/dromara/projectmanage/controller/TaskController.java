package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.projectmanage.domain.Task;
import org.dromara.projectmanage.service.ITaskService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 任务控制器。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/task")
public class TaskController extends BaseController {

    private final ITaskService taskService;

    @SaCheckPermission("project_manage:task:list")
    @GetMapping("/list")
    public TableDataInfo<Task> list(Task query) {
        return TableDataInfo.build(taskService.selectTaskList(query));
    }

    @SaCheckPermission("project_manage:task:update")
    @Log(title = "任务管理", businessType = BusinessType.UPDATE)
    @PutMapping("/update")
    public R<Void> update(@RequestBody Task task) {
        return toAjax(taskService.updateTaskProgress(task));
    }

    @SaCheckPermission("project_manage:task:pause")
    @PutMapping("/pause")
    public R<Void> pause(@RequestParam Long id, @RequestParam(defaultValue = "true") boolean pause) {
        return toAjax(taskService.pauseTask(id, pause));
    }

    @SaCheckPermission("project_manage:task:remove")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        return toAjax(taskService.deleteTask(id));
    }

    @SaCheckPermission("project_manage:task:list")
    @GetMapping("/{id}")
    public R<Task> detail(@PathVariable Long id) {
        Task query = new Task();
        query.setId(id);
        return R.ok(taskService.selectTaskList(query).stream().filter(i -> id.equals(i.getId())).findFirst().orElse(null));
    }

    @SaCheckPermission("project_manage:task:update")
    @PutMapping("/updateProgress")
    public R<Void> updateProgress(@RequestBody Task task) {
        return toAjax(taskService.updateTaskProgress(task));
    }

    @SaCheckPermission("project_manage:task:update")
    @PutMapping("/batchUpdateProgress")
    public R<Void> batchUpdateProgress(@RequestBody java.util.Map<String, Object> body) {
        Object ids = body.get("taskIds");
        Object progress = body.get("progress");
        if (ids instanceof List<?> idList) {
            for (Object id : idList) {
                Task task = new Task();
                task.setId(Long.valueOf(String.valueOf(id)));
                if (progress != null) {
                    task.setProgress(Integer.valueOf(String.valueOf(progress)));
                }
                taskService.updateTaskProgress(task);
            }
        }
        return R.ok();
    }

    @SaCheckPermission("project_manage:task:list")
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(Task query) {
        byte[] bytes = "task export placeholder".getBytes();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=task.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(bytes);
    }
}
