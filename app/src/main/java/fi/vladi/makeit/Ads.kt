package fi.vladi.makeit
import android.app.Activity
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.*

internal class MakeitAds(private val activity:Activity){
 // Do not access either advertising SDK until an explicit age-choice session.
 private val consent by lazy { UserMessagingPlatform.getConsentInformation(activity) }
 var ready by mutableStateOf(false)
 var privacyRequired by mutableStateOf(false)
 private var initialized=false
 private var initializing=false
 private var consentReadyGeneration=-1
 private var mode=MakeitAdMode.NONE
 private val restricted get()=mode==MakeitAdMode.FAMILY
 private fun canUseNetwork()=mode!=MakeitAdMode.NONE&&hasInternet(activity)&&!activity.isFinishing&&!activity.isDestroyed
 private fun hasExpectedTreatment():Boolean {
  val config=MobileAds.getRequestConfiguration()
  val expected=if(restricted)AgeRestrictedTreatment.CHILD else AgeRestrictedTreatment.UNSPECIFIED
  return config.ageRestrictedTreatment==expected&&config.maxAdContentRating==RequestConfiguration.MAX_AD_CONTENT_RATING_G
 }
 private val frequency=BalancedInterstitial(activity)
 private var interstitial:InterstitialAd?=null
 private var loading=false
 private var showing=false
 private var generation=0
 fun completedProject(){frequency.completed()}
 fun returnedToList(){
  if(mode!=MakeitAdMode.ADULT||!canUseNetwork()||!frequency.transition()||!ready||!consent.canRequestAds()||!hasExpectedTreatment()||showing)return
  if(activity.isFinishing||activity.isDestroyed||!activity.hasWindowFocus())return
  val ad=interstitial?:run{preload();return}
  interstitial=null
  showing=true
  ad.fullScreenContentCallback=object:FullScreenContentCallback(){
   override fun onAdShowedFullScreenContent(){frequency.displayed()}
   override fun onAdDismissedFullScreenContent(){showing=false;preload()}
   override fun onAdFailedToShowFullScreenContent(error:AdError){showing=false;preload()}
  }
  ad.show(activity)
 }
 private fun preload(){
  val id=BuildConfig.INTERSTITIAL_ID
  if(mode!=MakeitAdMode.ADULT||!canUseNetwork()||id.isBlank()||!ready||!consent.canRequestAds()||!hasExpectedTreatment()||loading||interstitial!=null)return
  loading=true
  val token=generation
  if(BuildConfig.DEBUG) android.util.Log.i("MakeItAdsQA","interstitial-request")
  InterstitialAd.load(activity,id,AdRequest.Builder().build(),object:InterstitialAdLoadCallback(){
   override fun onAdLoaded(ad:InterstitialAd){if(token==generation){loading=false;if(ready&&canUseNetwork())interstitial=ad}}
   override fun onAdFailedToLoad(error:LoadAdError){if(token==generation)loading=false}
  })
 }
 fun enable(value:MakeitAdMode){
  if(value==MakeitAdMode.NONE){
   if(mode!=MakeitAdMode.NONE){mode=MakeitAdMode.NONE;generation++;ready=false;privacyRequired=false;loading=false;interstitial=null;frequency.clearActions()}
   return
  }
  if(mode!=MakeitAdMode.NONE||!hasInternet(activity))return
  mode=value
  val token=++generation
  // Configure child treatment for all minors and unknown age BEFORE initialization
  // or ad requests. Adults still have the same maximum content rating.
  MobileAds.setRequestConfiguration(RequestConfiguration.Builder()
   .setAgeRestrictedTreatment(if(restricted)AgeRestrictedTreatment.CHILD else AgeRestrictedTreatment.UNSPECIFIED)
   .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G).build())
  if(!canUseNetwork()||!hasExpectedTreatment())return
  if(BuildConfig.DEBUG) android.util.Log.i("MakeItAdsQA",if(restricted)"family-config-child" else "adult-config")
  val parameters=ConsentRequestParameters.Builder().setTagForUnderAgeOfConsent(restricted).build()
  if(BuildConfig.DEBUG) android.util.Log.i("MakeItAdsQA",if(restricted)"family-consent-start" else "adult-consent-start")
  consent.requestConsentInfoUpdate(activity,parameters,{
   if(token==generation&&canUseNetwork()){
    if(restricted) {
     if(BuildConfig.DEBUG) android.util.Log.i("MakeItAdsQA",if(consent.canRequestAds())"family-consent-ready" else "family-consent-not-ready")
     refresh()
    }
    else UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity){if(token==generation)refresh()}
   }
  },{
   if(token==generation) {
    if(restricted){if(BuildConfig.DEBUG)android.util.Log.i("MakeItAdsQA","family-consent-error")}
    else refresh()
   }
  }) // No cached adult-consent fallback for family sessions.
 }
 private fun refresh(){
  if(!canUseNetwork()||!hasExpectedTreatment())return
  privacyRequired=!restricted&&consent.privacyOptionsRequirementStatus==ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
  ready=false
  if(consent.canRequestAds()){
   consentReadyGeneration=generation
   if(initialized){ready=true;preload();return}
   if(initializing)return
   initializing=true
   MobileAds.initialize(activity){activity.runOnUiThread{
    initialized=true;initializing=false
    if(consentReadyGeneration==generation&&canUseNetwork()&&consent.canRequestAds()&&hasExpectedTreatment()){ready=true;preload()}
   }}
  }
 }
 fun privacy(){
  if(restricted||!canUseNetwork()||!privacyRequired)return
  ready=false;generation++;loading=false;interstitial=null;frequency.clearActions()
  val token=generation
  UserMessagingPlatform.showPrivacyOptionsForm(activity){if(token==generation)refresh()}
 }
}
private const val LIVE_BANNER="ca-app-pub-5274592019802045/8437252898"
private const val TEST_BANNER="ca-app-pub-3940256099942544/9214589741"
@Composable internal fun MakeitBanner(family:Boolean){
 val context=LocalContext.current
 val config=MobileAds.getRequestConfiguration()
 val expected=if(family)AgeRestrictedTreatment.CHILD else AgeRestrictedTreatment.UNSPECIFIED
 if(config.ageRestrictedTreatment!=expected||config.maxAdContentRating!=RequestConfiguration.MAX_AD_CONTENT_RATING_G)return
 // Separate family ads from app navigation and never place them in the editor.
 BoxWithConstraints(Modifier.fillMaxWidth().then(if(family)Modifier.padding(vertical=12.dp) else Modifier)){
  val width=maxWidth.value.toInt().coerceAtLeast(1)
  val view=remember(width,family){AdView(context).apply{
   adUnitId=if(BuildConfig.DEBUG)TEST_BANNER else LIVE_BANNER
   setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context,width))
   if(BuildConfig.DEBUG) android.util.Log.i("MakeItAdsQA",if(family)"family-banner-request" else "banner-request")
   loadAd(AdRequest.Builder().build())
  }}
  DisposableEffect(view){onDispose{view.destroy()}}
  AndroidView(factory={view},modifier=Modifier.fillMaxWidth())
 }
}
internal val privacyLabels=mapOf("nl" to "Privacyopties",
"pt" to "Opções de privacidade",
"cs" to "Nastavení soukromí",
"sk" to "Nastavenia súkromia",
"hu" to "Adatvédelmi beállítások",
"ro" to "Opțiuni de confidențialitate",
"bg" to "Настройки за поверителност",
"hr" to "Postavke privatnosti",
"sl" to "Nastavitve zasebnosti",
"el" to "Επιλογές απορρήτου",
"uk" to "Параметри конфіденційності",
"en" to "Privacy options","fi" to "Tietosuoja-asetukset","et" to "Privaatsusseaded","ru" to "Настройки конфиденциальности","sv" to "Sekretessinställningar","de" to "Datenschutzeinstellungen","fr" to "Options de confidentialité","pl" to "Ustawienia prywatności","es" to "Opciones de privacidad","it" to "Opzioni sulla privacy","lv" to "Privātuma iestatījumi","lt" to "Privatumo nustatymai","nb" to "Personverninnstillinger","da" to "Privatlivsindstillinger")
