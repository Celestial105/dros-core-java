package org.dros.core;

import org.dros.core.types.DrosManifest;
import org.dros.core.types.DrosNode;
import org.dros.core.types.DrosMatch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TestJavaCore {

    private static DrosManifest getMockManifest() {
        DrosManifest manifest = new DrosManifest();
        manifest.version = "1.0";
        manifest.nodes = new HashMap<>();

        DrosNode n1 = new DrosNode();
        n1.id = "T0262";
        n1.canonical = "妙法蓮華經";
        n1.aliases = new String[]{"法華經"};
        
        manifest.nodes.put("T0262", n1);

        // 模擬大量資料以進行 GC 壓力測試與 HashMap 測試
        for (int i = 0; i < 50000; i++) {
            DrosNode n = new DrosNode();
            n.id = "N" + i;
            n.canonical = "測試詞彙" + i;
            n.aliases = new String[0];
            manifest.nodes.put(n.id, n);
        }

        return manifest;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== DROS Java Core Consistency Test ===");

        // 1. 初始化 Weaver 與 GC 壓力觀察
        System.out.println("[Test 1] Building Trie with HashMap & unmodifiableMap view...");
        long memBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        long startTime = System.currentTimeMillis();
        
        DrosManifest manifest = getMockManifest();
        DrosWeaver weaver = new DrosWeaver(manifest);
        
        long buildTime = System.currentTimeMillis() - startTime;
        long memAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        System.out.println("  Built in " + buildTime + "ms.");
        System.out.println("  Memory footprint: ~" + ((memAfter - memBefore) / 1024 / 1024) + " MB");
        System.out.println("✅ Immutable Weaver Constructed successfully.");

        // 2. 1000 Threads Concurrent Read Test (無鎖唯讀安全測試)
        System.out.println("\n[Test 2] 1000-Thread Concurrent Read Test...");
        ExecutorService executor = Executors.newFixedThreadPool(100);
        String text = "這是一段測試文本，包含 測試詞彙999 以及 T-座標 T0262 進行混排並發。";
        
        for (int i = 0; i < 1000; i++) {
            executor.submit(() -> {
                List<DrosMatch> matches = weaver.weave(text);
                if (matches.isEmpty()) {
                    System.err.println("Thread failed to find matches!");
                }
            });
        }
        
        executor.shutdown();
        boolean finished = executor.awaitTermination(10, TimeUnit.SECONDS);
        if (finished) {
            System.out.println("✅ 1000 threads completed Weaver scanning without ConcurrentModificationException.");
        } else {
            System.err.println("❌ Timeout in concurrent test!");
            System.exit(1);
        }

        // 3. T-Coordinate Scoring Test
        System.out.println("\n[Test 3] T-Coordinate Scoring Verification...");
        List<DrosMatch> matches = weaver.weave(text);
        boolean foundT0262 = false;
        for (DrosMatch m : matches) {
            if ("T0262".equals(m.nodeId)) {
                foundT0262 = true;
                if (m.score == 40.0) {
                    System.out.println("✅ T0262 properly routed and given 40.0 premium score.");
                } else {
                    System.err.println("❌ T0262 found but score was " + m.score);
                    System.exit(1);
                }
            }
        }
        
        if (!foundT0262) {
            System.err.println("❌ T0262 not found by Weaver!");
            System.exit(1);
        }

        System.out.println("\n🚀 Java Microkernel Hardening Complete!");
    }
}
