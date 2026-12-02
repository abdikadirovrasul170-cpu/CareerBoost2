package kz.careerboost.patterns.factory;

import kz.careerboost.patterns.strategy.ClassicTemplateStrategy;
import kz.careerboost.patterns.strategy.ModernTemplateStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeTemplateFactoryTest {

    private ResumeTemplateFactory factory;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        factory = new ResumeTemplateFactory(
                Map.of(
                        "CLASSIC", new ClassicTemplateStrategy(),
                        "MODERN", new ModernTemplateStrategy()
                )
        );
    }

    @Test
    void shouldReturnClassicStrategy() {
        assertInstanceOf(
                ClassicTemplateStrategy.class,
                factory.getTemplate("CLASSIC")
        );
    }

    @Test
    void shouldReturnModernStrategy() {
        assertInstanceOf(
                ModernTemplateStrategy.class,
                factory.getTemplate("MODERN")
        );
    }

    @Test
    void shouldAcceptLowercaseTemplateName() {
        assertInstanceOf(
                ClassicTemplateStrategy.class,
                factory.getTemplate("classic")
        );
    }

    @Test
    void shouldThrowExceptionForUnknownTemplate() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> {
                    factory.getTemplate("UNKNOWN");
                }
        );
        assertTrue(exception.getMessage().contains("UNKNOWN"));
    }

    @Test
    void shouldThrowExceptionForEmptyTemplate() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> {
                    factory.getTemplate("");
                }
        );
        assertTrue(exception.getMessage().contains("Белгісіз"));
    }
}