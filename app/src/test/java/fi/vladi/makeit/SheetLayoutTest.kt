package fi.vladi.makeit

import org.junit.Assert.*
import org.junit.Test

class SheetLayoutTest {
    @Test fun physicalDimensionsAndOverlapInBothOrientations() {
        for ((a3,landscape,dimensions) in listOf(
            Triple(false,false,210 to 297),Triple(false,true,297 to 210),
            Triple(true,false,297 to 420),Triple(true,true,420 to 297))) {
            val l=SheetLayout(660.0,1220.0,a3,landscape)
            assertEquals(dimensions,l.paperW to l.paperH)
            assertEquals(10,l.usableW-l.stepX)
            assertEquals(10,l.usableH-l.stepY)
            assertTrue(l.originX(l.columns-1)+l.usableW>=660)
            assertTrue(l.originY(l.rows-1)+l.usableH>=1220)
            for (c in 0 until l.columns-1) {
                val modelX=l.originX(c+1)+5f
                assertEquals(15f,l.pageX(modelX,c+1),0.0001f)
                assertEquals(l.pageX(modelX,c),l.pageX(modelX,c+1)+l.stepX,0.0001f)
            }
            for (r in 0 until l.rows-1) {
                val modelY=l.originY(r+1)+5f
                assertEquals(15f,l.pageY(modelY,r+1),0.0001f)
                assertEquals(l.pageY(modelY,r),l.pageY(modelY,r+1)+l.stepY,0.0001f)
            }
        }
    }

    @Test fun edgeOfPrintableAreaDoesNotCreateAnEmptySheet() {
        assertEquals(1,SheetLayout(190.0,277.0,false).count)
        assertEquals(2,SheetLayout(190.001,277.0,false).count)
        assertEquals(2,SheetLayout(190.0,277.001,false).count)
    }
}
