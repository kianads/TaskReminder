
package com.example.taskreminder.alarm
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
object AlarmScheduler {
 fun schedule(c:Context,id:Long,title:String,at:Long){ val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
   val i=Intent(c,AlarmReceiver::class.java).apply{ putExtra("id",id); putExtra("title",title) }
   val pi=PendingIntent.getBroadcast(c,id.toInt(),i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
   try{ if(Build.VERSION.SDK_INT>=23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi) else am.setExact(AlarmManager.RTC_WAKEUP,at,pi) }catch(e:SecurityException){ am.set(AlarmManager.RTC_WAKEUP,at,pi) } }
 fun cancel(c:Context,id:Long){ val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager; val i=Intent(c,AlarmReceiver::class.java); val pi=PendingIntent.getBroadcast(c,id.toInt(),i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE); am.cancel(pi) }
}
