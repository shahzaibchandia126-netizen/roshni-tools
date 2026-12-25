package com.roshni.tools
import android.app.*
import android.content.*
import android.net.Uri
import android.os.*
import android.provider.ContactsContract
import android.speech.tts.TextToSpeech
import android.telephony.*
import java.util.*
class AnnouncerService:Service(),TextToSpeech.OnInitListener{
 lateinit var tts:TextToSpeech;var ready=false;var lastBat=-1;var lastMin=-1;var ringing=false;var caller=""
 val h=Handler(Looper.getMainLooper())
 val tick=object:Runnable{override fun run(){
  val c=Calendar.getInstance();val m=c.get(Calendar.MINUTE)
  if(m%15==0&&m!=lastMin){lastMin=m;say("Waqt "+c.get(Calendar.HOUR_OF_DAY)+" baj kar "+m+" minute")}
  h.postDelayed(this,20000)}}
 val batRx=object:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){
  val level=i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);val scale=i.getIntExtra(BatteryManager.EXTRA_SCALE,100)
  if(level>=0){val p=level*100/scale
   if(lastBat==-1)lastBat=p
   else if(p%5==0&&p!=lastBat){lastBat=p;say("Battery "+p+" feesad hai")}}}} 
 val phone=object:PhoneStateListener(){override fun onCallStateChanged(state:Int,number:String?){
  if(state==TelephonyManager.CALL_STATE_RINGING){ringing=true
   caller=lookup(number?:"");repeatCall()}
  else ringing=false}}
 fun repeatCall(){if(ringing){say(caller+" ki call aa rahi hai");h.postDelayed({repeatCall()},6000)}}
 fun lookup(num:String):String{if(num.isEmpty())return "Kisi"
  try{val uri=Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI,Uri.encode(num))
   val cur=contentResolver.query(uri,arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME),null,null,null)
   cur?.use{if(it.moveToFirst())return it.getString(0)?:""}}catch(e:Exception){}
  return num}
 override fun onCreate(){super.onCreate();tts=TextToSpeech(this,this)
  val nm=getSystemService(NOTIFICATION_SERVICE)as NotificationManager
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(NotificationChannel("r","Roshni",NotificationManager.IMPORTANCE_LOW))
  val notif=Notification.Builder(this,"r").setContentTitle("Roshni Tools").setContentText("Awaz wali khidmat chal rahi hai").setSmallIcon(android.R.drawable.ic_dialog_info).build()
  startForeground(1,notif)
  registerReceiver(batRx,IntentFilter(Intent.ACTION_BATTERY_CHANGED))
  val tm=getSystemService(TELEPHONY_SERVICE)as TelephonyManager
  tm.listen(phone,PhoneStateListener.LISTEN_CALL_STATE)
  h.post(tick)}
 override fun onInit(s:Int){if(s==TextToSpeech.SUCCESS){tts.language=Locale("ur","PK");ready=true}}
 fun say(t:String){if(ready)tts.speak(t,TextToSpeech.QUEUE_ADD,null,"s"+System.currentTimeMillis())}
 override fun onStartCommand(i:Intent?,f:Int,id:Int)=START_STICKY
 override fun onBind(i:Intent?)=null
 override fun onDestroy(){h.removeCallbacksAndMessages(null);try{unregisterReceiver(batRx)}catch(e:Exception){};tts.shutdown();super.onDestroy()}
}
