package org.dromara.projectmanage.domain.enums;

/**
 * 用户角色枚举。
 */
public enum UserRoleEnum {

    ADMIN("admin"),
    MODEL_DIRECTOR("model_director"),
    PROJECT_MANAGER("project_manager"),
    OPERATOR("operator"),
    RESEARCH_AUDITOR("research_auditor"),
    RESEARCH_CC("research_cc"),
    VIEWER("viewer");

    private final String role;

    UserRoleEnum(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}
