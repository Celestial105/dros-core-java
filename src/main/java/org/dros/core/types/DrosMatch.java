package org.dros.core.types;

/**
 * 📿 DROS Standard Match Struct - Java Edition
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public final class DrosMatch {
    public final String nodeId;
    public final int startIndex;   // 字元陣列中的起點索引 (0-based)
    public final int endIndex;     // 字元陣列中的終點索引 (exclusive)
    public final String matchedText;
    public final double score;

    public DrosMatch(String nodeId, int startIndex, int endIndex, String matchedText) {
        this(nodeId, startIndex, endIndex, matchedText, 0.0);
    }

    public DrosMatch(String nodeId, int startIndex, int endIndex, String matchedText, double score) {
        this.nodeId = nodeId;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.matchedText = matchedText;
        this.score = score;
    }
}
