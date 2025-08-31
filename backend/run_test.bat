@echo off
echo run code coverage report
echo report will be generated: target/site/jacoco/index.html
mvn clean test
mvn jacoco:report