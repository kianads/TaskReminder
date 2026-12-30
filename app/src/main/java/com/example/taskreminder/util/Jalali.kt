
package com.example.taskreminder.util
import java.util.Calendar
import java.util.TimeZone
object Jalali {
    fun tz(): TimeZone = TimeZone.getTimeZone("Asia/Tehran")
    fun isLeap(y:Int):Boolean{ val r=((y%33)+33)%33; return r==1||r==5||r==9||r==13||r==17||r==22||r==26||r==30 }
    fun monthLen(y:Int,m:Int)= if(m<=6)31 else if(m<=11)30 else if(isLeap(y))30 else 29
    fun gregNum(gy:Int,gm:Int,gd:Int):Long{ val y=if(gm<=2)gy-1 else gy; val era=Math.floorDiv(y,400); val yoe=y-era*400; val mp=((gm+9)%12); val doy=(153*mp+2)/5+gd-1; val doe=yoe*365+yoe/4-yoe/100+doy; return era*146097L+doe }
    fun numToGreg(z0:Long):IntArray{ val era=Math.floorDiv(z0,146097L); val doe=z0-era*146097; val yoe=(doe-doe/1460+doe/36524-doe/146096)/365; var y=yoe+era*400; val doy=doe-(365*yoe+yoe/4-yoe/100); val mp=(5*doy+2)/153; val d=doy-(153*mp+2)/5+1; val m=if(mp<10)mp+3 else mp-9; if(m<=2)y++; return intArrayOf(y.toInt(),m.toInt(),d.toInt()) }
    // anchor: 1979-03-21 = 1358-01-01 Jalali
    fun toJalali(millis:Long):IntArray{ val c=Calendar.getInstance(tz()); c.timeInMillis=millis; return toJalaliDate(c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH)) }
    fun toJalaliDate(gy:Int,gm:Int,gd:Int):IntArray{ var diff=gregNum(gy,gm,gd)-gregNum(1979,3,21); var y=1358
        while(diff<0){ y--; diff+=(if(isLeap(y))366 else 365) }
        while(true){ val len=if(isLeap(y))366 else 365; if(diff<len)break; diff-=len; y++ }
        var m=1; while(true){ val ml=monthLen(y,m); if(diff<ml)break; diff-=ml; m++ }
        return intArrayOf(y,m,(diff+1).toInt()) }
    fun jalaliToMillis(jy:Int,jm:Int,jd:Int,hour:Int,min:Int):Long{ var diff=0L
        // days from 1358-01-01 to jy-jm-jd
        var y=1358
        if(jy>=1358){ while(y<jy){ diff+=if(isLeap(y))366 else 365; y++ } } else { while(y>jy){ y--; diff-=if(isLeap(y))366 else 365 } }
        var m=1; while(m<jm){ diff+=monthLen(jy,m); m++ }; diff+=(jd-1)
        val greg=numToGreg(gregNum(1979,3,21)+diff)
        val c=Calendar.getInstance(tz()); c.set(greg[0],greg[1]-1,greg[2],hour,min,0); c.set(Calendar.MILLISECOND,0); return c.timeInMillis }
    fun format(millis:Long):String{ val c=Calendar.getInstance(tz()); c.timeInMillis=millis; val j=toJalaliDate(c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH))
        return "%04d/%02d/%02d  %02d:%02d".format(j[0],j[1],j[2],c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE)) }
}
