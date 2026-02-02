package cn.com.mooyea.mongo.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * MongoDB索引注解
 * 用于定义集合的索引
 *
 * @author lingma
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Indexes.Container.class)
public @interface Indexes {

    /**
     * 索引字段定义
     *
     * @return 索引字段
     */
    Index[] value();

    /**
     * 索引注解容器
     */
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface Container {
        Indexes[] value();
    }

    /**
     * 索引定义
     */
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface Index {
        /**
         * 索引字段名（支持函数式引用）
         *
         * @return 字段名
         */
        String field() default "";

        /**
         * 索引方向：1为升序，-1为降序
         *
         * @return 方向
         */
        int direction() default 1;

        /**
         * 是否唯一索引
         *
         * @return 是否唯一
         */
        boolean unique() default false;

        /**
         * 是否稀疏索引
         *
         * @return 是否稀疏
         */
        boolean sparse() default false;

        /**
         * 过期时间（秒），0表示不过期
         *
         * @return 过期时间
         */
        long expireAfterSeconds() default 0;
    }
}