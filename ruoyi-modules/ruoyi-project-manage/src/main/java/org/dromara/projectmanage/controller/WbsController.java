package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.dromara.projectmanage.domain.WbsNode;
import org.dromara.projectmanage.service.IWbsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * WBS 控制器。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/wbs")
public class WbsController extends BaseController {

    private final IWbsService wbsService;

    @SaCheckPermission("project_manage:wbs:tree")
    @GetMapping("/tree")
    public R<List<WbsNode>> tree(@RequestParam Long projectId) {
        return R.ok(wbsService.selectWbsTree(projectId));
    }

    @SaCheckPermission("project_manage:wbs:save")
    @Log(title = "WBS管理", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public R<Void> save(@RequestBody WbsNode node) {
        return toAjax(node.getId() == null ? wbsService.insertWbsNode(node) : wbsService.updateWbsNode(node));
    }

    @SaCheckPermission("project_manage:wbs:delete")
    @Log(title = "WBS管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        return toAjax(wbsService.deleteWbsNode(id));
    }

    @SaCheckPermission("project_manage:wbs:tree")
    @GetMapping("/detail")
    public R<WbsNode> detail(@RequestParam Long id) {
        return R.ok(wbsService.selectWbsTree(null).stream().filter(i -> id.equals(i.getId())).findFirst().orElse(null));
    }

    @SaCheckPermission("project_manage:wbs:delete")
    @DeleteMapping("/delete")
    public R<Void> deleteCompat(@RequestParam Long id, @RequestParam(required = false) Long projectId) {
        return toAjax(wbsService.deleteWbsNode(id));
    }

    @SaCheckPermission("project_manage:wbs:import")
    @PostMapping("/import")
    public R<java.util.Map<String, Object>> importData(@RequestPart("file") MultipartFile file) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        result.put("fileName", file.getOriginalFilename());
        return R.ok(result);
    }

    @SaCheckPermission("project_manage:wbs:export")
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam Long projectId) {
        byte[] bytes = "wbs export placeholder".getBytes();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=wbs.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(bytes);
    }

    @GetMapping("/template/list")
    public R<java.util.List<java.util.Map<String, Object>>> templateList() {
        return R.ok(java.util.Collections.emptyList());
    }

    @GetMapping("/template/download")
    public ResponseEntity<byte[]> templateDownload() {
        byte[] bytes = "template".getBytes();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=wbs-template.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(bytes);
    }
}
