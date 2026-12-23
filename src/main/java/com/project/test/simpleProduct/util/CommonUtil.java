package com.project.test.simpleProduct.util;


import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class CommonUtil {

    private CommonUtil(){}

    public static boolean checkIsNotBlank(String value){
        return value!=null && !value.isBlank();
    }
    public static boolean checkIsNotBlank(Object value){
        return value!=null;
    }

    private static Authentication getLoggedAuth(){ return SecurityContextHolder.getContext().getAuthentication(); }

    public static String getCurrentUsername(){
        Authentication auth = getLoggedAuth();
        return auth.getPrincipal().toString();
    }
}
