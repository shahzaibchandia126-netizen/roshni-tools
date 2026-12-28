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
 lateinit var tts:TextToSpeech;var ready=false;lateinit var num:EditText
 override fun onCreate(b:Bundle?){super.onCreate(b);tts=TextToSpeech(this,this)
  val perms=mutableListOf(Manifest.permission.CALL_PHONE,Manifest.permission.READ_CONTACTS,Manifest.permission.READ_PHONE_STATE,Manifest.permission.READ_CALL_LOG)
  if(Build.VERSION.SDK_INT>=33)perms.add(Manifest.permission.POST_NOTIFICATIONS)
  requestPermissions(perms.toTypedArray(),1)
  val svc=Intent(this,AnnouncerService::class.java)
  if(Build.VERSION.SDK_INT>=26)startForegroundService(svc)else startService(svc)
  val lay=LinearLayout(this);lay.orientation=LinearLayout.VERTICAL;lay.setPadding(40,40,40,40)
  num=EditText(this);num.hint="Number likhen";num.inputType=3;num.textSize=24f;lay.addView(num)
  fun btn(t:String,f:()->Unit){val x=Button(this);x.text=t;x.textSize=24f;x.setOnClickListener{f()};lay.addView(x)}
  btn("Bol kar number likhen"){listen(3,"Number bolen, zero three zero")}
  btn("Number mitayen"){num.setText("");say("Number mita diya")}
  btn("Call karen"){val n=num.text.toString().trim();if(n.isNotEmpty()){say(n+" ko call milai ja rahi hai");dial(n)}else say("Pehle number likhen")}
  btn("Bol kar call karen"){listen(2,"Naam ya number bolen")}
  btn("Battery sunen"){val bm=getSystemService(BATTERY_SERVICE)as android.os.BatteryManager
   say("Battery "+bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)+" feesad hai")}
btn("Waqt aur tareekh sunen"){say(Waqt.waqt())}
btn("Torch on band karen"){say(Waqt.torch(this))}
  setContentView(lay)}
 fun listen(code:Int,prompt:String){say(prompt)
  val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ur-PK")
  i.putExtra(RecognizerIntent.EXTRA_PROMPT,prompt)
  try{startActivityForResult(i,code)}catch(e:Exception){say("Bolna is phone par nahi chal raha")}}
 override fun onInit(s:Int){if(s==TextToSpeech.SUCCESS){tts.language=Locale("ur","PK");ready=true}}
 fun say(t:String){if(ready)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"m");Toast.makeText(this,t,Toast.LENGTH_LONG).show()}
 fun dial(n:String){startActivity(Intent(Intent.ACTION_CALL,Uri.parse("tel:"+Uri.encode(n))))}
 fun digitsOf(txt:String):String{
  val words=mapOf("zero" to "0","one" to "1","two" to "2","three" to "3","four" to "4","five" to "5","six" to "6","seven" to "7","eight" to "8","nine" to "9","double" to "","sifar" to "0","aik" to "1","ek" to "1","do" to "2","teen" to "3","char" to "4","paanch" to "5","panch" to "5","chay" to "6","che" to "6","saat" to "7","aath" to "8","no" to "9","nau" to "9",
  "صفر" to "0","ایک" to "1","دو" to "2","تین" to "3","چار" to "4","پانچ" to "5","چھ" to "6","سات" to "7","آٹھ" to "8","نو" to "9","زیرو" to "0","ون" to "1","ٹو" to "2","تھری" to "3","فور" to "4","فائیو" to "5","سکس" to "6","سیون" to "7","ایٹ" to "8","نائن" to "9")
  val out=StringBuilder();var dbl=false
  for(w in txt.lowercase().split(" ","-","،",",")){
   if(w=="double"||w=="ڈبل"){dbl=true;continue}
   var d=""
   if(words.containsKey(w))d=words[w]?:""
   else for(ch in w){if(ch.isDigit())d+=ch;if(ch in '۰'..'۹')d+=(ch-'۰')}
   if(d.isNotEmpty()){out.append(d);if(dbl){out.append(d);dbl=false}}}
  return out.toString()}
 override fun onActivityResult(r:Int,c:Int,d:Intent?){super.onActivityResult(r,c,d)
  if(c!=RESULT_OK)return
  val txt=d?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?:""
  if(r==3){val dig=digitsOf(txt)
   if(dig.isEmpty()){say("Number samajh nahi aaya, dobara bolen");return}
   num.setText(num.text.toString()+dig)
   say("Number likha gaya "+num.text.toString().toCharArray().joinToString(" "));return}
  if(r==2){val dig=digitsOf(txt)
   if(dig.length>=7){say(dig+" ko call milai ja rahi hai");dial(dig);return}
   val name=txt.trim()
   val cur=contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER),null,null,null)
   var found="";var foundName=""
   cur?.use{while(it.moveToNext()){val dn=it.getString(0)?:""
    if(dn.contains(name,true)||name.contains(dn,true)){foundName=dn;found=it.getString(1)?:"";break}}}
   if(found.isNotEmpty()){say(foundName+" ko call milai ja rahi hai");dial(found)}
   else say(name+" rabton mein nahi mila")}}
 override fun onDestroy(){tts.shutdown();super.onDestroy()}
}
