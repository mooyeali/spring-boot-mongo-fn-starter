# Kotlin Support in MongoDB Spring Boot Starter

## Overview
This project demonstrates full integration support for both Java and Kotlin in the MongoDB Spring Boot Starter. The starter provides functional field mapping, chain query construction, and generic service interfaces that work seamlessly with both languages.

## Project Structure
```
src/
├── main/
│   ├── java/cn/com/mooyea/mongo/          # Java implementation
│   │   ├── aggregate/                     # Aggregation query components
│   │   ├── annotation/                    # Entity annotations (@Id, @Field, @Indexes)
│   │   ├── application/                   # Demo applications (Java)
│   │   ├── config/                        # Configuration classes
│   │   ├── core/                          # Core interfaces and implementations
│   │   ├── demo/                          # Demo classes
│   │   ├── entity/                        # Entity annotations
│   │   ├── example/                       # Example usage (Java)
│   │   ├── exception/                     # Exception classes
│   │   ├── mapper/                        # Mapper interfaces
│   │   └── service/                       # Service interfaces
│   └── kotlin/cn/com/mooyea/mongo/        # Kotlin implementation
│       ├── demo/                          # Demo classes (Kotlin)
│       ├── web/                           # Controller classes (Kotlin)
│       ├── config/                        # Configuration classes (Kotlin)
│       └── application/                   # Application classes (Kotlin)
└── test/
    └── java/com/example/mongo/            # Test classes (Java)
```

## Key Features

### 1. Functional Field Mapping
Both Java and Kotlin support functional field mapping to avoid hardcoded field names:

**Java:**
```java
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.eq(User::getName, "John");
```

**Kotlin:**
```kotlin
val wrapper = QueryWrapper<User>()
wrapper.eq(User::getName, "John")
```

### 2. Entity Annotations
Support for MongoDB entity annotations in both languages:

**Java:**
```java
@MongoEntity(collection = "users")
public class User {
    @Id
    @Field("_id")
    private String id;
    // ...
}
```

**Kotlin:**
```kotlin
@MongoEntity(collection = "products")
data class Product(
    @Id
    @Field("_id")
    var id: String? = null,
    // ...
)
```

### 3. Generic Service Implementation
The starter provides generic service interfaces that work with both Java and Kotlin:

**Java:**
```java
public class UserService extends MongoServiceImpl<User> {
    // Implementation
}
```

**Kotlin:**
```kotlin
@Service
class ProductService(
    factory: MongoAutoConfiguration.MongoTemplateFactory
) : MongoServiceImpl<Product>(factory.createMongoTemplate(Product::class.java)) {
    // Implementation
}
```

### 4. Aggregation Queries
Full support for complex aggregation queries in both languages:

**Java:**
```java
AggregationWrapper<User> aggregationWrapper = new AggregationWrapper<>();
aggregationWrapper.match(queryWrapper)
    .group(idFields, groupOps)
    .count("total");
```

**Kotlin:**
```kotlin
val aggregationWrapper = AggregationWrapper<User>()
aggregationWrapper.match(queryWrapper)
    .group(idFields, groupOps)
    .count("total")
```

## Usage Examples

### Java Example
See `cn.com.mooyea.mongo.example.UserService` and `cn.com.mooyea.mongo.application.ExampleApplication`

### Kotlin Example
See `cn.com.mooyea.mongo.demo.ProductService` and `cn.com.mooyea.mongo.application.KotlinDemoApplication`

## Maven Configuration
The project uses the Kotlin Maven plugin to compile both Java and Kotlin sources:

```xml
<plugin>
    <groupId>org.jetbrains.kotlin</groupId>
    <artifactId>kotlin-maven-plugin</artifactId>
    <version>${kotlin.version}</version>
    <executions>
        <execution>
            <id>compile</id>
            <goals>
                <goal>compile</goal>
            </goals>
            <configuration>
                <sourceDirs>
                    <sourceDir>${project.basedir}/src/main/java</sourceDir>
                    <sourceDir>${project.basedir}/src/main/kotlin</sourceDir>
                </sourceDirs>
            </configuration>
        </execution>
    </executions>
</plugin>
```

## Benefits of Mixed Language Support

1. **Flexibility**: Teams can choose Java or Kotlin based on preference and expertise
2. **Interoperability**: Full interoperability between Java and Kotlin code
3. **Modern Features**: Kotlin offers modern language features like data classes, extension functions, and null safety
4. **Backward Compatibility**: Existing Java code continues to work unchanged
5. **Performance**: Both languages compile to JVM bytecode with similar performance characteristics

## Configuration Properties
All configuration properties work identically in both languages:

```yaml
spring:
  data:
    mongodb:
      fn:
        uri: mongodb://localhost:27017/test
        enable-query-log: true
        connection-pool-size: 10
        max-connection-idle-time: 30000
        max-connection-life-time: 120000
```

## Testing
The starter provides comprehensive testing capabilities for both languages, with full support for unit and integration tests.