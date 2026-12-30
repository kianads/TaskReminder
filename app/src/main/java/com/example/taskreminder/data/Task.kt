
package com.example.taskreminder.data
data class Task(var id:Long, var title:String, var dueMillis:Long, var repeatDays:Int, var done:Boolean=false)
