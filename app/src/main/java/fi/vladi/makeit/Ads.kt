package fi.vladi.makeit
import android.app.Activity
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.*

internal class MakeitAds(private val activity:Activity){
 private val consent=UserMessagingPlatform.getConsentInformation(activity)
 var ready by mutableStateOf(false)
 var privacyRequired by mutableStateOf(false)
 private var initialized=false
 private val frequency=BalancedInterstitial(activity)
 private var interstitial:InterstitialAd?=null
 private var loading=false
 private var showing=false
 private var generation=0
 fun completedProject(){frequency.completed()}
 fun returnedToList(){
  if(!frequency.transition()||!ready||!consent.canRequestAds()||showing)return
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
  if(id.isBlank()||!ready||!consent.canRequestAds()||activity.isDestroyed||loading||interstitial!=null)return
  loading=true
  val token=generation
  InterstitialAd.load(activity,id,AdRequest.Builder().build(),object:InterstitialAdLoadCallback(){
   override fun onAdLoaded(ad:InterstitialAd){if(token==generation){loading=false;if(ready)interstitial=ad}}
   override fun onAdFailedToLoad(error:LoadAdError){if(token==generation)loading=false}
  })
 }
 fun start(){
  consent.requestConsentInfoUpdate(activity,ConsentRequestParameters.Builder().build(),{
   UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity){refresh()}
  },{refresh()})
 }
 private fun refresh(){
  privacyRequired=consent.privacyOptionsRequirementStatus==ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
  ready=false
  if(consent.canRequestAds()){
   if(initialized){ready=true;preload();return}
   initialized=true
   MobileAds.initialize(activity){activity.runOnUiThread{ready=consent.canRequestAds();preload()}}
  }
 }
 fun privacy(){
  ready=false;generation++;loading=false;interstitial=null;frequency.clearActions()
  UserMessagingPlatform.showPrivacyOptionsForm(activity){refresh()}
 }
}
private const val LIVE_BANNER="ca-app-pub-5274592019802045/8437252898"
private const val TEST_BANNER="ca-app-pub-3940256099942544/9214589741"
@Composable internal fun MakeitBanner(){
 val context=LocalContext.current
 BoxWithConstraints(Modifier.fillMaxWidth()){
  val width=maxWidth.value.toInt().coerceAtLeast(1)
  val view=remember(width){AdView(context).apply{
   adUnitId=if(BuildConfig.DEBUG)TEST_BANNER else LIVE_BANNER
   setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context,width))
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
