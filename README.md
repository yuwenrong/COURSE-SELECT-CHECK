# 课程选择校验系统

基于责任链模式的课程时段选择校验框架，支持从 Apollo 等配置中心动态加载校验规则。

## 业务背景

课程矩阵包含 C1-C3 三个阶段，每个阶段包含 6 个季度（暑、秋上、秋下、寒、春上、春下），共 18 个时段节点。用户选择课程时需满足以下规则约束。

## 支持的校验规则

| 规则 | 说明 | 配置项 |
|------|------|--------|
| **连续性校验** | 禁止跳着选择时段 | `forbidSkipSelection` |
| **数量限制** | 限制最多选择的时段数量 | `maxSelectionCount` |
| **跨阶段校验** | 是否允许跨阶段（C1→C2）选择 | `allowCrossPhase` |
| **单独选择校验** | 指定哪些季度可以单独选择 | `standaloneAllowedQuarters` |
| **结尾校验** | 指定哪些季度不允许作为结尾 | `forbiddenEndQuarters` |
| **快速失败** | 遇到第一个错误立即终止 | `failFast` |

## 快速开始

### 1. 定义用户选择

```java
UserSelection selection = new UserSelection(List.of(
    new TimeSlot(Phase.C1, Quarter.SUMMER),
    new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST),
    new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND)
));
```

### 2. 配置校验规则

```java
ValidationRule rule = ValidationRule.builder()
    .forbidSkipSelection(true)                          // 禁止跳着选
    .maxSelectionCount(5)                               // 最多选5个
    .allowCrossPhase(false)                             // 不允许跨阶段
    .standaloneAllowedQuarters(Set.of(Quarter.SUMMER))  // 仅暑可单独选
    .forbiddenEndQuarters(Set.of(Quarter.SPRING_FIRST)) // 春上不可结尾
    .build();
```

### 3. 执行校验

```java
@Autowired
private CourseSelectionValidationService validationService;

ValidationResult result = validationService.validate(selection, rule);
if (!result.isValid()) {
    result.getErrors().forEach(System.out::println);
}
```

## 项目结构

```
src/main/java/com/example/course_select_check/
├── model/                          # 数据模型
│   ├── Phase.java                  # 阶段枚举 (C1, C2, C3)
│   ├── Quarter.java                # 季度枚举 (暑, 秋上...)
│   ├── TimeSlot.java               # 时段节点
│   ├── ValidationRule.java         # 校验规则配置
│   ├── UserSelection.java          # 用户选择
│   └── ValidationResult.java       # 校验结果
├── validator/                      # 校验器
│   ├── CourseValidator.java        # 校验器接口
│   ├── AbstractValidator.java      # 抽象基类
│   ├── ContinuityValidator.java    # 连续性校验
│   ├── CountLimitValidator.java    # 数量限制校验
│   ├── CrossPhaseValidator.java    # 跨阶段校验
│   ├── StandaloneValidator.java    # 单独选择校验
│   └── EndQuarterValidator.java    # 结尾校验
├── service/                        # 服务层
│   ├── CourseSelectionValidationService.java
│   └── CourseSelectionValidationServiceImpl.java
└── config/
    └── ValidationConfig.java       # Spring配置
```

## 扩展校验器

实现 `CourseValidator` 接口并注册到服务中：

```java
@Component
public class CustomValidator implements CourseValidator {
    @Override
    public ValidationResult validate(UserSelection selection, ValidationRule rule) {
        // 自定义校验逻辑
        return ValidationResult.success();
    }

    @Override
    public String getName() {
        return "CustomValidator";
    }
}
```

## 测试

```bash
mvn test -Dtest=CourseSelectionValidationTest
```

## 设计特点

- **责任链模式**：各校验器职责单一，链路清晰
- **开闭原则**：新增校验器无需修改现有代码
- **配置化**：规则从外部配置加载，支持动态调整
