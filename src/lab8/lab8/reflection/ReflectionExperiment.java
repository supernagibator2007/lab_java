package lab8.reflection;

import lab8.annotation.ReportColumn;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;

public class ReflectionExperiment {
    public static void run(Object object) {
        Class<?> clazz = object.getClass();
        System.out.println("\nКласс: " + clazz.getName());
        Method[] methods = clazz.getDeclaredMethods();
        Arrays.sort(methods, Comparator.comparing(Method::getName));
        for (Method method : methods) {
            System.out.printf("Метод: %s | return type: %s | модификаторы: %s | ReportColumn: %s%n",
                    method.getName(), method.getReturnType().getSimpleName(),
                    Modifier.toString(method.getModifiers()),
                    method.isAnnotationPresent(ReportColumn.class));
        }
    }
}
