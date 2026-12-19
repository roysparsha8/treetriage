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
                    .map(ResponseDTO::id)
                    .flatMap(resourceId -> ReactiveSecurityContextHolder.getContext()
                            .flatMap(context -> {
                                Authentication authentication = context.getAuthentication();
                                if(authentication instanceof JwtAuthenticationToken jwtAuthentication) {
                                    String claimsString = jwtAuthentication.getToken().getClaims().toString();
                                    try {
                                        UserJwtPayload payload = objectMapper.readValue(claimsString, UserJwtPayload.class);
                                        return Mono.just(Long.valueOf(payload.sub()));
                                    }
                                    catch(JacksonIOException e) {
                                        return Mono.error(new ObjectMapperException("Error in object mapper reading system"));
                                    }
                                    catch(StreamReadException | DatabindException e) {
                                        return Mono.error(new InvalidJwtTokenException("Jwt token is invalid"));
                                    }
                                } else {
                                    return Mono.empty();
                                }
                            })
                            .switchIfEmpty(Mono.error(new UserNotAuthenticatedException("User authentication not found")))
                            .flatMap(userId -> resourceOwnershipRepository.save(new ResourceOwnership(own.resourceType(), userId, resourceId)))
                            .then(monoResult)
                    );
        }
        return result;
    }
}
