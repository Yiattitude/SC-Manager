package org.dromara.projectmanage.service;

import org.dromara.projectmanage.domain.WbsNode;

import java.util.List;

public interface IWbsService {

    List<WbsNode> selectWbsTree(Long projectId);

    boolean insertWbsNode(WbsNode node);

    boolean updateWbsNode(WbsNode node);

    boolean deleteWbsNode(Long id);
}
