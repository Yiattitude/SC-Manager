package org.dromara.projectmanage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.projectmanage.domain.WbsNode;

import java.util.List;

/**
 * WBS Mapper。
 */
@Mapper
public interface WbsMapper extends BaseMapperPlus<WbsNode, WbsNode> {

    List<WbsNode> selectWbsTree(@Param("projectId") Long projectId);
}
