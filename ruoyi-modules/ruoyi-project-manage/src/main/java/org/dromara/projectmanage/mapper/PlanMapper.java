package org.dromara.projectmanage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.projectmanage.domain.Plan;

import java.util.List;

/**
 * 滚动计划Mapper。
 */
@Mapper
public interface PlanMapper extends BaseMapperPlus<Plan, Plan> {

    List<Plan> selectPlanList(Plan query);

    List<Plan> selectPlanByVersion(@Param("projectId") Long projectId, @Param("version") String version);
}
