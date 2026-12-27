# Проект 4. MoodCover

Генератор атмосферных PNG-изображений на основе алгоритма **fractal flame**
и идеи **Chaos Game**. Такие картинки музыкальный сервис мог бы использовать
для обложек плейлистов или экрана «сейчас играет»:

```text
mood-cover --width 1920 --height 1080 --iterations 2500 --seed 42 --output result.png
```

Сначала делается однопоточный рендерер, который по конфигу рисует изображение.
Затем многопоточная версия и benchmark, который честно показывает, насколько
она быстрее.

Главное в этом проекте — не картинки, а **многопоточность на честной задаче**.
Генерация упирается в процессор: сделать корректную однопоточную версию,
распараллелить её без гонок и, самое важное, **измерить** результат.

Статья про алгоритм: <https://flam3.com/flame_draves.pdf>

Задание разбито на три merge request'а. Делай их по очереди.

---

## Быстрый старт

```bash
./gradlew run     # запустить программу
./gradlew check   # тесты и линтеры — ровно то, что проверяет CI
```

Нужен **JDK 25 или новее**. Gradle ставить не нужно — в проекте лежит `gradlew`,
он скачает нужную версию сам.

## Где что лежит

| Файл | О чём |
|---|---|
| [TASK.md](TASK.md) | Задание: этапы MR1–MR3, обязательные тесты, баллы |
| [HELP.md](HELP.md) | Работа с шаблоном: установка, команды, IDEA, линтеры, как сдавать |

Свой код складывай в `src/main/java/academy/moodcover/`.

**Этот файл — твой.** Опиши здесь, что получилось, как это запускать и какие
решения ты принял. Обновление README входит в чеклист каждого merge request'а.



# MR1: Однопоточный рендерер
<p style="color: red">Что сделано:</p>
<p style="padding-left: 50px; border: 1px solid red">Модель данных и валидация:<p>

- Валидация инвариантов
- AffineParams содержит методы transformX/transformY

<p style="padding-left: 50px; border: 1px solid red">Трансформации (Variations):<p>

- Реализованы 4 нелинейные трансформации: Linear, Sinusoidal, Spherical, Swirl
- VariationFactory - фабрика, создаёт экземпляр по имени

<p style="padding-left: 50px; border: 1px solid red">Ядро рендерера:<p>

- PointGenerator - генерация точек через случайный выбор функции с учётом весов и стабилизацией аттрактора
- ImageBuilder - построение BufferedImage с автоматическим масштабированием по вычисленным границам фрактала , накопление попаданий в пиксели и усреднение цвета
- ImageSaver - сохранение в PNG через javax.imageio.ImageIO, создание родительских директорий при необходимости
- Render - координатор, делегирует работу трём классам
- Цветовая схема: каждая функция получает свой оттенок HSB (hue = index/totalFunctions, saturation=0.8, brightness=0.9)


## Структура проекта:

| Файл | О чём |
| :--- | :--- |
| `Main.java`                                          | Точка входа в программу |
| `model/AffineParams.java`                            | Record с параметрами аффинного преобразования и методами transformX/transformY |
| `model/FunctionConfig.java`                          | Record содержащий имя функции, вес, аффинные параметры |
| `model/RenderConfig.java`                            | Полная конфигурация рендеринга с валидацией инвариантов |
| `variation/Variation.java`                           | Интерфейс нелинейной трансформации |
| `variation/LinearVariation.java`                     | Линейное преобразование |
| `variation/SinusoidalVariation.java`                 | Синусоидальное преобразование |
| `variation/SphericalVariation.java`                  | Свирическое преобразование |
| `variation/SwirlVariation.java`                      | Вращение на угол r² |
| `render/Render.java`                                 | Отвечает за управление рендеринга |
| `render/Point.java`                                  | Record: точка фрактала (x, y, functionIndex) |
| `render/PointGenerator.java`                         | Генерация точек через Chaos Game |
| `render/VariationFactory.java`                       | Фабрика трансформаций по имени |
| `render/ImageBuilder.java`                           | Построение BufferedImage с масштабированием и накоплением цвета |
| `render/ImageSaver.java`                             | Сохраняет файл в формате png |
| `mandatory/mr1/RendererTest.java`                    | Обязательные тесты - аффинное преобразование, 4 трансформации, PNG, seed |




# MR2: Конфигурация
<p style="color: red">Что сделано:</p>
<p style="padding-left: 50px; border: 1px solid red">Конфигурация (CLI и JSON):<p>

- `CliArgs` - парсинг аргументов командной строки через picocli
- `ConfigDto` - DTO для десериализации JSON-конфигурации
- `ConfigMerger` - логика слияния параметров с приоритетами
- `FunctionParser` - выделенный парсер трансформаций для CLI и JSON

<p style="padding-left: 50px; border: 1px solid red">Пресеты и палитры:<p>

- `Palette` - 5 цветовых схем с расчетом HSB
- `Preset` — 4 пресета настроения, задающих базовую палитру и набор функций
- `ImageBuilder` — обновлен для применения палитры из конфига при рендеринге

<p style="padding-left: 50px; border: 1px solid red">Валидация и обработка ошибок:<p>

- Расширенная валидация с понятными ошибками
- Проверка позитивных значений размеров и итераций
- Проверка расширения выходного файла `.png`

## Структура проекта:

| Файл | О чём |
| :--- | :--- |
| `Main.java`                                          | Точка входа в программу, парсинг CLI и загрузка JSON |
| `cli/CliArgs.java`                                   | Описание CLI-флагов и парсинг через picocli |
| `config/ConfigDto.java`                              | Record для хранения JSON-конфигурации |
| `config/ConfigMerger.java`                           | Слияние параметров (CLI > JSON > Default) |
| `config/FunctionParser.java`                         | Парсинг списка функций из CLI или JSON |
| `model/AffineParams.java`                            | Record с параметрами аффинного преобразования |
| `model/FunctionConfig.java`                          | Record содержащий имя функции, вес, аффинные параметры |
| `model/RenderConfig.java`                            | Полная конфигурация рендеринга с валидацией |
| `model/Palette.java`                                 | Перечисление палитр и генерация цветов |
| `model/Preset.java`                                  | Перечисление пресетов и их дефолтные настройки |
| `variation/Variation.java`                           | Интерфейс нелинейной трансформации |
| `variation/LinearVariation.java`                     | Линейное преобразование |
| `variation/SinusoidalVariation.java`                 | Синусоидальное преобразование |
| `variation/SphericalVariation.java`                  | Сферическое преобразование |
| `variation/SwirlVariation.java`                      | Вращение на угол r² |
| `variation/HorseshoeVariation.java`                  | Трансформация подковы |
| `render/Render.java`                                 | Отвечает за управление рендерингом |
| `render/Point.java`                                  | Record: точка фрактала (x, y, functionIndex) |
| `render/PointGenerator.java`                         | Генерация точек через Chaos Game |
| `render/VariationFactory.java`                       | Фабрика трансформаций по имени |
| `render/ImageBuilder.java`                           | Построение BufferedImage с использованием палитры |
| `render/ImageSaver.java`                             | Сохранение файла в формате png |
| `mandatory/mr1/RendererTest.java`                    | Обязательные тесты MR1 |
| `mandatory/mr2/ConfigTest.java`                      | Обязательные тесты MR2 (валидация, JSON, CLI) |







# MR3: Многопоточность и benchmark
<p style="color: red">Что сделано:</p>
<p style="padding-left: 50px; border: 1px solid red">Многопоточность:<p>

- `PointGenerationTask` - Решает задачу генерации точек для одного потока (локальный буфер, свой Random)
- `PointGenerator` - Распределяет итерации между потоками, сливает результаты через `future.get()` в главном потоке

<p style="padding-left: 50px; border: 1px solid red">Benchmark:<p>

- `BenchmarkCommand` - подкоманда CLI для запуска benchmark
- `BenchmarkRunner` - логика замеров времени с warm-up прогоном (чтобы JIT-накладные не искажали базовое время)
- `BenchmarkReporter` - генерация Markdown-отчёта
- `BenchmarkResult` - record для хранения результатов замера

<p style="padding-left: 50px; border: 1px solid red">Исправления рендера:<p>

- `FunctionParser` — каждая функция получает свой сдвиг по окружности
- `ImageBuilder` — логарифмическое масштабирование плотности (`log1p`) для видимости редких попаданий
- `Preset` — каждый пресет содержит минимум 2 функции

## Структура проекта:

| Файл | О чём |
| :--- | :--- |
| `benchmark/BenchmarkCommand.java`        | Подкоманда CLI для benchmark |
| `benchmark/BenchmarkRunner.java`         | Логика замеров времени с предварительным разгоном |
| `benchmark/BenchmarkReporter.java`       | Генерация Markdown-отчёта |
| `benchmark/BenchmarkResult.java`         | Record для результатов замера |
| `render/PointGenerationTask.java`        | Задача генерации точек для одного потока |
| `render/PointGenerator.java`             | Оркестратор многопоточной генерации |
| `render/ImageBuilder.java`               | Построение BufferedImage с логарифмическим масштабированием |
| `config/FunctionParser.java`             | Парсинг функций с распределёнными аффинными параметрами |
| `model/Preset.java`                      | Пресеты с 2+ функциями |
| `mandatory/mr3/MultithreadingTest.java`  | Обязательные тесты MR3 |

## Бонусы

- 5 видов трансформации: linear, sinusoidal, spherical, swirl, horseshoe
- Gamma correction: логарифмическое масштабирование плотности (`log1p`) в `ImageBuilder` для видимости редких попаданий
- HTML-отчёт benchmark: флаг `--html` генерирует HTML


## Запуск

```bash
# Обычный рендер (однопоточный)
./gradlew run --args="--width 800 --height 600 --iterations 5000 --seed 42 --output reports/result.png"

# Многопоточный рендер
./gradlew run --args="--width 1920 --height 1080 --iterations 200000 --threads 4 --seed 42 --output reports/result.png"

# Benchmark-режим в формате md
./gradlew run --args="benchmark --config config/chill.example.json --threads 1,2,4,8 --output reports/benchmark.md"

# Benchmark-режим в формате html
.\gradlew run --args="benchmark --config config/chill.example.json --threads 1,2,4,8 --output reports/benchmark.html --html"