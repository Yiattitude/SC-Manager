package org.dromara.projectmanage.domain.enums;

/**
 * 预警级别枚举。
 */
public enum WarningLevelEnum {

    NORMAL(0, "正常"),
    RISK(1, "风险预警"),
    DELAY(2, "延期预警");

    private final Integer code;
    private final String name;

    WarningLevelEnum(Integer code, String name) {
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
