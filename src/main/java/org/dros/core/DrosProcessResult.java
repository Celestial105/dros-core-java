package org.dros.core;

import org.dros.core.types.DrosMatch;
import org.dros.core.types.ActiveNeighbor;

import java.util.List;

/**
 * 📿 DROS Process Result - Java Edition
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public final class DrosProcessResult {
    public final List<DrosMatch> matches;
    public final List<ActiveNeighbor> activeNeighbors;
    public final String contextPrompt;

    public DrosProcessResult(List<DrosMatch> matches, List<ActiveNeighbor> activeNeighbors, String contextPrompt) {
        this.matches = matches;
        this.activeNeighbors = activeNeighbors;
        this.contextPrompt = contextPrompt;
    }
}
