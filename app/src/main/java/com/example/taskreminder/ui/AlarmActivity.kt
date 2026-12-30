
package com.example.taskreminder.ui
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.*
import com.example.taskreminder.R
import com.example.taskreminder.data.TaskStore
import com.example.taskreminder.alarm.AlarmScheduler
import com.example.taskreminder.util.Jalali
class AlarmActivity:AppCompatActivity(){
 override fun onCreate(s:Bundle?){ super.onCreate(s); setContentView(R.layout.activity_alarm)
  val id=intent.getLongExtra("id",-1); findViewById<TextView>(R.id.alarmTitle).text=intent.getStringExtra("title")?:""
  findViewById<Button>(R.id.doneBtn).setOnClickListener{ val l=TaskStore.load(this); val t=l.find{it.id==id}
    if(t!=null){ if(t.repeatDays>0){ val left=t.repeatDays-1; if(left>=0){ t.dueMillis+=86400000L; t.repeatDays=left; t.done=false; AlarmScheduler.schedule(this,t.id,t.title,t.dueMillis) } else t.done=true } else t.done=true }
    TaskStore.save(this,l); finish() }
  findViewById<Button>(R.id.snoozeBtn).setOnClickListener{ DatePickerHelper.pick(this,System.currentTimeMillis(),"موکول به:"){ newAt->
    val l=TaskStore.load(this); val t=l.find{it.id==id}; if(t!=null){ t.dueMillis=newAt; t.done=false; TaskStore.save(this,l); AlarmScheduler.schedule(this,t.id,t.title,newAt) }; finish() } }
 }
}
