package org.dros.core;

import org.dros.core.types.DrosManifest;
import org.dros.core.types.DrosNode;
import org.dros.core.types.DrosMatch;

import java.util.*;
import java.util.*;
import java.util.regex.*;

/**
 * 📿 DROS Weaver - Concurrent UTF-16 Trie LMF Scanner
 * RFC 001: Unified Multi-Language µDROS Core Specification
 */
public class DrosWeaver {
    private static final Pattern T_COORD_PATTERN = Pattern.compile("\\b(T\\d{4}[A-Za-z]?)\\b");

    private static class TrieNode {
        // GC 優化：降級為普通 HashMap，大幅降低記憶體開銷
        Map<Character, TrieNode> children = new HashMap<>();
        String nodeId = null;

        public void seal() {
            for (TrieNode child : children.values()) {
                child.seal();
            }
            // 強化唯讀契約，避免執行期修改
            this.children = Collections.unmodifiableMap(this.children);
        }
    }

    private final TrieNode root = new TrieNode();
    private final Map<String, DrosNode> nodeMap;

    public DrosWeaver(DrosManifest manifest) {
        this.nodeMap = manifest.nodes;
        buildTrie();
    }

    private void buildTrie() {
        for (Map.Entry<String, DrosNode> entry : nodeMap.entrySet()) {
            String nodeId = entry.getKey();
            DrosNode node = entry.getValue();
            insert(node.canonical, nodeId);
            for (String alias : node.aliases) {
                insert(alias, nodeId);
            }
        }
        // 建構完畢後立即封裝為 Immutable View
        root.seal();
    }

    private void insert(String word, String nodeId) {
        String cleaned = word.trim();
        if (cleaned.isEmpty()) return;

        TrieNode current = root;
        for (char c : cleaned.toCharArray()) {
            current = current.children.computeIfAbsent(c, k -> new TrieNode());
        }
        current.nodeId = nodeId;
    }

    /**
     * 最長匹配優先（LMF）前綴滑動掃描
     * 時間複雜度：O(N) 線性掃描
     */
    public List<DrosMatch> weave(String text) {
        List<DrosMatch> matches = new ArrayList<>();
        
        // [Feature] T-Coordinate 直連檢索 (+40.0 溢價分)
        try {
            Matcher matcher = T_COORD_PATTERN.matcher(text);
            while (matcher.find()) {
                String nodeId = matcher.group(1);
                if (nodeMap.containsKey(nodeId)) {
                    matches.add(new DrosMatch(nodeId, matcher.start(), matcher.end(), nodeId, 40.0));
                }
            }
        } catch (Exception e) {
            // Exception handling & logging as requested
            System.err.println("[Weaver] Error during T-Coordinate regex extraction: " + e.getMessage());
        }

        char[] chars = text.toCharArray(); // Java 的 char 天然對齊 UTF-16 Unicode 碼元
        int length = chars.length;
        int i = 0;

        while (i < length) {
            TrieNode current = root;
            String longestMatchNodeId = null;
            int longestMatchLength = 0;

            for (int j = i; j < length; j++) {
                char c = chars[j];
                TrieNode next = current.children.get(c);
                if (next == null) {
                    break;
                }
                current = next;
                if (current.nodeId != null) {
                    longestMatchNodeId = current.nodeId;
                    longestMatchLength = j - i + 1;
                }
            }

            if (longestMatchNodeId != null) {
                String matchedText = new String(chars, i, longestMatchLength);
                matches.add(new DrosMatch(longestMatchNodeId, i, i + longestMatchLength, matchedText));
                i += longestMatchLength; // 步進最長匹配寬度，熔斷重複短詞
            } else {
                i++;
            }
        }

        return matches;
    }

    public DrosNode getNode(String nodeId) {
        return nodeMap.get(nodeId);
    }

    public Collection<DrosNode> getAllNodes() {
        return nodeMap.values();
    }
}
