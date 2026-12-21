package fi.vladi.makeit

import org.junit.Assert.*
import org.junit.Test

class WelcomeRulesTest {
    @Test fun durationAndRestoration() {
        assertEquals(2_000L, welcomeRemaining(3_000, 1_000))
        assertEquals(1_250L, welcomeRemaining(3_000, 1_750))
        assertEquals(0L, welcomeRemaining(3_000, 3_001))
        assertEquals(2_000L, welcomeRemaining(7_000, 1_000))
    }
    @Test fun greetingMatchesMynestTimeBoundaries() {
        assertEquals("Добрый вечер", welcomeGreeting("ru", 4, ""))
        assertEquals("Доброе утро, Влад!", welcomeGreeting("ru", 5, "  Влад  "))
        assertEquals("Доброе утро", welcomeGreeting("ru", 11, ""))
        assertEquals("Добрый день", welcomeGreeting("ru", 12, ""))
        assertEquals("Добрый день", welcomeGreeting("ru", 17, ""))
        assertEquals("Добрый вечер", welcomeGreeting("ru", 18, ""))
        assertEquals("Good evening", welcomeGreeting("invalid", 23, ""))
    }
    @Test fun allLanguagesHaveGreetingAndNameLabels() {
        assertEquals(25, welcomeLabels.size)
        welcomeLabels.forEach { (lang, labels) ->
            assertEquals(5, labels.size)
            assertTrue(labels.all { it.isNotBlank() })
            assertTrue(welcomeGreeting(lang, 9, "Alex").endsWith(", Alex!"))
        }
        assertEquals("", normalizeWelcomeName("   "))
        assertEquals(60, normalizeWelcomeName("a".repeat(90)).length)
        assertEquals("A B", normalizeWelcomeName("A\nB"))
    }
}
