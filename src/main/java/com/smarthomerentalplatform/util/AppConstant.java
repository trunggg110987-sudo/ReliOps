package com.smarthomerentalplatform.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class AppConstant {
    public static final String INTERNAL_USER_ID = "inuid";
    public static final String USER_NOT_FOUND = "Không tìm thấy người dùng";
    public static final String ALGORITHM = "HmacSHA256";
    public static final String INVALID_TOKEN = "invalid_token";
    public static final String BEARER_TOKEN_TYPE = "Bearer";
    public static final String ACCESS = "access";
    public static final String REFRESH = "refresh";
    public static final String TYPE = "type";
    public static final String EMAIL_REQUIRED = "Email is required";
    public static final String EMAIL_INVALID = "Email is invalid";
    public static final String PASSWORD_REQUIRED = "Password is required";
    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
}
