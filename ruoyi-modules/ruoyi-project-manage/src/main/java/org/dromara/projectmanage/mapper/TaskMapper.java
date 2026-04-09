package org.dromara.projectmanage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.projectmanage.domain.Task;

import java.util.List;

/**
 * 任务Mapper。
 */
@Mapper
public interface TaskMapper extends BaseMapperPlus<Task, Task> {

    List<Task> selectTaskList(Task query);

    List<Task> selectTasksByWbsId(@Param("wbsNodeId") Long wbsNodeId);
}
