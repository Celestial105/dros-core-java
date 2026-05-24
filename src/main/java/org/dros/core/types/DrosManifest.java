package org.dros.core.types;

import java.util.Map;

/**
 * 📿 DROS Standard Manifest Struct - Java Edition
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public final class DrosManifest {
    public final String version;
    public final Map<String, DrosNode> nodes;

    public DrosManifest(String version, Map<String, DrosNode> nodes) {
        this.version = version;
        this.nodes = nodes;
    }
}
