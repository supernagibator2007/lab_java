package lab8.export;

import lab8.annotation.ReportColumn;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.StringJoiner;

public class AnnotationReportExporter {
    public String export(List<?> objects) {
        if (objects.isEmpty()) return "Нет данных";
        if (objects.get(0) == null) throw new IllegalArgumentException("Объект равен null");
        Class<?> clazz = objects.get(0).getClass();
        List<Method> columns = new ArrayList<>();
        for (Method method : clazz.getMethods()) {
            if (method.isAnnotationPresent(ReportColumn.class)) {
                if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 0
                        || method.getReturnType() == void.class) {
                    throw new IllegalArgumentException("Некорректный метод: " + method.getName());
                }
                columns.add(method);
            }
        }
        columns.sort(Comparator.comparingInt((Method m) -> m.getAnnotation(ReportColumn.class).order())
                .thenComparing(Method::getName));
        if (columns.isEmpty()) throw new IllegalArgumentException("Нет колонок ReportColumn");
        StringBuilder report = new StringBuilder();
        StringJoiner header = new StringJoiner(" | ");
        for (Method method : columns) {
            header.add(method.getAnnotation(ReportColumn.class).name());
        }
        report.append(header);
        for (Object object : objects) {
            if (object == null || object.getClass() != clazz) {
                throw new IllegalArgumentException("В одном отчете должны быть объекты одного класса");
            }
            StringJoiner row = new StringJoiner(" | ");
            for (Method method : columns) {
                try {
                    row.add(String.valueOf(method.invoke(object)));
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new IllegalStateException("Ошибка вызова " + method.getName(), e);
                }
            }
            report.append(System.lineSeparator()).append(row);
        }
        return report.toString();
    }
}
