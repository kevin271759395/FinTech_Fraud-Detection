@echo off
echo Starting ResilienceTest...
REM # 方法1: 使用系统属性
REM mvn test -Dtest="ResilienceTest" -Dspring.profiles.active=test
REM # 方法2: 使用Maven属性
REM mvn test -Dtest=ResilienceTest -Dspring.profiles.active=test
REM # 方法3: 最简单的方式
REM mvn test -Dtest=ResilienceTest

mvn test -Dtest=ResilienceTest | findstr /C:"Tests run" /C:"BUILD SUCCESS" /C:"BUILD FAILURE" /C:"ERROR" /C:"弹性测试" /C:"并发测试" /C:"异步处理" /C:"异常恢复"