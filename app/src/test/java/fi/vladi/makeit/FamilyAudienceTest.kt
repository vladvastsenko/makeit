package fi.vladi.makeit
import org.junit.Test
import org.junit.Assert.*

class FamilyAudienceTest {
 @Test fun onlyExplicitAdultCanRequestAds() {
  assertTrue(permitsMakeitAds("adult"))
  for(value in listOf("", "child", "teen", "unknown", "invalid", "ADULT")) {
   assertFalse("Unexpected ads for $value", permitsMakeitAds(value))
  }
 }
 @Test fun all25LanguagesHaveNeutralOptions() {
  assertEquals(25,familyLabels.size)
  assertTrue(familyLabels.values.all { it.size == 7 && it.all(String::isNotBlank) })
 }
}
