package fi.vladi.makeit

import kotlin.math.ceil

internal class SheetLayout(val width: Double,val height: Double,val a3:Boolean,val landscape:Boolean=false,val fitOne:Boolean=false) {
 val paperW=if(landscape) (if(a3)420 else 297) else (if(a3)297 else 210)
 val paperH=if(landscape) (if(a3)297 else 210) else (if(a3)420 else 297)
 val usableW=paperW-20
 val usableH=paperH-20
 val stepX=usableW-10
 val stepY=usableH-10
 val columns=1+ceil((width-usableW).coerceAtLeast(0.0)/stepX).toInt()
 val rows=1+ceil((height-usableH).coerceAtLeast(0.0)/stepY).toInt()
 val count=columns*rows
 fun originX(col:Int)=col*stepX
 fun originY(row:Int)=row*stepY
 /** Physical paper placement for points in the model shared by every page. */
 fun pageX(modelX:Float,col:Int)=10f+modelX-originX(col)
 fun pageY(modelY:Float,row:Int)=10f+modelY-originY(row)
}
