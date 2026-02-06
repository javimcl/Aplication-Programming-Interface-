package com.pichincha.cliente.exception.config;

import com.pichincha.cliente.exception.resolver.ErrorResolver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Configuration for error resolvers
 */
@Configuration
@Slf4j
public class ErrorResolverConfig {

    @Bean
    public <T extends Throwable> Map<Class<T>, ErrorResolver<T>> resolverMap(Set<ErrorResolver<T>> resolvers) {
        var resolverMap = new HashMap<Class<T>, ErrorResolver<T>>();
        resolvers.forEach(resolver -> putErrorResolvers(resolver, resolverMap));
        return resolverMap;
    }

    private static <T extends Throwable> void putErrorResolvers(ErrorResolver<T> resolver,
                                                                Map<Class<T>, ErrorResolver<T>> resolverMap) {
        var parameterizedType = (ParameterizedType) resolver.getClass().getGenericSuperclass();
        iterateTypeArguments(parameterizedType, resolver, resolverMap);
    }

    private static <T extends Throwable> void iterateTypeArguments(ParameterizedType parameterizedType,
                                                                   ErrorResolver<T> resolver,
                                                                   Map<Class<T>, ErrorResolver<T>> resolverMap) {
        Arrays.stream(parameterizedType.getActualTypeArguments())
                .map(type -> (Class<?>) type)
                .filter(Throwable.class::isAssignableFrom)
                .findFirst()
                .ifPresent(clazz -> {
                    @SuppressWarnings("unchecked")
                    var throwable = (Class<T>) clazz;
                    resolverMap.put(throwable, resolver);
                });
    }
}
