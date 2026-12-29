package com.daymark.app;
import android.content.*; import android.app.*;
public class BootReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  // Android may clear alarms after reboot. Open DAYMARK once to re-arm saved reminders.
 }
}
