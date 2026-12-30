package com.example.taskreminder.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.taskreminder.R
import com.example.taskreminder.alarm.AlarmScheduler
import com.example.taskreminder.data.Task
import com.example.taskreminder.data.TaskStore
import com.example.taskreminder.util.Jalali

class MainActivity : AppCompatActivity() {
    var selectedMillis: Long = System.currentTimeMillis()
    var filter = "all"
    val checked = mutableSetOf<Long>()

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        try {
        setContentView(R.layout.activity_main)
        if (Build.VERSION.SDK_INT >= 33 && ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        val dateLabel = findViewById<TextView>(R.id.dateLabel)
        fun upd() { dateLabel.text = "🕐 " + Jalali.format(selectedMillis) }
        upd()
        findViewById<Button>(R.id.dateBtn).setOnClickListener {
            DatePickerHelper.pick(this, selectedMillis, "انتخاب تاریخ و ساعت") { selectedMillis = it; upd() }
        }
        findViewById<Button>(R.id.addBtn).setOnClickListener {
            val title = findViewById<EditText>(R.id.titleInput).text.toString().trim()
            if (title.isEmpty()) { Toast.makeText(this, "عنوان را وارد کنید", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            val rep = when (findViewById<RadioGroup>(R.id.repeatGroup).checkedRadioButtonId) { R.id.r7 -> 7; R.id.r30 -> 30; R.id.r90 -> 90; else -> 0 }
            val l = TaskStore.load(this)
            val id = System.currentTimeMillis()
            l.add(Task(id, title, selectedMillis, rep))
            TaskStore.save(this, l)
            AlarmScheduler.schedule(this, id, title, selectedMillis)
            findViewById<EditText>(R.id.titleInput).text.clear()
            Toast.makeText(this, "ثبت شد ✓", Toast.LENGTH_SHORT).show()
            refresh()
        }
        fun setF(f: String) { filter = f; refresh() }
        findViewById<Button>(R.id.fAll).setOnClickListener { setF("all") }
        findViewById<Button>(R.id.fUpcoming).setOnClickListener { setF("up") }
        findViewById<Button>(R.id.fOverdue).setOnClickListener { setF("over") }
        findViewById<Button>(R.id.fDone).setOnClickListener { setF("done") }
        findViewById<Button>(R.id.deleteBtn).setOnClickListener {
            val l = TaskStore.load(this)
            checked.toList().forEach { AlarmScheduler.cancel(this, it) }
            l.removeAll { it.id in checked }
            checked.clear()
            TaskStore.save(this, l)
            refresh()
        }
        refresh()
        } catch (e: Throwable) {
            try {
                val tv = TextView(this)
                tv.text = "خطا در باز شدن برنامه:\n\n" + e.javaClass.name + ": " + e.message + "\n\n" + android.util.Log.getStackTraceString(e)
                tv.setTextColor(android.graphics.Color.WHITE)
                tv.textSize = 14f
                setContentView(tv)
            } catch (_: Throwable) { }
        }
    }

    override fun onResume() {
        super.onResume()
        try { refresh() } catch (e: Exception) { }
    }

    fun refresh() {
      try {
        val list = findViewById<LinearLayout>(R.id.list) ?: return
        list.removeAllViews()
        val now = System.currentTimeMillis()
        val l = TaskStore.load(this).sortedBy { it.dueMillis }
        for (t in l) {
            val status = when { t.done -> "done"; t.dueMillis < now -> "over"; else -> "up" }
            if (filter != "all" && filter != status) continue
            val color = when (status) { "done" -> Color.parseColor("#2ECC71"); "over" -> Color.parseColor("#E74C3C"); else -> Color.parseColor("#F1C40F") }
            val card = LinearLayout(this)
            card.orientation = LinearLayout.VERTICAL
            card.setBackgroundResource(R.drawable.bg_card)
            card.setPadding(24, 20, 24, 20)
            val lp = LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 0, 0, 16); card.layoutParams = lp
            val row = LinearLayout(this); row.gravity = Gravity.CENTER_VERTICAL
            val cb = CheckBox(this); cb.isChecked = t.id in checked
            cb.setOnCheckedChangeListener { _, v -> if (v) checked.add(t.id) else checked.remove(t.id) }
            val tv = TextView(this)
            tv.text = "${t.title}\n${Jalali.format(t.dueMillis)}" + if (t.repeatDays > 0) "  •  تکرار روزانه (${t.repeatDays} روز مانده)" else ""
            tv.setTextColor(color); tv.textSize = 16f
            row.addView(cb); row.addView(tv); card.addView(row)
            val brow = LinearLayout(this)
            val doneB = Button(this); doneB.text = "انجام شد"
            doneB.setOnClickListener {
                val ll = TaskStore.load(this); val tt = ll.find { it.id == t.id }
                if (tt != null) {
                    if (tt.repeatDays > 1) { tt.repeatDays--; tt.dueMillis += 86400000L; AlarmScheduler.schedule(this, tt.id, tt.title, tt.dueMillis) }
                    else if (tt.repeatDays == 1) { tt.repeatDays = 0; tt.dueMillis += 86400000L; AlarmScheduler.schedule(this, tt.id, tt.title, tt.dueMillis) }
                    else tt.done = true
                }
                TaskStore.save(this, ll); refresh()
            }
            val snoB = Button(this); snoB.text = "موکول کردن"
            snoB.setOnClickListener {
                DatePickerHelper.pick(this, t.dueMillis, "موکول به:") { newAt ->
                    val ll = TaskStore.load(this); val tt = ll.find { it.id == t.id }
                    if (tt != null) { tt.dueMillis = newAt; tt.done = false; TaskStore.save(this, ll); AlarmScheduler.schedule(this, tt.id, tt.title, newAt); refresh() }
                }
            }
            brow.addView(doneB); brow.addView(snoB); card.addView(brow); list.addView(card)
        }
        if (list.childCount == 0) {
            val e = TextView(this); e.text = "وظیفه‌ای در این بخش نیست."; e.setTextColor(Color.WHITE); list.addView(e)
        }
      } catch (e: Throwable) {
        try { Toast.makeText(this, "خطا در نمایش فهرست: " + e.message, Toast.LENGTH_LONG).show() } catch (_: Throwable) {}
      }
    }
}
