package com.h4rsh_prog.payment_validation_service.security;

import java.util.Collection;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

public class HmacAuthenticationToken extends AbstractAuthenticationToken{
    private final String principal;
    private final String signature;

    public HmacAuthenticationToken(String principal, String signature, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        this.signature = signature;
        setAuthenticated(true);
    }

    @Override
    public @Nullable Object getCredentials() {
        return this.signature;
    }

    @Override
    public @Nullable Object getPrincipal() {
        return this.principal;
    }

}
