package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.projectmanage.domain.SystemConfig;
import org.dromara.projectmanage.service.ISystemService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 项目系统设置与日志控制器。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/project/system")
public class ProjectSystemController {

    private final ISystemService systemService;

    @SaCheckPermission("project_manage:system:config")
    @GetMapping("/setting")
    public R<SystemConfig> getSetting() {
        return R.ok(systemService.getConfig("project.manage.setting"));
    }

    @SaCheckPermission("project_manage:system:config")
    @PutMapping("/setting")
    public R<Void> updateSetting(@RequestBody SystemConfig setting) {
        setting.setConfigKey("project.manage.setting");
        return systemService.updateConfig(setting) ? R.ok() : R.fail();
    }

    @SaCheckPermission("project_manage:system:log")
    @GetMapping("/log/list")
    public R<java.util.List<Map<String, Object>>> logList() {
        return R.ok(Collections.emptyList());
    }

    @SaCheckPermission("project_manage:system:log")
    @GetMapping("/log/export")
    public ResponseEntity<byte[]> export() {
        byte[] bytes = "audit log".getBytes();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=audit-log.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(bytes);
    }
}
