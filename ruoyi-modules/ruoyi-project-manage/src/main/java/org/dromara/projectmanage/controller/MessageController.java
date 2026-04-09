package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.projectmanage.domain.Message;
import org.dromara.projectmanage.service.ISystemService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息中心控制器。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/message")
public class MessageController {

    private final ISystemService systemService;

    @SaCheckPermission("project_manage:system:message")
    @GetMapping("/list")
    public R<List<Message>> list() {
        return R.ok(systemService.getMessageList(LoginHelper.getUserId()));
    }

    @SaCheckPermission("project_manage:system:message")
    @GetMapping("/detail")
    public R<Message> detail(@RequestParam Long messageId) {
        return R.ok(systemService.getMessageList(LoginHelper.getUserId()).stream()
            .filter(i -> messageId.equals(i.getId())).findFirst().orElse(null));
    }

    @SaCheckPermission("project_manage:system:message")
    @GetMapping("/unreadCount")
    public R<Map<String, Object>> unreadCount() {
        long count = systemService.getMessageList(LoginHelper.getUserId()).stream().filter(i -> i.getIsRead() == null || i.getIsRead() == 0).count();
        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", count);
        return R.ok(result);
    }

    @SaCheckPermission("project_manage:system:message")
    @PutMapping("/read")
    public R<Void> read(@RequestBody Map<String, Object> body) {
        Long messageId = Long.valueOf(String.valueOf(body.get("messageId")));
        return systemService.markMessageRead(messageId, LoginHelper.getUserId()) ? R.ok() : R.fail();
    }

    @SaCheckPermission("project_manage:system:message")
    @PutMapping("/batchRead")
    public R<Void> batchRead(@RequestBody Map<String, Object> body) {
        Object ids = body.get("messageIds");
        if (ids instanceof List<?> idList) {
            for (Object id : idList) {
                systemService.markMessageRead(Long.valueOf(String.valueOf(id)), LoginHelper.getUserId());
            }
        }
        return R.ok();
    }

    @SaCheckPermission("project_manage:system:message")
    @DeleteMapping("/delete")
    public R<Void> delete(@RequestBody Map<String, Object> body) {
        return R.ok();
    }
}
