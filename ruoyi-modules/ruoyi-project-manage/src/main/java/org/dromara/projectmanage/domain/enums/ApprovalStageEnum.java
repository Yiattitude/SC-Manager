package org.dromara.projectmanage.domain.enums;

/**
 * 变更审批阶段。
 */
public enum ApprovalStageEnum {

    DRAFT(0, "草稿"),
    MODEL_APPROVE(1, "待型号办审批"),
    RESEARCH_APPROVE(2, "待科研处终审"),
    APPROVED(3, "审批通过"),
    REJECTED(4, "审批驳回");

    private final Integer code;
    private final String name;

    ApprovalStageEnum(Integer code, String name) {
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
