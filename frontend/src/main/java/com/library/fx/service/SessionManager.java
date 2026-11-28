package com.library.fx.service;

import com.library.fx.model.UserSession;

public final class SessionManager {
    private static final SessionManager INSTANCE = new SessionManager();
    private UserSession currentSession;

    private SessionManager() {}

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public UserSession getCurrentSession() {
        return currentSession;
    }

    public void setCurrentSession(UserSession currentSession) {
        this.currentSession = currentSession;
    }

    public String getToken() {
        return currentSession != null ? currentSession.getToken() : null;
    }

    public void clear() {
        this.currentSession = null;
    }
}
