package cn.com.mooyea.mongo.demo;

import cn.com.mooyea.mongo.aggregate.AggregationWrapper;
import cn.com.mooyea.mongo.config.MongoAutoConfiguration;
import cn.com.mooyea.mongo.core.QueryWrapper;
import cn.com.mooyea.mongo.service.impl.MongoServiceImpl;

import java.util.List;

/**
 * 转移日志服务类
 * 演示如何使用聚合查询功能
 *
 * @author Mooyeali
 */
public class TransferLogService extends MongoServiceImpl<TransferLog> {

    public TransferLogService(MongoAutoConfiguration.MongoTemplateFactory factory) {
        super(factory.createMongoTemplate(TransferLog.class));
    }

    /**
     * 根据时间范围和法院代码查询转移日志
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param fydm      法院代码
     * @return 转移日志列表
     */
    public List<TransferLog> findLogsByTimeAndCourt(Long startTime, Long endTime, String fydm) {
        QueryWrapper<TransferLog> wrapper = new QueryWrapper<>();
        wrapper.ge(TransferLog::getCreateTime, startTime)
               .le(TransferLog::getCreateTime, endTime);
        
        if (fydm != null && !fydm.isEmpty()) {
            wrapper.eq(TransferLog::getFydm, fydm);
        }
        
        return list(wrapper);
    }

    /**
     * 执行类似给定示例的聚合查询
     * db.ysp_transfer_log.aggregate([
     *   {
     *     $match: {
     *       create_time: { $gte: ISODate("2026-01-01T00:00:00Z"), $lte: ISODate("2026-01-29T23:59:59.999Z") },
     *     }
     *   },
     *   {
     *     $group: {
     *       _id: {
     *         manufacturer: "$manufacturer_name",
     *         courtCode: "$fydm",
     *         api: "$request_url"
     *       }
     *     }
     *   },
     *   {
     *     $count: "total"
     *   }
     * ])
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param fydm      法院代码（可选）
     * @return 聚合结果
     */
    public List<Object> aggregateTransferLogs(Long startTime, Long endTime, String fydm) {
        AggregationWrapper<TransferLog> aggregationWrapper = new AggregationWrapper<>();
        
        // 构建匹配条件
        QueryWrapper<TransferLog> matchQuery = new QueryWrapper<>();
        matchQuery.ge(TransferLog::getCreateTime, startTime)
                 .le(TransferLog::getCreateTime, endTime);
        
        if (fydm != null && !fydm.isEmpty()) {
            matchQuery.eq(TransferLog::getFydm, fydm);
        }
        
        aggregationWrapper.match(matchQuery);
        
        // 构建分组条件
        org.bson.Document idFields = new org.bson.Document();
        idFields.append("manufacturer", "$manufacturer_name")
                .append("courtCode", "$fydm")
                .append("api", "$request_url");
        
        aggregationWrapper.group(idFields, new org.bson.Document());
        
        // 构建计数操作
        aggregationWrapper.count("total");
        
        // 执行聚合查询，返回Map类型结果
        return aggregate(aggregationWrapper, Object.class);
    }

    /**
     * 按制造商分组统计转移日志数量
     *
     * @return 按制造商分组的统计结果
     */
    public List<Object> groupByManufacturer() {
        AggregationWrapper<TransferLog> aggregationWrapper = new AggregationWrapper<>();
        
        // 构建分组条件，按制造商分组
        org.bson.Document idFields = new org.bson.Document();
        idFields.append("manufacturer", "$manufacturer_name");
        
        // 添加计数操作
        org.bson.Document groupOps = new org.bson.Document();
        groupOps.append("count", new org.bson.Document("$sum", 1));
        
        aggregationWrapper.group(idFields, groupOps);
        
        return aggregate(aggregationWrapper, Object.class);
    }

    /**
     * 按时间范围和状态统计转移日志
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param status    状态
     * @return 统计结果
     */
    public List<Object> aggregateByTimeAndStatus(Long startTime, Long endTime, String status) {
        AggregationWrapper<TransferLog> aggregationWrapper = new AggregationWrapper<>();
        
        // 匹配条件
        QueryWrapper<TransferLog> matchQuery = new QueryWrapper<>();
        matchQuery.ge(TransferLog::getCreateTime, startTime)
                 .le(TransferLog::getCreateTime, endTime)
                 .eq(TransferLog::getStatus, status);
        
        aggregationWrapper.match(matchQuery);
        
        // 分组统计
        org.bson.Document idFields = new org.bson.Document();
        idFields.append("status", "$status");
        
        org.bson.Document groupOps = new org.bson.Document();
        groupOps.append("count", new org.bson.Document("$sum", 1));
        groupOps.append("totalAmount", new org.bson.Document("$sum", "$transfer_amount"));
        groupOps.append("avgAmount", new org.bson.Document("$avg", "$transfer_amount"));
        
        aggregationWrapper.group(idFields, groupOps);
        
        return aggregate(aggregationWrapper, Object.class);
    }
}