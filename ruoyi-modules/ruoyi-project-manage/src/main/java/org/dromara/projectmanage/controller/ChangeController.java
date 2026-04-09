package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.projectmanage.domain.ChangeApply;
import org.dromara.projectmanage.service.IChangeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 变更管理控制器。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/change")
public class ChangeController extends BaseController {

    private final IChangeService changeService;

    @SaCheckPermission("project_manage:change:apply")
    @Log(title = "变更管理", businessType = BusinessType.INSERT)
    @PostMapping("/apply")
    public R<Void> apply(@RequestBody ChangeApply apply) {
        return toAjax(changeService.applyChange(apply));
    }

    @SaCheckPermission("project_manage:change:approve")
    @PostMapping("/approve")
    public R<Void> approve(@RequestBody ChangeApply apply) {
        return toAjax(changeService.approveChange(apply));
    }

    @SaCheckPermission("project_manage:change:list")
    @GetMapping("/list")
    public TableDataInfo<ChangeApply> list(ChangeApply query) {
        return TableDataInfo.build(changeService.selectChangeList(query));
    }

    @SaCheckPermission("project_manage:change:remove")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        return toAjax(changeService.deleteChange(id));
    }

    @SaCheckPermission("project_manage:change:apply")
    @PostMapping("/draft")
    public R<Void> draft(@RequestBody ChangeApply apply) {
        apply.setApprovalStage(0);
        return toAjax(changeService.applyChange(apply));
    }

    @SaCheckPermission("project_manage:change:apply")
    @PostMapping("/submit")
    public R<Void> submit(@RequestBody ChangeApply apply) {
        apply.setApprovalStage(1);
        return toAjax(changeService.applyChange(apply));
    }

    @SaCheckPermission("project_manage:change:list")
    @GetMapping("/{id}")
    public R<ChangeApply> detail(@PathVariable Long id) {
        ChangeApply query = new ChangeApply();
        query.setId(id);
        return R.ok(changeService.selectChangeList(query).stream().filter(i -> id.equals(i.getId())).findFirst().orElse(null));
    }

    @SaCheckPermission("project_manage:change:list")
    @GetMapping("/exportPdf")
    public ResponseEntity<byte[]> exportPdf(@RequestParam Long changeId) {
        byte[] bytes = "change pdf placeholder".getBytes();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=change.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(bytes);
    }

    @SaCheckPermission("project_manage:change:list")
    @GetMapping("/version/compare")
    public R<java.util.Map<String, Object>> compare(@RequestParam Long changeId) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("changeId", changeId);
        result.put("diffs", java.util.Collections.emptyList());
        return R.ok(result);
    }
}
