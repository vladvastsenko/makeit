package fi.vladi.makeit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// No SDK calls before a choice. Known minors and unknown age receive
// the most protective family treatment, and only explicitly adult sessions can show interstitials.
internal enum class MakeitAdMode { NONE, FAMILY, ADULT }
internal fun makeitAdMode(audience:String):MakeitAdMode = when(audience) {
 "adult" -> MakeitAdMode.ADULT
 "child", "teen", "unknown" -> MakeitAdMode.FAMILY
 else -> MakeitAdMode.NONE
}

// A process may initialize the advertising SDK only under one immutable age group.
// This also prevents activity recreation from reopening a child gate in an adult SDK process.
internal class AudienceSession {
 var current:String = ""
  private set
 fun select(value:String):String {
  if(current.isEmpty()) current = if(value in setOf("child","teen","adult","unknown")) value else "unknown"
  return current
 }
}
internal val processAudience = AudienceSession()

@Composable
internal fun FamilyAudienceDialog(lang:String, select:(String)->Unit) {
 val t=familyLabels[lang] ?: familyLabels.getValue("en")
 AlertDialog(
  onDismissRequest={},
  title={Text(t[0])},
  text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Text(t[1])
   listOf("child" to 2,"teen" to 3,"adult" to 4,"unknown" to 6).forEach{(value,index)->
    OutlinedButton(onClick={select(value)},modifier=Modifier.fillMaxWidth()){Text(t[index])}
   }
  }},
  confirmButton={}
 )
}

internal val familyLabels=mapOf(
 "en" to listOf("Age range","Choose your age range.","12 or younger","13–17","18 or older","Privacy policy","Prefer not to answer","To change the age range, close MakeIt and open it again."),
 "fi" to listOf("Ikäryhmä","Valitse ikäryhmäsi.","12 vuotta tai alle","13–17","18 vuotta tai yli","Tietosuojaseloste","En halua vastata","Vaihda ikäryhmää sulkemalla MakeIt ja avaamalla se uudelleen."),
 "et" to listOf("Vanuserühm","Vali oma vanuserühm.","12 või noorem","13–17","18 või vanem","Privaatsuspoliitika","Ei soovi vastata","Vanuserühma muutmiseks sulge MakeIt ja ava see uuesti."),
 "ru" to listOf("Возрастная группа","Выбери свою возрастную группу.","12 лет и младше","13–17 лет","18 лет и старше","Политика конфиденциальности","Не хочу отвечать","Чтобы изменить возрастную группу, закрой MakeIt и открой его заново."),
 "sv" to listOf("Åldersgrupp","Välj din åldersgrupp.","12 år eller yngre","13–17 år","18 år eller äldre","Integritetspolicy","Vill inte svara","Byt åldersgrupp genom att stänga MakeIt och öppna appen igen."),
 "de" to listOf("Altersgruppe","Wähle deine Altersgruppe.","12 Jahre oder jünger","13–17 Jahre","18 Jahre oder älter","Datenschutzerklärung","Keine Angabe","Um die Altersgruppe zu ändern, schließe MakeIt und öffne die App erneut."),
 "fr" to listOf("Tranche d’âge","Choisis ta tranche d’âge.","12 ans ou moins","13–17 ans","18 ans ou plus","Politique de confidentialité","Je préfère ne pas répondre","Pour changer de tranche d’âge, ferme MakeIt et ouvre à nouveau l’application."),
 "pl" to listOf("Grupa wiekowa","Wybierz swoją grupę wiekową.","12 lat lub mniej","13–17 lat","18 lat lub więcej","Polityka prywatności","Wolę nie odpowiadać","Aby zmienić grupę wiekową, zamknij MakeIt i otwórz ponownie."),
 "es" to listOf("Grupo de edad","Elige tu grupo de edad.","12 años o menos","13–17 años","18 años o más","Política de privacidad","Prefiero no responder","Para cambiar el grupo de edad, cierra MakeIt y vuelve a abrirlo."),
 "it" to listOf("Fascia d’età","Scegli la tua fascia d’età.","12 anni o meno","13–17 anni","18 anni o più","Informativa sulla privacy","Preferisco non rispondere","Per cambiare fascia d’età, chiudi MakeIt e riaprila."),
 "lv" to listOf("Vecuma grupa","Izvēlies savu vecuma grupu.","12 gadi vai mazāk","13–17 gadi","18 gadi vai vairāk","Privātuma politika","Nevēlos atbildēt","Lai mainītu vecuma grupu, aizver MakeIt un atver vēlreiz."),
 "lt" to listOf("Amžiaus grupė","Pasirink savo amžiaus grupę.","12 metų arba jaunesni","13–17 metų","18 metų arba vyresni","Privatumo politika","Nenoriu atsakyti","Norėdamas pakeisti amžiaus grupę, uždaryk MakeIt ir atidaryk iš naujo."),
 "nb" to listOf("Aldersgruppe","Velg aldersgruppen din.","12 år eller yngre","13–17 år","18 år eller eldre","Personvernregler","Vil ikke svare","Lukk MakeIt og åpne appen på nytt for å endre aldersgruppe."),
 "da" to listOf("Aldersgruppe","Vælg din aldersgruppe.","12 år eller yngre","13–17 år","18 år eller ældre","Privatlivspolitik","Ønsker ikke at svare","Luk MakeIt, og åbn appen igen for at ændre aldersgruppe."),
 "nl" to listOf("Leeftijdsgroep","Kies je leeftijdsgroep.","12 jaar of jonger","13–17 jaar","18 jaar of ouder","Privacybeleid","Wil ik niet zeggen","Sluit MakeIt en open de app opnieuw om de leeftijdsgroep te wijzigen."),
 "pt" to listOf("Faixa etária","Escolhe a tua faixa etária.","12 anos ou menos","13–17 anos","18 anos ou mais","Política de privacidade","Prefiro não responder","Para alterar a faixa etária, fecha o MakeIt e volta a abri-lo."),
 "cs" to listOf("Věková skupina","Vyber svou věkovou skupinu.","12 let nebo méně","13–17 let","18 let nebo více","Zásady ochrany soukromí","Nechci odpovědět","Chceš-li změnit věkovou skupinu, zavři MakeIt a znovu ho otevři."),
 "sk" to listOf("Veková skupina","Vyber svoju vekovú skupinu.","12 rokov alebo menej","13–17 rokov","18 rokov alebo viac","Zásady ochrany súkromia","Nechcem odpovedať","Ak chceš zmeniť vekovú skupinu, zavri MakeIt a znova ho otvor."),
 "hu" to listOf("Korcsoport","Válaszd ki a korcsoportodat.","12 éves vagy fiatalabb","13–17 éves","18 éves vagy idősebb","Adatvédelmi tájékoztató","Nem szeretnék válaszolni","A korcsoport módosításához zárd be a MakeIt alkalmazást, majd nyisd meg újra."),
 "ro" to listOf("Grupa de vârstă","Alege grupa ta de vârstă.","12 ani sau mai puțin","13–17 ani","18 ani sau mai mult","Politica de confidențialitate","Prefer să nu răspund","Pentru a schimba grupa de vârstă, închide MakeIt și deschide din nou aplicația."),
 "bg" to listOf("Възрастова група","Избери своята възрастова група.","12 години или по-малко","13–17 години","18 години или повече","Политика за поверителност","Предпочитам да не отговарям","За да смениш възрастовата група, затвори MakeIt и го отвори отново."),
 "hr" to listOf("Dobna skupina","Odaberi svoju dobnu skupinu.","12 godina ili manje","13–17 godina","18 godina ili više","Pravila privatnosti","Ne želim odgovoriti","Za promjenu dobne skupine zatvori MakeIt i ponovno ga otvori."),
 "sl" to listOf("Starostna skupina","Izberi svojo starostno skupino.","12 let ali manj","13–17 let","18 let ali več","Pravilnik o zasebnosti","Ne želim odgovoriti","Če želiš spremeniti starostno skupino, zapri MakeIt in ga znova odpri."),
 "el" to listOf("Ηλικιακή ομάδα","Επίλεξε την ηλικιακή σου ομάδα.","12 ετών ή μικρότερος","13–17 ετών","18 ετών ή μεγαλύτερος","Πολιτική απορρήτου","Προτιμώ να μην απαντήσω","Για να αλλάξεις ηλικιακή ομάδα, κλείσε το MakeIt και άνοιξέ το ξανά."),
 "uk" to listOf("Вікова група","Обери свою вікову групу.","12 років і молодше","13–17 років","18 років і старше","Політика конфіденційності","Не хочу відповідати","Щоб змінити вікову групу, закрий MakeIt і відкрий його знову.")
)
