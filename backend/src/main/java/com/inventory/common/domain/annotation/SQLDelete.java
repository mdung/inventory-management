package com.inventory.common.domain.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark entities for soft delete functionality
 * This annotation indicates that the entity should use soft delete instead of hard delete
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SQLDelete {
    
    /**
     * The SQL WHERE clause to use for soft delete
     * Default is "deleted = true"
     */
    String sql() default "deleted = true";
    
    /**
     * The column name to mark as deleted
     * Default is "deleted"
     */
    String column() default "deleted";
    
    /**
     * Whether to use timestamp for soft delete
     * Default is false
     */
    boolean useTimestamp() default false;
    
    /**
     * The timestamp column name if useTimestamp is true
     * Default is "deleted_at"
     */
    String timestampColumn() default "deleted_at";
}

