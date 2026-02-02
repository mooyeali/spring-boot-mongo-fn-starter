package cn.com.mooyea.mongo.exception;

/**
 * MongoDB操作异常类
 * 用于封装MongoDB操作过程中可能出现的异常
 *
 * @author lingma
 */
public class MongoException extends RuntimeException {

    /**
     * 构造函数
     *
     * @param message 异常消息
     */
    public MongoException(String message) {
        super(message);
    }

    /**
     * 构造函数
     *
     * @param message 异常消息
     * @param cause   异常原因
     */
    public MongoException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 构造函数
     *
     * @param cause 异常原因
     */
    public MongoException(Throwable cause) {
        super(cause);
    }
}