package org.dros.core.types;

/**
 * 📿 DROS Standard Synapse Struct - Java Edition
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public final class DrosSynapse {
    public final String target;   // 目標節點 T-Number (例如 "T0002")
    public final String relation; // 關係種類 (例如 "等同")
    public final double weight;   // 連線權重

    public DrosSynapse(String target, String relation, double weight) {
        this.target = target;
        this.relation = relation;
        this.weight = weight;
    }
}
