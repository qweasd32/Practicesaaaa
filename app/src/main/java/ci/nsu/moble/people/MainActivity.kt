package ci.nsu.moble.people

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ci.nsu.moble.people.ui.theme.PeopleTheme
import ci.nsu.moble.people.ui.theme.*

// -----------------------------------------------------------------------------
//  ПОДРОБНЫЕ КОММЕНТАРИИ ДЛЯ НАЧИНАЮЩИХ (Kotlin + Jetpack Compose)
//  Я добавил комментарии ко всем важным частям кода и показал, где
//  и как добавить дополнительный цвет (например, чёрный).
// -----------------------------------------------------------------------------

// Это отображение словаря: название цвета (String) -> объект Color
// Здесь перечислены цвета, которые отображаются в списке и по названию
// могут применяться к кнопке.
private val colorsMap = mapOf(
    "Red" to Red,        // Red — определён в ui.theme (импортирован сверху)
    "Orange" to Orange,
    "Yellow" to Yellow,
    "Green" to Green,
    "Blue" to Blue,
    "Indigo" to Indigo,
    "Violet" to Violet,
    // Пример добавления ЧЁРНОГО цвета: можно использовать готовую константу
    // из Compose: Color.Black
    // Добавь эту строку, если хочешь, чтобы "Black" распознавался в приложении:
     "Black" to Color.Black,
)

// -------------------- Activity — точка входа приложения --------------------
// ComponentActivity — стандартная базовая Activity для Compose-приложений.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enableEdgeToEdge() — делает содержимое приложения "по краям" экрана
        enableEdgeToEdge()
        // setContent { ... } — здесь мы определяем UI с помощью Composable-функций
        setContent {
            // PeopleTheme — тема приложения (цвета, типографика и т.д.)
            PeopleTheme {
                // Вызов нашей главной composable-функции Main()
                Main()
            }
        }
    }
}

// -------------------- Основная Composable-функция --------------------
// Она рисует весь интерфейс: поле ввода, кнопку и список карточек с цветами.
@Composable
fun Main(modifier: Modifier = Modifier) {
    val context = LocalContext.current // контекст нужен для доступа к строковым ресурсам и логам

    // Scaffold — контейнер с поддержкой областей экрана (topBar, bottomBar и т.д.).
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.systemBars // учитываем системные панели
    ) { innerPadding ->

        // Column — вертикальное расположение элементов
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp) // внутренний отступ вокруг контента
        ) {
            // ----------------------------------
            // Состояния (state) — важная часть Compose
            // ----------------------------------
            // text — содержит текущее значение TextField (что ввёл пользователь)
            var text by remember { mutableStateOf("") }

            // colorsMap превращаем в список ColorItem-ов с индексом — для отображения
            val colorItems = remember {
                colorsMap.entries.mapIndexed { index, (name, color) ->
                    ColorItem(index, name, color)
                }
            }

            // buttonColor — цвет кнопки. Изначально задан как PurpleGrey80 (из темы)
            var buttonColor by remember { mutableStateOf(PurpleGrey80) }

            // items — список, который подаётся в LazyColumn. Можно изменять, если
            // нужно фильтровать список по вводу и т.д.
            var items by remember { mutableStateOf(colorItems) }

            // ---------------------- ТЕКСТОВОЕ ПОЛЕ ----------------------
            TextField(
                value = text,
                onValueChange = { text = it }, // сохраняем ввод в state
                modifier = Modifier.fillMaxWidth(),
                label = { stringResource(R.string.input_color_text_field) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ---------------------- КНОПКА ----------------------
            // При нажатии ищем соответствие в colorsMap. Сравнение без учёта регистра.
            Button(
                onClick = {
                    // Если название цвета найдено в словаре, берем его значение (Color).
                    val foundColor = colorsMap.entries.find {
                        it.key.equals(text.trim(), ignoreCase = true)
                    }?.value

                    // Если не найден — пишем предупреждение в лог приложения.
                    if (foundColor == null)
                        Log.w(
                            "IsColorFound",
                            "$text " + context.getString(R.string.color_not_found_error)
                        )

                    // Устанавливаем цвет кнопки: найденный цвет либо дефолтный PurpleGrey80.
                    buttonColor = foundColor ?: PurpleGrey80
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor, // здесь используется состояние buttonColor
                )
            ) {
                Text(stringResource(R.string.apply_color))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ---------------------- СПИСОК (LazyColumn) ----------------------
            // LazyColumn — эффективный вертикальный список, похож на RecyclerView
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // items(items) — для каждого элемента списка вызываем ColorListItem
                items(items) { item ->
                    ColorListItem(item = item)
                }
            }
        }
    }
}

// -------------------- Отдельная карточка цвета --------------------
@Composable
fun ColorListItem(item: ColorItem) {
    // Card — карточка визуального компонента
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        colors = CardDefaults.cardColors(
            containerColor = item.color // фон карточки — цвет из item
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Текст — название цвета. Цвет текста установлен белым, чтобы
            // он был видим на тёмных и ярких фонах карточек.
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
        }
    }
}

/* ВАЖНОЕ ДОПОЛНЕНИЕ:
   Если у тебя в проекте где-то определён класс ColorItem (например,
   data class ColorItem(val id: Int, val name: String, val color: Color)),
   то всё готово. Если нет — добавь его в тот же файл или в отдельный:

   data class ColorItem(val id: Int, val name: String, val color: Color)

   Без него код выше не будет собираться.
*/

@Preview
@Composable
fun PreviewMain() {
    PeopleTheme {
        Main()
    }
}
