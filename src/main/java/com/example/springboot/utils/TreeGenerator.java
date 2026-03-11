package com.example.springboot.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * DFA树（前缀树/字典树）生成器
 * 
 * <p>类作用说明：
 * 本类负责将敏感词构建成DFA树结构（Trie树）。前缀树是一种专门用于字符串匹配的树形数据结构，
 * 每个节点代表一个字符，从根节点到某个节点的路径代表一个前缀。
 * 
 * <p>前缀树构建原理：
 * 1. 根节点：不包含任何字符，作为树的起点
 * 2. 中间节点：每个节点存储一个字符及其子节点的映射关系
 * 3. 终止节点：在敏感词的最后一个字符节点添加特殊的终止标记"^"
 * 
 * <p>举例说明：
 * 假设有敏感词["中国", "中国人"]，构建的树结构如下：
 * <pre>
 *     root
 *      └─ 中
 *          └─ 国
 *              └─ ^ (标记"中国"结束)
 *              └─ 人
 *                  └─ ^ (标记"中国人"结束)
 * </pre>
 * 
 * @author hymer
 */
public class TreeGenerator {
    /**
     * 将敏感词添加到DFA树中（公共入口方法）
     * 
     * <p>方法说明：
     * 该方法是添加敏感词到树的公共入口，初始化索引为0，开始递归构建树结构。
     * 
     * @param tree DFA树的根节点
     * @param sensitiveWord 待添加的敏感词
     */
    public static void addWord2Tree(Map<String, Map> tree, String sensitiveWord) {
        // 从索引0开始递归添加敏感词到树中
        addWord2Tree(tree, sensitiveWord, 0);
    }

    /**
     * 递归地将敏感词添加到DFA树中
     * 
     * <p>方法说明：
     * 该方法通过递归的方式构建DFA树，每次处理敏感词的一个字符。
     * 如果当前字符对应的子节点不存在，则创建新节点；如果存在，则复用节点。
     * 
     * <p>递归逻辑：
     * 1. 基准情况：当索引等于敏感词长度时，说明已到达敏感词末尾，添加终止标记
     * 2. 递归步骤：取出当前字符，获取或创建对应的子树，继续递归处理下一个字符
     * 
     * @param tree 当前节点（子树的根）
     * @param word 待添加的敏感词
     * @param index 当前处理的字符索引
     * @return 构建完成的子树
     */
    private static Map<String, Map> addWord2Tree(Map<String, Map> tree,
                                                 String word, int index) {
        // 基准情况：索引等于单词长度，说明已遍历完所有字符
        if (index == word.length()) {
            // 在当前节点添加终止标记"^"，并存储敏感词的完整信息和长度
            tree.put(DFAUtil.TREE_END_KEY, generateWordMap(word));
            return tree;
        }
        // 获取当前字符（从index到index+1）
        String next = word.substring(index, index + 1);
        // 尝试从树中获取该字符对应的子树
        Map<String, Map> subTree = tree.get(next);
        // 如果子树不存在，创建一个新的HashMap作为子树
        if (subTree == null) { 
            subTree = new HashMap<String, Map>();
        }
        // 递归调用：将子树作为新的根，继续处理下一个字符（index+1）
        // 并将结果放回当前节点的子树映射中
        tree.put(next, addWord2Tree(subTree, word, index + 1));
        return tree;
    }

    /**
     * 生成敏感词的元数据映射
     * 
     * <p>方法说明：
     * 该方法创建一个Map对象，用于存储敏感词的完整信息和长度。
     * 这些信息存储在终止节点，当匹配到该节点时，可以获取到完整的敏感词。
     * 
     * <p>存储内容：
     * - WORD_VALUE ("v"): 存储敏感词的完整字符串
     * - WORD_LENGTH ("l"): 存储敏感词的长度
     * 
     * @param word 敏感词
     * @return 包含敏感词信息的Map对象
     */
    private static Map<String, Object> generateWordMap(String word) {
        // 创建Map对象存储敏感词的元数据
        Map<String, Object> wordMap = new HashMap<String, Object>();
        // 存储敏感词的完整内容
        wordMap.put(DFAUtil.WORD_VALUE, word);
        // 存储敏感词的长度
        wordMap.put(DFAUtil.WORD_LENGTH, word.length());
        return wordMap;
    }
}
