package com.murex.mks.interfaces.export.bosmxmlexport.core.utils;

public class InterfaceUtils {
    public static String substringLeading(String inputString,Integer size)
    {
        return inputString.substring(Math.max(0, inputString.length() - size));
    }
}
