package com.h4rsh_prog.payment_validation_service.security.token;

import java.util.Collection;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;

public class HmacAuthenticationToken extends AbstractAuthenticationToken{
    private final String principal;
    public HmacAuthenticationToken(String principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public @Nullable Object getPrincipal() {
        return this.principal;
    }

    @Override
    public @Nullable Object getCredentials() {
        throw ErrorEnum.PV_UNIMPLEMENTED_OPERATION.getError();
    }

}
