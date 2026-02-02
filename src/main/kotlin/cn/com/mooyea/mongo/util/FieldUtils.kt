package cn.com.mooyea.mongo.util

import java.lang.reflect.Method
import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties

/**
 * 字段工具类
 * 提供字段名提取等功能
 *
 * @author lingma
 */
object FieldUtils {
    
    /**
     * 从Kotlin属性引用中提取字段名
     *
     * @param property 属性引用
     * @return 字段名
     */
    fun <T, R> getFieldName(property: KProperty1<T, R>): String {
        return property.name
    }
    
    /**
     * 从方法引用中提取字段名
     * 
     * @param method 方法引用
     * @return 字段名
     */
    fun getFieldName(method: Method): String {
        val methodName = method.name
        return when {
            methodName.startsWith("get") || methodName.startsWith("set") -> {
                val fieldName = methodName.substring(3)
                if (fieldName.isNotEmpty()) {
                    fieldName[0].lowercaseChar() + fieldName.substring(1)
                } else {
                    fieldName.lowercase()
                }
            }
            methodName.startsWith("is") && method.returnType == Boolean::class.java -> {
                val fieldName = methodName.substring(2)
                if (fieldName.isNotEmpty()) {
                    fieldName[0].lowercaseChar() + fieldName.substring(1)
                } else {
                    fieldName.lowercase()
                }
            }
            else -> methodName
        }
    }
}