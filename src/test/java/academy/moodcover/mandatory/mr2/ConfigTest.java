package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.moodcover.CliArgs;
import academy.moodcover.config.ConfigMerger;
import academy.moodcover.model.ConfigDto;
import academy.moodcover.model.Palette;
import academy.moodcover.model.Preset;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.VariationFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

/** Обязательные тесты: конфигурация. */
@DisplayName("MR2. Конфигурация")
class ConfigTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @ParameterizedTest
    @ValueSource(strings = {"--width", "--height", "--iterations", "--threads"})
    @DisplayName("Значение <= 0 для \"{0}\" отклоняется")
    void nonPositiveNumbersAreRejected(String option) {
        CliArgs cli = new CliArgs();
        new CommandLine(cli).parseArgs(option, "0");

        assertThatThrownBy(() -> ConfigMerger.merge(cli, null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Пустой список трансформаций отклоняется")
    void emptyFunctionListIsRejected() {
        ConfigDto dto = new ConfigDto(null, null, null, null, null, null, null, null, List.of(), List.of());
        CliArgs cli = new CliArgs();

        assertThatThrownBy(() -> ConfigMerger.merge(cli, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("functions");
    }

    @Test
    @DisplayName("Неизвестная трансформация отклоняется с понятным сообщением")
    void unknownFunctionIsRejected() {
        assertThatThrownBy(() -> VariationFactory.create("unknown_effect"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("unknown_effect");
    }

    @Test
    @DisplayName("Файл вывода без расширения .png отклоняется")
    void outputWithoutPngExtensionIsRejected() {
        ConfigDto dto = new ConfigDto(100, 100, 100, 1L, 1, "out.jpg", "chill", "warm", null, null);
        CliArgs cli = new CliArgs();

        assertThatThrownBy(() -> ConfigMerger.merge(cli, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("png");
    }

    @Test
    @DisplayName("Параметры читаются из JSON-конфига")
    void parametersAreReadFromJson() throws Exception {
        String json = """
                {
                  "width": 320,
                  "height": 240,
                  "iterations": 1000,
                  "threads": 2,
                  "seed": 99,
                  "output": "custom.png",
                  "palette": "cold",
                  "preset": "energy",
                  "functions": [{"name": "horseshoe", "weight": 1.5}]
                }
                """;
        ConfigDto dto = mapper.readValue(json, ConfigDto.class);
        CliArgs cli = new CliArgs();

        RenderConfig config = ConfigMerger.merge(cli, dto);

        assertThat(config.width()).isEqualTo(320);
        assertThat(config.height()).isEqualTo(240);
        assertThat(config.iterations()).isEqualTo(1000);
        assertThat(config.threads()).isEqualTo(2);
        assertThat(config.seed()).isEqualTo(99L);
        assertThat(config.output()).isEqualTo("custom.png");
        assertThat(config.palette()).isEqualTo(Palette.COLD);
        assertThat(config.preset()).isEqualTo(Preset.ENERGY);
        assertThat(config.functions().get(0).name()).isEqualTo("horseshoe");
    }

    @Test
    @DisplayName("Невалидный JSON отклоняется")
    void invalidJsonIsRejected() {
        String badJson = "{ \"width\": 800, \"height\": }";
        assertThatThrownBy(() -> mapper.readValue(badJson, ConfigDto.class)).isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Пропущенные в конфиге поля заполняются значениями по умолчанию")
    void defaultsFillTheGaps() {
        ConfigDto dto = new ConfigDto(null, null, null, null, null, null, null, null, null, null);
        CliArgs cli = new CliArgs();

        RenderConfig config = ConfigMerger.merge(cli, dto);

        assertThat(config.width()).isEqualTo(1920);
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.iterations()).isEqualTo(2500);
        assertThat(config.threads()).isEqualTo(1);
        assertThat(config.seed()).isEqualTo(5L);
        assertThat(config.output()).isEqualTo("result.png");
        assertThat(config.palette()).isEqualTo(Palette.COLD);
        assertThat(config.preset()).isEqualTo(Preset.CHILL);
        assertThat(config.functions()).isNotEmpty();
    }

    @Test
    @DisplayName("CLI важнее конфига: JSON threads=2 плюс --threads 4 дают 4")
    void cliOverridesJson() {
        ConfigDto dto = new ConfigDto(null, null, null, null, 2, null, null, null, null, null);
        CliArgs cli = new CliArgs();
        new CommandLine(cli).parseArgs("--threads", "4");

        RenderConfig config = ConfigMerger.merge(cli, dto);

        assertThat(config.threads()).isEqualTo(4);
    }
}
