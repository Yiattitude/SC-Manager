package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.projectmanage.domain.Message;
import org.dromara.projectmanage.domain.SystemConfig;
import org.dromara.projectmanage.service.ISystemService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统通用控制器。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/system")
public class SystemController {

    private final ISystemService systemService;

    @SaCheckPermission("project_manage:system:message")
    @GetMapping("/message")
    public R<List<Message>> message() {
        return R.ok(systemService.getMessageList(LoginHelper.getUserId()));
    }

    @SaCheckPermission("project_manage:system:config")
    @PostMapping("/config")
    public R<Void> config(@RequestBody SystemConfig config) {
        return systemService.updateConfig(config) ? R.ok() : R.fail();
    }

    @SaCheckPermission("project_manage:system:log")
    @GetMapping("/log")
    public R<String> log() {
        return R.ok("请复用若依系统日志模块查询审计日志");
    }
}
