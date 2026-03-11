package com.example.springboot.utils;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 文本分析工具类
 * 
 * <p>类作用说明：
 * 本类负责基于DFA树对文本进行分析，包括敏感词查找、替换、标记等功能。
 * 通过遍历DFA树，快速定位文本中的敏感词，并进行相应的处理。
 * 
 * <p>DFA匹配原理：
 * 1. 从文本的起始位置开始，逐个字符遍历
 * 2. 对于每个位置，在DFA树中查找匹配的路径
 * 3. 如果遇到终止标记，则记录找到的敏感词
 * 4. 继续匹配，直到无法匹配为止
 * 
 * @author hymer
 */
public class TextAnalysis {

   /**
    * 分析文本，返回所有找到的敏感词
    * 
    * <p>方法说明：
    * 该方法是敏感词查找的公共入口，它会扫描整个文本，
    * 找出所有匹配的敏感词并返回。
    * 
    * <p>匹配策略：
    * - 从文本的第一个字符开始，逐个位置进行匹配
    * - 对于每个位置，尝试从该位置开始匹配敏感词
    * - 使用LinkedHashSet存储结果，保证敏感词的首次出现顺序且不重复
    * 
    * @param tree DFA敏感词树
    * @param text 待分析的文本
    * @return 包含所有敏感词的Set集合，按首次出现顺序排列
    */
   public Set<String> analysis(Map<String, Map> tree, String text) {
      // 创建LinkedHashSet存储找到的敏感词，保持顺序且去重
      Set<String> words = new LinkedHashSet<String>();
      // 参数校验：文本不能为null或空
      if (text != null && text.trim().length() > 0) {
         // 调用私有方法执行分析
         analysis(tree, text, words);
      }
      return words;
   }

   /**
    * 替换文本中的敏感词
    * 
    * <p>方法说明：
    * 该方法会扫描文本中的所有敏感词，并将其替换为指定的字符。
    * 替换时会保留敏感词的长度，确保文本格式不变。
    * 
    * <p>替换策略：
    * - 从文本起始位置开始，逐个字符匹配
    * - 找到敏感词后，用指定字符替换敏感词的每个字符
    * - 处理敏感词嵌套或重叠时，避免重复替换
    * - 使用StringBuffer提高字符串拼接效率
    * 
    * @param tree DFA敏感词树
    * @param text 待处理的文本
    * @param replacement 用于替换敏感词的字符，如果为null则使用默认的'*'
    * @return 替换后的文本
    */
   public String replace(Map<String, Map> tree, String text,
         Character replacement) {
      // 如果未指定替换字符，使用默认的'*'
      if (replacement == null) {
         replacement = DFAUtil.DEFAULT_REPLACEMENT;
      }
      // 参数校验：文本不能为null或空
      if (text != null && text.trim().length() > 0) {
         // 创建StringBuffer用于构建结果字符串
         StringBuffer sb = new StringBuffer("");
         // 调用私有方法执行替换操作
         replace(tree, text, 0, replacement, sb);
         return sb.toString();
      }
      // 如果文本为空，直接返回原文本
      return text;
   }

   /**
    * 标记文本中的敏感词
    * 
    * <p>方法说明：
    * 该方法会在文本中找出所有敏感词，并使用指定的标签对其进行标记。
    * 标记通常用于在前端高亮显示敏感词，提示用户注意。
    * 
    * <p>标记策略：
    * - 从文本起始位置开始，逐个字符匹配敏感词
    * - 找到敏感词后，在其前后插入开始标签和结束标签
    * - 处理敏感词嵌套或重叠时，优化标签位置，避免冗余嵌套
    * - 使用StringBuffer提高字符串拼接效率
    * 
    * @param tree DFA敏感词树
    * @param text 待处理的文本
    * @param startTag 敏感词的开始标记标签（如HTML标签）
    * @param endTag 敏感词的结束标记标签（如HTML标签）
    * @return 包含敏感词标记的文本
    * @author hymer
    */
   public String mark(Map<String, Map> tree, String text, String startTag,
                   String endTag) {
      // 参数校验：文本不能为null或空
      if (text != null && text.trim().length() > 0) {
         // 创建StringBuffer用于构建结果字符串
         StringBuffer sb = new StringBuffer("");
         // 调用私有方法执行标记操作
         mark(tree, text, 0, startTag, endTag, sb);
         return sb.toString();
      }
      // 如果文本为空，直接返回原文本
      return text;
   }

   /**
    * 私有方法：标记文本中的敏感词（具体实现）
    * 
    * <p>方法说明：
    * 该方法是标记操作的核心实现，使用DFA算法遍历文本，标记所有敏感词。
    * 通过last变量记录已处理的位置，避免重复标记或遗漏字符。
    * 
    * <p>标记逻辑：
    * 1. 遍历文本的每个位置
    * 2. 对每个位置，使用findMaxWord查找以该位置开始的最长敏感词
    * 3. 如果找到敏感词，添加标记；否则添加原字符
     * 4. 使用last变量记录已处理的文本位置
     * 5. 处理敏感词重叠时，通过insert方法优化标签位置
     * 
    * @param tree DFA敏感词树
    * @param text 待处理的文本
    * @param index 当前处理的位置索引
    * @param startTag 开始标记标签
    * @param endTag 结束标记标签
    * @param sb 用于构建结果的StringBuffer
    */
   private void mark(Map<String, Map> tree, String text, int index,
                  String startTag, String endTag, StringBuffer sb) {
      // 记录已经处理到的文本位置，用于处理敏感词重叠的情况
      int last = 0;
      // 获取文本总长度
      int textLen = text.length();
      // 遍历文本的每个字符
      while (index < textLen) {
         // 获取当前位置的字符
         String tmp = text.substring(index, index + 1);
         // 获取从当前位置开始的子串
         String nexts = text.substring(index);
         // 初始化敏感词为空
         String word = "";
         // 使用DFA算法查找从当前位置开始的最长敏感词
         word = findMaxWord(tree, nexts, 0, word);
         // 如果找到了敏感词
         if (!"".equals(word)) {
            // 获取敏感词长度
            int wordLen = word.length();
            // 如果当前位置未被处理过
            if (index >= last) {
               // 直接添加标记后的敏感词
               sb.append(startTag + word + endTag);
            } else {
               // 如果当前位置已被处理（敏感词重叠）
               // 检查是否还有未标记的字符
               if (last < index + wordLen) {
                  // 在结束标签前插入未标记的字符
                  sb.insert(sb.length() - endTag.length(),
                        text.substring(last, index + wordLen));
               }
            }
            // 更新已处理位置为敏感词结束位置
            last = index + wordLen;
         } else {
            // 如果未找到敏感词，且当前位置未被处理过
            if (index >= last) {
               // 添加原字符
               sb.append(tmp);
            }
         }
         // 移动到下一个位置
         index++;
      }
   }

   /**
    * 使用DFA算法查找从指定位置开始的最长敏感词
    * 
    * <p>方法说明：
    * 该方法通过递归遍历DFA树，查找从给定位置开始能匹配的最长敏感词。
     * 使用贪心算法策略，优先匹配更长的敏感词。
    * 
    * <p>查找逻辑：
    * 1. 获取当前位置的字符，在树中查找对应的子节点
     * 2. 如果找到子节点，检查是否有终止标记
     * 3. 如果有终止标记，记录该敏感词
    * 4. 继续向下匹配，直到无法匹配为止
    * 5. 返回匹配到的最长敏感词
     * 
    * <p>贪心策略：
    * 即使已经找到一个敏感词，如果还能继续匹配，会继续尝试匹配更长的敏感词。
    * 例如：如果"中国"和"中国人"都是敏感词，会优先返回"中国人"。
    * 
    * @param tree 当前DFA树的节点
    * @param text 待匹配的文本
    * @param index 当前匹配的位置
    * @param word 当前已找到的最长敏感词
    * @return 匹配到的最长敏感词，如果没有匹配则返回空字符串
    */
   private String findMaxWord(Map<String, Map> tree, String text, int index,
         String word) {
      // 在树中查找当前字符对应的子树
      Map<String, Map> subTree = tree.get(text.substring(index, index + 1));
      // 如果找到了对应的子树（说明字符匹配）
      if (subTree != null) {
         // 检查该节点是否有终止标记（说明这里是一个敏感词的结束）
         Map<String, Object> end = subTree.get(DFAUtil.TREE_END_KEY);
         // 如果有终止标记，说明找到了一个敏感词
         if (end != null) {
            // 获取敏感词的完整内容
            String sensitiveWord = (String) end.get(DFAUtil.WORD_VALUE);
            // 使用贪心策略：保留更长的敏感词
            if (word.length() < sensitiveWord.length()) {
               word = sensitiveWord;
            }
         }
         // 如果还有下一个字符可以匹配，并且当前节点还有子节点（可能匹配更长的词）
         if ((index + 1) < text.length()
               && (end == null || subTree.size() > 1)) {
            // 递归调用，继续匹配下一个字符
            return findMaxWord(subTree, text, index + 1, word);
         }
      }
      // 返回找到的最长敏感词
      return word;
   }

   private void analysis(Map<String, Map> tree, String text, Set<String> words) {
      int index = 0;
      while (index < text.length()) {
         findWord(tree, text, index, words);
         index++;
      }
   }

   private void findWord(Map<String, Map> tree, String text, int index,
         Set<String> words) {
      Map<String, Map> subTree = tree.get(text.substring(index, index + 1));
      if (subTree != null) {
         Map<String, Object> end = subTree.get(DFAUtil.TREE_END_KEY);
         if (end != null) {
            words.add((String) end.get(DFAUtil.WORD_VALUE));
         }
         if ((index + 1) < text.length()
               && (end == null || subTree.size() > 1)) {
            findWord(subTree, text, index + 1, words);
         }
      }
   }

   private void replace(Map<String, Map> tree, String text, int index,
         char replacement, StringBuffer sb) {
      int last = 0;
      int textLen = text.length();
      while (index < textLen) {
         String tmp = text.substring(index, index + 1);
         String nexts = text.substring(index);
         String word = "";
         word = findMaxWord(tree, nexts, 0, word);
         if (!"".equals(word)) {
            int replaceLen = 0;
            int wordLen = word.length();
            if (index >= last) {
               replaceLen = wordLen;
            } else {
               replaceLen = index + wordLen - last;
            }
            while (replaceLen > 0) {
               sb.append(replacement);
               replaceLen--;
            }
            last = index + wordLen;
         } else {
            if (index >= last) {
               sb.append(tmp);
            }
         }
         index++;
      }
   }

}
