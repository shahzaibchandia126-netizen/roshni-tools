package com.roshni.tools
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import java.util.Locale
class MainActivity:Activity(),TextToSpeech.OnInitListener{
 lateinit var tts:TextToSpeech;var ready=false
 override fun onCreate(b:Bundle?){super.onCreate(b);tts=TextToSpeech(this,this)
  val perms=mutableListOf(Manifest.permission.CALL_PHONE,Manifest.permission.READ_CONTACTS,Manifest.permission.READ_PHONE_STATE,Manifest.permission.READ_CALL_LOG)
  if(Build.VERSION.SDK_INT>=33)perms.add(Manifest.permission.POST_NOTIFICATIONS)
  requestPermissions(perms.toTypedArray(),1)
  val svc=Intent(this,AnnouncerService::class.java)
  if(Build.VERSION.SDK_INT>=26)startForegroundService(svc)else startService(svc)
  val lay=LinearLayout(this);lay.orientation=LinearLayout.VERTICAL;lay.setPadding(40,40,40,40)
  val num=EditText(this);num.hint="Number likhen";num.inputType=3;num.textSize=24f;lay.addView(num)
  val call=Button(this);call.text="Call karen";call.textSize=24f
  call.setOnClickListener{val n=num.text.toString().trim();if(n.isNotEmpty())dial(n)};lay.addView(call)
  val voice=Button(this);voice.text="Bol kar call karen";voice.textSize=24f
  voice.setOnClickListener{say("Naam ya number bolen")
   val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
   i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
   i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ur-PK")
   i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Naam ya number bolen")
   try{startActivityForResult(i,2)}catch(e:Exception){say("Bol kar call is phone par nahi chal rahi")}}
  lay.addView(voice)
  val bat=Button(this);bat.text="Battery sunen";bat.textSize=24f
  bat.setOnClickListener{val bm=getSystemService(BATTERY_SERVICE)as android.os.BatteryManager
   say("Battery "+bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)+" feesad hai")}
  lay.addView(bat);setContentView(lay)}
 override fun onInit(s:Int){if(s==TextToSpeech.SUCCESS){tts.language=Locale("ur","PK");ready=true}}
 fun say(t:String){if(ready)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"m");Toast.makeText(this,t,Toast.LENGTH_LONG).show()}
 fun dial(n:String){startActivity(Intent(Intent.ACTION_CALL,Uri.parse("tel:"+Uri.encode(n))))}
 override fun onActivityResult(r:Int,c:Int,d:Intent?){super.onActivityResult(r,c,d)
  if(r==2&&c==RESULT_OK){val txt=d?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?:""
   val digits=txt.filter{it.isDigit()}
   if(digits.length>=7){say(digits+" ko call milai ja rahi hai");dial(digits);return}
   val name=txt.trim()
   val cur=contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER),null,null,null)
   var found="";var foundName=""
   cur?.use{while(it.moveToNext()){val dn=it.getString(0)?:""
    if(dn.contains(name,true)||name.contains(dn,true)){foundName=dn;found=it.getString(1)?:"";break}}}
   if(found.isNotEmpty()){say(foundName+" ko call milai ja rahi hai");dial(found)}
   else say(name+" rabton mein nahi mila")}}
 override fun onDestroy(){tts.shutdown();super.onDestroy()}
}
