package com.project.test.simpleProduct.util;


public class CommonUtil {

    private CommonUtil(){}

    public static boolean checkIsNotBlank(String value){
        return value!=null && !value.isBlank();
    }
    public static boolean checkIsNotBlank(Object value){
        return value!=null;
    }
}
