package org.dromara.projectmanage.utils;

import org.dromara.projectmanage.domain.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 项目工具类。
 */
public final class ProjectUtils {

    private ProjectUtils() {
    }

    public static String generateProjectCode() {
        return "PRJ" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    }

    public static int calcProjectProgress(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return 0;
        }
        int total = tasks.stream().map(Task::getProgress).filter(p -> p != null).mapToInt(Integer::intValue).sum();
        return total / tasks.size();
    }
}
