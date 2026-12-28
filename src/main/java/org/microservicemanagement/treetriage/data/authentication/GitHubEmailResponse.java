package org.microservicemanagement.treetriage.data.authentication;

public record GitHubEmailResponse(
        String email,
        Boolean primary,
        Boolean verified,
        String visibility
) {}
