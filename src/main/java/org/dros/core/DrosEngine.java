package org.dros.core;

import org.dros.core.types.DrosManifest;
import org.dros.core.types.DrosMatch;
import org.dros.core.types.ActiveNeighbor;

import java.util.List;

/**
 * 📿 DROS Unified Integration Engine - Java Edition Pipeline
 * 為 Java 企業級微服務 (Spring Boot) 提供開箱即用的推理網格與熔斷合約管道
 */
public class DrosEngine {
    public final DrosWeaver weaver;

    public DrosEngine(DrosManifest manifest) {
        this.weaver = new DrosWeaver(manifest);
    }

    /**
     * 一鍵執行完整 DROS 管道 (Weave -> Navigate -> Compile)
     */
    public DrosProcessResult process(String text, String mode, double decayFactor) {
        List<DrosMatch> matches = weaver.weave(text);

        DrosNavigator navigator = new DrosNavigator(weaver);
        List<ActiveNeighbor> activeNeighbors = navigator.navigate(matches, decayFactor);

        DrosGuardVM guardVm = new DrosGuardVM(weaver);
        String contextPrompt = guardVm.compile(matches, activeNeighbors, mode);

        return new DrosProcessResult(matches, activeNeighbors, contextPrompt);
    }
}
