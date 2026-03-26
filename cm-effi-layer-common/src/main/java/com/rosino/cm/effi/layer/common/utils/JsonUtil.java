package com.rosino.cm.effi.layer.common.utils;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;


/**
 * @author pengxuejian
 */
public class JsonUtil {

    /**
     * 根据json路径获取值
     * @param json
     * @param path 例如：a.b.c
     * @return
     */
    public static String getValOrElseNullByPath(JSONObject json, String path) {
        if (StrUtil.isBlank(path) || ObjectUtil.isNull(json)) {
            return null;
        }
        String[] split = path.split("\\.");
        if (split.length == 1) {
            return json.getString(path);
        }
        try {
            for (int i = 0; i < split.length; i++) {
                String pathPart = split[i];
                if (i == split.length - 1) {
                    return json.getString(pathPart);
                }
                json = json.getJSONObject(pathPart);
            }
        } catch (NullPointerException e) {
            return null;
        }

        return null;
    }

    public static void main(String[] args) {
        JSONObject jsonObject = JSONObject.parseObject("{\"a\":{\"b\":{\"c\":\"d\"}}}");
        System.out.println(getValOrElseNullByPath(jsonObject, "a.b.c"));
        System.out.println(getValOrElseNullByPath(jsonObject, ""));
        System.out.println(getValOrElseNullByPath(jsonObject, "a.t.c"));
    }
}
