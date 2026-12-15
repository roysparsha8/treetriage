package org.microservicemanagement.treetriage.data.authentication;

import java.util.List;

public record UserJwtPayload(String sub, String iss, List<String> aud, Long iat, Long exp, Long nbf, List<String> roles) {}
