package com.roshni.tools
import android.content.Context
import android.hardware.camera2.CameraManager
import java.util.Calendar
object Waqt {
private var torchOn = false
fun waqt(): String {
val c = Calendar.getInstance()
val din = arrayOf("Itwaar","Peer","Mangal","Budh","Jumeraat","Jumma","Hafta")[c.get(Calendar.DAY_OF_WEEK)-1]
var h = c.get(Calendar.HOUR)
if (h == 0) h = 12
val m = c.get(Calendar.MINUTE)
val w = when (c.get(Calendar.HOUR_OF_DAY)) {
in 5..11 -> "subah"
in 12..15 -> "dopahar"
in 16..19 -> "shaam"
else -> "raat"
}
return "Aaj " + din + " hai, " + w + " ke " + h + " baj kar " + m + " minute"
}
fun torch(ctx: Context): String {
return try {
val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
torchOn = !torchOn
cm.setTorchMode(cm.cameraIdList[0], torchOn)
if (torchOn) "Torch on ho gayi" else "Torch band ho gayi"
} catch (e: Exception) { "Torch nahi chali" }
}
}
