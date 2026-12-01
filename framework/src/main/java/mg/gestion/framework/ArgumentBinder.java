package mg.gestion.framework;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Sprint 7 / 7 bis / 8 / 9 : resout les arguments des methodes de controleur
 * a partir de la requete HTTP : types simples, objets, fichiers, session,
 * requete/reponse et contexte Spring.
 */
public final class ArgumentBinder {

    private ArgumentBinder() {
    }

    public static Object[] resolve(Method method, HttpServletRequest req, HttpServletResponse res,
            SpringContext spring, Map<String, String> pathVars) {
        Parameter[] parameters = method.getParameters();
        Object[] args = new Object[parameters.length];
        for (int index = 0; index < parameters.length; index++) {
            args[index] = resolveOne(parameters[index], req, res, spring, pathVars);
        }
        return args;
    }

    private static Object resolveOne(Parameter parameter, HttpServletRequest req,
            HttpServletResponse res, SpringContext spring, Map<String, String> pathVars) {
        Class<?> type = parameter.getType();

        if (type.equals(HttpServletRequest.class)) {
            return req;
        }
        if (type.equals(HttpServletResponse.class)) {
            return res;
        }
        if (type.equals(HttpSession.class)) {
            return req.getSession(true);
        }
        if (type.equals(MySession.class)) {
            return new MySession(req.getSession(true));
        }
        if (type.equals(SpringContext.class)) {
            return spring;
        }

        String name = parameterName(parameter);

        if (type.equals(MapFile.class)) {
            return readPart(req, name);
        }
        if (isSimpleType(type)) {
            String value = valueOf(name, req, pathVars);
            return value == null ? defaultValue(type) : convert(value, type, name);
        }
        return bindObject(type, req, pathVars);
    }

    private static String parameterName(Parameter parameter) {
        RequestParam annotation = parameter.getAnnotation(RequestParam.class);
        if (annotation != null && !annotation.value().trim().isEmpty()) {
            return annotation.value().trim();
        }
        return parameter.getName();
    }

    private static String valueOf(String name, HttpServletRequest req, Map<String, String> pathVars) {
        if (pathVars != null && pathVars.containsKey(name)) {
            return pathVars.get(name);
        }
        return req.getParameter(name);
    }

    private static boolean isSimpleType(Class<?> type) {
        return type == String.class
                || type == char.class || type == Character.class
                || type == boolean.class || type == Boolean.class
                || type == byte.class || type == Byte.class
                || type == short.class || type == Short.class
                || type == int.class || type == Integer.class
                || type == long.class || type == Long.class
                || type == float.class || type == Float.class
                || type == double.class || type == Double.class
                || type == LocalDate.class || type == LocalDateTime.class
                || type == java.sql.Date.class || type == BigDecimal.class;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    public static Object convert(String value, Class<?> type, String name) {
        if (value == null) {
            return defaultValue(type);
        }
        String trimmed = value.trim();
        try {
            if (type == String.class) {
                return value;
            }
            if (type == char.class || type == Character.class) {
                return value.isEmpty() ? defaultValue(type) : value.charAt(0);
            }
            if (type == boolean.class || type == Boolean.class) {
                return trimmed.equalsIgnoreCase("true") || trimmed.equalsIgnoreCase("on")
                        || trimmed.equals("1") || trimmed.equalsIgnoreCase("oui");
            }
            if (type == byte.class || type == Byte.class) {
                return Byte.parseByte(trimmed);
            }
            if (type == short.class || type == Short.class) {
                return Short.parseShort(trimmed);
            }
            if (type == int.class || type == Integer.class) {
                return Integer.parseInt(trimmed);
            }
            if (type == long.class || type == Long.class) {
                return Long.parseLong(trimmed);
            }
            if (type == float.class || type == Float.class) {
                return Float.parseFloat(trimmed);
            }
            if (type == double.class || type == Double.class) {
                return Double.parseDouble(trimmed);
            }
            if (type == LocalDate.class) {
                return LocalDate.parse(trimmed);
            }
            if (type == LocalDateTime.class) {
                return LocalDateTime.parse(trimmed);
            }
            if (type == java.sql.Date.class) {
                return java.sql.Date.valueOf(trimmed);
            }
            if (type == BigDecimal.class) {
                return new BigDecimal(trimmed);
            }
        } catch (RuntimeException e) {
            throw new BindingException("Valeur invalide pour '" + name + "' : " + value, e);
        }
        throw new BindingException("Type non supporte pour '" + name + "' : " + type.getName());
    }

    private static Object bindObject(Class<?> type, HttpServletRequest req, Map<String, String> pathVars) {
        Object instance;
        try {
            instance = type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new BindingException("Constructeur sans argument requis pour " + type.getName(), e);
        }

        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                String fieldName = fieldName(field);
                String raw = valueOf(fieldName, req, pathVars);
                if (raw == null) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (!isSimpleType(fieldType)) {
                    continue;
                }
                setField(instance, field, convert(raw, fieldType, fieldName));
            }
            current = current.getSuperclass();
        }
        return instance;
    }

    private static String fieldName(Field field) {
        RequestParam annotation = field.getAnnotation(RequestParam.class);
        if (annotation != null && !annotation.value().trim().isEmpty()) {
            return annotation.value().trim();
        }
        return field.getName();
    }

    private static void setField(Object instance, Field field, Object value) {
        String setterName = "set" + Character.toUpperCase(field.getName().charAt(0))
                + field.getName().substring(1);
        try {
            Method setter = instance.getClass().getMethod(setterName, field.getType());
            setter.invoke(instance, value);
            return;
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            // fallback sur l'acces direct au champ
        }
        try {
            field.setAccessible(true);
            field.set(instance, value);
        } catch (IllegalAccessException e) {
            throw new BindingException("Impossible d'ecrire le champ " + field.getName(), e);
        }
    }

    private static MapFile readPart(HttpServletRequest req, String name) {
        try {
            Part part = req.getPart(name);
            if (part == null) {
                return null;
            }
            try (InputStream in = part.getInputStream()) {
                return new MapFile(part.getSubmittedFileName(), part.getContentType(), in.readAllBytes());
            }
        } catch (Exception e) {
            return null;
        }
    }
}
