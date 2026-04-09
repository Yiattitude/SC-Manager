package org.dromara.projectmanage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.projectmanage.domain.Message;
import org.dromara.projectmanage.domain.SystemConfig;

import java.util.List;

/**
 * 系统Mapper。
 */
@Mapper
public interface SystemMapper extends BaseMapperPlus<SystemConfig, SystemConfig> {

    List<Message> selectMessageList(@Param("userId") Long userId);

    int insertMessage(Message message);

    int markMessageRead(@Param("id") Long id, @Param("userId") Long userId);
}
