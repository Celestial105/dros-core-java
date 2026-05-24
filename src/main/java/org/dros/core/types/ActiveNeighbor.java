package org.dros.core.types;

/**
 * 📿 DROS Standard ActiveNeighbor Struct - Java Edition
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public final class ActiveNeighbor {
    public final String nodeId;
    public final String canonical;
    public final String relation;
    public final String sourceNodeId;
    public double weight; // 非 final，供共鳴累加算法修改

    public ActiveNeighbor(String nodeId, String canonical, String relation, String sourceNodeId, double weight) {
        this.nodeId = nodeId;
        this.canonical = canonical;
        this.relation = relation;
        this.sourceNodeId = sourceNodeId;
        this.weight = weight;
    }
}
