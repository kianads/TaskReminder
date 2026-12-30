
package com.example.taskreminder.ui
import android.app.AlertDialog
import android.content.Context
import android.widget.NumberPicker
import com.example.taskreminder.util.Jalali
object DatePickerHelper {
 fun pick(c:Context,initial:Long,title:String,cb:(Long)->Unit){
   val j=Jalali.toJalali(initial); val cal=java.util.Calendar.getInstance(Jalali.tz()); cal.timeInMillis=initial
   fun np(min:Int,max:Int,v:Int):NumberPicker{ val p=NumberPicker(c); p.minValue=min; p.maxValue=max; p.value=v; p.wrapSelectorWheel=false; return p }
   val y=np(1300,1500,j[0]); val mo=np(1,12,j[1]); val d=np(1,31,j[2]); val h=np(0,23,cal.get(java.util.Calendar.HOUR_OF_DAY)); val mi=np(0,59,cal.get(java.util.Calendar.MINUTE))
   mo.setOnValueChangedListener{_,_,v-> d.maxValue=Jalali.monthLen(y.value,v) }
   val ll=android.widget.LinearLayout(c); ll.orientation=android.widget.LinearLayout.HORIZONTAL; ll.addView(y); ll.addView(mo); ll.addView(d); ll.addView(h); ll.addView(mi)
   AlertDialog.Builder(c).setTitle(title).setView(ll).setPositiveButton("تأیید"){_,_-> cb(Jalali.jalaliToMillis(y.value,mo.value,d.value,h.value,mi.value)) }.setNegativeButton("انصراف",null).show()
 }
}
