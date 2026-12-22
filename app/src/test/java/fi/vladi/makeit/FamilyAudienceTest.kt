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
 @Test fun ageChoiceCannotChangeDuringAnAdvertisingProcess() {
  val adult=AudienceSession()
  assertEquals("adult",adult.select("adult"))
  assertEquals("adult",adult.select("child"))
  val child=AudienceSession()
  assertEquals("child",child.select("child"))
  assertFalse(permitsMakeitAds(child.select("adult")))
  assertEquals("unknown",AudienceSession().select("invalid"))
  assertEquals("",AudienceSession().current)
 }
 @Test fun all25LanguagesHaveNeutralOptions() {
  assertEquals(25,familyLabels.size)
  assertTrue(familyLabels.values.all { it.size == 8 && it.all(String::isNotBlank) })
 }
}
