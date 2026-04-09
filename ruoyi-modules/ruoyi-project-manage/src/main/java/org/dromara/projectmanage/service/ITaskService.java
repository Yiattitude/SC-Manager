package org.dromara.projectmanage.service;

import org.dromara.projectmanage.domain.Task;

import java.util.List;

public interface ITaskService {

    List<Task> selectTaskList(Task query);

    boolean updateTaskProgress(Task task);

    boolean pauseTask(Long id, boolean pause);

    boolean deleteTask(Long id);
}
