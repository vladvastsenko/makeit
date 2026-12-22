package fi.vladi.makeit
import org.junit.Test
import org.junit.Assert.*

class FamilyAudienceTest {
 @Test fun adsRequireAnExplicitAgeChoiceAndOnlyAdultsReceiveAdultMode() {
  assertEquals(MakeitAdMode.ADULT,makeitAdMode("adult"))
  for(value in listOf("child", "teen", "unknown")) {
   assertEquals("Family treatment required for $value", MakeitAdMode.FAMILY,makeitAdMode(value))
  }
  for(value in listOf("", "invalid", "ADULT")) {
   assertEquals("Unexpected ads for $value", MakeitAdMode.NONE,makeitAdMode(value))
  }
 }
 @Test fun ageChoiceCannotChangeDuringAnAdvertisingProcess() {
  val adult=AudienceSession()
  assertEquals("adult",adult.select("adult"))
  assertEquals("adult",adult.select("child"))
  val child=AudienceSession()
  assertEquals("child",child.select("child"))
  assertEquals(MakeitAdMode.FAMILY,makeitAdMode(child.select("adult")))
  assertEquals(MakeitAdMode.FAMILY,makeitAdMode(AudienceSession().select("invalid")))
  assertEquals("unknown",AudienceSession().select("invalid"))
  assertEquals("",AudienceSession().current)
 }
 @Test fun all25LanguagesHaveNeutralOptions() {
  assertEquals(25,familyLabels.size)
  assertTrue(familyLabels.values.all { it.size == 8 && it.all(String::isNotBlank) })
 }
}
