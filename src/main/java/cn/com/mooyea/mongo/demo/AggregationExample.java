package cn.com.mooyea.mongo.demo;

import cn.com.mooyea.mongo.aggregate.AggregationWrapper;
import cn.com.mooyea.mongo.core.QueryWrapper;
import cn.com.mooyea.mongo.service.impl.MongoServiceImpl;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 聚合查询示例类
 * 演示如何实现类似用户需求中的聚合查询
 * 
 * 对应原始需求中的查询：
 * db.ysp_transfer_log.aggregate([
 *   {
 *     $match: {
 *       create_time: { $gte: ISODate("2026-01-01T00:00:00Z"), $lte: ISODate("2026-01-29T23:59:59.999Z") },
 *       // 如果 fydm 有值，还会加上: "fydm": "xxx"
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
 * @author Mooyeali
 */
public class AggregationExample extends MongoServiceImpl<TransferLog> {

    public AggregationExample(cn.com.mooyea.mongo.config.MongoAutoConfiguration.MongoTemplateFactory factory) {
        super(factory.createMongoTemplate(TransferLog.class));
    }

    /**
     * 执行类似原始需求的聚合查询
     * 
     * @param startDate 开始日期（毫秒时间戳）
     * @param endDate 结束日期（毫秒时间戳）
     * @param fydm 法院代码（可选）
     * @return 聚合查询结果
     */
    public List<Object> aggregateTransferLogs(long startDate, long endDate, String fydm) {
        AggregationWrapper<TransferLog> aggregationWrapper = new AggregationWrapper<>();
        
        // 第一步：$match 阶段
        QueryWrapper<TransferLog> matchQuery = new QueryWrapper<>();
        matchQuery.ge(TransferLog::getCreateTime, startDate)
                 .le(TransferLog::getCreateTime, endDate);
        
        if (fydm != null && !fydm.isEmpty()) {
            matchQuery.eq(TransferLog::getFydm, fydm);
        }
        
        aggregationWrapper.match(matchQuery);
        
        // 第二步：$group 阶段
        // 构建分组的_id字段
        org.bson.Document idFields = new org.bson.Document();
        idFields.append("manufacturer", "$manufacturer_name")
                .append("courtCode", "$fydm")
                .append("api", "$request_url");
        
        // 创建空的分组操作（因为我们只需要分组，不需要额外的计算）
        org.bson.Document groupOps = new org.bson.Document("_id", idFields);
        
        aggregationWrapper.group(new org.bson.Document("_id", idFields), new org.bson.Document());
        
        // 第三步：$count 阶段
        aggregationWrapper.count("total");
        
        // 执行聚合查询
        return aggregate(aggregationWrapper, Object.class);
    }

    /**
     * 更详细的聚合查询示例，包含统计信息
     * 
     * @param startDate 开始日期（毫秒时间戳）
     * @param endDate 结束日期（毫秒时间戳）
     * @param fydm 法院代码（可选）
     * @return 聚合查询结果
     */
    public List<Object> aggregateTransferLogsWithStats(long startDate, long endDate, String fydm) {
        AggregationWrapper<TransferLog> aggregationWrapper = new AggregationWrapper<>();
        
        // $match 阶段
        QueryWrapper<TransferLog> matchQuery = new QueryWrapper<>();
        matchQuery.ge(TransferLog::getCreateTime, startDate)
                 .le(TransferLog::getCreateTime, endDate);
        
        if (fydm != null && !fydm.isEmpty()) {
            matchQuery.eq(TransferLog::getFydm, fydm);
        }
        
        aggregationWrapper.match(matchQuery);
        
        // $group 阶段 - 包含更多统计信息
        org.bson.Document idFields = new org.bson.Document();
        idFields.append("manufacturer", "$manufacturer_name")
                .append("courtCode", "$fydm")
                .append("api", "$request_url");
        
        // 添加统计操作
        org.bson.Document groupOps = new org.bson.Document();
        groupOps.append("_id", idFields)
                .append("count", new org.bson.Document("$sum", 1))
                .append("totalAmount", new org.bson.Document("$sum", "$transfer_amount"))
                .append("avgAmount", new org.bson.Document("$avg", "$transfer_amount"))
                .append("maxAmount", new org.bson.Document("$max", "$transfer_amount"))
                .append("minAmount", new org.bson.Document("$min", "$transfer_amount"));
        
        aggregationWrapper.group(new org.bson.Document("_id", idFields), groupOps);
        
        // 可选：添加$sort阶段
        org.bson.Document sortFields = new org.bson.Document();
        sortFields.append("count", -1); // 按数量降序排列
        aggregationWrapper.sort(sortFields);
        
        // 执行聚合查询
        return aggregate(aggregationWrapper, Object.class);
    }

    /**
     * 使用日期字符串的便捷方法
     * 
     * @param startDateStr 开始日期字符串，格式：yyyy-MM-dd
     * @param endDateStr 结束日期字符串，格式：yyyy-MM-dd
     * @param fydm 法院代码（可选）
     * @return 聚合查询结果
     */
    public List<Object> aggregateTransferLogsByDateString(String startDateStr, String endDateStr, String fydm) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date startDate = sdf.parse(startDateStr);
            Date endDate = sdf.parse(endDateStr);
            
            // 将日期转换为毫秒时间戳
            long startTimestamp = startDate.getTime();
            // 结束日期设置为当天23:59:59.999
            long endTimestamp = endDate.getTime() + 24 * 60 * 60 * 1000L - 1;
            
            return aggregateTransferLogs(startTimestamp, endTimestamp, fydm);
        } catch (Exception e) {
            throw new RuntimeException("日期格式错误", e);
        }
    }

    /**
     * 演示方法
     */
    public static void main(String[] args) {
        // 这里只是演示如何使用，实际使用时需要Spring上下文环境
        System.out.println("聚合查询示例：");
        System.out.println("1. aggregateTransferLogs(long startDate, long endDate, String fydm)");
        System.out.println("   - 执行类似原始需求的聚合查询");
        System.out.println("2. aggregateTransferLogsWithStats(long startDate, long endDate, String fydm)");
        System.out.println("   - 执行带统计信息的聚合查询");
        System.out.println("3. aggregateTransferLogsByDateString(String startDateStr, String endDateStr, String fydm)");
        System.out.println("   - 使用日期字符串的便捷方法");
    }
}