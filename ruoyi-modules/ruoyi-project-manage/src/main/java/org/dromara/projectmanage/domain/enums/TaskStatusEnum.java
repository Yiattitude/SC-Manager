package org.dromara.projectmanage.domain.enums;

/**
 * 任务状态枚举。
 */
public enum TaskStatusEnum {

    NOT_STARTED(0, "未开始"),
    IN_PROGRESS(1, "进行中"),
    COMPLETED(2, "已完成"),
    DELAYED(3, "延期"),
    PAUSED(4, "暂停");

    private final Integer code;
    private final String name;

    TaskStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
