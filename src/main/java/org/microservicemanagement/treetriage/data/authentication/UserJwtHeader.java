package org.microservicemanagement.treetriage.data.authentication;

public record UserJwtHeader(String alg, String typ, String kid) {}
