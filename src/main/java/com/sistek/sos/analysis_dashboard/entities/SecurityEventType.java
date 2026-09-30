package com.sistek.sos.analysis_dashboard.entities;

public enum SecurityEventType {

    LOGIN_SUCCESS,
    LOGIN_FAILURE,
    LOGOUT,

    PASSWORD_CHANGED,
    PASSWORD_RESET_BY_ADMIN,

    USER_CREATED,
    USER_UPDATED,
    USER_STATUS_CHANGED
}