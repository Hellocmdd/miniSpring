package edu.course.minispring;

import edu.course.minispring.annotation.Component;
import edu.course.minispring.exception.MiniSpringException;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 限定范围的组件扫描器：只在普通编译输出目录中查找 {@link Component} 类，并把定义交给注册表。
 *
 * <p>本类刻意只做"发现类 → 生成定义 → 调用注册表"这一段：不实例化、不执行 {@code @Init}、
 * 不创建代理。这样扫描与显式注册共用同一条创建链路，不会形成两套对象管理规则。
 * 按任务书边界，不扫描 JAR、模块路径或自定义类加载器；递归扫描指定包及其子包。
 */
public final class ComponentScanner {

    private final BeanDefinitionRegistry registry;
    private final ClassLoader classLoader;

    /**
     * 使用当前线程上下文类加载器创建扫描器。
     *
     * @param registry 共用的 Bean 定义注册表，不能为空
     */
    public ComponentScanner(BeanDefinitionRegistry registry) {
        this(registry, contextClassLoader());
    }

    /**
     * 使用指定类加载器创建扫描器，便于测试控制扫描来源。
     *
     * @param registry    共用的 Bean 定义注册表，不能为空
     * @param classLoader 用于定位包目录并加载类的类加载器，不能为空
     */
    public ComponentScanner(BeanDefinitionRegistry registry, ClassLoader classLoader) {
        this.registry = Objects.requireNonNull(registry, "registry 不能为空");
        this.classLoader = Objects.requireNonNull(classLoader, "classLoader 不能为空");
    }

    /**
     * 扫描包目录，把直接标注 {@link Component} 的可实例化类登记为 singleton 定义。
     *
     * <p>名称为类简单名首字母小写（如 {@code VenueStore → venueStore}）；重名由注册表统一拒绝。
     * 扫描结果按类名排序后登记，保证定义顺序可复现。本方法不创建任何 Bean。
     *
     * @param basePackage 要递归扫描的包名，非空且非空白
     * @return 本次新登记的定义数量
     * @throws IllegalArgumentException 包名为空或空白
     * @throws MiniSpringException      找不到编译输出目录，或扫描底层 I/O / 类加载失败
     */
    public int scan(String basePackage) {
        if (basePackage == null || basePackage.isBlank()) {
            throw new IllegalArgumentException("扫描包名不能为空");
        }
        String packageName = basePackage.trim();
        List<Path> roots = classDirectories(packageName);
        Set<String> classNames = new LinkedHashSet<>();
        for (Path root : roots) {
            collectClassNames(root, packageName, classNames);
        }
        List<String> orderedNames = new ArrayList<>(classNames);
        Collections.sort(orderedNames);

        int registered = 0;
        for (String className : orderedNames) {
            Class<?> type = loadClass(className);
            if (type.getDeclaredAnnotation(Component.class) == null || !instantiable(type)) {
                continue;
            }
            registry.register(beanName(type), type, ScopeType.SINGLETON);
            registered++;
        }
        return registered;
    }

    private List<Path> classDirectories(String packageName) {
        String resourcePath = packageName.replace('.', '/');
        try {
            Enumeration<URL> resources = classLoader.getResources(resourcePath);
            List<Path> directories = new ArrayList<>();
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                if (!"file".equals(url.getProtocol())) {
                    continue;
                }
                Path path = Paths.get(url.toURI());
                if (Files.isDirectory(path)) {
                    directories.add(path);
                }
            }
            if (directories.isEmpty()) {
                throw new MiniSpringException(
                        "未找到包 " + packageName + " 的编译输出目录，扫描仅支持普通 .class 目录");
            }
            return directories;
        } catch (IOException | URISyntaxException exception) {
            throw new MiniSpringException("扫描包 " + packageName + " 失败", exception);
        }
    }

    private void collectClassNames(Path root, String packageName, Set<String> classNames) {
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> {
                        String name = path.getFileName().toString();
                        return name.endsWith(".class")
                                && !name.equals("module-info.class")
                                && !name.equals("package-info.class");
                    })
                    .forEach(path -> classNames.add(binaryName(root, packageName, path)));
        } catch (IOException exception) {
            throw new MiniSpringException("遍历扫描目录 " + root + " 失败", exception);
        }
    }

    private String binaryName(Path root, String packageName, Path classFile) {
        String relative = root.relativize(classFile).toString();
        String relativeName = relative.substring(0, relative.length() - ".class".length())
                .replace(File.separatorChar, '.');
        return packageName + "." + relativeName;
    }

    private Class<?> loadClass(String className) {
        try {
            return Class.forName(className, false, classLoader);
        } catch (ClassNotFoundException | LinkageError exception) {
            throw new MiniSpringException("加载扫描到的类 " + className + " 失败", exception);
        }
    }

    private static boolean instantiable(Class<?> type) {
        if (type.isInterface() || type.isEnum() || type.isAnnotation()
                || type.isAnonymousClass() || type.isLocalClass()) {
            return false;
        }
        int modifiers = type.getModifiers();
        if (Modifier.isAbstract(modifiers)) {
            return false;
        }
        return !type.isMemberClass() || Modifier.isStatic(modifiers);
    }

    private static String beanName(Class<?> type) {
        String simpleName = type.getSimpleName();
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    private static ClassLoader contextClassLoader() {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        return loader == null ? ComponentScanner.class.getClassLoader() : loader;
    }
}
