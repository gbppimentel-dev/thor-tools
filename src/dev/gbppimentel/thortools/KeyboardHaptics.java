package dev.gbppimentel.thortools;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;

/** A short key-down tick; respects Android's touch-feedback setting. */
final class KeyboardHaptics {
 static final long TAP_MS=8;
 static void tap(Context context){
  try{
   if(Settings.System.getInt(context.getContentResolver(),Settings.System.HAPTIC_FEEDBACK_ENABLED,1)==0)return;
   Vibrator vibrator=(Vibrator)context.getSystemService(Context.VIBRATOR_SERVICE);
   if(vibrator==null||!vibrator.hasVibrator())return;
   int amplitude=vibrator.hasAmplitudeControl()?64:VibrationEffect.DEFAULT_AMPLITUDE;
   vibrator.vibrate(VibrationEffect.createOneShot(TAP_MS,amplitude),new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
  }catch(RuntimeException ignored){/* Feedback must never interrupt typing. */}
 }
 private KeyboardHaptics(){}
}
