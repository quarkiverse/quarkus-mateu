package io.quarkiverse.mateu.runtime.graal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.graalvm.nativeimage.hosted.Feature;
import org.graalvm.nativeimage.hosted.RuntimeClassInitialization;

/**
 * Initializes at run time the classes the extension lists in {@link #CLASSES}: Mateu's own, and those
 * of the application that hold a Mateu object in a static field.
 * <p>
 * A list read here, not one {@code RuntimeInitializedClassBuildItem} per class: Quarkus turns those
 * into the body of ONE generated method, and the more than a thousand classes of Mateu do not fit in
 * the 64 KB a method can have.
 */
public class MateuRuntimeInitializationFeature implements Feature {

    /** The resource the extension generates: one class name per line. */
    public static final String CLASSES = "META-INF/quarkus-mateu/runtime-initialized-classes.txt";

    @Override
    public String getDescription() {
        return "Initializes Mateu's classes at run time";
    }

    @Override
    public void beforeAnalysis(BeforeAnalysisAccess access) {
        InputStream list = access.getApplicationClassLoader().getResourceAsStream(CLASSES);
        if (list == null) {
            throw new IllegalStateException(CLASSES + " is not on the native image classpath");
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(list, StandardCharsets.UTF_8))) {
            RuntimeClassInitialization.initializeAtRunTime(reader.lines()
                    .filter(name -> !name.isBlank())
                    .map(access::findClassByName)
                    .filter(Objects::nonNull)
                    .toArray(Class<?>[]::new));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
