# 统一实时特征计算框架

## 简介
基于 Apache Flink 的统一实时特征计算框架，支持：
- 多特征统一计算
- 有状态窗口聚合
- QLExpress 过滤表达式
- 配置化驱动
- 抽象算子架构

## 架构设计
- **配置驱动**：通过 JSON 配置文件定义特征计算逻辑
- **有状态计算**：每个特征维护独立的状态
- **抽象算子**：支持多种聚合算子（count, sum, max, min, avg, countdistinct）
- **统一处理**：单个 ProcessFunction 处理所有特征
- **可扩展**：支持自定义聚合函数、过滤器、Source/Sink

## 快速开始

### 编译
```bash
mvn clean package
```
运行
java -jar target/realtime-feature-framework-1.0.0.jar
配置说明
配置文件位于 src/main/resources/config.json

测试数据
输入数据：src/main/resources/test.csv 输出结果：src/main/resources/sink.csv

支持的聚合算子
count: 计数
sum: 求和
max: 最大值
min: 最小值
avg: 平均值
countdistinct: 去重计数
特性支持
 多特征统一处理
 有状态窗口计算
 QLExpress 过滤
 多种时间窗口（秒、分钟、小时、天）
 多种聚合算子
 文件 Source/Sink
 Kafka Source/Sink
 数据库 Sink
 自定义聚合函数

## 🚀 构建和运行

```bash
# 1. 创建项目目录
mkdir realtime-feature-framework
cd realtime-feature-framework

# 2. 按照上述结构创建所有文件

# 3. 编译打包
mvn clean package

# 4. 运行
java -jar target/realtime-feature-framework-1.0.0.jar
🧪 预期输出示例
运行后生成的 sink.csv 文件内容示例：

7m_fail_sum,A,1000.0,1640995200000
1h_succ_count,A,1,1640995200000
5m_max_line,A,2000.0,1640995200000
7m_fail_sum,A,2500.0,1640995260000
5m_max_line,A,1500.0,1640995260000
7m_fail_sum,B,800.0,1640995320000
5m_max_line,B,800.0,1640995320000
1h_succ_count,A,2,1640995380000
...
✨ 核心特性
抽象算子架构：每个聚合类型都有独立的算子实现
CountDistinct 支持：使用 HashSet 存储去重值
实时计算：每来一条数据立即计算并输出结果
状态管理：窗口结束时清理状态，避免内存泄漏
可扩展性：新增算子只需实现 AggregationOperator 接口
配置驱动：通过 JSON 配置灵活定义特征计算逻辑