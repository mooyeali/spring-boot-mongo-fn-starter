package cn.com.mooyea.mongo.core;

import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 查询条件包装器
 * 支持函数式字段映射和链式查询条件构建
 *
 * @param <T> 实体类型
 * @author Mooyeali
 */
public class QueryWrapper<T> {

    private Document query = new Document();
    private Document projection = new Document();
    private Bson sort = null;
    private int limit = 0;
    private int skip = 0;
    private Map<String, Object> parameters;

    /**
     * 构建相等条件
     *
     * @param fieldGetter 字段获取函数
     * @param value       值
     * @return 当前查询包装器
     */
    public QueryWrapper<T> eq(Function<T, Object> fieldGetter, Object value) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, value);
        return this;
    }

    /**
     * 构建不等于条件
     *
     * @param fieldGetter 字段获取函数
     * @param value       值
     * @return 当前查询包装器
     */
    public QueryWrapper<T> ne(Function<T, Object> fieldGetter, Object value) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, new Document("$ne", value));
        return this;
    }

    /**
     * 构建大于条件
     *
     * @param fieldGetter 字段获取函数
     * @param value       值
     * @return 当前查询包装器
     */
    public QueryWrapper<T> gt(Function<T, Object> fieldGetter, Object value) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, new Document("$gt", value));
        return this;
    }

    /**
     * 构建大于等于条件
     *
     * @param fieldGetter 字段获取函数
     * @param value       值
     * @return 当前查询包装器
     */
    public QueryWrapper<T> ge(Function<T, Object> fieldGetter, Object value) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, new Document("$gte", value));
        return this;
    }

    /**
     * 构建小于条件
     *
     * @param fieldGetter 字段获取函数
     * @param value       值
     * @return 当前查询包装器
     */
    public QueryWrapper<T> lt(Function<T, Object> fieldGetter, Object value) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, new Document("$lt", value));
        return this;
    }

    /**
     * 构建小于等于条件
     *
     * @param fieldGetter 字段获取函数
     * @param value       值
     * @return 当前查询包装器
     */
    public QueryWrapper<T> le(Function<T, Object> fieldGetter, Object value) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, new Document("$lte", value));
        return this;
    }

    /**
     * 构建in条件
     *
     * @param fieldGetter 字段获取函数
     * @param values      值列表
     * @return 当前查询包装器
     */
    public QueryWrapper<T> in(Function<T, Object> fieldGetter, List<Object> values) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, new Document("$in", values));
        return this;
    }

    /**
     * 构建not in条件
     *
     * @param fieldGetter 字段获取函数
     * @param values      值列表
     * @return 当前查询包装器
     */
    public QueryWrapper<T> notIn(Function<T, Object> fieldGetter, List<Object> values) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, new Document("$nin", values));
        return this;
    }

    /**
     * 构建like条件（使用正则表达式）
     *
     * @param fieldGetter 字段获取函数
     * @param value       值
     * @return 当前查询包装器
     */
    public QueryWrapper<T> like(Function<T, Object> fieldGetter, String value) {
        String fieldName = getFieldName(fieldGetter);
        query.append(fieldName, new Document("$regex", value).append("$options", "i"));
        return this;
    }

    /**
     * 构建or条件
     *
     * @param queryWrappers 多个查询条件
     * @return 当前查询包装器
     */
    @SafeVarargs
    public final QueryWrapper<T> or(QueryWrapper<T>... queryWrappers) {
        Document[] orConditions = new Document[queryWrappers.length];
        for (int i = 0; i < queryWrappers.length; i++) {
            orConditions[i] = queryWrappers[i].getQuery();
        }
        query.append("$or", orConditions);
        return this;
    }

    /**
     * 构建and条件
     *
     * @param queryWrappers 多个查询条件
     * @return 当前查询包装器
     */
    @SafeVarargs
    public final QueryWrapper<T> and(QueryWrapper<T>... queryWrappers) {
        Document[] andConditions = new Document[queryWrappers.length];
        for (int i = 0; i < queryWrappers.length; i++) {
            andConditions[i] = queryWrappers[i].getQuery();
        }
        query.append("$and", andConditions);
        return this;
    }

    /**
     * 设置排序
     *
     * @param fieldGetter 字段获取函数
     * @param ascending   是否升序
     * @return 当前查询包装器
     */
    public QueryWrapper<T> orderBy(Function<T, Object> fieldGetter, boolean ascending) {
        String fieldName = getFieldName(fieldGetter);
        if (ascending) {
            this.sort = Sorts.ascending(fieldName);
        } else {
            this.sort = Sorts.descending(fieldName);
        }
        return this;
    }

    /**
     * 设置降序排序
     *
     * @param fieldGetter 字段获取函数
     * @return 当前查询包装器
     */
    public QueryWrapper<T> orderByDesc(Function<T, Object> fieldGetter) {
        String fieldName = getFieldName(fieldGetter);
        this.sort = Sorts.descending(fieldName);
        return this;
    }

    /**
     * 设置升序排序
     *
     * @param fieldGetter 字段获取函数
     * @return 当前查询包装器
     */
    public QueryWrapper<T> orderByAsc(Function<T, Object> fieldGetter) {
        String fieldName = getFieldName(fieldGetter);
        this.sort = Sorts.ascending(fieldName);
        return this;
    }

    /**
     * 设置跳过的记录数
     *
     * @param skip 跳过的记录数
     * @return 当前查询包装器
     */
    public QueryWrapper<T> skip(int skip) {
        this.skip = skip;
        return this;
    }

    /**
     * 设置限制的记录数
     *
     * @param limit 限制的记录数
     * @return 当前查询包装器
     */
    public QueryWrapper<T> limit(int limit) {
        this.limit = limit;
        return this;
    }

    /**
     * 设置投影字段（只返回指定字段）
     *
     * @param fieldGetter 字段获取函数
     * @return 当前查询包装器
     */
    public QueryWrapper<T> select(Function<T, Object> fieldGetter) {
        String fieldName = getFieldName(fieldGetter);
        projection.append(fieldName, 1);
        return this;
    }

    /**
     * 设置排除字段（不返回指定字段）
     *
     * @param fieldGetter 字段获取函数
     * @return 当前查询包装器
     */
    public QueryWrapper<T> exclude(Function<T, Object> fieldGetter) {
        String fieldName = getFieldName(fieldGetter);
        projection.append(fieldName, 0);
        return this;
    }

    /**
     * 获取查询条件
     *
     * @return 查询条件Document
     */
    public Document getQuery() {
        return query;
    }

    /**
     * 获取投影条件
     *
     * @return 投影条件Document
     */
    public Document getProjection() {
        return projection;
    }

    /**
     * 获取排序条件
     *
     * @return 排序Bson
     */
    public Bson getSort() {
        return sort;
    }

    /**
     * 获取跳过数量
     *
     * @return 跳过数量
     */
    public int getSkip() {
        return skip;
    }

    /**
     * 获取限制数量
     *
     * @return 限制数量
     */
    public int getLimit() {
        return limit;
    }

    /**
     * 获取参数
     *
     * @return 参数Map
     */
    public Map<String, Object> getParameters() {
        return parameters;
    }

    /**
     * 设置参数
     *
     * @param parameters 参数Map
     * @return 当前查询包装器
     */
    public QueryWrapper<T> setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
        return this;
    }

    /**
     * 从字段获取函数中提取字段名
     * 这是一个简化的实现，实际项目中可能需要更复杂的字段名提取逻辑
     * 在真实场景中，建议使用专门的字段映射工具或库来处理方法引用
     *
     * @param fieldGetter 字段获取函数
     * @return 字段名
     */
    private String getFieldName(Function<T, Object> fieldGetter) {
        // 在实际应用中，为了获得准确的字段名，可能需要使用反射、
        // 或者在实体类上使用注解来标识字段名
        // 这里提供一个简化的实现
        
        // 获取方法引用的字符串表示
        String methodRefStr = fieldGetter.toString();
        
        // 检查是否包含方法引用格式
        if (methodRefStr.contains("::")) {
            String methodName = methodRefStr.substring(methodRefStr.lastIndexOf("::") + 2);
            return convertMethodNameToFieldName(methodName);
        }
        
        // 尝试从toString中解析方法名
        String methodName = fieldGetter.toString();
        if (methodName.contains("get")) {
            String fieldName = methodName.substring(methodName.lastIndexOf("get") + 3);
            if (fieldName.length() > 1) {
                return Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
            }
            return fieldName.toLowerCase();
        } else if (methodName.contains("is")) {
            String fieldName = methodName.substring(methodName.lastIndexOf("is") + 2);
            if (fieldName.length() > 1) {
                return Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
            }
            return fieldName.toLowerCase();
        }
        
        return methodName;
    }
    
    /**
     * 将方法名转换为字段名
     * 例如：getName -> name, isStatus -> status
     *
     * @param methodName 方法名
     * @return 字段名
     */
    private String convertMethodNameToFieldName(String methodName) {
        if (methodName == null || methodName.isEmpty()) {
            return methodName;
        }
        
        if (methodName.startsWith("get") && methodName.length() > 3) {
            return Character.toLowerCase(methodName.charAt(3)) + methodName.substring(4);
        } else if (methodName.startsWith("set") && methodName.length() > 3) {
            return Character.toLowerCase(methodName.charAt(3)) + methodName.substring(4);
        } else if (methodName.startsWith("is") && methodName.length() > 2) {
            return Character.toLowerCase(methodName.charAt(2)) + methodName.substring(3);
        }
        
        // 如果不是getter/setter/is方法，则直接返回原名
        return methodName;
    }
}