package org.microservicemanagement.treetriage.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.annotation.Own;
import org.microservicemanagement.treetriage.dto.ResponseDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesResponseDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidJwtTokenException;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidOwnUsageException;
import org.microservicemanagement.treetriage.exception.serviceexception.UserNotAuthenticatedException;
import org.microservicemanagement.treetriage.model.ResourceOwnership;
import org.microservicemanagement.treetriage.repository.ResourceOwnershipRepository;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ResourceOwnershipAspectTest {

    @Own(resourceType = "roles")
    @SuppressWarnings("unused")
    private void annotatedDummy() {}

    @Test
    @SuppressWarnings("unchecked")
    void handleOwnAnnotationSavesOwnershipOnceAndReturnsResponse() throws Throwable {
        ResourceOwnershipRepository repo = mock(ResourceOwnershipRepository.class);
        ResourceOwnershipAspect aspect = new ResourceOwnershipAspect(new ObjectMapper(), repo);
        Own own = ResourceOwnershipAspectTest.class.getDeclaredMethod("annotatedDummy").getAnnotation(Own.class);

        AtomicInteger saveCalls = new AtomicInteger(0);
        RolesResponseDTO dto = new RolesResponseDTO(99L, "SRE");
        Mono<RolesResponseDTO> coldResult = Mono.fromSupplier(() -> {
            saveCalls.incrementAndGet();
            return dto;
        });

        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        when(joinPoint.proceed()).thenReturn(coldResult);
        when(repo.save(any(ResourceOwnership.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        Jwt jwt = Jwt.withTokenValue("tok")
                .header("alg", "RS256")
                .subject("12")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();
        JwtAuthenticationToken auth = new JwtAuthenticationToken(jwt, List.of());

        Mono<ResponseDTO> mono = (Mono<ResponseDTO>) aspect.handleOwnAnnotation(joinPoint, own);
        ResponseDTO out = mono.contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)).block();

        assertThat(out).isEqualTo(dto);
        assertThat(saveCalls.get()).isEqualTo(1);
        verify(repo).save(argThat(ro ->
                "roles".equals(ro.getResourceType()) && ro.getUserId().equals(12L) && ro.getResourceId().equals(99L)
        ));
    }

    @Test
    @SuppressWarnings("unchecked")
    void handleOwnAnnotationErrorsOnInvalidReturnOrMissingOrBadAuth() throws Throwable {
        ResourceOwnershipRepository repo = mock(ResourceOwnershipRepository.class);
        ResourceOwnershipAspect aspect = new ResourceOwnershipAspect(new ObjectMapper(), repo);
        Own own = ResourceOwnershipAspectTest.class.getDeclaredMethod("annotatedDummy").getAnnotation(Own.class);

        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);

        // Non-Mono return value passes through
        when(joinPoint.proceed()).thenReturn("plain");
        assertThat(aspect.handleOwnAnnotation(joinPoint, own)).isEqualTo("plain");

        // Mono not of ResponseDTO
        when(joinPoint.proceed()).thenReturn(Mono.just("not-dto"));
        Mono<?> invalidUsage = (Mono<?>) aspect.handleOwnAnnotation(joinPoint, own);
        assertThatThrownBy(invalidUsage::block).isInstanceOf(InvalidOwnUsageException.class);

        // Missing authentication
        when(joinPoint.proceed()).thenReturn(Mono.just(new RolesResponseDTO(1L, "SRE")));
        Mono<?> noAuth = (Mono<?>) aspect.handleOwnAnnotation(joinPoint, own);
        assertThatThrownBy(noAuth::block).isInstanceOf(UserNotAuthenticatedException.class);

        // Non-numeric subject
        Jwt badJwt = Jwt.withTokenValue("tok").header("alg", "RS256").subject("abc").build();
        JwtAuthenticationToken badAuth = new JwtAuthenticationToken(badJwt, List.of());
        Mono<?> badSub = (Mono<?>) aspect.handleOwnAnnotation(joinPoint, own);
        assertThatThrownBy(() -> badSub.contextWrite(ReactiveSecurityContextHolder.withAuthentication(badAuth)).block())
                .isInstanceOf(InvalidJwtTokenException.class);
    }
}
