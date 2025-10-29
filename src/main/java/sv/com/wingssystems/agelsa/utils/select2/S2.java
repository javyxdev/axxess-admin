package sv.com.wingssystems.agelsa.utils.select2;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.util.StringUtils;
import sv.com.wingssystems.agelsa.utils.Constants;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.MethodDescriptor;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Data
@AllArgsConstructor
public class S2 implements Serializable {

    private String id;
    private String text;
    private Serializable extraData;

    public static S2 converter(Serializable obj, String textSeparator) {
        try {
            List<String> ids = new ArrayList<>();
            for (Method method : Arrays.stream(obj.getClass().getDeclaredMethods()).filter(method -> method.isAnnotationPresent(S2Id.class)).collect(Collectors.toList())) {
                Optional.ofNullable(method.invoke(obj)).map(String::valueOf).ifPresent(ids::add);
            }
            if (ids.isEmpty()) {
                for (Field field : Arrays.stream(obj.getClass().getDeclaredFields()).filter(field -> field.isAnnotationPresent(S2Id.class)).collect(Collectors.toList())) {
                    MethodDescriptor getMethod = Stream.of(Introspector.getBeanInfo(obj.getClass()).getMethodDescriptors()).filter(
                            methodDescriptor -> methodDescriptor.getName().equals("get" + StringUtils.capitalize(field.getName()))
                    ).findFirst().orElseThrow(IllegalArgumentException::new);
                    Optional.ofNullable(getMethod.getMethod().invoke(obj)).map(String::valueOf).ifPresent(ids::add);
                }
            }
            List<String> texts = new ArrayList<>();
            for (Method method : Arrays.stream(obj.getClass().getDeclaredMethods()).filter(method -> method.isAnnotationPresent(S2Description.class)).collect(Collectors.toList())) {
                Optional.ofNullable(method.invoke(obj)).map(String::valueOf).ifPresent(texts::add);
            }
            if (texts.isEmpty()) {
                for (Field field : Arrays.stream(obj.getClass().getDeclaredFields()).filter(field -> field.isAnnotationPresent(S2Description.class)).collect(Collectors.toList())) {
                    MethodDescriptor getMethod = Stream.of(Introspector.getBeanInfo(obj.getClass()).getMethodDescriptors()).filter(
                            methodDescriptor -> methodDescriptor.getName().equals("get" + StringUtils.capitalize(field.getName()))
                    ).findFirst().orElseThrow(IllegalArgumentException::new);
                    Optional.ofNullable(getMethod.getMethod().invoke(obj)).map(o -> {
                        switch (o.getClass().getName()) {
                            case "java.time.LocalDate":
                                return ((LocalDate) o).format(DateTimeFormatter.ofPattern(Constants.DATE_FORMAT));
                            case "java.time.LocalDateTime":
                                return ((LocalDateTime) o).format(DateTimeFormatter.ofPattern(Constants.DATE_TIME_FORMAT));
                            default:
                                return String.valueOf(o);
                        }

                    }).ifPresent(texts::add);
                }
            }
            return texts.isEmpty() || ids.isEmpty() ? null : new S2(String.join(textSeparator, ids), String.join(" " + textSeparator + " ", texts), obj);
        } catch (IntrospectionException | IllegalAccessException | InvocationTargetException e) {
            return null;
        }
    }
}
