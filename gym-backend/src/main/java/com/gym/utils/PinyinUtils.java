package com.gym.utils;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

public class PinyinUtils {
    
    private static final Set<String> generatedUsernames = new HashSet<>();
    
    public static String toPinyin(String chinese) {
        if (chinese == null || chinese.isEmpty()) {
            return "";
        }
        
        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();
        format.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        format.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        format.setVCharType(HanyuPinyinVCharType.WITH_V);
        
        StringBuilder pinyin = new StringBuilder();
        char[] chars = chinese.trim().toCharArray();
        
        for (char c : chars) {
            if (Character.isWhitespace(c)) {
                continue;
            }
            if (c > 128) {
                try {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null && pinyinArray.length > 0) {
                        pinyin.append(pinyinArray[0]);
                    }
                } catch (BadHanyuPinyinOutputFormatCombination e) {
                    pinyin.append(c);
                }
            } else {
                pinyin.append(Character.toLowerCase(c));
            }
        }
        
        return pinyin.toString();
    }
    
    public static String generateUsername(String realName) {
        return generateUsername(realName, null);
    }
    
    public static String generateUsername(String realName, Function<String, Boolean> existsChecker) {
        String basePinyin = toPinyin(realName);
        if (basePinyin.isEmpty()) {
            return "user" + System.currentTimeMillis();
        }
        
        String username = basePinyin;
        int suffix = 1;
        
        while (true) {
            if (existsChecker != null) {
                if (!existsChecker.apply(username)) {
                    return username;
                }
            } else {
                if (!generatedUsernames.contains(username)) {
                    generatedUsernames.add(username);
                    return username;
                }
            }
            suffix++;
            username = basePinyin + suffix;
        }
    }
}
