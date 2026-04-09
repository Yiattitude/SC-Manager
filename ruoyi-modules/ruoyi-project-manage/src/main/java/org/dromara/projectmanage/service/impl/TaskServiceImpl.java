package org.dromara.projectmanage.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.projectmanage.domain.Task;
import org.dromara.projectmanage.domain.TaskProgressHistory;
import org.dromara.projectmanage.mapper.TaskMapper;
import org.dromara.projectmanage.service.ITaskService;
import org.dromara.projectmanage.utils.TaskUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 任务服务实现。
 */
@RequiredArgsConstructor
@Service
public class TaskServiceImpl implements ITaskService {

    private final TaskMapper taskMapper;

    @Override
    public List<Task> selectTaskList(Task query) {
        return taskMapper.selectTaskList(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTaskProgress(Task task) {
        if (task.getId() == null) {
            throw new ServiceException("任务ID不能为空");
        }
        task.setStatus(TaskUtils.calcTaskStatus(task));
        return taskMapper.updateById(task) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean pauseTask(Long id, boolean pause) {
        Task db = taskMapper.selectById(id);
        if (db == null) {
            throw new ServiceException("任务不存在");
        }
        db.setStatus(pause ? 4 : TaskUtils.calcTaskStatus(db));
        return taskMapper.updateById(db) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTask(Long id) {
        return taskMapper.deleteById(id) > 0;
    }
}
