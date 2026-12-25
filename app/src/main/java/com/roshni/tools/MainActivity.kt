package com.roshni.tools
import android.Manifest
import android.app.Activity
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.os.*
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.util.Locale
class MainActivity:Activity(),TextToSpeech.OnInitListener{
lateinit var tts:TextToSpeech
lateinit var number:EditText
lateinit var status:TextView
override fun onCreate(b:Bundle?){super.onCreate(b);tts=TextToSpeech(this,this)
val root=LinearLayout(this);root.orientation=LinearLayout.VERTICAL;root.gravity=Gravity.CENTER;root.setPadding(40,40,40,40)
val title=TextView(this);title.text="Roshni Tools";title.textSize=28f;root.addView(title)
status=TextView(this);status.textSize=20f;root.addView(status)
number=EditText(this);number.hint="Phone number likhen";number.inputType=android.text.InputType.TYPE_CLASS_PHONE;number.textSize=24f;root.addView(number)
val call=Button(this);call.text="Call karen";call.textSize=24f;call.setOnClickListener{makeCall()};root.addView(call)
val bat=Button(this);bat.text="Battery sunen";bat.textSize=24f;bat.setOnClickListener{speakBattery()};root.addView(bat)
setContentView(root);showBattery()}
override fun onInit(s:Int){if(s==TextToSpeech.SUCCESS){tts.language=Locale("ur","PK");speakBattery()}}
fun batteryLevel():Int{val i=registerReceiver(null,IntentFilter(Intent.ACTION_BATTERY_CHANGED));val level=i?.getIntExtra(BatteryManager.EXTRA_LEVEL,-1)?:-1;val scale=i?.getIntExtra(BatteryManager.EXTRA_SCALE,-1)?:-1;return if(level>=0&&scale>0)level*100/scale else -1}
fun showBattery(){status.text="Battery "+batteryLevel()+" percent"}
fun speakBattery(){showBattery();tts.speak("Battery "+batteryLevel()+" percent hai",TextToSpeech.QUEUE_FLUSH,null,"bat")}
fun makeCall(){val n=number.text.toString().trim();if(n.isEmpty()){tts.speak("Pehle number likhen",TextToSpeech.QUEUE_FLUSH,null,"e");return}
if(checkSelfPermission(Manifest.permission.CALL_PHONE)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.CALL_PHONE),1);return}
tts.speak("Call milai ja rahi hai",TextToSpeech.QUEUE_FLUSH,null,"c");startActivity(Intent(Intent.ACTION_CALL,Uri.parse("tel:"+n)))}
override fun onRequestPermissionsResult(r:Int,p:Array<out String>,g:IntArray){super.onRequestPermissionsResult(r,p,g);if(g.isNotEmpty()&&g[0]==PackageManager.PERMISSION_GRANTED)makeCall()}
override fun onDestroy(){tts.shutdown();super.onDestroy()}
}
