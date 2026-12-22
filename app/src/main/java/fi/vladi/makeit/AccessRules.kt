package fi.vladi.makeit

internal data class MakeitAccess(
 val keepWorkspace:Boolean,
 val blocked:Boolean,
 val allowAds:Boolean
)

// As in MyNest, a previous admission only preserves an open editor behind the
// non-dismissible gate. It never grants offline use.
internal fun makeitAccess(onboarded:Boolean,welcomeDone:Boolean,online:Boolean,admitted:Boolean):MakeitAccess {
 val started=onboarded&&welcomeDone
 return MakeitAccess(
  keepWorkspace=started&&(online||admitted),
  blocked=started&&!online,
  allowAds=started&&online
 )
}

internal fun validatedInternet(internet:Boolean,validated:Boolean)=internet&&validated
