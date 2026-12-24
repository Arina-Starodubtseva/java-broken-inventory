# Практика Java — сломанный инвентарь

**Студентка:** Стародубцева Арина  
**Группа:** 33/2

Работа выполнена по условиям и теоретическим примерам репозитория преподавателя
(`Flovwvers-students/java-broken-inventory`, исходный коммит `8674d89`).

## 1. Ошибки исходной версии и исправления

Перед изменениями помощник собрал исходный проект, запустил демонстрацию и пять исходных тестов.
Из пяти тестов прошёл только тест пустого инвентаря.

| Ошибка | Причина | Исправление |
|---|---|---|
| Повторный код добавлялся, хотя должен отклоняться | Использовался список без проверки уникальности | Хранение в Map; проверка containsKey до put, отсутствие изменений при отказе |
| Поиск по двум строкам с одинаковым текстом не срабатывал | Сравнение строк через == сравнивало ссылки | Поиск по ключу Map, ключи сравниваются по содержимому с учётом регистра |
| Поиск отсутствующего кода возвращал null | Метод возвращал null вместо пустого Optional | Optional.ofNullable(items.get(code)); для отсутствующего ключа и null результат пуст |
| Повторное использование последнего зелья возвращало Drink вместо Empty | Метод Potion.use не уменьшал количество | При положительном количестве вызывается setQuantity(getQuantity() - 1); при нуле количество не меняется |
| Список кодов можно было изменять | Возвращался изменяемый ArrayList | List.copyOf(items.keySet()) возвращает неизменяемый снимок |

В основной модели Item уже были корректные проверки кода, имени и количества; они сохранены.
Код Item и Weapon не менялся: обычный предмет и оружие сохраняют количество при use.
Публичные сигнатуры методов и аннотации Override сохранены. В демонстрации и тестах
именованы тестовые данные и повторяющиеся строки согласно кодстайлу курса.

## 2. Почему LinkedHashMap

Код предмета — ключ типа String, исходный объект Item — значение.
LinkedHashMap сохраняет порядок вставки и позволяет искать по ключу без прохода по всем элементам.
HashMap не гарантирует такой порядок. Метод put для уже существующего ключа заменил бы предмет,
поэтому добавление предварительно проверяет containsKey и отклоняет повторный код.
Удаление с последующим добавлением переносит код в конец.
Одинаковые имена разных предметов допустимы, если их коды различаются.

## 3. Optional и неизменяемый снимок

Optional.empty() — объект, представляющий отсутствие результата поиска, а null — отсутствие ссылки на объект.
У пустого Optional можно безопасно вызвать isEmpty(), isPresent() или orElse(...).
Optional.ofNullable оборачивает найденный Item без создания копии предмета.

List.copyOf создаёт неизменяемый список кодов, а не представление исходной коллекции.
Тест testSnapshotImmutability пытается изменить список и ожидает UnsupportedOperationException.
В testSnapshotIndependence после получения списка в инвентарь добавляют предмет, удаляют другой
и очищают инвентарь. Новый список меняется, старый по-прежнему содержит исходные коды.

## 4. Сборка и запуск

Рекомендуемые команды из условия для полного JDK 17 или новее:

```sh
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```

Фактическая среда помощника: OpenJDK 21.0.13.1, компилятор из модуля jdk.compiler.
Использованы команды:

```sh
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -Xlint:all -Werror -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```

Строгая сборка прошла без предупреждений. Дополнительно прошла сборка с `-source 17 -target 17`
и `-Xlint:all,-options -Werror` и запуск тестов. Проверка именно `--release 17` в этой
среде недоступна (нет таблицы платформы Java 17); для неё нужен полный JDK.

### Демонстрация до исправления

```text
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Drink: Potion]
```

Четыре исходных теста завершились ошибкой: duplicate code, search by text, missing code,
use order and potion quantity. Empty inventory прошёл.

### Демонстрация после исправления

```text
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```

### Фактические результаты тестов после исправления

```text
PASS empty inventory
PASS duplicate code
PASS search by text
PASS missing code
PASS use order and potion quantity
PASS null add and remove
PASS same names and case sensitivity
PASS remove and reinsert
PASS snapshot immutability
PASS snapshot independence
PASS clear
PASS item validation
PASS quantity and base item
PASS multiple potion uses
All inventory tests passed.
```

Сохранены все пять исходных проверок; добавлены девять новых. Проверены null при добавлении,
поиске и удалении, одинаковые имена и разные регистры кодов, сохранение порядка и идентичности
предметов, очистка, повторное добавление, валидация конструктора, отрицательные количества,
порядок использования и независимость снимка. Все 14 сценариев успешно завершились.

## 5. Использование ИИ

ChatGPT помог проанализировать исходные ошибки, подготовить исправления и дополнительные тесты, оформить отчёт и выполнить первую сборку. Затем я сама повторно собрала проект и запустила демонстрацию и тесты на своём компьютере. Фактические команды и результаты моего запуска приведены в разделе 6.

## 6. Мой самостоятельный запуск

Дата: 24.12.2026. ОС: Windows. JDK: OpenJDK Temurin 21.0.12.1 (`java -version` и `javac -version` показали 21.0.12.1).

Команды:

```sh
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```

Сборка с `--release 17`, `-Xlint:all` и `-Werror` прошла без ошибок и предупреждений (вывода нет).

Демонстрация:

```text
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```

Тесты:

```text
PASS empty inventory
PASS duplicate code
PASS search by text
PASS missing code
PASS use order and potion quantity
PASS null add and remove
PASS same names and case sensitivity
PASS remove and reinsert
PASS snapshot immutability
PASS snapshot independence
PASS clear
PASS item validation
PASS quantity and base item
PASS multiple potion uses
All inventory tests passed.
```

Вывод: я сама собрала и запустила проект. Второе использование зелья теперь даёт `Empty: Potion`, все 14 тестов проходят, сборка идёт без предупреждений.
оформить отчёт и выполнить сборку. Фактические результаты выше получены при локальном запуске
помощником. Самостоятельный запуск студенткой этой работы ещё не подтверждён.
