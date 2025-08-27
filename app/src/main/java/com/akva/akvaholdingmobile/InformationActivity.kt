package com.akva.akvaholdingmobile

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.akva.akvaholdingmobile.R



@Suppress("DEPRECATION")
class InformationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_information)

        // Находим кнопку "Назад" и устанавливаем слушатель кликов
        val backButton: ImageView = findViewById(R.id.back_button)
        backButton.setOnClickListener {
            onBackPressed() // Используем стандартный метод Android для возврата назад
        }
    }
}
