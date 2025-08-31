package com.hsbc.fraud.resilience;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 弹性测试报告生成器
 * 用于生成详细的弹性测试结果报告
 */
public class ResilienceTestReportGenerator implements TestExecutionListener {
    
    private final List<TestResult> testResults = new ArrayList<>();
    private LocalDateTime testStartTime;
    private LocalDateTime testEndTime;
    
    @Override
    public void executionStarted(TestIdentifier testIdentifier) {
        if (testStartTime == null) {
            testStartTime = LocalDateTime.now();
        }
    }
    
    @Override
    public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
        if (testIdentifier.isTest() && testIdentifier.getDisplayName().contains("弹性测试")) {
            TestResult result = new TestResult();
            result.testName = testIdentifier.getDisplayName();
            result.status = testExecutionResult.getStatus().toString();
            result.duration = System.currentTimeMillis(); // 简化处理
            
            if (testExecutionResult.getThrowable().isPresent()) {
                result.errorMessage = testExecutionResult.getThrowable().get().getMessage();
            }
            
            testResults.add(result);
        }
        testEndTime = LocalDateTime.now();
    }
    
    public void generateReport(String outputPath) {
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(generateHtmlReport());
        } catch (IOException e) {
            System.err.println("生成弹性测试报告失败: " + e.getMessage());
        }
    }
    
    private String generateHtmlReport() {
        StringBuilder html = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        html.append("<!DOCTYPE html>\n")
            .append("<html lang='zh-CN'>\n")
            .append("<head>\n")
            .append("    <meta charset='UTF-8'>\n")
            .append("    <title>弹性测试报告 (Resilience Test Report)</title>\n")
            .append("    <style>\n")
            .append("        body { font-family: Arial, sans-serif; margin: 20px; }\n")
            .append("        .header { background: #f4f4f4; padding: 20px; border-radius: 5px; }\n")
            .append("        .summary { margin: 20px 0; }\n")
            .append("        .test-result { margin: 10px 0; padding: 10px; border-left: 4px solid #ddd; }\n")
            .append("        .success { border-left-color: #4CAF50; background: #f1f8e9; }\n")
            .append("        .failure { border-left-color: #f44336; background: #ffebee; }\n")
            .append("        .error { border-left-color: #ff9800; background: #fff3e0; }\n")
            .append("        .metrics { display: flex; gap: 20px; margin: 20px 0; }\n")
            .append("        .metric-card { background: #f9f9f9; padding: 15px; border-radius: 5px; flex: 1; }\n")
            .append("    </style>\n")
            .append("</head>\n")
            .append("<body>\n");
        
        // 报告头部
        html.append("    <div class='header'>\n")
            .append("        <h1>🛡️ 实时欺诈检测系统 - 弹性测试报告</h1>\n")
            .append("        <p><strong>测试时间:</strong> ")
            .append(testStartTime != null ? testStartTime.format(formatter) : "未知")
            .append(" - ")
            .append(testEndTime != null ? testEndTime.format(formatter) : "未知")
            .append("</p>\n")
            .append("        <p><strong>测试环境:</strong> Spring Boot Test Environment</p>\n")
            .append("    </div>\n");
        
        // 测试摘要
        int totalTests = testResults.size();
        long successCount = testResults.stream().mapToLong(r -> "SUCCESSFUL".equals(r.status) ? 1 : 0).sum();
        long failureCount = totalTests - successCount;
        
        html.append("    <div class='summary'>\n")
            .append("        <h2>📊 测试摘要</h2>\n")
            .append("        <div class='metrics'>\n")
            .append("            <div class='metric-card'>\n")
            .append("                <h3>总测试数</h3>\n")
            .append("                <p style='font-size: 24px; color: #333;'>").append(totalTests).append("</p>\n")
            .append("            </div>\n")
            .append("            <div class='metric-card'>\n")
            .append("                <h3>成功测试</h3>\n")
            .append("                <p style='font-size: 24px; color: #4CAF50;'>").append(successCount).append("</p>\n")
            .append("            </div>\n")
            .append("            <div class='metric-card'>\n")
            .append("                <h3>失败测试</h3>\n")
            .append("                <p style='font-size: 24px; color: #f44336;'>").append(failureCount).append("</p>\n")
            .append("            </div>\n")
            .append("            <div class='metric-card'>\n")
            .append("                <h3>成功率</h3>\n")
            .append("                <p style='font-size: 24px; color: #2196F3;'>")
            .append(totalTests > 0 ? String.format("%.1f%%", (double) successCount / totalTests * 100) : "0%")
            .append("</p>\n")
            .append("            </div>\n")
            .append("        </div>\n")
            .append("    </div>\n");
        
        // 详细测试结果
        html.append("    <div class='details'>\n")
            .append("        <h2>🔍 详细测试结果</h2>\n");
        
        for (TestResult result : testResults) {
            String cssClass = "SUCCESSFUL".equals(result.status) ? "success" : "failure";
            html.append("        <div class='test-result ").append(cssClass).append("'>\n")
                .append("            <h3>").append(result.testName).append("</h3>\n")
                .append("            <p><strong>状态:</strong> ").append(result.status).append("</p>\n");
            
            if (result.errorMessage != null) {
                html.append("            <p><strong>错误信息:</strong> ").append(result.errorMessage).append("</p>\n");
            }
            
            html.append("        </div>\n");
        }
        
        html.append("    </div>\n");
        
        // 弹性测试关键指标
        html.append("    <div class='resilience-metrics'>\n")
            .append("        <h2>🚀 弹性测试关键指标</h2>\n")
            .append("        <ul>\n")
            .append("            <li><strong>并发处理能力:</strong> 测试50个并发请求的处理能力</li>\n")
            .append("            <li><strong>异步处理稳定性:</strong> 验证异步任务的可靠完成</li>\n")
            .append("            <li><strong>异常恢复能力:</strong> 测试系统从各种异常中恢复的能力</li>\n")
            .append("            <li><strong>日志系统弹性:</strong> 验证大量日志记录的处理能力</li>\n")
            .append("        </ul>\n")
            .append("    </div>\n");
        
        // 建议和改进
        html.append("    <div class='recommendations'>\n")
            .append("        <h2>💡 改进建议</h2>\n");
        
        if (failureCount > 0) {
            html.append("        <div class='test-result error'>\n")
                .append("            <h3>⚠️ 需要关注的问题</h3>\n")
                .append("            <ul>\n")
                .append("                <li>有 ").append(failureCount).append(" 个弹性测试失败，需要检查系统稳定性</li>\n")
                .append("                <li>建议增加重试机制和熔断器模式</li>\n")
                .append("                <li>考虑实施更完善的监控和告警机制</li>\n")
                .append("            </ul>\n")
                .append("        </div>\n");
        } else {
            html.append("        <div class='test-result success'>\n")
                .append("            <h3>✅ 系统弹性表现良好</h3>\n")
                .append("            <ul>\n")
                .append("                <li>所有弹性测试均通过，系统具备良好的容错能力</li>\n")
                .append("                <li>建议定期执行弹性测试以确保持续稳定</li>\n")
                .append("                <li>可以考虑增加更复杂的故障场景测试</li>\n")
                .append("            </ul>\n")
                .append("        </div>\n");
        }
        
        html.append("    </div>\n");
        
        html.append("    <footer style='margin-top: 40px; padding: 20px; background: #f4f4f4; text-align: center;'>\n")
            .append("        <p>报告生成时间: ").append(LocalDateTime.now().format(formatter)).append("</p>\n")
            .append("        <p>HSBC 实时欺诈检测系统 - 弹性测试报告</p>\n")
            .append("    </footer>\n");
        
        html.append("</body>\n</html>");
        
        return html.toString();
    }
    
    private static class TestResult {
        String testName;
        String status;
        long duration;
        String errorMessage;
    }
}