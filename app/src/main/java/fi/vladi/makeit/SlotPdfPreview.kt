package fi.vladi.makeit
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable internal fun SlotPdfPreview(file:File,lang:String,onCancel:()->Unit,onSave:()->Unit){
 val labels=(mapOf("nl" to "PDF-voorbeeld|PDF opslaan|Terug|Fout",
"pt" to "Pré-visualização do PDF|Guardar PDF|Voltar|Erro",
"cs" to "Náhled PDF|Uložit PDF|Zpět|Chyba",
"sk" to "Náhľad PDF|Uložiť PDF|Späť|Chyba",
"hu" to "PDF-előnézet|PDF mentése|Vissza|Hiba",
"ro" to "Previzualizare PDF|Salvează PDF|Înapoi|Eroare",
"bg" to "Преглед на PDF|Запази PDF|Назад|Грешка",
"hr" to "Pregled PDF-a|Spremi PDF|Natrag|Pogreška",
"sl" to "Predogled PDF|Shrani PDF|Nazaj|Napaka",
"el" to "Προεπισκόπηση PDF|Αποθήκευση PDF|Πίσω|Σφάλμα",
"uk" to "Попередній перегляд PDF|Зберегти PDF|Назад|Помилка",
"en" to "PDF preview|Save PDF|Back|Error","ru" to "Предпросмотр PDF|Сохранить PDF|Назад|Ошибка","fi" to "PDF-esikatselu|Tallenna PDF|Takaisin|Virhe","et" to "PDF eelvaade|Salvesta PDF|Tagasi|Viga","sv" to "PDF-förhandsvisning|Spara PDF|Tillbaka|Fel","de" to "PDF-Vorschau|PDF speichern|Zurück|Fehler","fr" to "Aperçu PDF|Enregistrer PDF|Retour|Erreur","pl" to "Podgląd PDF|Zapisz PDF|Wstecz|Błąd","es" to "Vista previa PDF|Guardar PDF|Volver|Error","it" to "Anteprima PDF|Salva PDF|Indietro|Errore","lv" to "PDF priekšskatījums|Saglabāt PDF|Atpakaļ|Kļūda","lt" to "PDF peržiūra|Išsaugoti PDF|Atgal|Klaida","nb" to "PDF-forhåndsvisning|Lagre PDF|Tilbake|Feil","da" to "PDF-forhåndsvisning|Gem PDF|Tilbage|Fejl")[lang] ?: "PDF preview|Save PDF|Back|Error").split('|')
 var index by remember(file){mutableStateOf(0)}
 var count by remember(file){mutableStateOf(0)}
 var bitmap by remember(file){mutableStateOf<Bitmap?>(null)}
 var failed by remember(file){mutableStateOf(false)}
 LaunchedEffect(file,index){
 bitmap=null;failed=false
 try{
 val result=withContext(Dispatchers.IO){
 ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY).use{fd->
 PdfRenderer(fd).use{renderer->
 renderer.openPage(index).use{page->
 val scale=1400f/maxOf(page.width,page.height)
 val b=Bitmap.createBitmap((page.width*scale).toInt().coerceAtLeast(1),(page.height*scale).toInt().coerceAtLeast(1),Bitmap.Config.ARGB_8888)
 b.eraseColor(android.graphics.Color.WHITE)
 page.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
 renderer.pageCount to b
 }
 }
 }
 }
 count=result.first;bitmap=result.second
 }catch(e:kotlinx.coroutines.CancellationException){throw e}catch(e:Exception){failed=true}
 }
 Dialog(onDismissRequest=onCancel,properties=DialogProperties(usePlatformDefaultWidth=false)){
 Surface(Modifier.fillMaxSize()){
 Column(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Text(labels[0],style=MaterialTheme.typography.titleLarge)
 Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=androidx.compose.ui.Alignment.Center){
 if(failed)Text(labels[3]) else if(bitmap==null)CircularProgressIndicator() else Image(bitmap!!.asImageBitmap(),"${index+1} / $count",Modifier.fillMaxSize())
 }
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
 OutlinedButton(onClick={index--},enabled=index>0){Text("◀")}
 Text("${index+1} / $count")
 OutlinedButton(onClick={index++},enabled=index+1<count){Text("▶")}
 }
 Button(onClick=onSave,enabled=bitmap!=null&&!failed,modifier=Modifier.fillMaxWidth()){MakeitActionLabel("💾",labels[1])}
 OutlinedButton(onClick=onCancel,modifier=Modifier.fillMaxWidth()){Text(labels[2])}
 }
 }
 }
}
