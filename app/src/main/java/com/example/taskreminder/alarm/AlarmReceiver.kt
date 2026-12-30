
package com.example.taskreminder.alarm
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import com.example.taskreminder.ui.AlarmActivity
class AlarmReceiver:BroadcastReceiver(){
 override fun onReceive(c:Context,i:Intent){ val id=i.getLongExtra("id",-1); val title=i.getStringExtra("title")?:"وظیفه"
   try{ RingtoneManager.getRingtone(c,RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))?.play() }catch(e:Exception){}
   val a=Intent(c,AlarmActivity::class.java).apply{ flags=Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP; putExtra("id",id); putExtra("title",title) }
   c.startActivity(a) }
}
