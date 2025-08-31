# 使用官方JDK镜像作为基础镜像
FROM openjdk:11-jre-slim

# 设置工作目录
WORKDIR /app

# 将构建后的jar文件复制到容器中
COPY target/fraud-detection-1.0.0.jar app.jar

# 复制配置文件
COPY src/main/resources/application.yml /app/application.yml

# 暴露应用运行的端口
EXPOSE 8080

# 设置环境变量
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

# 运行应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --spring.config.location=classpath:/application.yml,file:/app/application.yml"]