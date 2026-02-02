# 链式调用支持说明

## 概述
本项目全面支持在Spring Boot + Kotlin环境中使用链式调用。QueryWrapper类设计为支持流畅的API调用，允许开发者以连贯的方式构建复杂的查询条件。

## 链式调用特性

### 1. QueryWrapper链式方法
QueryWrapper类中的所有条件方法都返回自身实例（`this`），从而支持链式调用：

```java
// Java示例
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.eq(User::getName, "John")
       .ge(User::getAge, 18)
       .le(User::getAge, 65)
       .orderByDesc(User::getCreatedAt)
       .skip(0)
       .limit(10);
```

```kotlin
// Kotlin示例
val wrapper = QueryWrapper<User>()
    .eq(User::getName, "John")
    .ge(User::getAge, 18)
    .le(User::getAge, 65)
    .orderByDesc(User::getCreatedAt)
    .skip(0)
    .limit(10)
```

### 2. 支持的链式方法

#### 条件方法
- `eq()` - 等于
- `ne()` - 不等于
- `gt()` - 大于
- `ge()` - 大于等于
- `lt()` - 小于
- `le()` - 小于等于
- `in()` - 包含
- `notIn()` - 不包含
- `like()` - 模糊匹配

#### 排序方法
- `orderBy()` - 通用排序
- `orderByDesc()` - 降序
- `orderByAsc()` - 升序

#### 分页方法
- `skip()` - 跳过记录数
- `limit()` - 限制记录数

#### 投影方法
- `select()` - 选择字段
- `exclude()` - 排除字段

#### 逻辑操作方法
- `or()` - 或操作
- `and()` - 与操作

### 3. Kotlin中的链式调用优势

Kotlin语法使链式调用更加优雅：

```kotlin
// 复杂查询示例
fun findComplexProducts(): List<Product> {
    val wrapper = QueryWrapper<Product>()
        .eq(Product::getActive, true)
        .ge(Product::getPrice, 100.0)
        .le(Product::getPrice, 1000.0)
        .like(Product::getName, "手机")
        .orderByDesc(Product::getPrice)
        .skip(0)
        .limit(10)

    return list(wrapper)
}
```

### 4. 嵌套条件支持

支持构建复杂的嵌套查询条件：

```kotlin
fun findProductsWithNestedConditions(): List<Product> {
    val highPriceCondition = QueryWrapper<Product>()
        .gt(Product::getPrice, 500.0)
    
    val lowPriceCondition = QueryWrapper<Product>()
        .lt(Product::getPrice, 200.0)

    val wrapper = QueryWrapper<Product>()
        .eq(Product::getActive, true)
        .or(highPriceCondition, lowPriceCondition)
        .orderByAsc(Product::getName)

    return list(wrapper)
}
```

### 5. Spring Boot集成

在Spring Boot环境中，链式调用与依赖注入完美结合：

```kotlin
@Service
class ProductService(factory: MongoAutoConfiguration.MongoTemplateFactory) : 
    MongoServiceImpl<Product>(factory.createMongoTemplate(Product::class.java)) {

    fun findActiveProducts(): List<Product> {
        return QueryWrapper<Product>()
            .eq(Product::getActive, true)
            .orderByDesc(Product::getCreateTime)
            .let { list(it) }
    }
}
```

### 6. Web层应用

在REST控制器中使用链式调用：

```kotlin
@RestController
@RequestMapping("/api/products")
class ProductController {
    
    @Autowired
    lateinit var productService: ProductService

    @GetMapping("/search")
    fun searchProducts(
        @RequestParam minPrice: Double,
        @RequestParam maxPrice: Double
    ): List<Product> {
        return QueryWrapper<Product>()
            .ge(Product::getPrice, minPrice)
            .le(Product::getPrice, maxPrice)
            .eq(Product::getActive, true)
            .orderByDesc(Product::getPrice)
            .let { productService.list(it) }
    }
}
```

## 总结

项目完全支持Spring Boot + Kotlin环境中的链式调用，提供：
1. 完整的QueryWrapper链式API
2. Kotlin友好的语法支持
3. 与Spring Boot生态系统的无缝集成
4. 复杂查询条件的灵活构建能力
5. 类型安全的方法引用支持