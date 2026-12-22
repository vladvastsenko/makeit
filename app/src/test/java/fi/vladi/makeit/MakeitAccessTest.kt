package fi.vladi.makeit

import org.junit.Assert.*
import org.junit.Test

class MakeitAccessTest {
 @Test fun requiresValidatedNetwork(){
  assertFalse(validatedInternet(false,false))
  assertFalse(validatedInternet(true,false))
  assertFalse(validatedInternet(false,true))
  assertTrue(validatedInternet(true,true))
 }
 @Test fun onboardingAndWelcomeDoNotStartWorkspaceOrAds(){
  assertEquals(MakeitAccess(false,false,false),makeitAccess(false,false,false,false))
  assertEquals(MakeitAccess(false,false,false),makeitAccess(true,false,true,false))
 }
 @Test fun offlineColdLaunchIsBlocked(){
  assertEquals(MakeitAccess(false,true,false),makeitAccess(true,true,false,false))
 }
 @Test fun onlineAllowsWorkspaceAndAds(){
  assertEquals(MakeitAccess(true,false,true),makeitAccess(true,true,true,false))
 }
 @Test fun connectionLossPreservesEditorButBlocksAccessAndAds(){
  assertEquals(MakeitAccess(true,true,false),makeitAccess(true,true,false,true))
 }
 @Test fun reconnectionUnblocksSameEditor(){
  assertEquals(MakeitAccess(true,false,true),makeitAccess(true,true,true,true))
 }
}
