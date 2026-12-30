
package com.example.taskreminder.data
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
object TaskStore {
    private fun prefs(c:Context)=c.getSharedPreferences("tasks",Context.MODE_PRIVATE)
    fun load(c:Context):MutableList<Task>{ val s=prefs(c).getString("list","[]")?: "[]"; val a=JSONArray(s); val out=mutableListOf<Task>()
        for(i in 0 until a.length()){ val o=a.getJSONObject(i); out.add(Task(o.optLong("id"),o.optString("t"),o.optLong("d"),o.optInt("r"),o.optBoolean("done"))) }
        return out }
    fun save(c:Context,l:List<Task>){ val a=JSONArray(); l.forEach{ val o=JSONObject(); o.put("id",it.id); o.put("t",it.title); o.put("d",it.dueMillis); o.put("r",it.repeatDays); o.put("done",it.done); a.put(o) }; prefs(c).edit().putString("list",a.toString()).apply() }
}
