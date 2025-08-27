package com.akva.akvaholdingmobile

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet

@Suppress("DEPRECATION")
class SecondActivity : AppCompatActivity() {

    private val buttonIds = arrayOf(
        R.id.buttonMeteringDevices,
        R.id.buttonElevatorIssue,
        R.id.buttonLightingIssue,
        R.id.buttonEngineeringSystemsIssue,
        R.id.buttonSanitary,
        R.id.buttonSuggestion, // Кнопка "Предложение" теперь идет перед "Другое"
        R.id.buttonOther
    )

    private val fieldGroups = arrayOf(
        arrayOf(
            R.id.checkBoxMeteringDevices1,
            R.id.editTextWhereMeteringDevices1,
            R.id.imageButtonMeteringDevices1,
            R.id.imageViewMeteringDevices1,
            R.id.checkBoxMeteringDevices2,
            R.id.editTextWhereMeteringDevices2,
            R.id.imageButtonMeteringDevices2,
            R.id.imageViewMeteringDevices2,
            R.id.checkBoxMeteringDevices3,
            R.id.editTextWhereMeteringDevices3,
            R.id.imageButtonMeteringDevices3,
            R.id.imageViewMeteringDevices3
        ),
        arrayOf(
            R.id.checkBoxElevatorIssue1,
            R.id.checkBoxElevatorIssue2,
            R.id.editTextElevatorIssue,
            R.id.imageButtonElevatorIssue,
            R.id.imageViewElevatorIssue,
            R.id.editTextElevatorIssueEnter,
            R.id.editTextElevatorIssueFloor
        ),
        arrayOf(
            R.id.editTextLightingIssueFloor,
            R.id.editTextLightingIssueEntrance,
            R.id.editTextLightingIssuePlace,
            R.id.EditTextLightingIssueDiscr,
            R.id.imageButtonLightingIssue,
            R.id.imageViewLightingIssue
        ),
        arrayOf(
            R.id.checkBoxEngineeringSystemsIssueColdWater,
            R.id.checkBoxEngineeringSystemsIssueHotWater,
            R.id.checkBoxEngineeringSystemsIssueSewerage,
            R.id.checkBoxEngineeringSystemsIssueHeating,
            R.id.editTextEngineeringSystemsIssuePlace,
            R.id.editTextEngineeringSystemsIssueEnter,
            R.id.editTextEngineeringSystemsIssueFloor,
            R.id.editTextEngineeringSystemsIssueDiscr,
            R.id.imageButtonEngineeringSystemsIssue,
            R.id.imageViewEngineeringSystemsIssue
        ),
        arrayOf(
            R.id.editTextSanitaryPlace,
            R.id.editTextSanitaryDiscr,
            R.id.editTextSanitaryEnter,
            R.id.editTextSanitaryFloor,
            R.id.imageButtonSanitary,
            R.id.imageViewSanitary
        ),
        arrayOf(
            R.id.editTextSuggestionPlace,
            R.id.editTextSuggestionDiscr,
            R.id.imageButtonSuggestion,
            R.id.imageViewSuggestion
        ), // Поля для кнопки "Предложение" теперь перед "Другое"
        arrayOf(
            R.id.editTextOtherPlace,
            R.id.editTextOtherDiscr,
            R.id.editTextOtherEnter,
            R.id.editTextOtherFloor,
            R.id.imageButtonOther,
            R.id.imageViewOther
        )
    )

    private val PICK_IMAGE_REQUEST = 1

    // Added for data persistence
    private val PREFS_NAME = "UserFormData"
    private val formFields = arrayOf(
        R.id.lastNameEditText1,
        R.id.nameEditText1,
        R.id.patronymicEditText1,
        R.id.phoneEditText1,
        R.id.addressEditText1,
        R.id.emailEditText1
    )

    // Изменено для хранения списка URI изображений для каждой кнопки
    private val selectedImageUris = mutableMapOf<Int, MutableList<Uri>>()
    private var lastClickedButtonId: Int = 0

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        // Load saved form data
        loadFormData()

        buttonIds.forEachIndexed { index, buttonId ->
            findViewById<Button>(buttonId).setOnClickListener { handleButtonClick(index) }
        }

        findViewById<Button>(R.id.sendButton).setOnClickListener { sendEmail() }

        // Установка слушателей для всех кнопок добавления фото с отслеживанием последней нажатой кнопки
        fieldGroups.flatten().forEach { fieldId ->
            if (fieldId == R.id.imageButtonMeteringDevices1 ||
                fieldId == R.id.imageButtonMeteringDevices2 ||
                fieldId == R.id.imageButtonMeteringDevices3 ||
                fieldId == R.id.imageButtonElevatorIssue ||
                fieldId == R.id.imageButtonLightingIssue ||
                fieldId == R.id.imageButtonEngineeringSystemsIssue ||
                fieldId == R.id.imageButtonSanitary ||
                fieldId == R.id.imageButtonOther ||
                fieldId == R.id.imageButtonSuggestion
            ) {

                val imageButton = findViewById<ImageButton>(fieldId)
                
                // Обычное нажатие - добавить фото
                imageButton.setOnClickListener {
                    lastClickedButtonId = fieldId
                    openGallery()
                }
                
                // Долгое нажатие - очистить все фото для этой кнопки
                imageButton.setOnLongClickListener {
                    clearPhotosForButton(fieldId)
                    true
                }
            }
        }
        
        // Показываем подсказку о работе с фото при первом запуске
        showPhotoHintIfNeeded()
    }

    // Data persistence methods
    private fun loadFormData() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        formFields.forEach { fieldId ->
            val field = findViewById<EditText>(fieldId)
            val fieldKey = resources.getResourceEntryName(fieldId)
            field.setText(prefs.getString(fieldKey, ""))
        }
    }

    private fun saveFormData() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val editor = prefs.edit()

        formFields.forEach { fieldId ->
            val field = findViewById<EditText>(fieldId)
            val fieldKey = resources.getResourceEntryName(fieldId)
            editor.putString(fieldKey, field.text.toString())
        }

        editor.apply()
    }

    private fun handleButtonClick(index: Int) {
        try {
            val visibleFields = fieldGroups.getOrNull(index) ?: return

            fieldGroups.flatten().forEach { fieldId ->
                findViewById<View>(fieldId)?.apply {
                    visibility = View.GONE
                    clearAnimation()
                }
            }

            visibleFields.forEach { fieldId ->
                findViewById<View>(fieldId)?.apply {
                    visibility = View.VISIBLE
                    startAnimation(AnimationUtils.loadAnimation(this@SecondActivity,
                        R.anim.slide_down
                    ))
                }
            }

            updateLayout()
        } catch (e: Exception) {
            Log.e("SecondActivity", "Ошибка при обработке нажатия кнопки", e)
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data?.data != null) {
            val selectedImageUri: Uri = data.data!!

            // Добавляем URI в список для соответствующей кнопки
            if (selectedImageUris[lastClickedButtonId] == null) {
                selectedImageUris[lastClickedButtonId] = mutableListOf()
            }
            selectedImageUris[lastClickedButtonId]?.add(selectedImageUri)

            // Обновляем отображение количества фото на кнопке
            updatePhotoButtonText(lastClickedButtonId)

            // Находим соответствующий ImageView для отображения последнего добавленного фото
            val imageViewId = getImageViewForButton(lastClickedButtonId)
            if (imageViewId != 0) {
                findViewById<ImageView>(imageViewId).setImageURI(selectedImageUri)
                findViewById<ImageView>(imageViewId).visibility = View.VISIBLE
            }
            
            // Показываем уведомление о добавлении фото
            val photoCount = selectedImageUris[lastClickedButtonId]?.size ?: 0
            Toast.makeText(this, "Фото добавлено! Всего: $photoCount", Toast.LENGTH_SHORT).show()
        }
    }

    // Метод для очистки всех фото для определенной кнопки
    private fun clearPhotosForButton(buttonId: Int) {
        selectedImageUris[buttonId]?.clear()
        updatePhotoButtonText(buttonId)
        
        // Скрываем ImageView
        val imageViewId = getImageViewForButton(buttonId)
        if (imageViewId != 0) {
            findViewById<ImageView>(imageViewId).visibility = View.GONE
        }
        
        Toast.makeText(this, "Все фото удалены", Toast.LENGTH_SHORT).show()
    }

    // Метод для показа подсказки о работе с фотографиями при первом использовании
    private fun showPhotoHintIfNeeded() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val hasSeenPhotoHint = prefs.getBoolean("has_seen_photo_hint", false)
        
        if (!hasSeenPhotoHint) {
            Toast.makeText(
                this, 
                "💡 Подсказка: Теперь можно прикреплять несколько фото к заявке! Долгое нажатие на кнопку фото - удалить все", 
                Toast.LENGTH_LONG
            ).show()
            
            // Сохраняем, что пользователь увидел подсказку
            prefs.edit().putBoolean("has_seen_photo_hint", true).apply()
        }
    }

    // Новый метод для обновления текста кнопок с количеством фото
    private fun updatePhotoButtonText(buttonId: Int) {
        val photoCount = selectedImageUris[buttonId]?.size ?: 0
        val button = findViewById<ImageButton>(buttonId)
        
        // Создаем описание для кнопки, показывающее количество фото
        val description = if (photoCount > 0) {
            "Фото прикреплено: $photoCount шт. Нажмите для добавления еще, долгое нажатие - удалить все"
        } else {
            "Добавить фото к заявке"
        }
        button.contentDescription = description
        
        // Визуальная индикация: изменяем прозрачность и цвет
        if (photoCount > 0) {
            button.alpha = 0.8f
            button.setColorFilter(android.graphics.Color.GREEN)
        } else {
            button.alpha = 1.0f
            button.clearColorFilter()
        }
    }

    // Вспомогательный метод для получения ImageView по ID кнопки
    private fun getImageViewForButton(buttonId: Int): Int {
        return when (buttonId) {
            R.id.imageButtonMeteringDevices1 -> R.id.imageViewMeteringDevices1
            R.id.imageButtonMeteringDevices2 -> R.id.imageViewMeteringDevices2
            R.id.imageButtonMeteringDevices3 -> R.id.imageViewMeteringDevices3
            R.id.imageButtonElevatorIssue -> R.id.imageViewElevatorIssue
            R.id.imageButtonLightingIssue -> R.id.imageViewLightingIssue
            R.id.imageButtonEngineeringSystemsIssue -> R.id.imageViewEngineeringSystemsIssue
            R.id.imageButtonSanitary -> R.id.imageViewSanitary
            R.id.imageButtonSuggestion -> R.id.imageViewSuggestion
            R.id.imageButtonOther -> R.id.imageViewOther
            else -> 0
        }
    }

    private fun updateLayout() {
        val layout = findViewById<ConstraintLayout>(R.id.main)
        val constraintSet = ConstraintSet().apply { clone(layout) }

        // Changed to use emailEditText as the starting point
        var lastViewId = R.id.emailEditText

        buttonIds.forEachIndexed { index, buttonId ->
            constraintSet.connect(buttonId, ConstraintSet.TOP, lastViewId, ConstraintSet.BOTTOM, 16)
            constraintSet.connect(buttonId, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 16)
            constraintSet.connect(buttonId, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 16)
            lastViewId = buttonId

            fieldGroups.getOrNull(index)?.forEach { fieldId ->
                constraintSet.connect(fieldId, ConstraintSet.TOP, lastViewId, ConstraintSet.BOTTOM, 8)
                constraintSet.connect(fieldId, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 16)
                constraintSet.connect(fieldId, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 16)
                lastViewId = fieldId
            }
        }

        constraintSet.connect(R.id.sendButton, ConstraintSet.TOP, lastViewId, ConstraintSet.BOTTOM, 16)
        constraintSet.connect(R.id.sendButton, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 16)
        constraintSet.connect(R.id.sendButton, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 16)

        constraintSet.applyTo(layout)
    }

    @SuppressLint("QueryPermissionsNeeded")
    private fun sendEmail() {
        val data = StringBuilder()
        val requiredFields = arrayOf(
            R.id.lastNameEditText1,
            R.id.nameEditText1,
            R.id.patronymicEditText1,
            R.id.phoneEditText1,
            R.id.addressEditText1,
            R.id.emailEditText1
        )

        var allFieldsFilled = true

        // Проверка обязательных полей
        for (fieldId in requiredFields) {
            val view = findViewById<EditText>(fieldId)
            if (view.text.isEmpty()) {
                view.setBackgroundColor(Color.RED)
                allFieldsFilled = false
            } else {
                view.setBackgroundColor(Color.TRANSPARENT)
            }
        }

        if (!allFieldsFilled) {
            Toast.makeText(this, "Пожалуйста, заполните необходимые поля.", Toast.LENGTH_SHORT).show()
            return
        }

        // Save form data when validation passes
        saveFormData()

        // Обработка обязательных полей
        requiredFields.forEach { fieldId ->
            val view = findViewById<EditText>(fieldId)
            if (view.text.isNotEmpty()) {
                data.append(view.hint).append(": ").append(view.text).append("\n")
            }
        }

        // Обработка полей, открывающихся по нажатию кнопок
        buttonIds.forEachIndexed { index, buttonId ->
            val button = findViewById<Button>(buttonId)
            val groupFields = fieldGroups.getOrNull(index) ?: return@forEachIndexed

            val groupData = StringBuilder()

            groupFields.forEach { fieldId ->
                when (val view = findViewById<View>(fieldId)) {
                    is EditText -> {
                        if (view.text.isNotEmpty()) {
                            groupData.append(view.hint).append(": ").append(view.text).append("\n")
                        }
                    }
                    is CheckBox -> {
                        if (view.isChecked) {
                            groupData.append(view.text).append("\n")
                        }
                    }
                }
            }

            if (groupData.isNotEmpty()) {
                data.append(button.text).append("\n").append(groupData).append("\n")
            }
        }

        val messageBody = data.toString()
        val emailSubject = "Обращение из мобильного приложения"

        // Собираем все URI выбранных изображений из всех кнопок
        val attachments = mutableListOf<Uri>()
        selectedImageUris.values.forEach { uriList ->
            attachments.addAll(uriList)
        }
        
        // Добавляем информацию о количестве прикрепленных фото в сообщение
        val finalMessageBody = if (attachments.isNotEmpty()) {
            messageBody + "\n--- К заявке прикреплено фотографий: ${attachments.size} ---"
        } else {
            messageBody
        }

        // Отправляем email с вложениями
        EmailHelper.sendEmail(
            context = this,
            subject = emailSubject,
            messageBody = finalMessageBody,
            attachments = attachments,
            onComplete = {
                // После успешной отправки переходим на главный экран
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(intent)
                finish()
            }
        )
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}