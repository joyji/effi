package com.rosino.cm.effi.layer.common.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 对象属性比对工具类
 */
public class ObjectComparisonUtil {

    /**
     * 比对两个对象的所有属性值是否相等
     *
     * @param obj1 第一个对象
     * @param obj2 第二个对象
     * @param ignoreObj1NullField 是否忽略obj1的空值属性
     * @param noIgnoreObj1Fields 不忽略obj1的空值属性的字段名称
     * @return 如果所有属性值都相等则返回true，否则返回false
     */
    public static<T> boolean areObjectsEqual(T obj1, T obj2, boolean ignoreObj1NullField, List<String> noIgnoreObj1Fields) {
        // 处理null值情况
        if (obj1 == obj2) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }

        // 类型必须相同
        if (!obj1.getClass().equals(obj2.getClass())) {
            return false;
        }

        if (ObjectUtil.isNull(noIgnoreObj1Fields)) {
            noIgnoreObj1Fields = Collections.EMPTY_LIST;
        }
        // 获取所有字段（包括父类的字段）
        List<Field> fields = getAllFields(obj1.getClass());

        for (Field field : fields) {
            try {
                field.setAccessible(true);

                Object value1 = field.get(obj1);
                Object value2 = field.get(obj2);
                if (!noIgnoreObj1Fields.contains(field.getName()) && ignoreObj1NullField && ObjectUtil.isNull(value1)) {
                    continue;
                }
                // 比较字段值
                if (!areValuesEqual(value1, value2)) {
                    return false;
                }
            } catch (IllegalAccessException e) {
                // 如果无法访问字段，抛出运行时异常
                throw new RuntimeException("无法访问字段: " + field.getName(), e);
            }
        }

        return true;
    }

    /**
     * 比对obj1 对象与列表中的任一元素是否相等
     * @param obj1
     * @param obj2List
     * @param ignoreObj1NullField
     * @param noIgnoreObj1Fields
     * @return
     */
    public static<T> boolean areObjectsEqual(T obj1, List<T> obj2List, boolean ignoreObj1NullField, List<String> noIgnoreObj1Fields) {
        for (Object obj2 : obj2List) {
            if (areObjectsEqual(obj1, obj2, ignoreObj1NullField, noIgnoreObj1Fields)) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    /**
     * 比对两个列表中的元素属性内容是否全部相等
     * @param obj1List
     * @param obj2List
     * @param ignoreObj1NullField
     * @param noIgnoreObj1Fields
     * @return
     * @param <T>
     */
    public static<T> boolean areObjectsEqual(List<T> obj1List, List<T> obj2List, boolean ignoreObj1NullField, List<String> noIgnoreObj1Fields) {
        if (CollUtil.size(obj1List) != CollUtil.size(obj2List)) {
            return Boolean.FALSE;
        }
        boolean isAllSame = true;
        for (T obj1 : obj1List) {
            if (!areObjectsEqual(obj1, obj2List, ignoreObj1NullField, noIgnoreObj1Fields)) {
                isAllSame = false;
                break;
            }
        }
        return isAllSame;
    }

    /**
     * 比对两个值是否相等
     *
     * @param value1 第一个值
     * @param value2 第二个值
     * @return 如果值相等则返回true，否则返回false
     */
    private static boolean areValuesEqual(Object value1, Object value2) {
        if (value1 == value2) {
            return true;
        }
        if (value1 == null || value2 == null) {
            return false;
        }

        // 处理数组类型
        if (value1.getClass().isArray()) {
            return areArraysEqual(value1, value2);
        }

        // 使用equals方法比较
        return value1.equals(value2);
    }

    /**
     * 比较两个数组是否相等
     *
     * @param array1 第一个数组
     * @param array2 第二个数组
     * @return 如果数组相等则返回true，否则返回false
     */
    private static boolean areArraysEqual(Object array1, Object array2) {
        if (!array2.getClass().isArray()) {
            return false;
        }

        Class<?> componentType = array1.getClass().getComponentType();

        // 根据数组类型使用相应的比较方法
        if (componentType == boolean.class) {
            return Arrays.equals((boolean[]) array1, (boolean[]) array2);
        } else if (componentType == byte.class) {
            return Arrays.equals((byte[]) array1, (byte[]) array2);
        } else if (componentType == char.class) {
            return Arrays.equals((char[]) array1, (char[]) array2);
        } else if (componentType == double.class) {
            return Arrays.equals((double[]) array1, (double[]) array2);
        } else if (componentType == float.class) {
            return Arrays.equals((float[]) array1, (float[]) array2);
        } else if (componentType == int.class) {
            return Arrays.equals((int[]) array1, (int[]) array2);
        } else if (componentType == long.class) {
            return Arrays.equals((long[]) array1, (long[]) array2);
        } else if (componentType == short.class) {
            return Arrays.equals((short[]) array1, (short[]) array2);
        } else {
            // 对象数组
            return Arrays.equals((Object[]) array1, (Object[]) array2);
        }
    }

    /**
     * 获取类的所有字段（包括父类的字段）
     *
     * @param clazz 类
     * @return 所有字段列表
     */
    private static List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();

        while (clazz != null && !clazz.equals(Object.class)) {
            fields.addAll(Arrays.asList(clazz.getDeclaredFields()));
            clazz = clazz.getSuperclass();
        }

        return fields;
    }

    /**
     * 获取两个对象的属性差异
     *
     * @param obj1 第一个对象
     * @param obj2 第二个对象
     * @return 属性差异映射，key为属性名，value为[对象1的值, 对象2的值]
     */
    public static Map<String, Object[]> getPropertyDifferences(Object obj1, Object obj2) {
        Map<String, Object[]> differences = new HashMap<>();

        if (obj1 == null || obj2 == null) {
            return differences;
        }

        if (!obj1.getClass().equals(obj2.getClass())) {
            throw new IllegalArgumentException("两个对象类型不一致");
        }

        List<Field> fields = getAllFields(obj1.getClass());

        for (Field field : fields) {
            try {
                field.setAccessible(true);

                Object value1 = field.get(obj1);
                Object value2 = field.get(obj2);

                if (!areValuesEqual(value1, value2)) {
                    differences.put(field.getName(), new Object[]{value1, value2});
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("无法访问字段: " + field.getName(), e);
            }
        }

        return differences;
    }

}

