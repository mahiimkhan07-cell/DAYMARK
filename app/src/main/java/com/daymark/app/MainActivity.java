package com.daymark.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    static final String PREF="daymark_data";
    static final int GREEN=Color.rgb(34,116,82), INK=Color.rgb(35,42,39), MUTED=Color.rgb(116,126,120), BG=Color.rgb(247,249,247);
    LinearLayout page, content, nav;
    String tab="home";
    SharedPreferences prefs;
    JSONArray routines, expenses;
    int dp(float n){ return (int)(n*getResources().getDisplayMetrics().density+.5f); }
    String today(){ return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
    @Override public void onCreate(Bundle b){ super.onCreate(b); getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG); getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR); prefs=getSharedPreferences(PREF,0); routines=readArray("routines"); expenses=readArray("expenses"); ensureChannel(); askNotificationPermission(); render(); }
    JSONArray readArray(String k){ try{return new JSONArray(prefs.getString(k,"[]"));}catch(Exception e){return new JSONArray();} }
    void save(){ prefs.edit().putString("routines",routines.toString()).putString("expenses",expenses.toString()).apply(); }
    void ensureChannel(){ if(Build.VERSION.SDK_INT>=26){ NotificationChannel c=new NotificationChannel("daymark_reminders","DAYMARK reminders",NotificationManager.IMPORTANCE_HIGH); c.setDescription("Routine reminders"); ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c); } }
    void askNotificationPermission(){ if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},8); }
    TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(null,Typeface.BOLD); return t; }
    LinearLayout vertical(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    LinearLayout horizontal(){ LinearLayout l=new LinearLayout(this); l.setOrientation(0); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    void addSpace(LinearLayout l,int h){ View v=new View(this); l.addView(v,new LinearLayout.LayoutParams(1,dp(h))); }
    void card(LinearLayout parent, View child){ LinearLayout box=vertical(); box.setBackgroundColor(Color.WHITE); pad(box,16,14,16,14); box.addView(child); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(10); parent.addView(box,p); }
    void title(LinearLayout l,String s){ TextView t=text(s,18,INK,true); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(12); l.addView(t,p); }
    void render(){
        page=vertical(); page.setBackgroundColor(BG);
        LinearLayout header=horizontal(); pad(header,20,18,20,10);
        TextView brand=text("DAYMARK",20,GREEN,true); header.addView(brand);
        TextView date=text(new SimpleDateFormat("EEE, d MMM",Locale.getDefault()).format(new Date()),13,MUTED,false);
        LinearLayout.LayoutParams dp0=new LinearLayout.LayoutParams(0,-2,1); header.addView(new View(this),dp0); header.addView(date);
        page.addView(header);
        ScrollView scroll=new ScrollView(this); content=vertical(); pad(content,20,10,20,20); scroll.addView(content,new ScrollView.LayoutParams(-1,-2)); page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=horizontal(); nav.setBackgroundColor(Color.WHITE); String[][] items={{"home","আজ"},{"routine","রুটিন"},{"expense","খরচ"},{"report","রিপোর্ট"}};
        for(String[] it:items){ final String key=it[0]; TextView b=text(it[1],13,tab.equals(key)?GREEN:MUTED,tab.equals(key)); b.setGravity(Gravity.CENTER); pad(b,4,16,4,16); nav.addView(b,new LinearLayout.LayoutParams(0,-2,1)); b.setOnClickListener(v->{tab=key;render();}); }
        page.addView(nav); setContentView(page);
        if(tab.equals("home")) home(); else if(tab.equals("routine")) routinePage(); else if(tab.equals("expense")) expensePage(); else reportPage();
    }
    void home(){
        TextView hello=text("আজকের দিনটা নিজের মতো গুছিয়ে নিন।",16,INK,true); content.addView(hello); addSpace(content,14);
        int done=0,total=0; for(int i=0;i<routines.length();i++){JSONObject o=routines.optJSONObject(i); if(o!=null){total++; if(today().equals(o.optString("doneDate")))done++;}}
        double spent=spentToday();
        LinearLayout stats=horizontal(); stats.setWeightSum(2);
        stats.addView(statCard("রুটিন",done+" / "+total),new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(statCard("আজকের খরচ",money(spent)),new LinearLayout.LayoutParams(0,-2,1)); content.addView(stats);
        addSpace(content,18); title(content,"পরবর্তী কাজ");
        JSONObject next=nextRoutine();
        if(next==null){ card(content,text("আজকের জন্য কোনো রুটিন যোগ করা হয়নি। রুটিন পাতায় গিয়ে কাজ যোগ করুন।",14,MUTED,false));}
        else { card(content,text(next.optString("time")+"  ·  "+next.optString("name"),16,INK,true)); }
        addSpace(content,8); title(content,"আজকের রুটিন");
        if(routines.length()==0) card(content,text("এখনো কোনো কাজ নেই। রুটিন তৈরি করুন।",14,MUTED,false));
        for(int i=0;i<routines.length();i++){ final int idx=i; JSONObject o=routines.optJSONObject(i); if(o==null)continue; routineRow(o,idx); }
        addSpace(content,8); title(content,"দ্রুত খরচ যোগ");
        Button add=button("+ নতুন খরচ যোগ করুন"); content.addView(add); add.setOnClickListener(v->addExpenseDialog());
    }
    View statCard(String label,String value){ LinearLayout l=vertical(); l.setBackgroundColor(Color.WHITE); pad(l,14,14,14,14); l.addView(text(label,12,MUTED,false)); l.addView(text(value,20,INK,true)); return l; }
    Button button(String s){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN)); return b; }
    void routinePage(){
        title(content,"আপনার দৈনিক রুটিন");
        Button add=button("+ রুটিনে নতুন কাজ যোগ করুন"); content.addView(add); add.setOnClickListener(v->addRoutineDialog());
        addSpace(content,12);
        if(routines.length()==0) content.addView(text("যেমন: সকাল ৭টা — গণিত পড়া",14,MUTED,false));
        for(int i=0;i<routines.length();i++){ JSONObject o=routines.optJSONObject(i); if(o!=null) routineRow(o,i); }
    }
    void routineRow(JSONObject o,int idx){
        LinearLayout row=horizontal(); row.setBackgroundColor(Color.WHITE); pad(row,12,10,12,10);
        CheckBox cb=new CheckBox(this); cb.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN)); cb.setChecked(today().equals(o.optString("doneDate"))); row.addView(cb);
        LinearLayout details=vertical(); details.addView(text(o.optString("name"),15,INK,true)); details.addView(text(o.optString("time")+"  ·  "+o.optString("duration",""),12,MUTED,false)); row.addView(details,new LinearLayout.LayoutParams(0,-2,1));
        TextView del=text("⋮",22,MUTED,true); row.addView(del); del.setOnClickListener(v->{new AlertDialog.Builder(this).setItems(new String[]{"মুছে ফেলুন"},(d,w)->{routines.remove(idx);save();render();}).show();});
        cb.setOnCheckedChangeListener((v,checked)->{try{JSONObject x=routines.getJSONObject(idx); if(checked)x.put("doneDate",today());else x.remove("doneDate"); save();}catch(Exception e){} });
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(8); content.addView(row,p);
    }
    void addRoutineDialog(){
        LinearLayout form=vertical(); EditText name=new EditText(this); name.setHint("কাজের নাম (যেমন: পদার্থবিজ্ঞান)"); form.addView(name);
        EditText time=new EditText(this); time.setHint("সময় (২৪ ঘণ্টা, যেমন 07:30)"); form.addView(time);
        EditText duration=new EditText(this); duration.setHint("সময়কাল (যেমন ৫০ মিনিট)"); form.addView(duration);
        new AlertDialog.Builder(this).setTitle("নতুন রুটিন").setView(form).setNegativeButton("বাতিল",null).setPositiveButton("সংরক্ষণ",(d,w)->{
            String n=name.getText().toString().trim(), t=time.getText().toString().trim(), du=duration.getText().toString().trim();
            if(n.isEmpty()||!t.matches("\\d{1,2}:\\d{2}")){toast("কাজের নাম ও সময় ঠিকভাবে দিন।");return;}
            try{JSONObject o=new JSONObject(); o.put("name",n);o.put("time",t);o.put("duration",du);routines.put(o);save(); scheduleReminder(n,t,routines.length()-1);render();}catch(Exception e){}
        }).show();
    }
    void scheduleReminder(String name,String time,int id){
        try{
            String[] a=time.split(":"); Calendar c=Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY,Integer.parseInt(a[0])); c.set(Calendar.MINUTE,Integer.parseInt(a[1])); c.set(Calendar.SECOND,0);
            if(c.getTimeInMillis()<=System.currentTimeMillis())c.add(Calendar.DAY_OF_YEAR,1);
            Intent in=new Intent(this,ReminderReceiver.class); in.putExtra("name",name); in.putExtra("time",time); in.putExtra("id",id);
            PendingIntent pi=PendingIntent.getBroadcast(this,1000+id,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
            if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()){am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi);}
            else if(Build.VERSION.SDK_INT>=23)am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi); else am.setExact(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi);
            toast("রিমাইন্ডার সেট হয়েছে।");
        }catch(Exception e){toast("রিমাইন্ডার সেট করা যায়নি।");}
    }
    void expensePage(){
        title(content,"খরচের হিসাব");
        LinearLayout budgetRow=horizontal(); TextView b=text("দৈনিক বাজেট: "+money(prefs.getFloat("budget",200f)),15,INK,true); budgetRow.addView(b,new LinearLayout.LayoutParams(0,-2,1)); Button edit=button("বাজেট"); budgetRow.addView(edit); edit.setOnClickListener(v->budgetDialog()); card(content,budgetRow);
        Button add=button("+ খরচ যোগ করুন"); content.addView(add); add.setOnClickListener(v->addExpenseDialog()); addSpace(content,12);
        title(content,"আজকের খরচ: "+money(spentToday()));
        for(int i=expenses.length()-1;i>=0;i--){JSONObject o=expenses.optJSONObject(i); if(o==null||!today().equals(o.optString("date")))continue; LinearLayout r=horizontal(); r.setBackgroundColor(Color.WHITE); pad(r,12,12,12,12); LinearLayout d=vertical(); d.addView(text(o.optString("note"),15,INK,true)); d.addView(text(o.optString("category"),12,MUTED,false)); r.addView(d,new LinearLayout.LayoutParams(0,-2,1)); r.addView(text(money(o.optDouble("amount")),15,INK,true)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(7);content.addView(r,p);}
    }
    void budgetDialog(){ EditText e=new EditText(this);e.setInputType(8194);e.setHint("টাকা");e.setText(String.valueOf((int)prefs.getFloat("budget",200f)));new AlertDialog.Builder(this).setTitle("দৈনিক বাজেট").setView(e).setNegativeButton("বাতিল",null).setPositiveButton("সেভ",(d,w)->{try{prefs.edit().putFloat("budget",Float.parseFloat(e.getText().toString())).apply();render();}catch(Exception x){toast("সঠিক পরিমাণ লিখুন।");}}).show();}
    void addExpenseDialog(){
        LinearLayout f=vertical(); EditText amount=new EditText(this);amount.setHint("কত টাকা?");amount.setInputType(8194);f.addView(amount);
        EditText note=new EditText(this);note.setHint("কী খরচ?");f.addView(note);
        Spinner cat=new Spinner(this);String[] cats={"খাবার","যাতায়াত","পড়াশোনা","ব্যক্তিগত","অন্যান্য"};cat.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,cats));f.addView(cat);
        new AlertDialog.Builder(this).setTitle("খরচ যোগ করুন").setView(f).setNegativeButton("বাতিল",null).setPositiveButton("যোগ করুন",(d,w)->{try{double a=Double.parseDouble(amount.getText().toString()); if(a<=0)throw new Exception();JSONObject o=new JSONObject();o.put("amount",a);o.put("note",note.getText().toString().trim().isEmpty()?"খরচ":note.getText().toString().trim());o.put("category",cat.getSelectedItem().toString());o.put("date",today());expenses.put(o);save();double spent=spentToday();float budget=prefs.getFloat("budget",200f);if(spent>=budget*.9)toast("সতর্কতা: আজকের বাজেট প্রায় শেষ!");else if(spent>=budget*.7)toast("সতর্কতা: আজকের বাজেটের ৭০% খরচ হয়েছে।");render();}catch(Exception x){toast("সঠিক টাকার পরিমাণ লিখুন।");}}).show();
    }
    void reportPage(){
        title(content,"আপনার অগ্রগতি");
        int done=0,total=routines.length();for(int i=0;i<total;i++){JSONObject o=routines.optJSONObject(i);if(o!=null&&today().equals(o.optString("doneDate")))done++;}
        card(content,text("আজ সম্পন্ন: "+done+" / "+total+" কাজ",18,INK,true));
        card(content,text("আজকের মোট খরচ: "+money(spentToday()),18,INK,true));
        double month=0;String m=today().substring(0,7);for(int i=0;i<expenses.length();i++){JSONObject o=expenses.optJSONObject(i);if(o!=null&&o.optString("date").startsWith(m))month+=o.optDouble("amount");}
        card(content,text("এই মাসে মোট খরচ: "+money(month),18,INK,true));
        card(content,text("টিপস: প্রতিদিন রাতে রুটিনের টিক ও খরচের হিসাব আপডেট করুন।",14,MUTED,false));
    }
    JSONObject nextRoutine(){String now=new SimpleDateFormat("HH:mm",Locale.US).format(new Date());JSONObject best=null;String bt="99:99";for(int i=0;i<routines.length();i++){JSONObject o=routines.optJSONObject(i);if(o!=null&&!today().equals(o.optString("doneDate"))&&o.optString("time").compareTo(now)>=0&&o.optString("time").compareTo(bt)<0){best=o;bt=o.optString("time");}}return best;}
    double spentToday(){double s=0;for(int i=0;i<expenses.length();i++){JSONObject o=expenses.optJSONObject(i);if(o!=null&&today().equals(o.optString("date")))s+=o.optDouble("amount");}return s;}
    String money(double n){return String.format(Locale.US,"৳%.0f",n);}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
