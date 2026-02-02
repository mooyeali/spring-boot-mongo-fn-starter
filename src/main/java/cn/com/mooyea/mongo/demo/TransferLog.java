package cn.com.mooyea.mongo.demo;

import cn.com.mooyea.mongo.annotation.Field;
import cn.com.mooyea.mongo.annotation.Id;
import cn.com.mooyea.mongo.annotation.Indexes;
import cn.com.mooyea.mongo.entity.MongoEntity;

/**
 * 转移日志实体类
 * 演示如何使用新的注解功能
 *
 * @author Mooyeali
 */
@MongoEntity(collection = "ysp_transfer_log")
@Indexes(value = {
        @Indexes.Index(field = "createTime", direction = -1),
        @Indexes.Index(field = "fydm", direction = 1),
        @Indexes.Index(field = "manufacturerName", direction = 1, unique = true)
})
public class TransferLog {

    @Id(strategy = Id.Strategy.AUTO)
    @Field("_id")
    private String id;

    @Field("create_time")
    private Long createTime;

    @Field("fydm")
    private String fydm;

    @Field("manufacturer_name")
    private String manufacturerName;

    @Field("request_url")
    private String requestUrl;

    @Field("transfer_amount")
    private Double transferAmount;

    @Field("status")
    private String status;

    public TransferLog() {}

    public TransferLog(String manufacturerName, String fydm, String requestUrl, Long createTime) {
        this.manufacturerName = manufacturerName;
        this.fydm = fydm;
        this.requestUrl = requestUrl;
        this.createTime = createTime;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public String getFydm() {
        return fydm;
    }

    public void setFydm(String fydm) {
        this.fydm = fydm;
    }

    public String getManufacturerName() {
        return manufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }

    public Double getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(Double transferAmount) {
        this.transferAmount = transferAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "TransferLog{" +
                "id='" + id + '\'' +
                ", createTime=" + createTime +
                ", fydm='" + fydm + '\'' +
                ", manufacturerName='" + manufacturerName + '\'' +
                ", requestUrl='" + requestUrl + '\'' +
                ", transferAmount=" + transferAmount +
                ", status='" + status + '\'' +
                '}';
    }
}