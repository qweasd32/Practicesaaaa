/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.lunchtray

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lunchtray.datasource.DataSource
import com.example.lunchtray.ui.AccompanimentMenuScreen
import com.example.lunchtray.ui.CheckoutScreen
import com.example.lunchtray.ui.EntreeMenuScreen
import com.example.lunchtray.ui.OrderViewModel
import com.example.lunchtray.ui.SideDishMenuScreen
import com.example.lunchtray.ui.StartOrderScreen

// Перечисление, определяющее все возможные экраны (маршруты) в приложении.
// Каждый экран имеет заголовок, который берется из ресурсов строк (R.string.XXX).
enum class LunchTrayScreen(@StringRes val title: Int) {
    Start(title = R.string.app_name),
    Entree(title = R.string.choose_entree),
    SideDish(title = R.string.choose_side_dish),
    Accompaniment(title = R.string.choose_accompaniment),
    Checkout(title = R.string.order_checkout)
}

/**
 * Composable-функция, которая отображает верхнюю панель приложения (TopAppBar).
 * Она также отображает кнопку "Назад", если возможна навигация обратно.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LunchTrayAppBar(
    @StringRes currentScreenTitle: Int, // Заголовок, отображаемый на панели.
    canNavigateBack: Boolean, // Флаг, указывающий, можно ли вернуться назад.
    navigateUp: () -> Unit, // Лямбда-функция для выполнения навигации назад.
    modifier: Modifier = Modifier
) {
    CenterAlignedTopAppBar(
        title = { Text(stringResource(currentScreenTitle)) },
        modifier = modifier,
        navigationIcon = {
            // Отображаем кнопку "Назад" только в том случае, если навигация назад возможна.
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button) // Описание кнопки "Назад" для доступности
                    )
                }
            }
        }
    )
}

/**
 * Главная Composable-функция, которая определяет структуру приложения,
 * навигацию между экранами и управляет общим состоянием.
 */
@Composable
fun LunchTrayApp() {
    // Создаем контроллер навигации. Он управляет стеком экранов и навигацией.
    val navController = rememberNavController()
    // Получаем текущую запись в стеке возврата, чтобы определить текущий экран.
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Определяем имя текущего экрана, используя маршрут из стека. По умолчанию - Start.
    val currentScreen = LunchTrayScreen.valueOf(
        backStackEntry?.destination?.route ?: LunchTrayScreen.Start.name
    )
    // Создаем ViewModel, которая будет управлять данными заказа и логикой.
    // 'viewModel()' гарантирует, что один и тот же экземпляр сохранится при перекомпозициях.
    val viewModel: OrderViewModel = viewModel()

    Scaffold(
        // Определяем верхнюю панель для всех экранов
        topBar = {
            LunchTrayAppBar(
                currentScreenTitle = currentScreen.title,
                // Проверяем, существует ли предыдущая запись в стеке для активации кнопки "Назад".
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() } // Функция для перехода на предыдущий экран.
            )
        }
    ) { innerPadding ->
        // Собираем текущее состояние UI из Flow в ViewModel в виде State.
        val uiState by viewModel.uiState.collectAsState()

        // Определяем хост навигации, который будет переключаться между экранами.
        NavHost(
            navController = navController,
            // Начальная точка навигации приложения.
            startDestination = LunchTrayScreen.Start.name,
            modifier = Modifier.padding(innerPadding) // Применяем внутренние отступы от Scaffold (например, под TopAppBar).
        ) {
            // Маршрут: Начальный экран (Start)
            composable(route = LunchTrayScreen.Start.name) {
                StartOrderScreen(
                    onStartOrderButtonClicked = {
                        // Переход на экран выбора основного блюда (Entree).
                        navController.navigate(LunchTrayScreen.Entree.name)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                )
            }

            // Маршрут: Выбор основного блюда (Entree)
            composable(route = LunchTrayScreen.Entree.name) {
                EntreeMenuScreen(
                    options = DataSource.entreeMenuItems, // Данные берутся из DataSource.
                    onCancelButtonClicked = {
                        // Отмена заказа: сброс ViewModel и возврат на экран Start.
                        viewModel.resetOrder()
                        // popBackStack: удаляет все экраны до Start, оставляя Start как видимый.
                        navController.popBackStack(LunchTrayScreen.Start.name, inclusive = false)
                    },
                    onNextButtonClicked = {
                        // Переход к выбору гарнира (SideDish).
                        navController.navigate(LunchTrayScreen.SideDish.name)
                    },
                    onSelectionChanged = { item ->
                        // Обновление основного блюда в ViewModel при выборе.
                        viewModel.updateEntree(item)
                    },
                    modifier = Modifier
                        .verticalScroll(rememberScrollState()) // Делаем экран прокручиваемым.
                )
            }

            // Маршрут: Выбор гарнира (SideDish)
            composable(route = LunchTrayScreen.SideDish.name) {
                SideDishMenuScreen(
                    options = DataSource.sideDishMenuItems,
                    onCancelButtonClicked = {
                        // Отмена заказа.
                        viewModel.resetOrder()
                        navController.popBackStack(LunchTrayScreen.Start.name, inclusive = false)
                    },
                    onNextButtonClicked = {
                        // Переход к выбору дополнения (Accompaniment).
                        navController.navigate(LunchTrayScreen.Accompaniment.name)
                    },
                    onSelectionChanged = { item ->
                        // Обновление гарнира в ViewModel.
                        viewModel.updateSideDish(item)
                    },
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                )
            }

            // Маршрут: Выбор дополнения (Accompaniment)
            composable(route = LunchTrayScreen.Accompaniment.name) {
                AccompanimentMenuScreen(
                    options = DataSource.accompanimentMenuItems,
                    onCancelButtonClicked = {
                        // Отмена заказа.
                        viewModel.resetOrder()
                        navController.popBackStack(LunchTrayScreen.Start.name, inclusive = false)
                    },
                    onNextButtonClicked = {
                        // Переход к экрану оформления заказа (Checkout).
                        navController.navigate(LunchTrayScreen.Checkout.name)
                    },
                    onSelectionChanged = { item ->
                        // Обновление дополнения в ViewModel.
                        viewModel.updateAccompaniment(item)
                    },
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                )
            }

            // Маршрут: Оформление заказа (Checkout)
            composable(route = LunchTrayScreen.Checkout.name) {
                CheckoutScreen(
                    orderUiState = uiState, // Передаем текущее состояние заказа.
                    onCancelButtonClicked = {
                        // Отмена: сброс заказа и возврат на стартовый экран.
                        viewModel.resetOrder()
                        navController.popBackStack(LunchTrayScreen.Start.name, inclusive = false)
                    },
                    onNextButtonClicked = {
                        // Кнопка "Submit" (Отправить): сброс заказа после его оформления.
                        viewModel.resetOrder()
                        // Возврат на стартовый экран.
                        navController.popBackStack(LunchTrayScreen.Start.name, inclusive = false)
                    },
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        // Добавляем горизонтальные отступы для лучшего внешнего вида.
                        .padding(
                            start = dimensionResource(R.dimen.padding_medium),
                            end = dimensionResource(R.dimen.padding_medium),
                        )
                )
            }
        }
    }
}