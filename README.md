![Театр в кармане — Android-приложение на Java](docs/cover.svg)

<p align="center">
  <strong><a href="https://github.com/wegistert/teatr-v-karmane/releases/download/v1.0.0-demo/teatr-v-karmane-demo-1.0.apk">Скачать демоверсию для Android</a></strong>
  &nbsp; · &nbsp; <a href="#demo">Как попробовать</a>
  &nbsp; · &nbsp; <a href="#code">Код</a>
  &nbsp; · &nbsp; <a href="#build">Сборка</a>
</p>

## Дипломная работа

**«Театр в кармане»** — дипломная работа по разработке Android-приложения для бронирования театральных билетов. Зритель может выбрать спектакль, найти соседние места в зале и получить отдельный QR-билет для каждого участника заказа.

Демоверсия работает на Android 7.0 и новее без регистрации и подключения к серверу.

<p align="center">
  <a href="docs/screenshots/poster.png"><img alt="Афиша с поиском и фильтрами" src="docs/screenshots/poster.png" width="23%"></a>
  <a href="docs/screenshots/play.png"><img alt="Карточка спектакля Джейн Эйр" src="docs/screenshots/play.png" width="23%"></a>
  <a href="docs/screenshots/seats.png"><img alt="Выбор двух мест в третьем ряду" src="docs/screenshots/seats.png" width="23%"></a>
  <a href="docs/screenshots/qr.png"><img alt="Демонстрационный QR-билет" src="docs/screenshots/qr.png" width="23%"></a>
</p>

<p align="center"><a href="docs/screenshots/tickets.png">Список билетов</a> &nbsp; · &nbsp; <a href="docs/screenshots/poster-light.png">Светлая тема</a></p>

<a id="demo"></a>
## Как попробовать

1. Установите [отладочную сборку из GitHub Releases](https://github.com/wegistert/teatr-v-karmane/releases/tag/v1.0.0-demo). Приложение откроется на афише.
2. Найдите «Джейн Эйр», откройте карточку, нажмите **Выбрать места** и укажите первый сеанс.
3. Выберите места **5 и 6 в третьем ряду**. Итого получится 2 400 ₽. Оформите демобилеты.
4. В разделе **Билеты** откройте каждый билет. У них разные номера мест и QR-коды.

На афише также можно искать по режиссёру, фильтровать спектакли по жанру и сортировать по продолжительности. В карточке спектакля можно поставить оценку, написать отзыв или добавить постановку в избранное.

> Исходный сервер Supabase отключён. В деморежиме расписание, цены и отзывы вымышлены. Оплаты нет, QR-коды не дают права на вход. Брони, избранное и новые отзывы хранятся в памяти до завершения процесса приложения.

<a id="code"></a>
## Как устроен проект

Приложение написано на **Java**. Интерфейс использует Android Views, XML, Material Components и RecyclerView. В светлой и тёмной темах работают одни и те же экраны.

Клиент вызывает [Retrofit API](app/src/main/java/com/example/teatr/api/SupabaseApi.java). В деморежиме [перехватчик OkHttp](app/src/main/java/com/example/teatr/demo/DemoBackend.java) обрабатывает запросы локально и возвращает JSON. Gson преобразует ответы в те же модели, которые использовал сетевой клиент. Это позволяет пройти весь сценарий на исходных экранах без внешней базы данных.

| Сценарий | Где посмотреть |
| --- | --- |
| Выбор спектакля | [Афиша и фильтры](app/src/main/java/com/example/teatr/fragments/PosterFragment.java) · [Рейтинг и отзывы](app/src/main/java/com/example/teatr/PlayDetailActivity.java) |
| Выбор мест и расчёт суммы | [Экран бронирования](app/src/main/java/com/example/teatr/BookingActivity.java) · [Сетка зала](app/src/main/java/com/example/teatr/adapters/SeatAdapter.java) |
| Выдача билетов | [Список бронирований](app/src/main/java/com/example/teatr/fragments/TicketsFragment.java) · [Генерация QR-кода через ZXing](app/src/main/java/com/example/teatr/TicketQrActivity.java) |

**Если одно место уже занято**, демосервис отклоняет весь заказ. Приложение обновляет схему зала, чтобы зритель мог выбрать другие места. Этот сценарий и выдачу двух разных QR-кодов проверяют [тесты деморежима](app/src/test/java/com/example/teatr/DemoBackendTest.java).

<a id="build"></a>
## Сборка и тесты

Понадобятся JDK 17 или 21, Android SDK Platform 36 и доступ к репозиториям зависимостей при первой сборке. Gradle Wrapper входит в проект. Для демоверсии ключи API не нужны.

```bash
git clone https://github.com/wegistert/teatr-v-karmane.git
cd teatr-v-karmane
```

Откройте проект в Android Studio и выберите **Run** или выполните команды из корня проекта с настроенными `JAVA_HOME` и `ANDROID_HOME`.

| Система | Команда |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` |
| macOS / Linux | `./gradlew :app:assembleDebug :app:testDebugUnitTest` |

APK появится в `app/build/outputs/apk/debug/app-debug.apk`. Идентификатор приложения в деморежиме — `com.example.teatr.demo`.

<details>
<summary>О сетевом режиме</summary>

В проекте сохранён [клиент Supabase](app/src/main/java/com/example/teatr/SupabaseClient.java). Чтобы переключить сборку на собственный совместимый сервер, задайте `teatr.url` с адресом HTTPS и `teatr.anonKey` с публичным клиентским ключом в пользовательском файле `~/.gradle/gradle.properties`. Серверная схема и данные исходного проекта в репозиторий не входят. Для возврата к деморежиму уберите оба параметра.

</details>
