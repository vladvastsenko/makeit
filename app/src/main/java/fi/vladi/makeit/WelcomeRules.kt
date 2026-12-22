package fi.vladi.makeit

internal const val WELCOME_MS = 2_000L
internal const val MAX_WELCOME_NAME_LENGTH = 60

internal fun welcomeRemaining(deadline: Long, now: Long) =
    (deadline - now).coerceIn(0L, WELCOME_MS)

internal fun normalizeWelcomeName(name: String): String =
    name.replace('\n', ' ').replace('\r', ' ').trim().take(MAX_WELCOME_NAME_LENGTH).trim()

internal val welcomeLabels = mapOf(
    "en" to listOf("Good morning", "Good afternoon", "Good evening", "Your name", "Save"),
    "fi" to listOf("Hyvää huomenta", "Hyvää päivää", "Hyvää iltaa", "Nimesi", "Tallenna"),
    "et" to listOf("Tere hommikust", "Tere päevast", "Tere õhtust", "Sinu nimi", "Salvesta"),
    "ru" to listOf("Доброе утро", "Добрый день", "Добрый вечер", "Ваше имя", "Сохранить"),
    "sv" to listOf("God morgon", "God dag", "God kväll", "Ditt namn", "Spara"),
    "de" to listOf("Guten Morgen", "Guten Tag", "Guten Abend", "Ihr Name", "Speichern"),
    "fr" to listOf("Bonjour", "Bon après-midi", "Bonsoir", "Votre nom", "Enregistrer"),
    "pl" to listOf("Dzień dobry", "Dzień dobry", "Dobry wieczór", "Twoje imię", "Zapisz"),
    "es" to listOf("Buenos días", "Buenas tardes", "Buenas noches", "Tu nombre", "Guardar"),
    "it" to listOf("Buongiorno", "Buon pomeriggio", "Buonasera", "Il tuo nome", "Salva"),
    "lv" to listOf("Labrīt", "Labdien", "Labvakar", "Tavs vārds", "Saglabāt"),
    "lt" to listOf("Labas rytas", "Laba diena", "Labas vakaras", "Jūsų vardas", "Išsaugoti"),
    "nb" to listOf("God morgen", "God dag", "God kveld", "Navnet ditt", "Lagre"),
    "da" to listOf("Godmorgen", "Goddag", "Godaften", "Dit navn", "Gem"),
    "nl" to listOf("Goedemorgen", "Goedemiddag", "Goedenavond", "Je naam", "Opslaan"),
    "pt" to listOf("Bom dia", "Boa tarde", "Boa noite", "O seu nome", "Guardar"),
    "cs" to listOf("Dobré ráno", "Dobrý den", "Dobrý večer", "Vaše jméno", "Uložit"),
    "sk" to listOf("Dobré ráno", "Dobrý deň", "Dobrý večer", "Vaše meno", "Uložiť"),
    "hu" to listOf("Jó reggelt", "Jó napot", "Jó estét", "Az Ön neve", "Mentés"),
    "ro" to listOf("Bună dimineața", "Bună ziua", "Bună seara", "Numele tău", "Salvează"),
    "bg" to listOf("Добро утро", "Добър ден", "Добър вечер", "Вашето име", "Запази"),
    "hr" to listOf("Dobro jutro", "Dobar dan", "Dobra večer", "Vaše ime", "Spremi"),
    "sl" to listOf("Dobro jutro", "Dober dan", "Dober večer", "Vaše ime", "Shrani"),
    "el" to listOf("Καλημέρα", "Καλό απόγευμα", "Καλησπέρα", "Το όνομά σας", "Αποθήκευση"),
    "uk" to listOf("Доброго ранку", "Добрий день", "Добрий вечір", "Ваше ім’я", "Зберегти")
)

internal fun welcomeGreeting(lang: String, hour: Int, name: String): String {
    require(hour in 0..23)
    val part = when (hour) {
        in 5..11 -> 0
        in 12..17 -> 1
        else -> 2
    }
    val hello = (welcomeLabels[lang] ?: welcomeLabels.getValue("en"))[part]
    val displayName = normalizeWelcomeName(name)
    return if (displayName.isBlank()) hello else "$hello, $displayName!"
}
