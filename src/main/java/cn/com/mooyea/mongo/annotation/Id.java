package cn.com.mooyea.mongo.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * MongoDB主键注解
 * 用于标识实体类中的主键字段
 *
 * @author lingma
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Id {

    /**
     * 主键生成策略
     *
     * @return 生成策略
     */
    Strategy strategy() default Strategy.AUTO;

    /**
     * 主键生成策略枚举
     */
    enum Strategy {
        /**
         * 自动生成（默认ObjectId）
         */
        AUTO,

        /**
         * UUID生成
         */
        UUID,

        /**
         * 雪花算法生成
         */
        SNOWFLAKE,

        /**
         * 机器码+时间戳生成
         */
        MACHINE_TIMESTAMP
    }
}