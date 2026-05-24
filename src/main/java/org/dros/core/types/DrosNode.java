package org.dros.core.types;

import java.util.List;
import java.util.Map;

/**
 * 📿 DROS Standard Node Struct - Java Edition
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public final class DrosNode {
    public final String id;
    public final String canonical;
    public final List<String> aliases;
    public final Map<String, Double> weights;
    public final String definition;
    public final List<DrosSynapse> synapses;

    public DrosNode(String id, String canonical, List<String> aliases, Map<String, Double> weights, String definition, List<DrosSynapse> synapses) {
        this.id = id;
        this.canonical = canonical;
        this.aliases = aliases;
        this.weights = weights;
        this.definition = definition;
        this.synapses = synapses;
    }
}
