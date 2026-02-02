package cn.com.mooyea.mongo.entity;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * MongoDB实体注解
 * 用于标记MongoDB实体类并指定集合名称
 *
 * @author lingma
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface MongoEntity {
    /**
     * 集合名称
     *
     * @return 集合名称，默认为空，表示使用类名小写作为集合名
     */
    String collection() default "";
}