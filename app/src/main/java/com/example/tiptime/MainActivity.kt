/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.tiptime  // Пакет, в котором хранится этот файл. Уникальное имя для проекта

// Импортируем нужные библиотеки и функции для Android и Compose UI
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiptime.ui.theme.TipTimeTheme
import java.text.NumberFormat

// Главная Activity — точка входа в приложение
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge() // Делаем так, чтобы интерфейс отображался под статусбаром и навигационной панелью
        super.onCreate(savedInstanceState)
        setContent { // Задаем содержимое экрана с помощью Jetpack Compose
            TipTimeTheme { // Применяем тему приложения
                Surface(
                    modifier = Modifier.fillMaxSize(), // Занимает весь экран
                ) {
                    TipTimeLayout() // Основной интерфейс приложения
                }
            }
        }
    }
}

// Основной Composable, который рисует экран с расчетом чаевых
@Composable
fun TipTimeLayout() {
    var amountInput by remember { mutableStateOf("") } // Храним ввод пользователя (сумма счета)

    val amount = amountInput.toDoubleOrNull() ?: 0.0 // Преобразуем ввод в число, если не удалось — 0
    val tip = calculateTip(amount) // Вычисляем чаевые

    Column(
        modifier = Modifier
            .statusBarsPadding() // Отступ сверху под статусбар
            .padding(horizontal = 40.dp) // Отступы слева и справа
            .verticalScroll(rememberScrollState()) // Позволяет экрану скроллиться, если содержимого много
            .safeDrawingPadding(), // Безопасный отступ для вырезов экрана
        horizontalAlignment = Alignment.CenterHorizontally, // Центрирование по горизонтали
        verticalArrangement = Arrangement.Center // Центрирование по вертикали
    ) {
        Text(
            text = stringResource(R.string.calculate_tip), // Текст "Рассчитать чаевые" из ресурсов
            modifier = Modifier
                .padding(bottom = 16.dp, top = 40.dp) // Отступ сверху и снизу
                .align(alignment = Alignment.Start) // Выровнять по левому краю
        )
        EditNumberField(
            value = amountInput, // Передаем текущее значение поля ввода
            onValueChanged = { amountInput = it }, // Обновляем значение при вводе
            modifier = Modifier.padding(bottom = 32.dp).fillMaxWidth() // Отступ снизу и заполняет ширину
        )
        Text(
            text = stringResource(R.string.tip_amount, tip), // Отображаем рассчитанные чаевые
            style = MaterialTheme.typography.displaySmall // Стиль текста
        )
        Spacer(modifier = Modifier.height(150.dp)) // Пустое пространство внизу
    }
}

// Composable для поля ввода числа
@Composable
fun EditNumberField(
    value: String, // Текущее значение
    onValueChanged: (String) -> Unit, // Функция для обновления значения
    modifier: Modifier // Модификаторы интерфейса
) {
    TextField(
        value = value, // Что отображать в поле
        singleLine = true, // Однострочное поле
        modifier = modifier,
        onValueChange = onValueChanged, // Обновление при вводе
        label = { Text(stringResource(R.string.bill_amount)) }, // Подпись поля "Сумма счета"
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number) // Ввод только чисел
    )
}

/**
 * Функция для расчета чаевых
 * @param amount сумма счета
 * @param tipPercent процент чаевых (по умолчанию 15%)
 * @return строка с форматированными чаевыми по локальной валюте
 */
private fun calculateTip(amount: Double, tipPercent: Double = 15.0): String {
    val tip = tipPercent / 100 * amount // Вычисляем чаевые
    return NumberFormat.getCurrencyInstance().format(tip) // Форматируем как валюту
}

// Превью для редактора, чтобы видеть экран без запуска приложения
@Preview(showBackground = true)
@Composable
fun TipTimeLayoutPreview() {
    TipTimeTheme {
        TipTimeLayout() // Показываем интерфейс в редакторе
    }
}
