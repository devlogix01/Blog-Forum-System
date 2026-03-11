package com.example.springboot.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
    
/**
 * DFA（Deterministic Finite Automaton，确定有限自动机）敏感词过滤工具类
 * 
 * <p>类作用说明：
 * 本类提供了一套完整的敏感词过滤解决方案，基于DFA算法实现。DFA算法是一种高效的字符串匹配算法，
 * 通过预先构建敏感词的前缀树（字典树/Trie树），将敏感词的匹配过程转化为状态转移，实现O(n)的时间复杂度。
 * 
 * <p>DFA算法原理：
 * 1. 预处理阶段：将所有敏感词构建成一个树形结构，每个节点表示一个字符
 * 2. 匹配阶段：从文本的起始位置开始，沿着树结构逐个字符匹配
 * 3. 状态转移：当遇到匹配的字符时，继续向下遍历；遇到不匹配字符时，跳过
 * 4. 终止判断：当到达树的终止标记时，表示找到了一个完整的敏感词
 * 
 * <p>优势：
 * - 匹配速度快，时间复杂度为O(n)，n为文本长度
 * - 支持敏感词的动态添加
 * - 支持敏感词查找、替换、标记等功能
 * 
 * @author hymer
 */
@Slf4j
@SuppressWarnings({ "rawtypes", "unchecked" })
@Component
public class DFAUtil {
   // 存储所有敏感词的集合，用于去重
   private static Set<String> WORDS = new HashSet<String>();
   // 由敏感词生成的DFA树（前缀树），使用ConHashMap保证线程安全
   private static Map<String, Map> TREE = new ConcurrentHashMap<String, Map>();
   /* 在树当中标志一个词的结束，使用特殊字符"^"作为终止标记 */
   public static final String TREE_END_KEY = "^";
   // 敏感词value标记，用于存储敏感词的完整内容
   public static final String WORD_VALUE = "v";
   // 敏感词长度标记，用于存储敏感词的长度
   public static final String WORD_LENGTH = "l";
   // 默认替换字符，当替换敏感词时使用
   public static final char DEFAULT_REPLACEMENT = '*';
   // 默认起始标记，用于HTML格式标记敏感词（红色字体）
   public static final String DEFAULT_START_TAG = "<font color=\"red\">";
   // 默认结束标记，用于HTML格式标记敏感词
   public static final String DEFAULT_END_TAG = "</font>";

   /**
    * 添加敏感词到过滤器中
    * 
    * <p>方法说明：
    * 该方法用于批量添加敏感词。添加敏感词时，会将敏感词构建到DFA树结构中。
    * 如果敏感词已经存在，则不会重复添加。
    * 
    * @param words 敏感词数组，支持一次添加多个敏感词
    * @author hymer
    */
   public void addSensitiveWords(String[] words) {
      // 参数校验：空数组或null直接返回
      if (words == null || words.length == 0) {
         return;
      }
      // 检查敏感词是否包含非法字符
      check(words);
      // 将敏感词添加到DFA树中
      addWords(words);
   }

   /**
    * 在文本中查找所有敏感词
    * 
    * <p>方法说明：
    * 该方法使用DFA算法遍历文本，找出所有匹配的敏感词。
    * 查找结果使用LinkedHashSet存储，保证敏感词的出现顺序且不重复。
    * 
    * <p>DFA查找原理：
    * 从文本的每个位置开始，沿着DFA树进行匹配。如果遇到树节点的终止标记"^"，
    * 则表示找到了一个敏感词，将其加入结果集。
    * 
    * @param text 待分析的文本内容
    * @return 包含所有敏感词的Set集合，按首次出现顺序排列
    * @author hymer
    */
   public Set<String> find(String text) {
      // 创建文本分析对象并执行分析
      return new TextAnalysis().analysis(TREE, text);
   }

   /**
    * 将文本中的敏感词替换为指定字符
    * 
    * <p>方法说明：
    * 该方法会扫描文本中的所有敏感词，并将其替换为指定的字符（如'*'）。
    * 替换时会保留敏感词的长度，即敏感词有几个字就替换为几个指定字符。
    * 
    * <p>替换原理：
    * 使用DFA算法找到所有敏感词及其位置，然后对敏感词部分进行字符替换。
    * 处理敏感词嵌套情况时，会优先替换最长的敏感词。
    * 
    * @param text 包含敏感词的原始文本
    * @param replacement 用于替换敏感词的字符，如果为null则使用默认的'*'
    * @return 替换后的文本
    */
   public String replace(String text, Character replacement) {
      // 创建文本分析对象并执行替换操作
      return new TextAnalysis().replace(TREE, text, replacement);
   }

   /**
    * 过滤文本并将敏感词用HTML标签标记
    * 
    * <p>方法说明：
    * 该方法会在文本中找出所有敏感词，并使用HTML标签对其进行标记。
    * 默认使用红色字体标签标记敏感词，方便在网页中高亮显示。
    * 
    * <p>标记原理：
    * 使用DFA算法找到所有敏感词及其位置，然后在敏感词前后插入HTML标签。
    * 处理敏感词嵌套或重叠情况时，会优化标记的位置，避免多余的标签嵌套。
    * 
    * @param text 待过滤的文本内容
    * @return 包含敏感词标记的HTML文本
    * @author hymer
    */
   public String filter(String text) {
      // 创建文本分析对象并执行标记操作，使用默认的HTML红色字体标签
      return new TextAnalysis().mark(TREE, text, DEFAULT_START_TAG, DEFAULT_END_TAG);
   }


   /**
    * 检查敏感词是否包含非法字符
    * 
    * <p>方法说明：
    * 由于"^"字符在DFA树中用作终止标记，因此敏感词不能包含该字符。
    * 该方法会在添加敏感词前进行检查，如果发现非法字符则抛出异常。
    * 
    * @param words 待检查的敏感词数组
    */
   private void check(String... words) {
      // 遍历所有敏感词
      for (String word : words) {
         // 检查是否包含终止标记字符"^"
         if (word != null && word.contains(TREE_END_KEY)) {
            throw new RuntimeException("包含非法字符：" + TREE_END_KEY);
         }
      }
   }

   /**
    * 将敏感词添加到DFA树中
    * 
    * <p>方法说明：
    * 该方法负责将敏感词构建到DFA树结构中。首先去除敏感词两端的空格，
    * 然后检查长度限制，最后调用TreeGenerator将敏感词添加到树中。
    * 
    * <p>构建原理：
    * - 使用Set集合WORDS存储敏感词，实现去重功能
    * - 通过TreeGenerator.addWord2Tree方法，将敏感词的每个字符作为树的节点
    * - 在敏感词的最后一个字符节点处添加终止标记"^"
    * 
    * @param sensitiveWords 待添加的敏感词数组
    */
   private void addWords(String... sensitiveWords) {
      // 遍历所有敏感词
      for (String word : sensitiveWords) {
         // 跳过空词
         if (word != null && !word.trim().equals("")) {
            // 去除首尾空格
            word = word.trim();
            int len = word.length();
            // 限制敏感词最大长度，防止过长的敏感词影响性能
            if (len > 1024) {
               throw new RuntimeException("敏感词太长[最长1024]!");
            }
            // 添加该词到Set集合，如果未重复（add返回true），则添加到DFA树
            if (WORDS.add(word)) {
               TreeGenerator.addWord2Tree(TREE, word);
            }
         }
      }
   }

   /**
    * 打印DFA树结构（调试用）
    * 
    * <p>方法说明：
    * 该方法用于递归打印DFA树的完整结构，方便调试和查看敏感词树的构建情况。
    * 
    * <p>打印格式：
    * 通过缩进显示树的层级关系，每个节点显示其对应的字符。
    * 
    * @param wordTree 待打印的DFA树
    * @param level 当前树的层级，用于控制缩进
    */
   @SuppressWarnings("unused")
   private void printTree(Map<String, Map> wordTree, int level) {
      // 如果树为空，直接返回
      if (wordTree == null || wordTree.isEmpty()) {
         return;
      }
      // 获取所有节点的key（字符）
      Iterator<String> it = wordTree.keySet().iterator();
      // 递归遍历树的每个节点
      while (it.hasNext()) {
         String next = it.next();
         Object tmp = wordTree.get(next);
         // 如果是子树，继续递归打印
         if (tmp instanceof Map) {
            printTree((Map) tmp, level + 1);
         }
      }
   }

}
