package com.appsbj.starter.util.core;

import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Markdown 转 Word 文档工具类
 * 
 * <p>功能说明：</p>
 * <ul>
 *   <li>支持将 Markdown 格式文件转换为 Word (.docx) 格式</li>
 *   <li>支持标题（### 三级标题）</li>
 *   <li>支持列表项（- 开头）</li>
 *   <li>支持加粗文本（**text**）</li>
 *   <li>支持普通段落</li>
 * </ul>
 * 
 * <p>使用方法：</p>
 * <pre>{@code
 * // 方式1：命令行运行
 * java -cp starter-util-core.jar com.appsbj.starter.util.core.MarkdownToWord input.md output.docx
 * 
 * // 方式2：在代码中调用
 * MarkdownToWord.convert("input.md", "output.docx");
 * }</pre>
 * 
 * <p>参数说明：</p>
 * <ul>
 *   <li>第一个参数：输入的 Markdown 文件路径（必需）</li>
 *   <li>第二个参数：输出的 Word 文件路径（可选，默认为输入文件名.docx）</li>
 * </ul>
 * 
 * <p>示例：</p>
 * <pre>{@code
 * // 指定输入和输出文件
 * java MarkdownToWord document.md document.docx
 * 
 * // 只指定输入文件，输出文件自动生成
 * java MarkdownToWord document.md
 * // 将生成 document.docx
 * }</pre>
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class MarkdownToWord {

    private static final Logger logger = LoggerFactory.getLogger(MarkdownToWord.class);

    /**
     * 主方法，支持命令行参数
     * 
     * @param args 命令行参数
     *             args[0]: 输入的 Markdown 文件路径（必需）
     *             args[1]: 输出的 Word 文件路径（可选）
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("错误：请指定输入的 Markdown 文件路径");
            System.err.println("使用方法：");
            System.err.println("  java MarkdownToWord <输入文件> [输出文件]");
            System.err.println("示例：");
            System.err.println("  java MarkdownToWord document.md document.docx");
            System.err.println("  java MarkdownToWord document.md");
            System.exit(1);
            return;
        }

        String inputFile = args[0];
        String outputFile;

        // 如果指定了输出文件，使用指定的；否则自动生成
        if (args.length >= 2) {
            outputFile = args[1];
        } else {
            // 自动生成输出文件名：将 .md 扩展名替换为 .docx
            if (inputFile.toLowerCase().endsWith(".md")) {
                outputFile = inputFile.substring(0, inputFile.length() - 3) + ".docx";
            } else {
                outputFile = inputFile + ".docx";
            }
        }

        try {
            convert(inputFile, outputFile);
            System.out.println("转换完成！输出文件: " + outputFile);
        } catch (Exception e) {
            logger.error("转换失败：", e);
            System.err.println("转换失败：" + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * 将 Markdown 文件转换为 Word 文档
     * 
     * @param inputFile  输入的 Markdown 文件路径
     * @param outputFile 输出的 Word 文件路径
     * @throws IOException 文件读写异常
     */
    public static void convert(String inputFile, String outputFile) throws IOException {
        logger.info("开始转换：{} -> {}", inputFile, outputFile);

        // 检查输入文件是否存在
        if (!Files.exists(Paths.get(inputFile))) {
            throw new FileNotFoundException("输入文件不存在: " + inputFile);
        }

        // 读取 markdown 文件
        String content = new String(Files.readAllBytes(Paths.get(inputFile)), "UTF-8");

        // 创建 Word 文档
        XWPFDocument document = new XWPFDocument();

        try {
            // 解析并转换内容
            convertMarkdownToWord(content, document);

            // 保存文档
            try (FileOutputStream out = new FileOutputStream(outputFile)) {
                document.write(out);
            }

            logger.info("转换成功：{} -> {}", inputFile, outputFile);
        } finally {
            // 确保文档资源被释放
            document.close();
        }
    }

    /**
     * 将 Markdown 内容转换为 Word 文档内容
     * 
     * @param markdown Markdown 文本内容
     * @param document Word 文档对象
     */
    private static void convertMarkdownToWord(String markdown, XWPFDocument document) {
        String[] lines = markdown.split("\n");

        for (String line : lines) {
            line = line.trim();

            if (line.isEmpty()) {
                // 空行，添加段落间距
                XWPFParagraph para = document.createParagraph();
                para.setSpacingAfter(100);
                continue;
            }

            // 处理标题
            if (line.startsWith("###")) {
                String titleText = line.substring(3).trim();
                titleText = processInlineFormatting(titleText);
                XWPFParagraph para = document.createParagraph();
                para.setSpacingAfter(200);
                XWPFRun run = para.createRun();
                run.setText(titleText);
                run.setBold(true);
                run.setFontSize(14);
                continue;
            }

            // 处理列表项
            if (line.startsWith("- ")) {
                String listText = line.substring(2).trim();
                listText = processInlineFormatting(listText);
                XWPFParagraph para = document.createParagraph();
                para.setIndentationLeft(400);
                para.setSpacingAfter(100);
                XWPFRun run = para.createRun();
                run.setText("• " + listText);
                run.setFontSize(11);
                continue;
            }

            // 处理普通段落
            XWPFParagraph para = document.createParagraph();
            para.setSpacingAfter(150);

            // 处理段落中的加粗和普通文本
            processParagraphWithFormatting(para, line);
        }
    }

    /**
     * 处理段落中的格式化文本（加粗等）
     * 
     * @param para 段落对象
     * @param text 文本内容
     */
    private static void processParagraphWithFormatting(XWPFParagraph para, String text) {
        // 匹配加粗文本 **text**
        Pattern boldPattern = Pattern.compile("\\*\\*(.*?)\\*\\*");
        Matcher matcher = boldPattern.matcher(text);

        int lastEnd = 0;
        while (matcher.find()) {
            // 添加加粗前的普通文本
            if (matcher.start() > lastEnd) {
                String normalText = text.substring(lastEnd, matcher.start());
                XWPFRun run = para.createRun();
                run.setText(normalText);
                run.setFontSize(11);
            }

            // 添加加粗文本
            String boldText = matcher.group(1);
            XWPFRun run = para.createRun();
            run.setText(boldText);
            run.setBold(true);
            run.setFontSize(11);

            lastEnd = matcher.end();
        }

        // 添加剩余的普通文本
        if (lastEnd < text.length()) {
            String remainingText = text.substring(lastEnd);
            XWPFRun run = para.createRun();
            run.setText(remainingText);
            run.setFontSize(11);
        }

        // 如果没有匹配到任何加粗，直接添加整个文本
        if (lastEnd == 0) {
            XWPFRun run = para.createRun();
            run.setText(text);
            run.setFontSize(11);
        }
    }

    /**
     * 处理行内格式化（移除加粗标记，保留文本）
     * 
     * @param text 文本内容
     * @return 处理后的文本
     */
    private static String processInlineFormatting(String text) {
        // 移除加粗标记，保留文本（在段落处理中会单独处理格式）
        return text.replace("**", "");
    }
}
