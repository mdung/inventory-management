package com.inventory.common.presentation.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom parameter annotation for API documentation
 * This is a simplified version of the Swagger Parameter annotation
 */
@Target({ElementType.PARAMETER, ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Parameter {
    
    /**
     * The name of the parameter
     */
    String name() default "";
    
    /**
     * The description of the parameter
     */
    String description() default "";
    
    /**
     * Whether the parameter is required
     */
    boolean required() default false;
    
    /**
     * The example value for the parameter
     */
    String example() default "";
    
    /**
     * The parameter type
     */
    String type() default "";
    
    /**
     * The format of the parameter
     */
    String format() default "";
    
    /**
     * Whether the parameter is hidden
     */
    boolean hidden() default false;
}








































