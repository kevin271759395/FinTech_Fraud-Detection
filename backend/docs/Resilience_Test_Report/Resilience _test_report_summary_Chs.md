The resilience test has completed successfully. Here's a summary of the filtered output:

弹性测试结果 (Resilience Test Results)
测试状态: ✅ BUILD SUCCESS

测试统计:

Tests run: 4

Failures: 0

Errors: 0

Skipped: 0

Time elapsed: 38.865 seconds

关键测试功能验证:

并发测试 - 系统成功处理了100个并发交易，使用5个异步线程池

异步处理 - 所有交易日志都通过异步线程正确处理 (fraud-async-1 到 fraud-async-5)

异常恢复 - 系统在模拟故障后成功恢复，处理了10个恢复测试交易

弹性测试 - 负载测试处理了50/50个交易，平均响应时间109ms

测试覆盖的弹性场景:

高并发交易处理能力

异步消息处理机制

系统故障恢复能力

负载压力下的性能表现