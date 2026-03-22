package com.ryanwoolf.authorizer.model;

import java.util.Collections;
import java.util.Map;

public class AuthorizerResponse {

    private boolean isAuthorized;
    private Map<String, Object> context;

    public AuthorizerResponse() {
    }

    public AuthorizerResponse(boolean isAuthorized, Map<String, Object> context) {
        this.isAuthorized = isAuthorized;
        this.context = context;
    }

    public static AuthorizerResponse allowed(Map<String, Object> context) {
        return new AuthorizerResponse(true, context);
    }

    public static AuthorizerResponse denied() {
        return new AuthorizerResponse(false, Collections.emptyMap());
    }

    public boolean isIsAuthorized() {
        return isAuthorized;
    }

    public void setIsAuthorized(boolean isAuthorized) {
        this.isAuthorized = isAuthorized;
    }

    public Map<String, Object> getContext() {
        return context;
    }

    public void setContext(Map<String, Object> context) {
        this.context = context;
    }
}