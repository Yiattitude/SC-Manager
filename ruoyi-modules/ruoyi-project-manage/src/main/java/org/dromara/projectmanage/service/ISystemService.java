package org.dromara.projectmanage.service;

import org.dromara.projectmanage.domain.Message;
import org.dromara.projectmanage.domain.SystemConfig;

import java.util.List;

public interface ISystemService {

    boolean sendMessage(Message message);

    boolean markMessageRead(Long messageId, Long userId);

    List<Message> getMessageList(Long userId);

    SystemConfig getConfig(String key);

    boolean updateConfig(SystemConfig config);
}
