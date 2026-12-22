package fi.vladi.makeit

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

// Same validated-network requirement as MyNest; Wi-Fi alone is not enough.
internal fun hasInternet(context:Context):Boolean=try {
 val cm=context.getSystemService(ConnectivityManager::class.java)
 val caps=cm?.getNetworkCapabilities(cm.activeNetwork)
 caps!=null&&validatedInternet(
  caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
  caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
 )
}catch(_:RuntimeException){false}

@Composable
internal fun InternetRequiredDialog(lang:String,retry:()->Unit,close:()->Unit){
 val labels=offlineLabels[lang]?:offlineLabels.getValue("en")
 Dialog(onDismissRequest={},properties=DialogProperties(
  dismissOnBackPress=false,dismissOnClickOutside=false,usePlatformDefaultWidth=false
 )){
  Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){
   Box(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),contentAlignment=Alignment.Center){
    Column(Modifier.widthIn(max=420.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
     horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(16.dp)){
     Text("makeit",style=MaterialTheme.typography.displaySmall,color=MaterialTheme.colorScheme.primary)
     Text(labels[0],style=MaterialTheme.typography.headlineSmall,textAlign=TextAlign.Center)
     Text(labels[1],style=MaterialTheme.typography.bodyLarge,textAlign=TextAlign.Center)
     Button(onClick=retry,modifier=Modifier.fillMaxWidth()){Text(labels[2])}
     OutlinedButton(onClick=close,modifier=Modifier.fillMaxWidth()){Text(labels[3])}
    }
   }
  }
 }
}
private val offlineLabels=mapOf(
 "en" to listOf("Internet connection required","Connect to Wi-Fi or mobile data to continue.","Retry","Close app"),
 "fi" to listOf("Internet-yhteys tarvitaan","Yhdistä Wi-Fi- tai mobiiliverkkoon jatkaaksesi.","Yritä uudelleen","Sulje sovellus"),
 "et" to listOf("Vajalik on internetiühendus","Jätkamiseks ühendu Wi-Fi või mobiilse andmesidega.","Proovi uuesti","Sulge rakendus"),
 "ru" to listOf("Требуется интернет","Подключитесь к Wi-Fi или мобильному интернету, чтобы продолжить.","Повторить","Закрыть приложение"),
 "sv" to listOf("Internetanslutning krävs","Anslut till wifi eller mobildata för att fortsätta.","Försök igen","Stäng appen"),
 "de" to listOf("Internetverbindung erforderlich","Verbinde dich mit WLAN oder mobilen Daten, um fortzufahren.","Erneut versuchen","App schließen"),
 "fr" to listOf("Connexion Internet requise","Connectez-vous au Wi-Fi ou aux données mobiles pour continuer.","Réessayer","Fermer l’application"),
 "pl" to listOf("Wymagane połączenie z internetem","Połącz się z Wi-Fi lub internetem mobilnym, aby kontynuować.","Spróbuj ponownie","Zamknij aplikację"),
 "es" to listOf("Se necesita conexión a Internet","Conéctate a una red Wi-Fi o a los datos móviles para continuar.","Reintentar","Cerrar aplicación"),
 "it" to listOf("Connessione Internet necessaria","Connettiti al Wi-Fi o ai dati mobili per continuare.","Riprova","Chiudi l’app"),
 "lv" to listOf("Nepieciešams interneta savienojums","Lai turpinātu, izveido savienojumu ar Wi-Fi vai mobilajiem datiem.","Mēģināt vēlreiz","Aizvērt lietotni"),
 "lt" to listOf("Reikalingas interneto ryšys","Norėdami tęsti, prisijunkite prie Wi-Fi arba mobiliojo interneto.","Bandyti dar kartą","Uždaryti programėlę"),
 "nb" to listOf("Internettforbindelse kreves","Koble til Wi-Fi eller mobildata for å fortsette.","Prøv igjen","Lukk appen"),
 "da" to listOf("Internetforbindelse påkrævet","Opret forbindelse til Wi-Fi eller mobildata for at fortsætte.","Prøv igen","Luk appen"),
 "nl" to listOf("Internetverbinding vereist","Maak verbinding met wifi of mobiele data om door te gaan.","Opnieuw proberen","App sluiten"),
 "pt" to listOf("É necessária uma ligação à Internet","Ligue-se ao Wi-Fi ou aos dados móveis para continuar.","Tentar novamente","Fechar aplicação"),
 "cs" to listOf("Je vyžadováno připojení k internetu","Chcete-li pokračovat, připojte se k Wi-Fi nebo mobilním datům.","Zkusit znovu","Zavřít aplikaci"),
 "sk" to listOf("Vyžaduje sa internetové pripojenie","Ak chcete pokračovať, pripojte sa k Wi-Fi alebo mobilným dátam.","Skúsiť znova","Zavrieť aplikáciu"),
 "hu" to listOf("Internetkapcsolat szükséges","A folytatáshoz csatlakozz Wi-Fi-hálózathoz vagy mobilinternethez.","Újrapróbálkozás","Alkalmazás bezárása"),
 "ro" to listOf("Este necesară o conexiune la internet","Conectează-te la Wi-Fi sau la datele mobile pentru a continua.","Încearcă din nou","Închide aplicația"),
 "bg" to listOf("Необходима е интернет връзка","Свържете се с Wi-Fi или мобилни данни, за да продължите.","Опитайте отново","Затворете приложението"),
 "hr" to listOf("Potrebna je internetska veza","Za nastavak se povežite na Wi-Fi ili mobilne podatke.","Pokušaj ponovno","Zatvori aplikaciju"),
 "sl" to listOf("Potrebna je internetna povezava","Za nadaljevanje se povežite z omrežjem Wi-Fi ali mobilnimi podatki.","Poskusi znova","Zapri aplikacijo"),
 "el" to listOf("Απαιτείται σύνδεση στο διαδίκτυο","Συνδεθείτε σε Wi-Fi ή δεδομένα κινητής τηλεφωνίας για να συνεχίσετε.","Δοκιμάστε ξανά","Κλείσιμο εφαρμογής"),
 "uk" to listOf("Потрібне підключення до інтернету","Підключіться до Wi-Fi або мобільного інтернету, щоб продовжити.","Повторити","Закрити застосунок")
)
