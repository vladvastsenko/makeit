package fi.vladi.makeit
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.io.File

private val slotLabels=mapOf(
"nl" to "3D-sjablonen|Sneeuwpop|Boom|Konijn|Pompoen|Breedte (cm)|Hoogte (cm)|Materiaal (mm)|Speling (mm)|PDF exporteren|Gereed|Fout",
"pt" to "Moldes 3D|Boneco de neve|Árvore|Coelho|Abóbora|Largura (cm)|Altura (cm)|Material (mm)|Folga (mm)|Exportar PDF|Concluído|Erro",
"cs" to "3D šablony|Sněhulák|Strom|Králík|Dýně|Šířka (cm)|Výška (cm)|Materiál (mm)|Vůle (mm)|Exportovat PDF|Hotovo|Chyba",
"sk" to "3D šablóny|Snehuliak|Strom|Králik|Tekvica|Šírka (cm)|Výška (cm)|Materiál (mm)|Vôľa (mm)|Exportovať PDF|Hotovo|Chyba",
"hu" to "3D sablonok|Hóember|Fa|Nyúl|Tök|Szélesség (cm)|Magasság (cm)|Anyag (mm)|Hézag (mm)|PDF exportálása|Kész|Hiba",
"ro" to "Șabloane 3D|Om de zăpadă|Copac|Iepure|Dovleac|Lățime (cm)|Înălțime (cm)|Material (mm)|Joc (mm)|Exportă PDF|Gata|Eroare",
"bg" to "3D шаблони|Снежен човек|Дърво|Заек|Тиква|Ширина (см)|Височина (см)|Материал (мм)|Хлабина (мм)|Експорт на PDF|Готово|Грешка",
"hr" to "3D predlošci|Snjegović|Drvo|Zec|Bundeva|Širina (cm)|Visina (cm)|Materijal (mm)|Zazor (mm)|Izvezi PDF|Gotovo|Pogreška",
"sl" to "3D predloge|Snežak|Drevo|Zajec|Buča|Širina (cm)|Višina (cm)|Material (mm)|Zračnost (mm)|Izvozi PDF|Končano|Napaka",
"el" to "Τρισδιάστατα πρότυπα|Χιονάνθρωπος|Δέντρο|Κουνέλι|Κολοκύθα|Πλάτος (cm)|Ύψος (cm)|Υλικό (mm)|Διάκενο (mm)|Εξαγωγή PDF|Έτοιμο|Σφάλμα",
"uk" to "Об’ємні шаблони|Сніговик|Дерево|Кролик|Гарбуз|Ширина (см)|Висота (см)|Матеріал (мм)|Зазор (мм)|Експорт PDF|Готово|Помилка",
"en" to "3D templates|Snowman|Tree|Rabbit|Pumpkin|Width (cm)|Height (cm)|Material (mm)|Clearance (mm)|Export PDF|Done|Error",
"ru" to "Объёмные фигуры|Снеговик|Ёлка|Заяц|Тыква|Ширина (см)|Высота (см)|Материал (мм)|Допуск (мм)|Экспорт PDF|Готово|Ошибка",
"fi" to "3D-mallit|Lumiukko|Kuusi|Jänis|Kurpitsa|Leveys (cm)|Korkeus (cm)|Materiaali (mm)|Välys (mm)|Vie PDF|Valmis|Virhe",
"et" to "3D-mallid|Lumememm|Kuusk|Jänes|Kõrvits|Laius (cm)|Kõrgus (cm)|Materjal (mm)|Lõtk (mm)|Ekspordi PDF|Valmis|Viga",
"sv" to "3D-mallar|Snögubbe|Gran|Kanin|Pumpa|Bredd (cm)|Höjd (cm)|Material (mm)|Spel (mm)|Exportera PDF|Klart|Fel",
"de" to "3D-Vorlagen|Schneemann|Tannenbaum|Hase|Kürbis|Breite (cm)|Höhe (cm)|Material (mm)|Spiel (mm)|PDF exportieren|Fertig|Fehler",
"fr" to "Modèles 3D|Bonhomme de neige|Sapin|Lapin|Citrouille|Largeur (cm)|Hauteur (cm)|Matériau (mm)|Jeu (mm)|Exporter PDF|Terminé|Erreur",
"pl" to "Szablony 3D|Bałwan|Choinka|Królik|Dynia|Szerokość (cm)|Wysokość (cm)|Materiał (mm)|Luz (mm)|Eksport PDF|Gotowe|Błąd",
"es" to "Plantillas 3D|Muñeco de nieve|Árbol|Conejo|Calabaza|Ancho (cm)|Alto (cm)|Material (mm)|Holgura (mm)|Exportar PDF|Listo|Error",
"it" to "Modelli 3D|Pupazzo di neve|Albero|Coniglio|Zucca|Larghezza (cm)|Altezza (cm)|Materiale (mm)|Gioco (mm)|Esporta PDF|Fatto|Errore",
"lv" to "3D veidnes|Sniegavīrs|Egle|Zaķis|Ķirbis|Platums (cm)|Augstums (cm)|Materiāls (mm)|Atstarpe (mm)|Eksportēt PDF|Gatavs|Kļūda",
"lt" to "3D šablonai|Sniego senis|Eglė|Kiškis|Moliūgas|Plotis (cm)|Aukštis (cm)|Medžiaga (mm)|Tarpas (mm)|Eksportuoti PDF|Atlikta|Klaida",
"nb" to "3D-maler|Snømann|Juletre|Kanin|Gresskar|Bredde (cm)|Høyde (cm)|Materiale (mm)|Klaring (mm)|Eksporter PDF|Ferdig|Feil",
"da" to "3D-skabeloner|Snemand|Juletræ|Kanin|Græskar|Bredde (cm)|Højde (cm)|Materiale (mm)|Spillerum (mm)|Eksportér PDF|Færdig|Fejl")
private fun slotOwnLabel(lang:String)=mapOf("nl" to "Eigen afbeelding",
"pt" to "Imagem própria",
"cs" to "Vlastní obrázek",
"sk" to "Vlastný obrázok",
"hu" to "Saját kép",
"ro" to "Imagine proprie",
"bg" to "Собствено изображение",
"hr" to "Vlastita slika",
"sl" to "Lastna slika",
"el" to "Δική σας εικόνα",
"uk" to "Власне зображення",
"en" to "Own image","ru" to "Своё изображение","fi" to "Oma kuva","et" to "Oma pilt","sv" to "Egen bild","de" to "Eigenes Bild","fr" to "Image personnelle","pl" to "Własny obraz","es" to "Imagen propia","it" to "Immagine personale","lv" to "Savs attēls","lt" to "Savas vaizdas","nb" to "Eget bilde","da" to "Eget billede").let{it[lang]?:it.getValue("en")}
private fun slotText(lang:String)=(slotLabels[lang]?:slotLabels.getValue("en")).split('|')
private fun slotPreview(id:Int,w:Float,h:Float,gap:Float,top:Boolean,custom:android.graphics.Path?=null):Bitmap{
 val b=Bitmap.createBitmap(320,360,Bitmap.Config.ARGB_8888);val c=Canvas(b);c.drawColor(android.graphics.Color.WHITE)
 val scale=minOf(300f/w,340f/h);c.translate((320-w*scale)/2,(360-h*scale)/2);c.scale(scale,scale)
 val p=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=0xffd7bb91.toInt()}
 val path=slotPart(id,w,h,gap,top,custom);c.drawPath(path,p);p.color=android.graphics.Color.BLACK;p.style=Paint.Style.STROKE;p.strokeWidth=1f/scale;c.drawPath(path,p);return b
}
@Composable internal fun SlotIdeas(lang:String,onOpen:(Int)->Unit){
 val t=slotText(lang);Text(t[0],style=MaterialTheme.typography.titleLarge)
 for(row in (0..3).chunked(2))Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 for(id in row){val b=remember(id){slotPreview(id,200f,300f,6f,false)}
 Card(onClick={onOpen(id)},modifier=Modifier.weight(1f)){Image(b.asImageBitmap(),t[id+1],Modifier.fillMaxWidth().aspectRatio(.89f));Text(t[id+1],Modifier.padding(8.dp))}}
 }
 OutlinedButton(onClick={onOpen(4)},modifier=Modifier.fillMaxWidth()){MakeitActionLabel("🖼️",slotOwnLabel(lang))}
}
private val slotInstructions=mapOf("nl" to "Druk af op 100%. Controleer het vierkant van 50 mm. Voeg de vellen samen, snijd delen A en B uit en schuif de sleuven onder 90° in elkaar. Test de sleuf eerst op restmateriaal.",
"pt" to "Imprima a 100%. Verifique o quadrado de 50 mm. Una as folhas, recorte as peças A e B e encaixe as ranhuras a 90°. Teste primeiro num retalho.",
"cs" to "Tiskněte na 100 %. Zkontrolujte čtverec 50 mm. Spojte listy, vyřízněte díly A a B a zasuňte drážky do sebe pod úhlem 90°. Drážku nejprve vyzkoušejte na odřezku.",
"sk" to "Tlačte na 100 %. Skontrolujte štvorec 50 mm. Spojte listy, vyrežte diely A a B a zasuňte drážky do seba pod uhlom 90°. Drážku najprv vyskúšajte na odrezku.",
"hu" to "Nyomtasson 100%-os méretben. Ellenőrizze az 50 mm-es négyzetet. Illessze össze a lapokat, vágja ki az A és B alkatrészt, majd csúsztassa egymásba a réseket 90°-ban. Először hulladékdarabon próbálja ki.",
"ro" to "Imprimați la 100%. Verificați pătratul de 50 mm. Uniți foile, decupați piesele A și B și îmbinați fantele la 90°. Testați fanta pe o bucată de material.",
"bg" to "Печатайте на 100%. Проверете квадрата от 50 мм. Съединете листовете, изрежете частите A и B и съединете прорезите под 90°. Първо изпробвайте прореза върху остатък от материала.",
"hr" to "Ispisujte na 100 %. Provjerite kvadrat od 50 mm. Spojite listove, izrežite dijelove A i B i spojite utore pod 90°. Prvo isprobajte utor na ostatku materijala.",
"sl" to "Tiskajte v 100 % velikosti. Preverite kvadrat 50 mm. Združite liste, izrežite dela A in B ter vstavite zarezi pod kotom 90°. Zarezo najprej preizkusite na odpadnem kosu.",
"el" to "Εκτυπώστε στο 100%. Ελέγξτε το τετράγωνο των 50 mm. Ενώστε τα φύλλα, κόψτε τα μέρη A και B και συνδέστε τις εγκοπές υπό γωνία 90°. Δοκιμάστε πρώτα σε ένα περισσευούμενο κομμάτι.",
"uk" to "Друкуйте в масштабі 100%. Перевірте квадрат 50 мм. З’єднайте аркуші, виріжте деталі A і B та з’єднайте пази під кутом 90°. Спочатку перевірте паз на обрізку матеріалу.",
"en" to "Print at 100%. Check the 50 mm square. Join the sheets, cut parts A and B and slide the slots together at 90°. Test the slot on scrap first.",
"ru" to "Печатайте в масштабе 100%. Проверьте квадрат 50 мм. Совместите листы, вырежьте детали A и B и соедините пазы под углом 90°. Сначала проверьте паз на обрезке.",
"fi" to "Tulosta 100 % koossa. Tarkista 50 mm neliö. Yhdistä arkit, leikkaa osat A ja B ja liitä urat 90° kulmassa. Testaa ura ensin hukkapalalla.",
"et" to "Prindi 100% mõõtkavas. Kontrolli 50 mm ruutu. Ühenda lehed, lõika osad A ja B ning ühenda pilud 90° nurga all. Katseta pilu esmalt jäägil.",
"sv" to "Skriv ut i 100 %. Kontrollera 50 mm-rutan. Foga arken, skär ut A och B och sammanfoga spåren i 90°. Prova först på en spillbit.",
"de" to "Drucke bei 100 %. Prüfe das 50-mm-Quadrat. Verbinde die Blätter, schneide A und B aus und stecke sie im 90°-Winkel zusammen. Teste den Schlitz am Reststück.",
"fr" to "Imprimez à 100 %. Vérifiez le carré de 50 mm. Assemblez les feuilles, découpez A et B et emboîtez les fentes à 90°. Testez sur une chute.",
"pl" to "Drukuj w skali 100%. Sprawdź kwadrat 50 mm. Połącz arkusze, wytnij A i B i złącz szczeliny pod kątem 90°. Najpierw wykonaj próbę na odpadzie.",
"es" to "Imprime al 100 %. Comprueba el cuadrado de 50 mm. Une las hojas, corta A y B y encaja las ranuras a 90°. Prueba primero en un recorte.",
"it" to "Stampa al 100%. Verifica il quadrato da 50 mm. Unisci i fogli, ritaglia A e B e incastra le fessure a 90°. Prova prima su uno scarto.",
"lv" to "Drukā 100% mērogā. Pārbaudi 50 mm kvadrātu. Savieno lapas, izgriez A un B un savieno rievas 90° leņķī. Vispirms pārbaudi uz atgriezuma.",
"lt" to "Spausdinkite 100% masteliu. Patikrinkite 50 mm kvadratą. Sujunkite lapus, išpjaukite A ir B ir sujunkite įpjovas 90° kampu. Pirmiausia išbandykite ant atraižos.",
"nb" to "Skriv ut i 100 %. Kontroller 50 mm-ruten. Sett sammen arkene, skjær ut A og B og sett sporene sammen i 90°. Test først på en restbit.",
"da" to "Udskriv i 100 %. Kontrollér 50 mm-firkanten. Saml arkene, skær A og B ud og saml slidserne i 90°. Test først på et reststykke.")
@Composable internal fun SlotEditor(lang:String,id:Int,project:org.json.JSONObject?=null,projectId:String?=null,onCompleted:()->Unit={}){
 val t=slotText(lang);val figureName=if(id==4)slotOwnLabel(lang) else t[id+1];val context=LocalContext.current;val scope=rememberCoroutineScope()
 var width by remember(id){mutableStateOf(project?.optString("width","30")?:"30")};var height by remember(id){mutableStateOf(project?.optString("height","60")?:"60")}
 var thickness by remember{mutableStateOf(project?.optString("thickness","6")?:"6")};var tolerance by remember{mutableStateOf(project?.optString("tolerance","0.2")?:"0.2")}
 var a3 by remember{mutableStateOf(project?.optBoolean("a3")?:false)};var busy by remember{mutableStateOf(false)};var status by remember{mutableStateOf("")};var pending by remember{mutableStateOf<File?>(null)}
 var showPdf by remember{mutableStateOf(false)}
 val saver=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")){uri->val f=pending;pending=null;scope.launch{try{if(uri!=null&&f!=null){withContext(Dispatchers.IO){context.contentResolver.openOutputStream(uri)?.use{out->f.inputStream().use{it.copyTo(out)}}?:error("output")};status=t[10]}else if(uri!=null){status=t[11]}}catch(e:Exception){status=t[11]}finally{f?.delete();busy=false}}}
 var mask by remember{mutableStateOf<Bitmap?>(null)}
 var restoring by remember{mutableStateOf(projectId!=null)}
 LaunchedEffect(projectId){try{if(projectId!=null){mask=withContext(Dispatchers.IO){creativeImage(File(creativeRoot(context),projectId),"isolated.png")};if(project?.optBoolean("custom")==true&&mask==null)status=t[11]}}catch(e:Exception){status=t[11]}finally{restoring=false}}
 val custom=remember(mask){mask?.let{runCatching{slotMaskPath(it)}.getOrNull()}}
 val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null){busy=true;scope.launch{try{mask=withContext(Dispatchers.IO){val o=android.graphics.BitmapFactory.Options().apply{inJustDecodeBounds=true};context.contentResolver.openInputStream(uri)?.use{android.graphics.BitmapFactory.decodeStream(it,null,o)};var sample=1;while(maxOf(o.outWidth,o.outHeight)/sample>1024)sample*=2;val b=context.contentResolver.openInputStream(uri)?.use{android.graphics.BitmapFactory.decodeStream(it,null,android.graphics.BitmapFactory.Options().apply{inSampleSize=sample})}?:error("image");smartSelection(b,.01f,.01f,.99f,.99f,30)};status=if(mask?.let{runCatching{slotMaskPath(it)}.isSuccess}==true)t[10] else t[11]}catch(e:Exception){status=t[11]}finally{busy=false}}}}
 Button(enabled=!busy,onClick={picker.launch("image/*")}){MakeitActionLabel("🖼️",slotOwnLabel(lang))}
 if(mask!=null&&project?.optBoolean("custom")!=true)OutlinedButton(onClick={mask=null},enabled=!busy){Text("×",style=MaterialTheme.typography.headlineSmall)}
 Text(figureName,style=MaterialTheme.typography.titleLarge)
 Card{Text(slotGuide(lang),Modifier.padding(12.dp))}
 OutlinedTextField(width,{width=it},label={Text(t[5])},enabled=!busy)
 OutlinedTextField(height,{height=it},label={Text(t[6])},enabled=!busy)
 OutlinedTextField(thickness,{thickness=it},label={Text(t[7])},enabled=!busy)
 OutlinedTextField(tolerance,{tolerance=it},label={Text(t[8])},enabled=!busy)
 Row{FilterChip(!a3,{a3=false},{Text("A4")});FilterChip(a3,{a3=true},{Text("A3")})}
 fun number(s:String)=s.replace(',','.').toFloatOrNull()
 val w=(number(width)?:0f)*10;val h=(number(height)?:0f)*10;val gap=(number(thickness)?:0f)+(number(tolerance)?:0f)
 val valid=(id!=4||custom!=null)&&!restoring&&(project?.optBoolean("custom")!=true||mask!=null)&&(mask==null||custom!=null)&&number(tolerance)!=null&&w in 30f..5000f&&h in 30f..5000f&&gap in .5f..minOf(w*.08f,h*.08f)&&(number(thickness)?:0f)>0f
 val geometryOk=remember(id,w,h,gap,custom,valid){valid&&runCatching{(0..1).all{slotConnected(slotPart(id,w,h,gap,it==1,custom),w,h)}}.getOrDefault(false)}
 if(valid&&!geometryOk)Text(t[11])
 if(geometryOk){
 val layout=SheetLayout(w.toDouble(),h.toDouble(),a3)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){for(part in 0..1){val b=remember(id,w,h,gap,part,custom){slotPreview(id,w,h,gap,part==1,custom)};Column(Modifier.weight(1f)){Text(if(part==0)"A" else "B");Image(b.asImageBitmap(),null,Modifier.fillMaxWidth().aspectRatio(.89f))}}}
 val saveText=mapOf("nl" to "Project opslaan",
"pt" to "Guardar projeto",
"cs" to "Uložit projekt",
"sk" to "Uložiť projekt",
"hu" to "Projekt mentése",
"ro" to "Salvează proiectul",
"bg" to "Запази проекта",
"hr" to "Spremi projekt",
"sl" to "Shrani projekt",
"el" to "Αποθήκευση έργου",
"uk" to "Зберегти проєкт",
"en" to "Save project","ru" to "Сохранить проект","fi" to "Tallenna projekti","et" to "Salvesta projekt","sv" to "Spara projekt","de" to "Projekt speichern","fr" to "Enregistrer le projet","pl" to "Zapisz projekt","es" to "Guardar proyecto","it" to "Salva progetto","lv" to "Saglabāt projektu","lt" to "Išsaugoti projektą","nb" to "Lagre prosjekt","da" to "Gem projekt").let{it[lang]?:it.getValue("en")}
 var name by remember{mutableStateOf(project?.optString("name")?:figureName)}
 OutlinedTextField(name,{name=it},label={MakeitActionLabel("💾",saveText)},enabled=!busy)
 Button(enabled=!busy,onClick={val j=org.json.JSONObject().put("name",name.ifBlank{figureName}).put("slotId",id).put("custom",mask!=null).put("width",width).put("height",height).put("thickness",thickness).put("tolerance",tolerance).put("a3",a3);busy=true;scope.launch{try{withContext(Dispatchers.IO){creativeSave(context,slotPreview(id,w,h,gap,false,custom),mask,j)};status=t[10];onCompleted()}catch(e:Exception){status=t[11]}finally{busy=false}}}){MakeitActionLabel("💾",saveText)}
 val pageCount=remember(id,w,h,gap,custom,a3){if(layout.count in 1..200)slotTiles(layout,slotOutline(id,w,h,gap,custom),gap).size+1 else layout.count+1}
 Text("PDF: $pageCount")
 Button(enabled=!busy&&layout.count in 1..200,onClick={busy=true;scope.launch{var temp:File?=null;try{val f=withContext(Dispatchers.IO){File.createTempFile("slots-",".pdf",context.cacheDir).also{temp=it;it.outputStream().use{out->exportSlots(id,layout,gap,out,custom,slotGuide(lang)+"\n\n"+slotJoinGuide(lang))}}};pending=f;showPdf=true;busy=false}catch(e:Exception){temp?.delete();busy=false;status=t[11]}}}){MakeitActionLabel("🖨️",t[9])}
 }
 if(showPdf&&pending!=null)SlotPdfPreview(pending!!,lang,onCancel={showPdf=false;pending?.delete();pending=null;busy=false},onSave={showPdf=false;busy=true;try{saver.launch("makeit-3d.pdf")}catch(e:Exception){pending?.delete();pending=null;busy=false;status=t[11]}})
 if(busy)CircularProgressIndicator()
 if(status.isNotEmpty())Text(status)
}

private fun slotGuide(lang:String)=mapOf("nl" to "Trek dezelfde contour tweemaal over. A: snijd alleen de onderste gestippelde sleuf. B: alleen de bovenste. Snijd niet beide sleuven in één deel.",
"pt" to "Trace o mesmo contorno duas vezes. A: corte apenas a ranhura tracejada inferior. B: apenas a superior. Não corte ambas numa só peça.",
"cs" to "Obkreslete stejný obrys dvakrát. A: vyřízněte pouze spodní přerušovanou drážku. B: pouze horní. Nevyřezávejte obě drážky v jednom dílu.",
"sk" to "Obkreslite rovnaký obrys dvakrát. A: vyrežte iba spodnú prerušovanú drážku. B: iba hornú. Nevyrezávajte obe drážky v jednom diele.",
"hu" to "Rajzolja át ugyanazt a kontúrt kétszer. A: csak az alsó szaggatott rést vágja ki. B: csak a felsőt. Ne vágja ki mindkét rést egy darabon.",
"ro" to "Trasați același contur de două ori. A: decupați doar fanta inferioară punctată. B: doar cea superioară. Nu decupați ambele fante în aceeași piesă.",
"bg" to "Очертайте един и същ контур два пъти. A: изрежете само долния пунктирен прорез. B: само горния. Не изрязвайте двата прореза в една част.",
"hr" to "Ocrtajte istu konturu dva puta. A: izrežite samo donji isprekidani utor. B: samo gornji. Nemojte izrezati oba utora u istom dijelu.",
"sl" to "Dvakrat prerišite isti obris. A: izrežite samo spodnjo črtkano zarezo. B: samo zgornjo. Ne izrežite obeh zarez v istem delu.",
"el" to "Σχεδιάστε το ίδιο περίγραμμα δύο φορές. A: κόψτε μόνο την κάτω διακεκομμένη εγκοπή. B: μόνο την πάνω. Μην κόψετε και τις δύο εγκοπές στο ίδιο μέρος.",
"uk" to "Обведіть той самий контур двічі. A: виріжте лише нижній пунктирний паз. B: лише верхній. Не вирізайте обидва пази в одній деталі.",
"en" to "Trace the same outline twice. A: cut only the bottom dashed slot. B: cut only the top dashed slot. Do not cut both slots in one part.",
"ru" to "Перенесите один контур дважды. A: вырежьте только нижний паз по пунктиру. B: только верхний. Не вырезайте оба паза в одной детали.",
"fi" to "Piirrä sama ääriviiva kahdesti. A: leikkaa vain alempi katkoviivaura. B: vain ylempi. Älä leikkaa molempia uria samaan osaan.",
"et" to "Kanna sama kontuur üle kaks korda. A: lõika ainult alumine katkendjoonega pilu. B: ainult ülemine. Ära lõika mõlemat pilu samasse detaili.",
"sv" to "Rita av konturen två gånger. A: skär bara det nedre streckade spåret. B: bara det övre. Skär inte båda i samma del.",
"de" to "Übertrage die Kontur zweimal. A: nur den unteren gestrichelten Schlitz ausschneiden. B: nur den oberen. Nie beide Schlitze in einem Teil.",
"fr" to "Reportez le contour deux fois. A : découpez uniquement la fente inférieure en pointillés. B : uniquement la supérieure. Ne découpez pas les deux sur une pièce.",
"pl" to "Odrysuj kontur dwa razy. A: wytnij tylko dolną szczelinę przerywaną. B: tylko górną. Nie wycinaj obu w jednej części.",
"es" to "Calca el contorno dos veces. A: corta solo la ranura inferior discontinua. B: solo la superior. No cortes ambas en una pieza.",
"it" to "Ricalca il contorno due volte. A: taglia solo la fessura inferiore tratteggiata. B: solo quella superiore. Non tagliare entrambe nello stesso pezzo.",
"lv" to "Pārnes kontūru divreiz. A: izgriez tikai apakšējo pārtraukto rievu. B: tikai augšējo. Neizgriez abas vienā detaļā.",
"lt" to "Perkelkite kontūrą du kartus. A: išpjaukite tik apatinę punktyrinę įpjovą. B: tik viršutinę. Nepjaukite abiejų vienoje detalėje.",
"nb" to "Tegn av omrisset to ganger. A: skjær bare det nedre stiplede sporet. B: bare det øvre. Ikke skjær begge i samme del.",
"da" to "Tegn omridset af to gange. A: skær kun den nederste stiplede slids. B: kun den øverste. Skær ikke begge i samme del.").let{(it[lang]?:it.getValue("en"))+"\n\n"+(slotInstructions[lang]?:slotInstructions.getValue("en"))}

internal fun slotJoinGuide(lang:String)=mapOf(
"nl" to "Overlap 10 mm. Snijd de linker-/bovenmarge langs de streep-stippellijn af. Lijn de kruisjes (+) uit en volg het genummerde schema.",
"pt" to "Sobreposição de 10 mm. Apare a margem esquerda/superior pela linha de traço e ponto. Alinhe as cruzes (+) e siga o esquema numerado.",
"cs" to "Překrytí 10 mm. Ořízněte levý/horní okraj podle čerchovaných čar. Srovnejte křížky (+) a postupujte podle číslovaného plánu.",
"sk" to "Prekrytie 10 mm. Orežte ľavý/horný okraj podľa bodkočiarkovaných čiar. Zarovnajte krížiky (+) a postupujte podľa číslovaného plánu.",
"hu" to "10 mm átfedés. Vágja le a bal/felső margót a pontvonal mentén. Igazítsa össze a kereszteket (+), és kövesse a számozott ábrát.",
"ro" to "Suprapunere de 10 mm. Tăiați marginea stângă/superioară pe liniile punct-linie. Aliniați crucile (+) și urmați schema numerotată.",
"bg" to "Застъпване 10 мм. Изрежете лявото/горното поле по щрихпунктирните линии. Подравнете кръстчетата (+) и следвайте номерираната схема.",
"hr" to "Preklop 10 mm. Odrežite lijevi/gornji rub po crta-točka linijama. Poravnajte križiće (+) i slijedite numerirani plan.",
"sl" to "Prekrivanje 10 mm. Odrežite levi/zgornji rob po črtkano-pikčastih črtah. Poravnajte križce (+) in sledite oštevilčenemu načrtu.",
"el" to "Επικάλυψη 10 mm. Κόψτε το αριστερό/πάνω περιθώριο στις γραμμές παύλας-τελείας. Ευθυγραμμίστε τους σταυρούς (+) και ακολουθήστε το αριθμημένο σχέδιο.",
"uk" to "Нахлест 10 мм. Обріжте ліве/верхнє поле за штрихпунктирними лініями. Сумістіть хрестики (+) та дотримуйтесь пронумерованої схеми.",
"en" to "Overlap 10 mm. Trim the left/top paper margin on dash-dot lines. Match the crosses (+) and follow the numbered map.",
"ru" to "Нахлёст 10 мм. Обрежьте левое/верхнее поле по штрихпунктиру. Совместите крестики (+) по схеме листов.",
"fi" to "Limitys 10 mm. Leikkaa vasen/yläreuna pistekatkoviivaa pitkin. Kohdista ristit (+) numerokartan mukaan.",
"et" to "Ülekate 10 mm. Lõika vasak/ülemine serv kriipspunktjoonelt. Ühita ristid (+) numbriskeemi järgi.",
"sv" to "Överlapp 10 mm. Klipp vänster/övre marginal längs streckpunktlinjen. Passa ihop korsen (+) enligt kartan.",
"de" to "10 mm Überlappung. Linken/oberen Rand an der Strichpunktlinie abschneiden. Kreuze (+) nach Plan ausrichten.",
"fr" to "Chevauchement 10 mm. Coupez la marge gauche/haute sur le trait mixte. Alignez les croix (+) selon le plan.",
"pl" to "Zakład 10 mm. Odetnij lewy/górny margines wzdłuż linii kreska-kropka. Dopasuj krzyżyki (+) według schematu.",
"es" to "Solape 10 mm. Recorte el margen izquierdo/superior por la línea de trazo y punto. Alinee las cruces (+) según el mapa.",
"it" to "Sovrapposizione 10 mm. Taglia il margine sinistro/superiore sulla linea tratto-punto. Allinea le croci (+) secondo lo schema.",
"lv" to "Pārlaidums 10 mm. Nogriez kreiso/augšējo malu pa svītrpunktu līniju. Savieto krustiņus (+) pēc shēmas.",
"lt" to "Užlaida 10 mm. Nukirpk kairįjį/viršutinį kraštą pagal brūkšnio ir taško liniją. Sutapdink kryželius (+) pagal schemą.",
"nb" to "Overlapp 10 mm. Klipp venstre/øvre marg langs strekpunktlinjen. Juster kryssene (+) etter kartet.",
"da" to "Overlap 10 mm. Klip venstre/øverste margen langs stregpunktlinjen. Juster krydserne (+) efter kortet."
).let{it[lang]?:it.getValue("en")}
