package fi.vladi.makeit
import android.graphics.*
import android.graphics.pdf.PdfDocument
import java.io.OutputStream
import kotlin.math.ceil
import kotlin.math.roundToInt

internal fun exportPattern(bitmap:Bitmap, layout:SheetLayout, output:OutputStream, skipBlank:Boolean=true, lineMm:Float=0.5f, instructions:String=slotJoinGuide("en")) {
 require(layout.count in 1..400)
 val pt=72f/25.4f
 val doc=PdfDocument()
 val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 try {
 val pixels=IntArray(bitmap.width*bitmap.height)
 bitmap.getPixels(pixels,0,bitmap.width,0,0,bitmap.width,bitmap.height)
 for(i in pixels.indices){
 val p=pixels[i]
 pixels[i]=if(Color.alpha(p)>=128 && (Color.red(p)+Color.green(p)+Color.blue(p))/3<180)Color.BLACK else Color.WHITE
 }
 val vector=vectorLines(pixels,bitmap.width,bitmap.height,layout.width.toFloat(),layout.height.toFloat())
 val tiles=(0 until layout.rows).flatMap { row -> (0 until layout.columns).map { col -> row to col } }.filter { (row,col) ->
 if(!skipBlank) true else {
 val left=(col*layout.stepX/layout.width*bitmap.width).toInt().coerceIn(0,bitmap.width)
 val top=(row*layout.stepY/layout.height*bitmap.height).toInt().coerceIn(0,bitmap.height)
 val right=ceil((col*layout.stepX+layout.usableW)/layout.width*bitmap.width).toInt().coerceIn(0,bitmap.width)
 val bottom=ceil((row*layout.stepY+layout.usableH)/layout.height*bitmap.height).toInt().coerceIn(0,bitmap.height)
 (top until bottom).any { y -> (left until right).any { x -> pixels[y*bitmap.width+x] != Color.WHITE } }
 }
 }
 require(tiles.isNotEmpty())
 val tileSet=tiles.toSet()
 // The map and calibration are always on page one, before the printable tiles.
 run {
 val page=doc.startPage(PdfDocument.PageInfo.Builder((layout.paperW*pt).roundToInt(),(layout.paperH*pt).roundToInt(),1).create())
 val c=page.canvas
 c.scale(pt,pt)
 paint.color=Color.BLACK
 paint.style=Paint.Style.FILL
 paint.textSize=6f
 c.drawText("MAKEIT / 1:1",10f,16f,paint)
 paint.textSize=4f
 c.drawText("${layout.width.roundToInt()} × ${layout.height.roundToInt()} mm",10f,24f,paint)
 val gridW=layout.originX(layout.columns-1)+layout.usableW
 val gridH=layout.originY(layout.rows-1)+layout.usableH
 val mapW=(layout.paperW-25f)*.49f
 val mapH=layout.paperH-110f
 val mapScale=minOf(mapW/gridW,mapH/gridH)
 c.save()
 c.translate(10f,32f)
 c.scale(mapScale,mapScale)
 for((i,tile) in tiles.withIndex()){
   val (row,col)=tile
   val x=layout.originX(col).toFloat();val y=layout.originY(row).toFloat()
   paint.style=Paint.Style.STROKE;paint.color=Color.GRAY;paint.strokeWidth=.18f/mapScale
   c.drawRect(x,y,x+layout.usableW,y+layout.usableH,paint)
   paint.style=Paint.Style.FILL;paint.color=Color.BLACK;paint.textSize=3f/mapScale
   c.drawText((i+2).toString(),x+2f/mapScale,y+4f/mapScale,paint)
 }
 paint.style=Paint.Style.STROKE;paint.color=Color.BLACK;paint.strokeWidth=.24f/mapScale
 c.drawPath(vector,paint)
 c.restore()
 val tx=15f+mapW
 val tp=android.text.TextPaint(paint).apply{textSize=3.5f;color=Color.BLACK;style=Paint.Style.FILL}
 val guide="2–${tiles.size+1} / ${if(layout.a3)"A3" else "A4"} / 100%\n\n"+instructions
 val text=android.text.StaticLayout.Builder.obtain(guide,0,guide.length,tp,(layout.paperW-tx-10).toInt()).build()
 c.save();c.translate(tx,32f);text.draw(c);c.restore()
 paint.style=Paint.Style.STROKE;paint.strokeWidth=.2f
 val y=layout.paperH-30f
 c.drawLine(15f,y,115f,y,paint)
 for(x in listOf(15f,115f))c.drawLine(x,y-2f,x,y+2f,paint)
 c.drawRect(140f,y-50f,190f,y,paint)
 paint.style=Paint.Style.FILL;paint.textSize=3.8f
 c.drawText("100 mm / 100%",15f,y+7f,paint)
 c.drawText("50 × 50 mm",140f,y+7f,paint)
 doc.finishPage(page)
 }
 for((i,tile) in tiles.withIndex()) {
 val (row,col)=tile
 val index=i+2
 val page=doc.startPage(PdfDocument.PageInfo.Builder((layout.paperW*pt).roundToInt(),(layout.paperH*pt).roundToInt(),index).create())
 val c=page.canvas
 c.save()
 c.scale(pt,pt)
 c.clipRect(10f,10f,10f+layout.usableW,10f+layout.usableH)
 val x=layout.pageX(0f,col)
 val y=layout.pageY(0f,row)
 c.translate(x,y)
 paint.color=Color.BLACK
 paint.style=Paint.Style.STROKE
 paint.strokeWidth=lineMm
 paint.strokeCap=Paint.Cap.ROUND
 paint.strokeJoin=Paint.Join.ROUND
 c.drawPath(vector,paint)
 c.restore()
 c.save()
 c.scale(pt,pt)
 paint.color=Color.BLACK
 paint.style=Paint.Style.STROKE
 paint.strokeWidth=0.2f
 paint.pathEffect=DashPathEffect(floatArrayOf(1f,2f),0f)
 c.drawRect(10f,10f,10f+layout.usableW,10f+layout.usableH,paint)
 paint.color=Color.GRAY
 paint.pathEffect=DashPathEffect(floatArrayOf(4f,1f,1f,1f),0f)
 if((row to col-1) in tileSet)c.drawLine(10f,10f,10f,10f+layout.usableH,paint)
 if((row-1 to col) in tileSet)c.drawLine(10f,10f,10f+layout.usableW,10f,paint)
 paint.pathEffect=null
 fun cross(x:Float,y:Float){
   c.drawLine(x-2f,y,x+2f,y,paint)
   c.drawLine(x,y-2f,x,y+2f,paint)
 }
 for(y in listOf(35f,10f+layout.usableH-25f)){
   if((row to col-1) in tileSet)cross(15f,y)
   if((row to col+1) in tileSet)cross(15f+layout.stepX,y)
 }
 for(x in listOf(35f,10f+layout.usableW-25f)){
   if((row-1 to col) in tileSet)cross(x,15f)
   if((row+1 to col) in tileSet)cross(x,15f+layout.stepY)
 }
 paint.color=Color.BLACK
 paint.style=Paint.Style.FILL
 paint.textSize=3f
 c.drawText("$index / ${tiles.size+1}   R${row+1} C${col+1}   100%",10f,7f,paint)
 c.restore()
 doc.finishPage(page)
 }
 doc.writeTo(output)
 output.flush()
 } finally { doc.close() }
}
internal fun outlineBitmap(source:Bitmap, threshold:Int):Bitmap {
 val w=source.width; val h=source.height
 val pixels=IntArray(w*h)
 source.getPixels(pixels,0,w,0,0,w,h)
 val rgb=IntArray(pixels.size){i -> val p=pixels[i];val a=Color.alpha(p);fun blend(c:Int)=(c*a+255*(255-a))/255
 Color.rgb(blend(Color.red(p)),blend(Color.green(p)),blend(Color.blue(p))) }
 fun diff(a:Int,b:Int):Int=maxOf(kotlin.math.abs(Color.red(a)-Color.red(b)),kotlin.math.abs(Color.green(a)-Color.green(b)),kotlin.math.abs(Color.blue(a)-Color.blue(b)))
 val strength=IntArray(pixels.size)
 var peak=0
 for(y in 1 until h-1)for(x in 1 until w-1){
 val i=y*w+x
 val e=maxOf(diff(rgb[i-1],rgb[i+1]),diff(rgb[i-w],rgb[i+w]),diff(rgb[i-w-1],rgb[i+w+1]),diff(rgb[i-w+1],rgb[i+w-1]))
 strength[i]=e;peak=maxOf(peak,e)
 }
 val out=IntArray(pixels.size){Color.WHITE}
 val limit=minOf(threshold.coerceAtLeast(4),maxOf(4,peak/3))
 if(peak>=4)for(i in strength.indices)if(strength[i]>=limit)out[i]=Color.BLACK
 return Bitmap.createBitmap(out,w,h,Bitmap.Config.ARGB_8888)
}

internal fun outerOnly(source:Bitmap):Bitmap {
 val w=source.width; val h=source.height
 val p=IntArray(w*h); source.getPixels(p,0,w,0,0,w,h)
 val seen=BooleanArray(p.size); val queue=IntArray(p.size); var head=0; var tail=0
 fun visit(i:Int){if(!seen[i]&&p[i]==Color.WHITE){seen[i]=true;queue[tail++]=i}}
 for(x in 0 until w){visit(x);visit((h-1)*w+x)}
 for(y in 0 until h){visit(y*w);visit(y*w+w-1)}
 while(head<tail){val i=queue[head++];val x=i%w;val y=i/w
 if(x>0)visit(i-1);if(x<w-1)visit(i+1);if(y>0)visit(i-w);if(y<h-1)visit(i+w)}
 val out=IntArray(p.size){i ->
 val x=i%w;val y=i/w
 if(!seen[i]&&(x==0||x==w-1||y==0||y==h-1||seen[i-1]||seen[i+1]||seen[i-w]||seen[i+w]))Color.BLACK else Color.WHITE
 }
 return Bitmap.createBitmap(out,w,h,Bitmap.Config.ARGB_8888)
}
internal fun thicken(source:Bitmap,mm:Float,widthMm:Double,heightMm:Double):Bitmap {
 val w=source.width;val h=source.height
 val p=IntArray(w*h);source.getPixels(p,0,w,0,0,w,h)
 val out=p.copyOf()
 val rx=(mm*w/widthMm/2).toInt().coerceIn(0,32)
 val ry=(mm*h/heightMm/2).toInt().coerceIn(0,32)
 for(y in 0 until h)for(x in 0 until w)if(p[y*w+x]==Color.BLACK)
 for(dy in -ry..ry)for(dx in -rx..rx)if(x+dx in 0 until w&&y+dy in 0 until h)out[(y+dy)*w+x+dx]=Color.BLACK
 return Bitmap.createBitmap(out,w,h,Bitmap.Config.ARGB_8888)
}

private fun vectorLines(p:IntArray,w:Int,h:Int,wm:Float,hm:Float):Path {
 val path=Path()
 val sx=wm/w;val sy=hm/h
 val visited=BooleanArray(p.size)
 fun neighbors(i:Int):List<Int>{
 val x=i%w;val y=i/w
 return buildList{
 for(dy in -1..1)for(dx in -1..1){
 if(dx==0&&dy==0)continue
 if(x+dx !in 0 until w||y+dy !in 0 until h)continue
 val j=i+dy*w+dx
 if(p[j]!=Color.BLACK)continue
 if(dx!=0&&dy!=0&&(p[i+dx]==Color.BLACK||p[i+dy*w]==Color.BLACK))continue
 add(j)
 }
 }
 }
 fun trace(start:Int){
 val points=ArrayList<Int>();var current=start
 while(!visited[current]){
 visited[current]=true;points.add(current)
 val next=neighbors(current).firstOrNull{!visited[it]} ?: break
 current=next
 }
 fun x(i:Int)=(i%w+0.5f)*sx
 fun y(i:Int)=(i/w+0.5f)*sy
 path.moveTo(x(start),y(start))
 if(points.size==1){path.lineTo(x(start)+0.001f,y(start));return}
 for(k in 1 until points.lastIndex){
 val a=points[k];val b=points[k+1]
 path.quadTo(x(a),y(a),(x(a)+x(b))/2,(y(a)+y(b))/2)
 }
 val end=points.last()
 path.lineTo(x(end),y(end))
 if(points.size>3&&start in neighbors(end))path.close()
 }
 for(i in p.indices)if(p[i]==Color.BLACK&&!visited[i]&&neighbors(i).size<=1)trace(i)
 for(i in p.indices)if(p[i]==Color.BLACK&&!visited[i])trace(i)
 return path
}

/** Local color-connected background removal, seeded from the selected rectangle perimeter. */
internal fun isolatePattern(source:Bitmap, left:Float, top:Float, right:Float, bottom:Float, tolerance:Int):Bitmap {
 val w=source.width;val h=source.height
 val p=IntArray(w*h);source.getPixels(p,0,w,0,0,w,h)
 val x0=(left*w).toInt().coerceIn(0,w-1);val x1=(right*w).toInt().coerceIn(x0+1,w)
 val y0=(top*h).toInt().coerceIn(0,h-1);val y1=(bottom*h).toInt().coerceIn(y0+1,h)
 val seen=BooleanArray(p.size);val queue=IntArray(p.size);var head=0;var tail=0
 fun seed(i:Int){if(!seen[i]){seen[i]=true;queue[tail++]=i}}
 fun distance(a:Int,b:Int)=maxOf(kotlin.math.abs(Color.red(a)-Color.red(b)),kotlin.math.abs(Color.green(a)-Color.green(b)),kotlin.math.abs(Color.blue(a)-Color.blue(b)))
 for(x in x0 until x1){seed(y0*w+x);seed((y1-1)*w+x)}
 for(y in y0 until y1){seed(y*w+x0);seed(y*w+x1-1)}
 while(head<tail){
 val i=queue[head++];val x=i%w;val y=i/w
 fun visit(j:Int){if(!seen[j]&&(Color.alpha(p[j])<128||distance(p[i],p[j])<=tolerance))seed(j)}
 if(x>x0)visit(i-1);if(x<x1-1)visit(i+1);if(y>y0)visit(i-w);if(y<y1-1)visit(i+w)
 }
 val out=IntArray(p.size){i->val x=i%w;val y=i/w;if(x !in x0 until x1||y !in y0 until y1||seen[i])Color.TRANSPARENT else p[i]}
 return Bitmap.createBitmap(out,w,h,Bitmap.Config.ARGB_8888)
}
internal fun silhouettePattern(source:Bitmap):Bitmap{
 val w=source.width;val h=source.height;val p=IntArray(w*h);source.getPixels(p,0,w,0,0,w,h)
 fun inside(x:Int,y:Int)=x in 0 until w&&y in 0 until h&&Color.alpha(p[y*w+x])>=128
 val out=IntArray(p.size){i->val x=i%w;val y=i/w;if(inside(x,y)&&(!inside(x-1,y)||!inside(x+1,y)||!inside(x,y-1)||!inside(x,y+1)))Color.BLACK else Color.WHITE}
 return Bitmap.createBitmap(out,w,h,Bitmap.Config.ARGB_8888)
}
