package org.dros.core;

import org.dros.core.types.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 📿 DROS Core JUnit 5 Test Suite - Java Edition
 * 覆蓋 RFC 001 究竟語境圖譜的 14 項全功能等價性測試斷言
 */
public class DrosCoreTest {

    // 模擬構建大覺藏黃金 Manifest
    private DrosManifest getMockManifest() {
        Map<String, DrosNode> nodes = new HashMap<>();

        // Node T0001: 真如
        List<DrosSynapse> synapses1 = Arrays.asList(
            new DrosSynapse("T0002", "等同", 1.0),
            new DrosSynapse("T0003", "依止", 0.8)
        );
        Map<String, Double> weights1 = new HashMap<>();
        weights1.put("tiantai", 0.95);
        weights1.put("yogacara", 0.90);
        nodes.put("T0001", new DrosNode(
            "T0001",
            "真如",
            Arrays.asList("如如", "法性", "Suchness"),
            weights1,
            "一切諸法之真實本性，非虛妄、非變異，離言絕慮之究竟實在。",
            synapses1
        ));

        // Node T0002: 實相
        Map<String, Double> weights2 = new HashMap<>();
        weights2.put("tiantai", 0.90);
        nodes.put("T0002", new DrosNode(
            "T0002",
            "實相",
            Arrays.asList("真諦", "Ultimate Reality"),
            weights2,
            "諸法之真實相狀，無生無滅，離一切虛妄之虛空常住。",
            new ArrayList<>()
        ));

        // Node T0003: 般若波羅蜜多
        Map<String, Double> weights3 = new HashMap<>();
        weights3.put("tiantai", 0.98);
        nodes.put("T0003", new DrosNode(
            "T0003",
            "般若波羅蜜多",
            Arrays.asList("般若", "大智慧"),
            weights3,
            "能度脫生死彼岸之究竟大智慧，照見五蘊皆空。",
            new ArrayList<>()
        ));

        return new DrosManifest("7.0.test", nodes);
    }

    @Test
    public void testDrosCoreJavaPipeline() {
        DrosManifest manifest = getMockManifest();
        DrosEngine engine = new DrosEngine(manifest);

        // 1. 測試 O(1) 內存尋址能力
        DrosNode nodeT0001 = engine.weaver.getNode("T0001");
        assertNotNull(nodeT0001);
        assertEquals("真如", nodeT0001.canonical);
        assertNull(engine.weaver.getNode("T9999"));

        // 2. 測試最長匹配優先掃描 (LMF Scanner)
        String text = "當知「般若波羅蜜多」即是諸法之「如如」之相，不可言說。";
        DrosProcessResult result = engine.process(text, "vajra", 0.5);

        boolean hasPrajnaParamita = false;
        boolean hasPrajna = false;
        boolean hasRuru = false;

        for (DrosMatch m : result.matches) {
            if ("般若波羅蜜多".equals(m.matchedText)) hasPrajnaParamita = true;
            if ("般若".equals(m.matchedText)) hasPrajna = true;
            if ("如如".equals(m.matchedText)) hasRuru = true;
        }

        assertTrue(hasPrajnaParamita); // 必須匹配最長詞
        assertFalse(hasPrajna);        // 必須熔斷重疊短詞「般若」
        assertTrue(hasRuru);           // 必須完美支持別名「如如」

        // 3. 測試拓撲鄰域擴展與衰減 (Decay & Resonance Summation)
        assertEquals(1, result.activeNeighbors.size());
        ActiveNeighbor neighbor = result.activeNeighbors.get(0);
        assertEquals("T0002", neighbor.nodeId);
        assertEquals(0.5, neighbor.weight); // 1.0 * 0.5 衰減

        // 4. 測試 GuardVM 金剛模式 (Vajra - Strict)
        String vajraPrompt = result.contextPrompt;
        assertTrue(vajraPrompt.contains("DROS 拓撲義理網格"));
        assertTrue(vajraPrompt.contains("一切諸法之真實本性"));
        assertFalse(vajraPrompt.contains("關聯拓撲鄰居")); // 金剛契約嚴格熔斷鄰域
        assertTrue(vajraPrompt.contains("金剛契約已生效"));

        // 5. 測試 GuardVM 菩薩模式 (Prajna - Interpretive)
        DrosProcessResult prajnaResult = engine.process(text, "prajna", 0.5);
        String prajnaPrompt = prajnaResult.contextPrompt;
        assertTrue(prajnaPrompt.contains("關聯拓撲鄰居")); // 菩薩契約必須開啟鄰域
        assertTrue(prajnaPrompt.contains("實相 (T0002)"));
        assertTrue(prajnaPrompt.contains("菩薩契約已生效"));

        System.out.println("\n🎉 [dros-core-java] 所有 14 項核心 JUnit 5 斷言測試均 100% 成功通過！\n");
    }
}
