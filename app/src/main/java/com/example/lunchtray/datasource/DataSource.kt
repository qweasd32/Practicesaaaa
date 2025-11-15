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
package com.example.lunchtray.datasource

import com.example.lunchtray.model.MenuItem.AccompanimentItem
import com.example.lunchtray.model.MenuItem.EntreeItem
import com.example.lunchtray.model.MenuItem.SideDishItem

/**
 * Map of available menu items to be displayed in the menu fragments.
 * Переведенный на русский язык список доступных блюд.
 */
object DataSource {

    val entreeMenuItems = listOf(
        EntreeItem(
            name = "Цветная капуста",
            description = "Целая цветная капуста, выдержанная в рассоле, запеченная и обжаренная во фритюре",
            price = 7.00,
        ),
        EntreeItem(
            name = "Чили из трех видов фасоли",
            description = "Черная, красная и фасоль кидни, медленно приготовленные, с добавлением лука",
            price = 4.00,
        ),
        EntreeItem(
            name = "Паста с грибами",
            description = "Паста пенне, грибы, базилик, сливовые томаты, приготовленные в чесночном и оливковом масле",
            price = 5.50,
        ),
        EntreeItem(
            name = "Острая сковорода с черной фасолью",
            description = "Сезонные овощи, черная фасоль, фирменная смесь специй, подается с авокадо и быстро маринованным луком",
            price = 5.50,
        )
    )

    val sideDishMenuItems = listOf(
        SideDishItem(
            name = "Летний салат",
            description = "Старинные томаты, масляный салат, персики, авокадо, бальзамическая заправка",
            price = 2.50,
        ),
        SideDishItem(
            name = "Суп из мускатной тыквы",
            description = "Запеченная мускатная тыква, запеченный перец, масло чили",
            price = 3.00,
        ),
        SideDishItem(
            name = "Острый картофель",
            description = "Мраморный картофель, запеченный и обжаренный в фирменной смеси специй",
            price = 2.00,
        ),
        SideDishItem(
            name = "Кокосовый рис",
            description = "Рис, кокосовое молоко, лайм и сахар",
            price = 1.50,
        )
    )

    val accompanimentMenuItems = listOf(
        AccompanimentItem(
            name = "Ланч-ролл",
            description = "Свежеиспеченный рулет, приготовленный на месте",
            price = 0.50,
        ),
        AccompanimentItem(
            name = "Смесь ягод",
            description = "Клубника, голубика, малина и черника",
            price = 1.00,
        ),
        AccompanimentItem(
            name = "Маринованные овощи",
            description = "Маринованные огурцы и морковь, приготовленные на месте",
            price = 0.50,
        ),
        AccompanimentItem(
            name = "Слёзы студентов",
            description = "Бесплатное дополнение, специально для преподавателей",
            price = 0.00,
        )
    )
}