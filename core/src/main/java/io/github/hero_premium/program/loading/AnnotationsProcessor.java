package io.github.hero_premium.program.loading;

import io.github.hero_premium.clients.Client;
import io.github.hero_premium.commands.Command;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.tools.Tool;
import org.jspecify.annotations.NonNull;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.tools.Diagnostic;
import java.util.Set;

@SupportedAnnotationTypes("io.github.hero_premium.program.loading.Extension")
public class AnnotationsProcessor extends AbstractProcessor {

    @Override
    public boolean process(Set<? extends TypeElement> annotations, @NonNull RoundEnvironment roundEnv) {
        for (Element element : roundEnv.getElementsAnnotatedWith(Extension.class)) {
            if (isSubType(element, Tool.class)) {
                continue;
            }
            if (isSubType(element, Client.class)) {
                continue;
            }
            if (isSubType(element, Command.class)) {
                continue;
            }
            if (isSubType(element, LocalAi.class)) {
                continue;
            }
            processingEnv
                    .getMessager()
                    .printMessage(
                            Diagnostic.Kind.ERROR,
                            element.getSimpleName() + " is not a subtype of any extendable type",
                            element
                    );
        }
        return true;
    }

    public boolean isSubType(@NonNull Element element, @NonNull Class<?> expectedParent) {
        return processingEnv
                .getTypeUtils()
                .isSubtype(element.asType(), classToTypeMirror(expectedParent));
    }

    private TypeMirror classToTypeMirror(@NonNull Class<?> expectedParent) {
        TypeMirror expectedParentAsType = processingEnv
                .getElementUtils()
                .getTypeElement(expectedParent.getCanonicalName())
                .asType();
        expectedParentAsType = processingEnv
                .getTypeUtils()
                .erasure(expectedParentAsType);
        return expectedParentAsType;
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.RELEASE_25;
    }
}
