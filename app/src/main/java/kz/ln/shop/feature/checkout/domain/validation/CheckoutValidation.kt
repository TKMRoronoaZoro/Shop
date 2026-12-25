package kz.ln.shop.feature.checkout.domain.validation

object CheckoutValidation {

    fun validateName(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Введите имя"
            v.length < 2 -> "Слишком короткое имя"
            v.any { it.isDigit() } -> "Имя не должно содержать цифры"
            else -> null
        }
    }

    fun validatePhone(value: String): String? {
        val v = value.trim()
        val digits = v.count { it.isDigit() }
        return when {
            v.isEmpty() -> "Введите номер телефона"
            !v.all { it.isDigit() || it in "+-() " } -> "Допустимы цифры, +, пробел, скобки и дефис"
            digits !in 10..15 -> "Нужно от 10 до 15 цифр"
            else -> null
        }
    }

    fun validateCity(value: String): String? =
        if (value.isBlank()) "Укажите город" else null

    fun validateAddress(value: String): String? = when {
        value.isBlank() -> "Укажите адрес"
        value.trim().length < 5 -> "Адрес слишком короткий"
        else -> null
    }
}