package org.dros.core;

import org.dros.core.types.DrosMatch;
import org.dros.core.types.ActiveNeighbor;
import org.dros.core.types.DrosNode;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 📿 DROS GuardVM - High-Performance StringBuilder Prompt Compiler
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public class DrosGuardVM {
    private final DrosWeaver weaver;

    public DrosGuardVM(DrosWeaver weaver) {
        this.weaver = weaver;
    }

    /**
     * 合約編譯與熔斷機制：編譯 Context Prompt
     */
    public String compile(List<DrosMatch> matches, List<ActiveNeighbor> activeNeighbors, String mode) {
        StringBuilder sb = new StringBuilder();

        sb.append("<!-- DROS_SOVEREIGN_CONTEXT_START -->\n");
        sb.append("## 📿 DROS 拓撲義理網格 (Sovereign Context Grid)\n");
        sb.append("當前文本中已成功編織以下義理突觸：\n\n");

        // 1. 輸出核心名相定義
        sb.append("### 核心名相定義 (Canonical Core Nodes)\n");
        if (matches.isEmpty()) {
            sb.append("- *無直接匹配核心名相*\n");
        } else {
            Set<String> seenCoreIds = new HashSet<>();
            for (DrosMatch m : matches) {
                if (seenCoreIds.contains(m.nodeId)) {
                    continue;
                }
                seenCoreIds.add(m.nodeId);

                DrosNode node = weaver.getNode(m.nodeId);
                if (node != null) {
                    sb.append("- **").append(node.canonical).append(" (").append(node.id).append(")**：").append(node.definition).append("\n");
                }
            }
        }
        sb.append("\n");

        // 2. 輸出關聯拓撲鄰居 (僅在 Prajna 模式下輸出)
        if ("prajna".equalsIgnoreCase(mode)) {
            sb.append("### 關聯拓撲鄰居 (Active Synaptic Neighbors)\n");
            if (activeNeighbors.isEmpty()) {
                sb.append("- *無關聯拓撲鄰居*\n");
            } else {
                for (ActiveNeighbor neighbor : activeNeighbors) {
                    String sourceName = neighbor.sourceNodeId;
                    DrosNode sourceNode = weaver.getNode(neighbor.sourceNodeId);
                    if (sourceNode != null) {
                        sourceName = sourceNode.canonical;
                    }
                    // 明確使用 Locale.US，保證浮點數小數點格式全局一致為 "."
                    sb.append(String.format(Locale.US, "- **%s (%s)** (共鳴權重: %.2f)：與 [%s] 具有 [%s] 關係。\n",
                        neighbor.canonical, neighbor.nodeId, neighbor.weight, sourceName, neighbor.relation));
                }
            }
            sb.append("\n");
        }

        // 3. 輸出合約熔斷規則
        sb.append("### 推理合約熔斷規則 (GuardVM Execution Mode: ").append(mode.toUpperCase()).append(")\n");
        if ("vajra".equalsIgnoreCase(mode)) {
            sb.append("[金剛契約已生效]：你的一切推論必須 100% 侷限在上述給定的【核心名相定義】中。你必須保持極致的學術客觀，逐字對齊定義，不得添加任何未經定義的宗教發揮或主觀推演。如果用戶的問題超出了上述定義的範疇，你必須坦誠回答「非本合約所及」。\n");
        } else {
            sb.append("[菩薩契約已生效]：在立足於【核心名相定義】的前提下，你可以沿著【關聯拓撲鄰居】所勾勒的突觸網格（特別是各鄰居之間的關係，如等同、依止、生起等），進行溫和、融會貫通的跨學科或現代化義理詮釋。請結合當前筆記內容，引導用戶體會空性與智慧的隨流運用。\n");
        }

        sb.append("<!-- DROS_SOVEREIGN_CONTEXT_END -->");

        return sb.str();
    }
}
