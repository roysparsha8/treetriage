package org.microservicemanagement.treetriage.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import org.microservicemanagement.treetriage.component.serializer.ObfuscateIdDeserializer;
import org.microservicemanagement.treetriage.component.serializer.ObfuscateIdSerializer;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(value = RetentionPolicy.RUNTIME)
@Target(value = {ElementType.FIELD, ElementType.PARAMETER})
@JacksonAnnotationsInside
@JsonSerialize(using = ObfuscateIdSerializer.class)
@JsonDeserialize(using = ObfuscateIdDeserializer.class)
public @interface ObfuscateId {
    String value() default "";
}