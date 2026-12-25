package com.roshni.tools
import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.os.*
import android.speech.tts.TextToSpeech
import java.util.*
class AnnouncerService:Service(),TextToSpeech.OnInitListener{
lateinit var tts:TextToSpeech
var ready=false
var lastBattery=-1
var lastTime=-1
val handler=Handler(Looper.getMainLooper())
val receiver=object:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){checkBattery(i)}}
val ticker=object:Runnable{override fun run(){checkTime();handler.postDelayed(this,20000)}}
override fun onBind(i:Intent?):IBinder?=null
override fun onCreate(){super.onCreate();tts=TextToSpeech(this,this)
val nm=getSystemService(NotificationManager::class.java)
nm.createNotificationChannel(NotificationChannel("roshni","Roshni Tools",NotificationManager.IMPORTANCE_LOW))
val n=Notification.Builder(this,"roshni").setContentTitle("Roshni Tools").setContentText("Battery aur ghari ki awaz chal rahi hai").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).build()
if(Build.VERSION.SDK_INT>=34)startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)else startForeground(1,n)
registerReceiver(receiver,IntentFilter(Intent.ACTION_BATTERY_CHANGED))
handler.post(ticker)}
override fun onStartCommand(i:Intent?,f:Int,s:Int):Int{return START_STICKY}
override fun onInit(s:Int){if(s==TextToSpeech.SUCCESS){tts.language=Locale("ur","PK");ready=true}}
fun say(t:String){if(ready)tts.speak(t,TextToSpeech.QUEUE_ADD,null,t.hashCode().toString())}
fun checkBattery(i:Intent){val level=i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);val scale=i.getIntExtra(BatteryManager.EXTRA_SCALE,-1);if(level<0||scale<=0)return;val pct=level*100/scale
if(lastBattery==-1){lastBattery=pct;return}
if(pct%5==0&&pct!=lastBattery){if(pct>lastBattery)say("Battery barh gayi hai, ab "+pct+" percent hai")else say("Battery kam ho gayi hai, ab "+pct+" percent reh gayi hai");lastBattery=pct}
else if(pct/5!=lastBattery/5){lastBattery=pct}}
fun checkTime(){val c=Calendar.getInstance();val h=c.get(Calendar.HOUR_OF_DAY);val m=c.get(Calendar.MINUTE);val key=h*60+m
if(m%15==0&&key!=lastTime){lastTime=key;val hour=if(h==0)12 else if(h>12)h-12 else h;val ap=if(h<12)"subah" else if(h<17)"dopahar" else if(h<20)"sham" else "raat"
if(m==0)say(ap+" ke "+hour+" baj gaye hain")else say(ap+" ke "+hour+" baj kar "+m+" minute ho gaye hain")}}
override fun onDestroy(){handler.removeCallbacks(ticker);try{unregisterReceiver(receiver)}catch(e:Exception){};tts.shutdown();super.onDestroy()}
}
