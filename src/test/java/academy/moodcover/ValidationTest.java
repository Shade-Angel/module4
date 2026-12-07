package academy.moodcover;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.FunctionConfig;
import academy.moodcover.model.Palette;
import academy.moodcover.model.Preset;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.VariationFactory;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Валидация модели")
class ValidatonTest {

    private static final AffineParams DEFAULT_AFFINE = new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0);

    private static final FunctionConfig DEFAULT_FUNCTION = new FunctionConfig("swirl", 1.0, DEFAULT_AFFINE);

    @Test
    @DisplayName("RenderConfig отклоняет width = 0")
    void rejectZeroWidth() {
        assertThatThrownBy(() -> new RenderConfig(
                        0, 50, 100, 1, 1L, "out.png", List.of(DEFAULT_FUNCTION), Palette.WARM, Preset.CHILL))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("RenderConfig отклоняет отрицательный height")
    void rejectNegativeHeight() {
        assertThatThrownBy(() -> new RenderConfig(
                        50, -1, 100, 1, 1L, "out.png", List.of(DEFAULT_FUNCTION), Palette.WARM, Preset.CHILL))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("RenderConfig отклоняет iterations = 0")
    void rejectZeroIterations() {
        assertThatThrownBy(() -> new RenderConfig(
                        50, 50, 0, 1, 1L, "out.png", List.of(DEFAULT_FUNCTION), Palette.WARM, Preset.CHILL))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("RenderConfig отклоняет output без расширения .png")
    void rejectOutputWithoutPngExtension() {
        assertThatThrownBy(() -> new RenderConfig(
                        50, 50, 100, 1, 1L, "out.jpg", List.of(DEFAULT_FUNCTION), Palette.WARM, Preset.CHILL))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("RenderConfig отклоняет пустой список функций")
    void rejectEmptyFunctions() {
        assertThatThrownBy(() -> new RenderConfig(50, 50, 100, 1, 1L, "out.png", List.of(), Palette.WARM, Preset.CHILL))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("FunctionConfig отклоняет вес = 0")
    void rejectZeroWeight() {
        assertThatThrownBy(() -> new FunctionConfig("swirl", 0.0, DEFAULT_AFFINE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("FunctionConfig отклоняет отрицательный вес")
    void rejectNegativeWeight() {
        assertThatThrownBy(() -> new FunctionConfig("swirl", -0.5, DEFAULT_AFFINE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("VariationFactory отклоняет неизвестное имя трансформации")
    void rejectUnknownVariation() {
        assertThatThrownBy(() -> VariationFactory.create("spiral"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("spiral");
    }
}
