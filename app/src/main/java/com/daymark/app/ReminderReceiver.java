package com.daymark.app;
import android.app.*;
import android.content.*;
import android.os.*;
import java.util.*;

public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  String name=i.getStringExtra("name");
  String time=i.getStringExtra("time");
  int id=i.getIntExtra("id",1);
  if(name==null)name="আপনার নির্ধারিত কাজ";
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"daymark_reminders"):new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_dialog_info)
   .setContentTitle("DAYMARK · এখন কাজের সময়")
   .setContentText(name+" — ফোনটা রেখে কাজে বসুন।")
   .setAutoCancel(true);
  ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(id,b.build());

  // Schedule the next daily reminder.
  try {
   if(time==null || !time.matches("\\d{1,2}:\\d{2}")) return;
   String[] parts=time.split(":");
   Calendar next=Calendar.getInstance();
   next.add(Calendar.DAY_OF_YEAR,1);
   next.set(Calendar.HOUR_OF_DAY,Integer.parseInt(parts[0]));
   next.set(Calendar.MINUTE,Integer.parseInt(parts[1]));
   next.set(Calendar.SECOND,0);
   Intent again=new Intent(c,ReminderReceiver.class);
   again.putExtra("name",name); again.putExtra("time",time); again.putExtra("id",id);
   PendingIntent pi=PendingIntent.getBroadcast(c,1000+id,again,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
   if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),pi);
   else if(Build.VERSION.SDK_INT>=23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),pi);
   else am.setExact(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),pi);
  } catch(Exception ignored) {}
 }
}
