package cn.com.mooyea.mongo.mapper;

import cn.com.mooyea.mongo.core.QueryWrapper;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;

import java.io.Serializable;
import java.util.List;

/**
 * MongoDB映射器接口
 * 提供直接编写查询语句的能力
 *
 * @param <T> 实体类型
 * @author lingma
 */
public interface MongoMapper<T> {

    /**
     * 插入实体
     *
     * @param entity 实体对象
     * @return 插入是否成功
     */
    boolean insert(T entity);

    /**
     * 批量插入实体
     *
     * @param entities 实体列表
     * @return 插入成功的数量
     */
    int insertBatch(List<T> entities);

    /**
     * 根据ID更新实体
     *
     * @param entity 实体对象
     * @return 更新结果
     */
    UpdateResult updateById(T entity);

    /**
     * 根据条件更新实体
     *
     * @param entity 实体对象
     * @param wrapper 查询条件包装器
     * @return 更新结果
     */
    UpdateResult update(T entity, QueryWrapper<T> wrapper);

    /**
     * 根据ID删除实体
     *
     * @param id 实体ID
     * @return 删除结果
     */
    DeleteResult deleteById(Serializable id);

    /**
     * 根据条件删除实体
     *
     * @param wrapper 查询条件包装器
     * @return 删除结果
     */
    DeleteResult delete(QueryWrapper<T> wrapper);

    /**
     * 根据ID查询实体
     *
     * @param id 实体ID
     * @return 实体对象
     */
    T selectById(Serializable id);

    /**
     * 根据条件查询实体列表
     *
     * @param wrapper 查询条件包装器
     * @return 实体列表
     */
    List<T> selectList(QueryWrapper<T> wrapper);

    /**
     * 根据条件查询单个实体
     *
     * @param wrapper 查询条件包装器
     * @return 实体对象
     */
    T selectOne(QueryWrapper<T> wrapper);

    /**
     * 查询所有实体
     *
     * @return 所有实体列表
     */
    List<T> selectAll();

    /**
     * 根据条件统计数量
     *
     * @param wrapper 查询条件包装器
     * @return 数量
     */
    long selectCount(QueryWrapper<T> wrapper);
}