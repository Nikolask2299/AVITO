package com.avito.qa.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExtractID {

    private static final Pattern patternID = Pattern.compile("([a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12})");

    public static String extractIDfromStatus(String statusMsg) {
        Matcher matcher = patternID.matcher(statusMsg);
        return matcher.find() ? matcher.group(1) : null;
    }

    public static Pattern getPatternID() {
        return patternID;
    }
    
}
