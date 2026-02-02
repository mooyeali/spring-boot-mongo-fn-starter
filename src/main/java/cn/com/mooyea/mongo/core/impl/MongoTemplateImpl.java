package cn.com.mooyea.mongo.core.impl;

import cn.com.mooyea.mongo.config.MongoProperties;
import cn.com.mooyea.mongo.core.MongoTemplate;
import cn.com.mooyea.mongo.core.QueryWrapper;
import cn.com.mooyea.mongo.entity.MongoEntity;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * MongoDB模板实现类
 * 提供具体的CRUD操作实现
 *
 * @param <T> 实体类型
 * @author Mooyeali
 */
public class MongoTemplateImpl<T> implements MongoTemplate<T> {

    private static final Logger logger = LoggerFactory.getLogger(MongoTemplateImpl.class);

    private final MongoDatabase mongoDatabase;
    private final Class<T> entityClass;
    private final String collectionName;
    private final MongoProperties mongoProperties;

    @Autowired
    public MongoTemplateImpl(MongoDatabase mongoDatabase, Class<T> entityClass, MongoProperties mongoProperties) {
        this.mongoDatabase = mongoDatabase;
        this.entityClass = entityClass;
        this.mongoProperties = mongoProperties;
        this.collectionName = getCollectionNameFromEntity();
    }

    /**
     * 从实体类获取集合名称
     * 如果实体类上有注解定义集合名，则使用注解中的名称，否则使用类名的小写形式
     *
     * @return 集合名称
     */
    private String getCollectionNameFromEntity() {
        // 检查是否有自定义集合名称注解
        MongoEntity annotation = entityClass.getAnnotation(MongoEntity.class);
        if (annotation != null && !annotation.collection().isEmpty()) {
            return annotation.collection();
        }
        // 默认使用类名小写作为集合名
        return entityClass.getSimpleName().toLowerCase();
    }

    @Override
    public T save(T entity) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Saving entity to collection: {}", collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        Document document = convertToDocument(entity);
        collection.insertOne(document);
        return entity;
    }

    @Override
    public List<T> saveBatch(List<T> entities) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Saving batch entities to collection: {}, size: {}", collectionName, entities.size());
        }
        if (entities.isEmpty()) {
            return entities;
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        List<Document> documents = new ArrayList<>();
        for (T entity : entities) {
            documents.add(convertToDocument(entity));
        }
        collection.insertMany(documents);
        return entities;
    }

    @Override
    public T findById(Object id) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Finding entity by id: {} in collection: {}", id, collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        Document filter = new Document("_id", id instanceof String ? new ObjectId((String) id) : id);
        Document result = collection.find(filter).first();
        if (result != null) {
            return convertToObject(result);
        }
        return null;
    }

    @Override
    public List<T> findByIds(List<Object> ids) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Finding entities by ids: {} in collection: {}", ids, collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        List<Object> convertedIds = new ArrayList<>();
        for (Object id : ids) {
            convertedIds.add(id instanceof String ? new ObjectId((String) id) : id);
        }
        Bson filter = Filters.in("_id", convertedIds);
        List<T> results = new ArrayList<>();
        for (Document doc : collection.find(filter)) {
            results.add(convertToObject(doc));
        }
        return results;
    }

    @Override
    public List<T> find(QueryWrapper<T> queryWrapper) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Finding entities with query: {} in collection: {}", queryWrapper.getQuery(), collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        List<T> results = new ArrayList<>();
        
        com.mongodb.client.FindIterable<Document> findIterable = collection.find(queryWrapper.getQuery());
        
        // 应用投影
        if (!queryWrapper.getProjection().isEmpty()) {
            findIterable.projection(queryWrapper.getProjection());
        }
        
        // 应用排序
        if (queryWrapper.getSort() != null) {
            findIterable.sort(queryWrapper.getSort());
        }
        
        // 应用skip和limit
        if (queryWrapper.getSkip() > 0) {
            findIterable.skip(queryWrapper.getSkip());
        }
        if (queryWrapper.getLimit() > 0) {
            findIterable.limit(queryWrapper.getLimit());
        }
        
        for (Document doc : findIterable) {
            results.add(convertToObject(doc));
        }
        return results;
    }

    @Override
    public T findOne(QueryWrapper<T> queryWrapper) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Finding one entity with query: {} in collection: {}", queryWrapper.getQuery(), collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        
        com.mongodb.client.FindIterable<Document> findIterable = collection.find(queryWrapper.getQuery()).limit(1);
        
        // 应用投影
        if (!queryWrapper.getProjection().isEmpty()) {
            findIterable.projection(queryWrapper.getProjection());
        }
        
        // 应用排序
        if (queryWrapper.getSort() != null) {
            findIterable.sort(queryWrapper.getSort());
        }
        
        Document result = findIterable.first();
        if (result != null) {
            return convertToObject(result);
        }
        return null;
    }

    @Override
    public List<T> findAll() {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Finding all entities in collection: {}", collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        List<T> results = new ArrayList<>();
        for (Document doc : collection.find()) {
            results.add(convertToObject(doc));
        }
        return results;
    }

    @Override
    public long count(QueryWrapper<T> queryWrapper) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Counting entities with query: {} in collection: {}", queryWrapper.getQuery(), collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        return collection.countDocuments(queryWrapper.getQuery());
    }

    @Override
    public UpdateResult updateById(T entity) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Updating entity by id in collection: {}", collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        Document entityDoc = convertToDocument(entity);
        Object id = entityDoc.get("_id");
        if (id == null) {
            throw new IllegalArgumentException("Entity must have an id for update operation");
        }
        Document filter = new Document("_id", id instanceof String ? new ObjectId((String) id) : id);
        Document update = new Document("$set", entityDoc);
        update.remove("_id"); // 移除_id字段，因为不能更新_id
        return collection.updateOne(filter, update);
    }

    @Override
    public UpdateResult update(T entity, QueryWrapper<T> queryWrapper) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Updating entities with query: {} in collection: {}", queryWrapper.getQuery(), collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        Document entityDoc = convertToDocument(entity);
        entityDoc.remove("_id"); // 移除_id字段，因为不能更新_id
        Document update = new Document("$set", entityDoc);
        return collection.updateMany(queryWrapper.getQuery(), update);
    }

    @Override
    public DeleteResult deleteById(Object id) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Deleting entity by id: {} in collection: {}", id, collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        Document filter = new Document("_id", id instanceof String ? new ObjectId((String) id) : id);
        return collection.deleteOne(filter);
    }

    @Override
    public DeleteResult delete(QueryWrapper<T> queryWrapper) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Deleting entities with query: {} in collection: {}", queryWrapper.getQuery(), collectionName);
        }
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        return collection.deleteMany(queryWrapper.getQuery());
    }

    @Override
    public String getCollectionName() {
        return collectionName;
    }

    @Override
    public Class<T> getEntityClass() {
        return entityClass;
    }

    @Override
    public List<T> aggregate(cn.com.mooyea.mongo.aggregate.AggregationWrapper<T> aggregationWrapper) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Executing aggregation pipeline in collection: {}", collectionName);
        }
        
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        List<Document> pipeline = aggregationWrapper.getPipeline();
        
        List<T> results = new ArrayList<>();
        for (Document doc : collection.aggregate(pipeline)) {
            results.add(convertToObject(doc));
        }
        
        return results;
    }

    @Override
    public <R> List<R> aggregate(cn.com.mooyea.mongo.aggregate.AggregationWrapper<T> aggregationWrapper, Class<R> resultClass) {
        if (mongoProperties.getEnableQueryLog()) {
            logger.info("Executing aggregation pipeline in collection: {} with result type: {}", collectionName, resultClass.getName());
        }
        
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        List<Document> pipeline = aggregationWrapper.getPipeline();
        
        List<R> results = new ArrayList<>();
        for (Document doc : collection.aggregate(pipeline)) {
            // 尝试将Document转换为目标类型
            R result = convertToObjectForClass(doc, resultClass);
            if (result != null) {
                results.add(result);
            }
        }
        
        return results;
    }

    /**
     * 将实体对象转换为Document
     *
     * @param entity 实体对象
     * @return Document对象
     */
    private Document convertToDocument(T entity) {
        Document document = new Document();
        Field[] fields = entityClass.getDeclaredFields();
        
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object value = field.get(entity);
                
                // 如果是id字段，特殊处理
                if ("id".equals(field.getName()) || "_id".equals(field.getName())) {
                    if (value instanceof String && ((String) value).length() == 24) {
                        // 尝试将24位字符串转换为ObjectId
                        document.append("_id", new ObjectId((String) value));
                    } else {
                        document.append("_id", value);
                    }
                } else {
                    document.append(field.getName(), value);
                }
            } catch (IllegalAccessException e) {
                logger.error("Error accessing field: " + field.getName(), e);
            }
        }
        return document;
    }

    /**
     * 将Document转换为指定类型的对象
     *
     * @param document Document对象
     * @param clazz 目标类型
     * @param <R> 目标类型泛型
     * @return 目标类型对象
     */
    @SuppressWarnings("unchecked")
    private <R> R convertToObjectForClass(Document document, Class<R> clazz) {
        try {
            // 如果目标类型就是Document，则直接返回
            if (clazz.isAssignableFrom(Document.class)) {
                return (R) document;
            }
            
            // 如果目标类型是Map，则转换为Map
            if (Map.class.isAssignableFrom(clazz)) {
                return (R) document;
            }
            
            // 如果是基本类型或包装类型，根据需要进行转换
            if (clazz == String.class) {
                return (R) document.toJson();
            }
            
            // 对于其他类型，暂时返回null，实际项目中可以使用Jackson等库进行转换
            // 或者使用自定义的转换逻辑
            return null;
        } catch (Exception e) {
            logger.error("Error converting document to object of type: " + clazz.getName(), e);
            return null;
        }
    }

    /**
     * 将Document转换为实体对象
     * 
     * @param document Document对象
     * @return 实体对象
     */
    @SuppressWarnings("unchecked")
    private T convertToObject(Document document) {
        try {
            T entity = entityClass.newInstance();
            Field[] fields = entityClass.getDeclaredFields();
            
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                
                // 特殊处理_id字段
                if ("id".equals(fieldName) && document.containsKey("_id")) {
                    field.set(entity, document.get("_id").toString());
                } else if (document.containsKey(fieldName)) {
                    Object value = document.get(fieldName);
                    if (value != null) {
                        field.set(entity, value);
                    }
                }
            }
            return entity;
        } catch (InstantiationException | IllegalAccessException e) {
            logger.error("Error converting document to object", e);
            throw new RuntimeException("Error converting document to object", e);
        }
    }
}