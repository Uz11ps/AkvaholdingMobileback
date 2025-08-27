package com.akva.akvaholdingmobile

import android.content.Context
import android.net.Uri
import android.os.AsyncTask
import android.util.Log
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.*
import javax.activation.CommandMap
import javax.activation.DataHandler
import javax.activation.FileDataSource
import javax.activation.MailcapCommandMap
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeBodyPart
import javax.mail.internet.MimeMessage
import javax.mail.internet.MimeMultipart

class EmailHelper {
    companion object {
        private const val TAG = "EmailHelper"

        fun sendEmail(
            context: Context,
            subject: String,
            messageBody: String,
            attachments: List<Uri> = emptyList(),
            onComplete: () -> Unit
        ) {
            object : AsyncTask<Void, Void, Boolean>() {
                private var errorMessage = "Ошибка при отправке обращения"

                override fun doInBackground(vararg params: Void?): Boolean {
                    try {
                        // Регистрируем необходимые обработчики MIME типов для JavaMail
                        registerMailcapHandlers()

                        val props = Properties().apply {
                            put("mail.smtp.auth", "true")
                            put("mail.smtp.socketFactory.port", "465") // SSL порт
                            put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
                            put("mail.smtp.host", "smtp.yandex.ru")
                            put("mail.smtp.port", "465")
                            put("mail.smtp.ssl.trust", "smtp.yandex.ru")
                            put("mail.debug", "true") // Включаем отладку для диагностики
                        }

                        Log.d(TAG, "Настройка соединения с SMTP сервером Яндекса через SSL")

                        // Для Яндекса требуется полный адрес электронной почты
                        val username = "obrashenie-ot-jiltsa@ya.ru"
                        // Используем пароль приложения вместо обычного пароля
                        val password = "sfctxluavtayvdkp"

                        val session = Session.getInstance(props, object : Authenticator() {
                            override fun getPasswordAuthentication(): PasswordAuthentication {
                                return PasswordAuthentication(username, password)
                            }
                        })

                        // Включаем подробное логирование
                        session.debug = true

                        val message = MimeMessage(session).apply {
                            setFrom(InternetAddress(username))
                            setRecipients(
                                Message.RecipientType.TO,
                                InternetAddress.parse("uk-akva-holding@ya.ru")
                            )
                            setSubject(subject)
                        }

                        // Создаем multipart сообщение для текста и вложений
                        val multipart = MimeMultipart("mixed")  // Используем тип "mixed"

                        // Добавляем текстовую часть
                        val textPart = MimeBodyPart()
                        textPart.setText(messageBody, "UTF-8")
                        multipart.addBodyPart(textPart)

                        // Добавляем вложения, если они есть
                        if (attachments.isNotEmpty()) {
                            for (uri in attachments) {
                                try {
                                    // Конвертируем URI в временный файл
                                    val file = uriToTempFile(context, uri)
                                    if (file != null && file.exists()) {
                                        Log.d(TAG, "Добавление вложения: ${file.absolutePath}")

                                        val attachmentPart = MimeBodyPart()
                                        val source = FileDataSource(file)
                                        val handler = DataHandler(source)

                                        attachmentPart.dataHandler = handler
                                        attachmentPart.fileName = file.name

                                        multipart.addBodyPart(attachmentPart)
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "Ошибка при обработке вложения: ${e.message}", e)
                                }
                            }
                        }

                        // Устанавливаем содержимое сообщения
                        message.setContent(multipart)

                        Log.d(TAG, "Отправка сообщения с ${attachments.size} вложениями...")
                        Transport.send(message)
                        Log.d(TAG, "Сообщение успешно отправлено")

                        return true
                    } catch (e: AuthenticationFailedException) {
                        // Ошибка аутентификации
                        Log.e(TAG, "Ошибка аутентификации: ${e.message}", e)
                        errorMessage = "Ошибка аутентификации. Проверьте настройки почты в приложении."
                        return false
                    } catch (e: MessagingException) {
                        // Другие ошибки отправки
                        Log.e(TAG, "Ошибка при отправке: ${e.message}", e)
                        errorMessage = "Ошибка при отправке: ${e.message}"
                        return false
                    } catch (e: Exception) {
                        // Прочие ошибки
                        Log.e(TAG, "Непредвиденная ошибка: ${e.message}", e)
                        errorMessage = "Непредвиденная ошибка при отправке обращения"
                        return false
                    }
                }

                override fun onPostExecute(result: Boolean) {
                    if (result) {
                        Toast.makeText(
                            context,
                            "Обращение отправлено успешно!",
                            Toast.LENGTH_LONG
                        ).show()
                        onComplete()
                    } else {
                        Toast.makeText(
                            context,
                            errorMessage,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }.execute()
        }

        /**
         * Регистрирует необходимые обработчики MIME типов для JavaMail
         */
        private fun registerMailcapHandlers() {
            // Получаем текущие настройки командной карты
            val mailcap = CommandMap.getDefaultCommandMap() as MailcapCommandMap

            // Добавляем обработчики для различных MIME типов
            mailcap.addMailcap("text/plain;;x-java-content-handler=com.sun.mail.handlers.text_plain")
            mailcap.addMailcap("text/html;;x-java-content-handler=com.sun.mail.handlers.text_html")
            mailcap.addMailcap("text/xml;;x-java-content-handler=com.sun.mail.handlers.text_xml")
            mailcap.addMailcap("multipart/*;;x-java-content-handler=com.sun.mail.handlers.multipart_mixed")
            mailcap.addMailcap("message/rfc822;;x-java-content-handler=com.sun.mail.handlers.message_rfc822")

            // Устанавливаем обновленную карту как карту по умолчанию
            CommandMap.setDefaultCommandMap(mailcap)
        }

        /**
         * Преобразует URI в временный файл, который можно использовать для вложения
         */
        private fun uriToTempFile(context: Context, uri: Uri): File? {
            try {
                val contentResolver = context.contentResolver
                val inputStream = contentResolver.openInputStream(uri) ?: return null

                // Создаем временный файл
                val fileName = "attachment_${System.currentTimeMillis()}"
                val extension = getFileExtension(context, uri)
                val tempFile = File(context.cacheDir, "$fileName$extension")

                // Копируем данные из входного потока во временный файл
                inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(4 * 1024) // 4KB buffer
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                }

                return tempFile
            } catch (e: IOException) {
                Log.e(TAG, "Ошибка при создании временного файла: ${e.message}", e)
                return null
            }
        }

        /**
         * Определяем расширение файла из URI
         */
        private fun getFileExtension(context: Context, uri: Uri): String {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: return ".jpg" // По умолчанию jpg

            return when {
                mimeType.contains("jpeg") || mimeType.contains("jpg") -> ".jpg"
                mimeType.contains("png") -> ".png"
                mimeType.contains("gif") -> ".gif"
                else -> ".dat"
            }
        }
    }
}