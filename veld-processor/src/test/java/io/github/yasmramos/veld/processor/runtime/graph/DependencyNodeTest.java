package io.github.yasmramos.veld.processor.runtime.graph;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DependencyNodeTest {
    private final DependencyNode node = new DependencyNode("example.Service", "service", "singleton");

    @Test
    void exposesComponentProperties() {
        assertEquals("example.Service", node.getClassName());
        assertEquals("service", node.getComponentName());
        assertEquals("Service", node.getSimpleName());
    }

    @ParameterizedTest
    @ValueSource(strings = {"singleton", "prototype", "tenant-session", "TenantScope"})
    void retainsBuiltInAndCustomScopeIds(String scopeId) {
        assertEquals(scopeId, new DependencyNode("example.Service", "service", scopeId).getScopeId());
    }

    @ParameterizedTest
    @CsvSource({
        "Service, Service",
        "example.services.Service, Service",
        "example.Outer$Inner, Inner",
        "example.Outer$Middle$Inner, Inner"
    })
    void extractsSimpleName(String className, String simpleName) {
        assertEquals(simpleName, new DependencyNode(className, "service", "singleton").getSimpleName());
    }

    @Test
    void handlesNullConstructorArgumentsLikeTheOriginal() {
        DependencyNode unnamed = new DependencyNode("Service", null, null);
        assertNull(unnamed.getComponentName());
        assertNull(unnamed.getScopeId());
        assertThrows(NullPointerException.class, () -> new DependencyNode(null, "service", "singleton"));
    }

    @Test
    void canSetAndClearPrimary() {
        assertFalse(node.isPrimary());
        node.setPrimary(true);
        assertTrue(node.isPrimary());
        node.setPrimary(false);
        assertFalse(node.isPrimary());
    }

    @Test
    void tracksUniqueProfilesInALiveSet() {
        assertTrue(node.getProfiles().isEmpty());
        node.addProfile("dev");
        node.addProfile("prod");
        node.addProfile("dev");
        assertEquals(Set.of("dev", "prod"), node.getProfiles());

        node.addProfile(null);
        assertTrue(node.getProfiles().contains(null));
        node.getProfiles().remove("dev");
        assertFalse(node.getProfiles().contains("dev"));
    }

    @Test
    void startsWithEmptyCollections() {
        assertTrue(node.getConstructorDependencies().isEmpty());
        assertTrue(node.getFieldDependencies().isEmpty());
        assertTrue(node.getMethodDependencies().isEmpty());
        assertTrue(node.getAllDependencies().isEmpty());
        assertTrue(node.getInterfaces().isEmpty());
    }

    @Test
    void tracksEachDependencyTypeAndCombinesThemInOrder() {
        node.addMethodDependency("method");
        node.addFieldDependency("field");
        node.addConstructorDependency("constructor");
        node.addConstructorDependency("secondConstructor");

        assertEquals(List.of("constructor", "secondConstructor"), node.getConstructorDependencies());
        assertEquals(List.of("field"), node.getFieldDependencies());
        assertEquals(List.of("method"), node.getMethodDependencies());
        assertEquals(List.of("constructor", "secondConstructor", "field", "method"), node.getAllDependencies());
    }

    @Test
    void preservesDuplicatesNullsAndLiveDependencyLists() {
        node.addConstructorDependency("shared");
        node.addConstructorDependency("shared");
        node.addFieldDependency("shared");
        node.getFieldDependencies().add(null);
        node.getMethodDependencies().add("method");
        node.getConstructorDependencies().add("constructor");
        assertEquals(Arrays.asList("shared", "shared", "constructor", "shared", null, "method"),
                node.getAllDependencies());
    }

    @Test
    void returnsAnIndependentMutableDependencySnapshot() {
        node.addFieldDependency("field");
        List<String> snapshot = node.getAllDependencies();
        snapshot.add("extra");
        node.addMethodDependency("method");
        assertEquals(List.of("field", "extra"), snapshot);
        assertEquals(List.of("field", "method"), node.getAllDependencies());
    }

    @Test
    void tracksInterfacesSeparatelyInInsertionOrder() {
        node.addInterface("example.First");
        node.addInterface("example.Second");
        node.addInterface("example.First");
        node.getInterfaces().add(null);
        assertEquals(Arrays.asList("example.First", "example.Second", "example.First", null), node.getInterfaces());
        assertTrue(node.getAllDependencies().isEmpty());
    }
}
