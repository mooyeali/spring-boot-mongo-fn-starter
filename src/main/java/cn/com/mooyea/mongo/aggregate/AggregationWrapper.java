package cn.com.mooyea.mongo.aggregate;

import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 聚合查询包装器
 * 支持MongoDB聚合管道操作
 *
 * @param <T> 实体类型
 * @author Mooyeali
 */
public class AggregationWrapper<T> {

    private final List<Document> pipeline = new ArrayList<>();

    /**
     * 构建匹配条件
     *
     * @param queryWrapper 查询条件包装器
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> match(cn.com.mooyea.mongo.core.QueryWrapper<T> queryWrapper) {
        Document matchStage = new Document("$match", queryWrapper.getQuery());
        pipeline.add(matchStage);
        return this;
    }

    /**
     * 构建匹配条件（使用函数式字段映射）
     *
     * @param conditions 匹配条件
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> match(Function<T, Object> fieldGetter, Object value) {
        String fieldName = extractFieldName(fieldGetter);
        Document query = new Document(fieldName, value);
        Document matchStage = new Document("$match", query);
        pipeline.add(matchStage);
        return this;
    }

    /**
     * 构建分组条件
     *
     * @param idFields 分组字段
     * @param groupOps 分组操作
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> group(Document idFields, Document groupOps) {
        Document groupDoc = new Document("_id", idFields);
        // 将groupOps的内容合并到groupDoc中
        for (String key : groupOps.keySet()) {
            groupDoc.append(key, groupOps.get(key));
        }
        Document groupStage = new Document("$group", groupDoc);
        pipeline.add(groupStage);
        return this;
    }

    /**
     * 构建分组条件（使用函数式字段映射）
     *
     * @param idFields 分组字段映射函数
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> group(Function<T, Object>... idFields) {
        Document idDoc = new Document();
        for (Function<T, Object> fieldGetter : idFields) {
            String fieldName = extractFieldName(fieldGetter);
            idDoc.append(fieldName, "$" + fieldName);
        }
        Document groupStage = new Document("$group", new Document("_id", idDoc));
        pipeline.add(groupStage);
        return this;
    }

    /**
     * 构建计数操作
     *
     * @param countFieldName 计数字段名
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> count(String countFieldName) {
        Document countStage = new Document("$count", countFieldName);
        pipeline.add(countStage);
        return this;
    }

    /**
     * 构建排序操作
     *
     * @param sortFields 排序字段
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> sort(Document sortFields) {
        Document sortStage = new Document("$sort", sortFields);
        pipeline.add(sortStage);
        return this;
    }

    /**
     * 构建投影操作
     *
     * @param projectionFields 投影字段
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> project(Document projectionFields) {
        Document projectStage = new Document("$project", projectionFields);
        pipeline.add(projectStage);
        return this;
    }

    /**
     * 构建跳过操作
     *
     * @param skipNum 跳过数量
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> skip(long skipNum) {
        Document skipStage = new Document("$skip", skipNum);
        pipeline.add(skipStage);
        return this;
    }

    /**
     * 构建限制操作
     *
     * @param limitNum 限制数量
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> limit(long limitNum) {
        Document limitStage = new Document("$limit", limitNum);
        pipeline.add(limitStage);
        return this;
    }

    /**
     * 构建求和操作
     *
     * @param sumField 求和字段
     * @param asFieldName 结果字段名
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> sum(Function<T, Object> sumField, String asFieldName) {
        String fieldName = extractFieldName(sumField);
        Document groupOps = new Document(asFieldName, new Document("$sum", "$" + fieldName));
        Document groupDoc = new Document("_id", null);
        // 将groupOps的内容合并到groupDoc中
        for (String key : groupOps.keySet()) {
            groupDoc.append(key, groupOps.get(key));
        }
        Document groupStage = new Document("$group", groupDoc);
        pipeline.add(groupStage);
        return this;
    }

    /**
     * 构建平均值操作
     *
     * @param avgField 平均值字段
     * @param asFieldName 结果字段名
     * @return 当前聚合包装器
     */
    public AggregationWrapper<T> avg(Function<T, Object> avgField, String asFieldName) {
        String fieldName = extractFieldName(avgField);
        Document groupOps = new Document(asFieldName, new Document("$avg", "$" + fieldName));
        Document groupDoc = new Document("_id", null);
        // 将groupOps的内容合并到groupDoc中
        for (String key : groupOps.keySet()) {
            groupDoc.append(key, groupOps.get(key));
        }
        Document groupStage = new Document("$group", groupDoc);
        pipeline.add(groupStage);
        return this;
    }

    /**
     * 获取聚合管道
     *
     * @return 聚合管道
     */
    public List<Document> getPipeline() {
        return pipeline;
    }

    /**
     * 从字段获取函数中提取字段名
     *
     * @param fieldGetter 字段获取函数
     * @return 字段名
     */
    private String extractFieldName(Function<T, Object> fieldGetter) {
        // 使用与QueryWrapper相同的字段名提取逻辑
        String methodRefStr = fieldGetter.toString();
        
        if (methodRefStr.contains("::")) {
            String methodName = methodRefStr.substring(methodRefStr.lastIndexOf("::") + 2);
            return convertMethodNameToFieldName(methodName);
        }
        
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

        return methodName;
    }
}