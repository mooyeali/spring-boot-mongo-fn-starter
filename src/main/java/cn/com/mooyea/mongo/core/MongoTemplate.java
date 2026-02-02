package cn.com.mooyea.mongo.core;

import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;

import java.util.List;
import java.util.function.Function;

/**
 * MongoDB模板接口
 * 提供基本的CRUD操作和查询功能
 *
 * @param <T> 实体类型
 * @author Mooyeali
 */
public interface MongoTemplate<T> {

    /**
     * 保存实体
     *
     * @param entity 实体对象
     * @return 保存后的实体
     */
    T save(T entity);

    /**
     * 批量保存实体
     *
     * @param entities 实体列表
     * @return 保存后的实体列表
     */
    List<T> saveBatch(List<T> entities);

    /**
     * 根据ID查找实体
     *
     * @param id 实体ID
     * @return 实体对象，如果不存在则返回null
     */
    T findById(Object id);

    /**
     * 根据ID列表查找实体
     *
     * @param ids ID列表
     * @return 实体列表
     */
    List<T> findByIds(List<Object> ids);

    /**
     * 根据条件查询实体
     *
     * @param queryWrapper 查询条件包装器
     * @return 实体列表
     */
    List<T> find(QueryWrapper<T> queryWrapper);

    /**
     * 根据条件查询单个实体
     *
     * @param queryWrapper 查询条件包装器
     * @return 实体对象，如果不存在则返回null
     */
    T findOne(QueryWrapper<T> queryWrapper);

    /**
     * 查询所有实体
     *
     * @return 所有实体列表
     */
    List<T> findAll();

    /**
     * 根据条件统计数量
     *
     * @param queryWrapper 查询条件包装器
     * @return 符合条件的数量
     */
    long count(QueryWrapper<T> queryWrapper);

    /**
     * 更新实体
     *
     * @param entity 实体对象
     * @return 更新结果
     */
    UpdateResult updateById(T entity);

    /**
     * 根据条件更新实体
     *
     * @param entity         实体对象
     * @param queryWrapper   查询条件包装器
     * @return 更新结果
     */
    UpdateResult update(T entity, QueryWrapper<T> queryWrapper);

    /**
     * 根据ID删除实体
     *
     * @param id 实体ID
     * @return 删除结果
     */
    DeleteResult deleteById(Object id);

    /**
     * 根据条件删除实体
     *
     * @param queryWrapper 查询条件包装器
     * @return 删除结果
     */
    DeleteResult delete(QueryWrapper<T> queryWrapper);

    /**
     * 获取实体对应的集合名称
     *
     * @return 集合名称
     */
    String getCollectionName();

    /**
     * 获取实体Class对象
     *
     * @return 实体Class对象
     */
    Class<T> getEntityClass();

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