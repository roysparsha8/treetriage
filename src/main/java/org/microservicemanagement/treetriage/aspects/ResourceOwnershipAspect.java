package org.microservicemanagement.treetriage.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.microservicemanagement.treetriage.annotation.Own;
import org.microservicemanagement.treetriage.data.authentication.UserJwtPayload;
import org.microservicemanagement.treetriage.dto.ResponseDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidJwtTokenException;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidOwnUsageException;
import org.microservicemanagement.treetriage.exception.serviceexception.ObjectMapperException;
import org.microservicemanagement.treetriage.exception.serviceexception.UserNotAuthenticatedException;
import org.microservicemanagement.treetriage.model.ResourceOwnership;
import org.microservicemanagement.treetriage.repository.ResourceOwnershipRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import tools.jackson.core.exc.JacksonIOException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.ObjectMapper;

@Component
@Aspect
public class ResourceOwnershipAspect {
    private final ObjectMapper objectMapper;
    private final ResourceOwnershipRepository resourceOwnershipRepository;

    public ResourceOwnershipAspect(ObjectMapper objectMapper, ResourceOwnershipRepository resourceOwnershipRepository) {
        this.objectMapper = objectMapper;
        this.resourceOwnershipRepository = resourceOwnershipRepository;
    }

    @Around(value = "@annotation(own)")
    public Object handleOwnAnnotation(ProceedingJoinPoint joinPoint, Own own) throws Throwable {
        Object result = joinPoint.proceed();
        if(result instanceof Mono<?> monoResult) {
            return monoResult.ofType(ResponseDTO.class)
                    .switchIfEmpty(Mono.error(new InvalidOwnUsageException("Response structure is not valid for using own annotation")))
                    .flatMap(response -> ReactiveSecurityContextHolder.getContext()
                            .mapNotNull(SecurityContext::getAuthentication).ofType(JwtAuthenticationToken.class)
                            .map(JwtAuthenticationToken::getToken)
                            .mapNotNull(Jwt::getSubject)
                            .map(Long::valueOf)
                            .onErrorMap(NumberFormatException.class, e -> new InvalidJwtTokenException("Invalid user id in JWT subject", e))
                            .switchIfEmpty(Mono.error(new UserNotAuthenticatedException("User authentication not found")))
                            .flatMap(userId -> resourceOwnershipRepository.save(new ResourceOwnership(own.resourceType(), userId, response.id())))
                            .thenReturn(response)
                    );
        }
        return result;
    }
}
