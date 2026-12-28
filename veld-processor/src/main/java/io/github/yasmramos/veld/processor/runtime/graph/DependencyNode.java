// Adapted from the Apache-2.0-licensed veld-runtime 1.0.3 DependencyNode.
// This port moves the class to the processor and represents scope as a String.

package io.github.yasmramos.veld.processor.runtime.graph;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a component in the dependency graph.
 */
public final class DependencyNode {
    private final String className;
    private final String simpleName;
    private final String componentName;
    private final String scopeId;
    private boolean primary;
    private final Set<String> profiles = new HashSet<>();
    private final List<String> constructorDependencies = new ArrayList<>();
    private final List<String> fieldDependencies = new ArrayList<>();
    private final List<String> methodDependencies = new ArrayList<>();
    private final List<String> interfaces = new ArrayList<>();

    /**
     * Creates a dependency node.
     *
     * @param className the component's binary class name
     * @param componentName the component name, or {@code null} if absent
     * @param scopeId the built-in or custom scope identifier, or {@code null} if absent
     * @throws NullPointerException if the class name is {@code null}
     */
    public DependencyNode(String className, String componentName, String scopeId) {
        this.className = className;
        this.simpleName = extractSimpleName(className);
        this.componentName = componentName;
        this.scopeId = scopeId;
    }

    private static String extractSimpleName(String className) {
        int lastDollar = className.lastIndexOf('$');
        if (lastDollar >= 0) {
            return className.substring(lastDollar + 1);
        }
        int lastDot = className.lastIndexOf('.');
        return lastDot >= 0 ? className.substring(lastDot + 1) : className;
    }

    /**
     * Returns the fully qualified class name.
     *
     * @return the fully qualified class name
     */
    public String getClassName() {
        return className;
    }

    /**
     * Returns the simple class name.
     *
     * @return the simple class name
     */
    public String getSimpleName() {
        return simpleName;
    }

    /**
     * Returns the component name, or {@code null} if absent.
     *
     * @return the component name, or {@code null} if absent
     */
    public String getComponentName() {
        return componentName;
    }

    /**
     * Returns the supplied scope identifier, or {@code null} if absent.
     *
     * @return the supplied scope identifier, or {@code null} if absent
     */
    public String getScopeId() {
        return scopeId;
    }

    /**
     * Returns the live set of profiles.
     *
     * @return the live set of profiles
     */
    public Set<String> getProfiles() {
        return profiles;
    }

    /**
     * Returns the live list of constructor dependencies.
     *
     * @return the live list of constructor dependencies
     */
    public List<String> getConstructorDependencies() {
        return constructorDependencies;
    }

    /**
     * Returns the live list of field dependencies.
     *
     * @return the live list of field dependencies
     */
    public List<String> getFieldDependencies() {
        return fieldDependencies;
    }

    /**
     * Returns the live list of method dependencies.
     *
     * @return the live list of method dependencies
     */
    public List<String> getMethodDependencies() {
        return methodDependencies;
    }

    /**
     * Returns the live list of interfaces.
     *
     * @return the live list of interfaces
     */
    public List<String> getInterfaces() {
        return interfaces;
    }

    /**
     * Indicates whether the component is primary.
     *
     * @return whether the component is primary
     */
    public boolean isPrimary() {
        return primary;
    }

    /**
     * Sets whether the component is primary.
     *
     * @param primary whether the component is primary
     */
    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

    /**
     * Adds a profile.
     *
     * @param profile the profile
     */
    public void addProfile(String profile) {
        profiles.add(profile);
    }

    /**
     * Adds a constructor dependency.
     *
     * @param dependency the constructor dependency
     */
    public void addConstructorDependency(String dependency) {
        constructorDependencies.add(dependency);
    }

    /**
     * Adds a field dependency.
     *
     * @param dependency the field dependency
     */
    public void addFieldDependency(String dependency) {
        fieldDependencies.add(dependency);
    }

    /**
     * Adds a method dependency.
     *
     * @param dependency the method dependency
     */
    public void addMethodDependency(String dependency) {
        methodDependencies.add(dependency);
    }

    /**
     * Adds an interface name.
     *
     * @param interfaceName the interface name
     */
    public void addInterface(String interfaceName) {
        interfaces.add(interfaceName);
    }

    /**
     * Copies constructor, field, and method dependencies in that order.
     *
     * @return a new mutable list containing all injection dependencies
     */
    public List<String> getAllDependencies() {
        List<String> all = new ArrayList<>();
        all.addAll(constructorDependencies);
        all.addAll(fieldDependencies);
        all.addAll(methodDependencies);
        return all;
    }
}
