package org.dromara.projectmanage.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.projectmanage.domain.Message;
import org.dromara.projectmanage.domain.SystemConfig;
import org.dromara.projectmanage.mapper.SystemMapper;
import org.dromara.projectmanage.service.ISystemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 系统服务实现。
 */
@RequiredArgsConstructor
@Service
public class SystemServiceImpl implements ISystemService {

    private final SystemMapper systemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean sendMessage(Message message) {
        return systemMapper.insertMessage(message) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markMessageRead(Long messageId, Long userId) {
        return systemMapper.markMessageRead(messageId, userId) > 0;
    }

    @Override
    public List<Message> getMessageList(Long userId) {
        return systemMapper.selectMessageList(userId);
    }

    @Override
    public SystemConfig getConfig(String key) {
        return systemMapper.selectOne(Wrappers.lambdaQuery(SystemConfig.class).eq(SystemConfig::getConfigKey, key));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateConfig(SystemConfig config) {
        if (config.getId() == null) {
            return systemMapper.insert(config) > 0;
        }
        return systemMapper.updateById(config) > 0;
    }
}
