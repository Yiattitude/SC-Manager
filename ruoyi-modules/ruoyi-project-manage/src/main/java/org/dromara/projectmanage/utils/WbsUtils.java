package org.dromara.projectmanage.utils;

import org.dromara.projectmanage.domain.WbsNode;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * WBS工具类。
 */
public final class WbsUtils {

    private WbsUtils() {
    }

    public static boolean hasCycle(Long nodeId, Long parentId, List<WbsNode> allNodes) {
        if (nodeId == null || parentId == null || allNodes == null) {
            return false;
        }
        Set<Long> childrenIds = allNodes.stream()
            .filter(n -> nodeId.equals(n.getParentId()))
            .map(WbsNode::getId)
            .collect(Collectors.toSet());
        return childrenIds.contains(parentId);
    }
}
