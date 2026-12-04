package edu.course.minispring.internal;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.exception.BeanCreationException;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * 生命周期回调执行器 {@code InitDestroyLifecycle}：按注解查找 {@code @Init} / {@code @Destroy} 方法并调用。
 *
 * <p>只认 public、无参、返回 {@code void} 的实例方法；签名不符直接报错，避免回调"看似写了但从未执行"。
 * 同一类型上的多个回调按方法名排序后依次执行，保证顺序确定（反射返回的方法顺序在 JVM 规范中未定义）。
 *
 * <p>本类只负责"怎么调"，不负责"何时调、按什么顺序销毁"：初始化在依赖注入完成后由工厂调用，
 * 销毁在关闭时由工厂按初始化成功顺序逆序调用。
 */
public final class InitDestroyLifecycle {

    private static final Comparator<Method> METHOD_ORDER =
            Comparator.comparing(Method::getName)
                    .thenComparing(method -> Arrays.toString(method.getParameterTypes()));

    /**
     * 调用目标对象的全部 {@code @Init} 方法。
     *
     * @param target   已完成实例化与依赖注入的对象
     * @param beanName Bean 名称，用于错误上下文
     * @throws BeanCreationException 回调签名非法，或回调抛出异常
     */
    public void invokeInit(Object target, String beanName) {
        for (Method method : methodsAnnotatedWith(target.getClass(), Init.class)) {
            invoke(target, method, Init.class, beanName);
        }
    }

    /**
     * 调用目标对象的全部 {@code @Destroy} 方法。
     *
     * @param target   已成功初始化的 singleton 目标对象
     * @param beanName Bean 名称，用于错误上下文
     * @throws BeanCreationException 回调签名非法，或回调抛出异常
     */
    public void invokeDestroy(Object target, String beanName) {
        for (Method method : methodsAnnotatedWith(target.getClass(), Destroy.class)) {
            invoke(target, method, Destroy.class, beanName);
        }
    }

    private static List<Method> methodsAnnotatedWith(
            Class<?> beanType, Class<? extends Annotation> annotationType) {
        return Arrays.stream(beanType.getMethods())
                .filter(method -> method.isAnnotationPresent(annotationType))
                .sorted(METHOD_ORDER)
                .toList();
    }

    private static void invoke(
            Object target, Method method, Class<? extends Annotation> annotationType, String beanName) {
        validateSignature(target.getClass(), method, annotationType);
        try {
            method.invoke(target);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new BeanCreationException(
                    "Bean '" + beanName + "' 的 @" + annotationType.getSimpleName()
                            + " 方法 '" + method.getName() + "' 抛出受检异常", cause);
        } catch (IllegalAccessException exception) {
            throw new BeanCreationException(
                    "Bean '" + beanName + "' 的 @" + annotationType.getSimpleName()
                            + " 方法 '" + method.getName() + "' 不可访问", exception);
        }
    }

    private static void validateSignature(
            Class<?> beanType, Method method, Class<? extends Annotation> annotationType) {
        if (Modifier.isStatic(method.getModifiers())) {
            throw BeanCreationException.forType(beanType,
                    "@" + annotationType.getSimpleName() + " 方法 '" + method.getName() + "' 不能是 static");
        }
        if (method.getParameterCount() != 0 || method.getReturnType() != void.class) {
            throw BeanCreationException.forType(beanType,
                    "@" + annotationType.getSimpleName() + " 方法 '" + method.getName()
                            + "' 必须是 public 无参 void");
        }
    }
}
