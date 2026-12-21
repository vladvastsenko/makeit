package fi.vladi.makeit
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val modes=mapOf(
"nl" to "Snijsjabloon|Schilderen op nummer|Afdrukken op ware grootte",
"pt" to "Molde de corte|Pintura por números|Impressão em tamanho real",
"cs" to "Šablona pro vyřezávání|Malování podle čísel|Tisk ve skutečné velikosti",
"sk" to "Šablóna na vyrezávanie|Maľovanie podľa čísel|Tlač v skutočnej veľkosti",
"hu" to "Kivágósablon|Festés számok szerint|Életnagyságú nyomtatás",
"ro" to "Șablon de decupare|Pictură pe numere|Imprimare la dimensiune reală",
"bg" to "Шаблон за изрязване|Рисуване по номера|Печат в реален размер",
"hr" to "Predložak za rezanje|Slikanje po brojevima|Ispis u stvarnoj veličini",
"sl" to "Predloga za izrezovanje|Slikanje po številkah|Tisk v dejanski velikosti",
"el" to "Πρότυπο κοπής|Ζωγραφική με αριθμούς|Εκτύπωση σε φυσικό μέγεθος",
"uk" to "Шаблон для вирізання|Розфарбовування за номерами|Друк у натуральну величину",
"en" to "Cutting template|Paint by numbers|Full-size printing",
"fi" to "Leikkausmalli|Maalaus numeroiden mukaan|Täysikokoinen tulostus",
"et" to "Lõikemall|Numbrite järgi värvimine|Täissuuruses printimine",
"ru" to "Шаблон для вырезания|Раскраска по номерам|Полноразмерная печать",
"sv" to "Skärmall|Måla efter nummer|Utskrift i full storlek",
"de" to "Schneidevorlage|Malen nach Zahlen|Druck in Originalgröße",
"fr" to "Gabarit de découpe|Peinture par numéros|Impression grandeur réelle",
"pl" to "Szablon do wycinania|Malowanie po numerach|Druk w pełnym rozmiarze",
"es" to "Plantilla de corte|Pintar por números|Impresión a tamaño real",
"it" to "Sagoma da ritagliare|Dipingere con i numeri|Stampa a grandezza naturale",
"lv" to "Griešanas veidne|Krāsošana pēc numuriem|Drukāšana pilnā izmērā",
"lt" to "Pjovimo šablonas|Spalvinimas pagal skaičius|Viso dydžio spausdinimas",
"nb" to "Skjæremal|Maling etter tall|Utskrift i full størrelse",
"da" to "Skæreskabelon|Mal efter tal|Udskrivning i fuld størrelse")
@Composable
internal fun CreateModeMenu(lang:String,comingSoon:String,slotTitle:String?=null,onSelect:(Int)->Unit){
 val titles=(modes[lang]?:modes.getValue("en")).split('|')+listOfNotNull(slotTitle)
 titles.forEachIndexed { i,title ->
  Card(onClick={onSelect(i)},modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=listOf(androidx.compose.ui.graphics.Color(0xFFFFD9B8),androidx.compose.ui.graphics.Color(0xFFD8E7DC),androidx.compose.ui.graphics.Color(0xFFDCE4F4),androidx.compose.ui.graphics.Color(0xFFF6DDBD))[i]),shape=androidx.compose.foundation.shape.RoundedCornerShape(24.dp)){
   Row(Modifier.fillMaxWidth().heightIn(min=100.dp).padding(20.dp),horizontalArrangement=Arrangement.spacedBy(20.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
    if(i==3) androidx.compose.foundation.Canvas(Modifier.size(56.dp)){
 val w=size.width;val h=size.height;val p=androidx.compose.ui.graphics.Path().apply{moveTo(w*.5f,h*.05f);lineTo(w*.95f,h*.28f);lineTo(w*.95f,h*.75f);lineTo(w*.5f,h*.98f);lineTo(w*.05f,h*.75f);lineTo(w*.05f,h*.28f);close();moveTo(w*.05f,h*.28f);lineTo(w*.5f,h*.52f);lineTo(w*.95f,h*.28f);moveTo(w*.5f,h*.52f);lineTo(w*.5f,h*.98f)}
 drawPath(p,androidx.compose.ui.graphics.Color(0xFF243B35),style=androidx.compose.ui.graphics.drawscope.Stroke(width=2.dp.toPx()))
 }else Text(listOf("✂️","🎨","🖨️")[i],fontSize=48.sp)
    Text(title,modifier=Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
   }
  }
 }
}
