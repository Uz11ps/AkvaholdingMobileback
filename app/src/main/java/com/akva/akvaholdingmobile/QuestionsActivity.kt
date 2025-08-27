package com.akva.akvaholdingmobile

import android.os.Bundle
import android.text.Html
import android.text.method.LinkMovementMethod
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.akva.akvaholdingmobile.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuestionsActivity : AppCompatActivity() {

    // Кэшируем все представления для лучшей производительности
    private lateinit var questionWater: TextView
    private lateinit var showHideButtonWater: Button
    private lateinit var responseWater: TextView

    private lateinit var questionDisconnect: TextView
    private lateinit var showHideButtonDisconnect: Button
    private lateinit var responseDisconnect: TextView

    private lateinit var questionVerification: TextView
    private lateinit var showHideButtonVerification: Button
    private lateinit var responseVerification: TextView

    private lateinit var questionCabinet: TextView
    private lateinit var showHideButtonCabinet: Button
    private lateinit var responseCabinet: TextView

    private lateinit var questionMeters: TextView
    private lateinit var showHideButtonMeters: Button
    private lateinit var responseMeters: TextView

    private lateinit var questionOverpayment: TextView
    private lateinit var showHideButtonOverpayment: Button
    private lateinit var responseOverpayment: TextView

    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_questions)

        // Инициализируем представления
        initViews()

        // Подготавливаем HTML контент в фоновом потоке
        prepareHtmlContent()

        // Устанавливаем обработчики событий
        setupClickListeners()
    }

    private fun initViews() {
        // Инициализация нового вопроса про показания воды
        questionWater = findViewById(R.id.question_water)
        showHideButtonWater = findViewById(R.id.show_hide_button_water)
        responseWater = findViewById(R.id.response_water)

        // Инициализация элементов UI с новыми ID
        questionDisconnect = findViewById(R.id.question_disconnect)
        showHideButtonDisconnect = findViewById(R.id.show_hide_button_disconnect)
        responseDisconnect = findViewById(R.id.response_disconnect)

        questionVerification = findViewById(R.id.question_verification)
        showHideButtonVerification = findViewById(R.id.show_hide_button_verification)
        responseVerification = findViewById(R.id.response_verification)

        questionCabinet = findViewById(R.id.question_cabinet)
        showHideButtonCabinet = findViewById(R.id.show_hide_button_cabinet)
        responseCabinet = findViewById(R.id.response_cabinet)

        questionMeters = findViewById(R.id.question_meters)
        showHideButtonMeters = findViewById(R.id.show_hide_button_meters)
        responseMeters = findViewById(R.id.response_meters)

        questionOverpayment = findViewById(R.id.question_overpayment)
        showHideButtonOverpayment = findViewById(R.id.show_hide_button_overpayment)
        responseOverpayment = findViewById(R.id.response_overpayment)

        backButton = findViewById(R.id.back_button)
    }

    private fun prepareHtmlContent() {
        // Выполняем форматирование HTML в фоновом потоке
        lifecycleScope.launch(Dispatchers.Default) {
            val formattedText = Html.fromHtml(
                "передача показаний осуществляется <b>ТОЛЬКО</b> через официальные сайты или мобильные приложения: " +
                        "<br>1) mos.ru " +
                        "<br>2) gosuslugi.ru " +
                        "<br>3) по телефону единой сервисной службы: <a href=\"tel:84955392525\">8(495)-539-25-25</a> " +
                        "<br>показания по воде переданные на портал гис жкх и другие общедомовые приложения <b>НЕ ПОСТУПАЮТ</b> в базу данных единого информационного расчетного центра",
                Html.FROM_HTML_MODE_COMPACT
            )

            // После форматирования обновляем UI в основном потоке
            withContext(Dispatchers.Main) {
                responseWater.text = formattedText
                responseWater.movementMethod = LinkMovementMethod.getInstance()
            }
        }
    }

    private fun setupClickListeners() {
        // Для нового вопроса про воду
        questionWater.setOnClickListener { toggleResponseVisibility(showHideButtonWater, responseWater) }
        showHideButtonWater.setOnClickListener { toggleResponseVisibility(showHideButtonWater, responseWater) }

        // Для остальных вопросов
        val questions = arrayOf(
            questionDisconnect,
            questionVerification,
            questionCabinet,
            questionMeters,
            questionOverpayment
        )

        val buttons = arrayOf(
            showHideButtonDisconnect,
            showHideButtonVerification,
            showHideButtonCabinet,
            showHideButtonMeters,
            showHideButtonOverpayment
        )

        val responses = arrayOf(
            responseDisconnect,
            responseVerification,
            responseCabinet,
            responseMeters,
            responseOverpayment
        )

        // Устанавливаем слушатели нажатий на текст вопроса и кнопки
        for (i in questions.indices) {
            questions[i].setOnClickListener { toggleResponseVisibility(buttons[i], responses[i]) }
            buttons[i].setOnClickListener { toggleResponseVisibility(buttons[i], responses[i]) }
        }

        // Кнопка "Назад"
        backButton.setOnClickListener {
            // Важно: не блокируем поток UI тяжелыми операциями
            finish() // Лучше использовать finish() вместо onBackPressed()
        }
    }

    private fun toggleResponseVisibility(button: Button, response: TextView) {
        // Делаем переключение видимости максимально эффективным
        val isVisible = response.visibility == View.VISIBLE

        response.visibility = if (isVisible) View.GONE else View.VISIBLE
        button.text = if (isVisible) getString(R.string.open_answer) else getString(R.string.close_answer)
    }

    // Метод для обработки onClick из XML
    fun toggleAnswer(view: View) {
        try {
            // Избегаем блокировки UI-потока
            lifecycleScope.launch {
                // Определяем, какая кнопка была нажата
                val buttonId = resources.getResourceEntryName(view.id)
                // Получаем id соответствующего TextView с ответом
                val responseId = "response_" + buttonId.replace("show_hide_button_", "")
                // Находим TextView с ответом
                val responseViewId = resources.getIdentifier(responseId, "id", packageName)

                if (responseViewId != 0) {
                    val responseView = findViewById<TextView>(responseViewId)

                    // Переключаем видимость ответа в UI-потоке
                    withContext(Dispatchers.Main) {
                        val isVisible = responseView.visibility == View.VISIBLE
                        responseView.visibility = if (isVisible) View.GONE else View.VISIBLE
                        (view as Button).text = if (isVisible)
                            getString(R.string.open_answer) else getString(R.string.close_answer)
                    }
                }
            }
        } catch (e: Exception) {
            // Обработка ошибок для предотвращения краха приложения
            e.printStackTrace()
        }
    }

    // Строки лучше вынести в ресурсы
    companion object {
        const val OPEN_ANSWER = "Открыть ответ"
        const val CLOSE_ANSWER = "Закрыть ответ"
    }
}