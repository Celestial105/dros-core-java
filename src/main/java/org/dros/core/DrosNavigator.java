package org.dros.core;

import org.dros.core.types.DrosMatch;
import org.dros.core.types.DrosNode;
import org.dros.core.types.DrosSynapse;
import org.dros.core.types.ActiveNeighbor;

import java.util.*;

/**
 * 📿 DROS Navigator - High-Performance Java Topology Routing
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public class DrosNavigator {
    private final DrosWeaver weaver;

    public DrosNavigator(DrosWeaver weaver) {
        this.weaver = weaver;
    }

    /**
     * 拓撲鄰域擴展導航與共鳴度累加演算法
     */
    public List<ActiveNeighbor> navigate(List<DrosMatch> matches, double decayFactor) {
        Set<String> coreNodeIds = new HashSet<>();
        for (DrosMatch m : matches) {
            coreNodeIds.add(m.nodeId);
        }

        Map<String, ActiveNeighbor> neighborMap = new HashMap<>();

        for (DrosMatch m : matches) {
            DrosNode coreNode = weaver.getNode(m.nodeId);
            if (coreNode == null) continue;

            for (DrosSynapse synapse : coreNode.synapses) {
                // 如果鄰居節點本身已被直接匹配，過濾以防冗餘
                if (coreNodeIds.contains(synapse.target)) {
                    continue;
                }

                DrosNode targetNode = weaver.getNode(synapse.target);
                if (targetNode == null) continue;

                double decayedWeight = synapse.weight * decayFactor;

                if (neighborMap.containsKey(synapse.target)) {
                    // 【共鳴累加】
                    neighborMap.get(synapse.target).weight += decayedWeight;
                } else {
                    neighborMap.put(synapse.target, new ActiveNeighbor(
                        synapse.target,
                        targetNode.canonical,
                        synapse.relation,
                        m.nodeId,
                        decayedWeight
                    ));
                }
            }
        }

        List<ActiveNeighbor> result = new ArrayList<>(neighborMap.values());
        
        // 依照衰減共鳴權重進行降序排序 (Lambda 高效比較)
        result.sort((a, b) -> Double.compare(b.weight, a.weight));

        return result;
    }
}
