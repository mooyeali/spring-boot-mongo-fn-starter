package cn.com.mooyea.mongo.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * MongoDB字段注解
 * 用于映射Java实体类字段与MongoDB集合字段名
 *
 * @author lingma
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Field {

    /**
     * MongoDB集合中的字段名
     *
     * @return 字段名
     */
    String value() default "";

    /**
     * 是否必需
     *
     * @return 是否必需
     */
    boolean required() default false;

    /**
     * 字段长度限制
     *
     * @return 长度限制
     */
    int length() default -1;

    /**
     * 默认值
     *
     * @return 默认值
     */
    String defaultValue() default "";
}