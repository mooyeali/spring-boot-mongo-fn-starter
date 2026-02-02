package cn.com.mooyea.mongo.aggregate;

import java.util.List;

/**
 * 聚合查询模板接口
 *
 * @param <T> 实体类型
 * @author Mooyeali
 */
public interface AggregationTemplate<T> {

    /**
     * 执行聚合查询
     *
     * @param aggregationWrapper 聚合查询包装器
     * @return 查询结果列表
     */
    List<T> aggregate(cn.com.mooyea.mongo.aggregate.AggregationWrapper<T> aggregationWrapper);

    /**
     * 执行聚合查询并返回特定类型的结果
     *
     * @param aggregationWrapper 聚合查询包装器
     * @param resultClass        结果类型
     * @param <R>                结果类型泛型
     * @return 查询结果列表
     */
    <R> List<R> aggregate(cn.com.mooyea.mongo.aggregate.AggregationWrapper<T> aggregationWrapper, Class<R> resultClass);
}