package com.inventory.common.domain.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to add WHERE clause to entity queries
 * This annotation is used to filter out soft-deleted records automatically
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Where {
    
    /**
     * The SQL WHERE clause to apply to all queries for this entity
     * Default is "deleted = false"
     */
    String clause() default "deleted = false";
    
    /**
     * Whether this annotation is active
     * Default is true
     */
    boolean active() default true;
}

