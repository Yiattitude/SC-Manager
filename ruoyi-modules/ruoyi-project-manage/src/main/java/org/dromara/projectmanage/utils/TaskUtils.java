package org.dromara.projectmanage.utils;

import org.dromara.projectmanage.domain.Task;
import org.dromara.projectmanage.domain.enums.TaskStatusEnum;

import java.util.Date;

/**
 * 任务工具类。
 */
public final class TaskUtils {

    private TaskUtils() {
    }

    public static Integer calcTaskStatus(Task task) {
        Date now = new Date();
        if (task.getStatus() != null && task.getStatus().equals(TaskStatusEnum.PAUSED.getCode())) {
            return TaskStatusEnum.PAUSED.getCode();
        }
        if (task.getProgress() != null && task.getProgress() >= 100) {
            return TaskStatusEnum.COMPLETED.getCode();
        }
        if (task.getPlanEndTime() != null && now.after(task.getPlanEndTime()) && (task.getProgress() == null || task.getProgress() < 100)) {
            return TaskStatusEnum.DELAYED.getCode();
        }
        if (task.getProgress() != null && task.getProgress() > 0) {
            return TaskStatusEnum.IN_PROGRESS.getCode();
        }
        return TaskStatusEnum.NOT_STARTED.getCode();
    }
}
