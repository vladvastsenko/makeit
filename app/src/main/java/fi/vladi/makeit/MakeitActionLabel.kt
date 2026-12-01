package fi.vladi.makeit
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun MakeitActionLabel(symbol:String,label:String){
 Row(modifier=Modifier.heightIn(min=36.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
  Text(symbol,fontSize=24.sp,modifier=Modifier.clearAndSetSemantics{})
  Text(label,modifier=Modifier.weight(1f,fill=false))
 }
}
