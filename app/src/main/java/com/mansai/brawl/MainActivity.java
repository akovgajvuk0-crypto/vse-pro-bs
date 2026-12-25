package com.mansai.brawl;

import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int CAPTURE=41;
    private TextView status,direction,threat,access;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable refresh=new Runnable(){ public void run(){
        status.setText(ScreenCaptureService.status);
        direction.setText("НАПРАВЛЕНИЕ: "+ScreenCaptureService.direction);
        threat.setText("УРОВЕНЬ УГРОЗЫ: "+ScreenCaptureService.threat+"%");
        access.setText(DodgeAccessibilityService.isReady()?"Управление: подключено":"Управление: включите службу доступности");
        handler.postDelayed(this,500);
    }};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,36,24,24); root.setBackgroundColor(0xFF090D16);
        TextView title=label("MANS AI",30,0xFF42E8D5); root.addView(title);
        TextView sub=label("SAFE DODGE SYSTEM  •  v1.0",13,0xFF9BAABD); root.addView(sub);
        status=panel("Ожидание запуска"); root.addView(status);
        direction=panel("НАПРАВЛЕНИЕ: —"); root.addView(direction);
        threat=panel("УРОВЕНЬ УГРОЗЫ: 0%"); root.addView(threat);
        access=panel("Управление: проверка"); root.addView(access);
        Button enable=button("1. ВКЛЮЧИТЬ УПРАВЛЕНИЕ"); root.addView(enable);
        enable.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        Button start=button("2. ЗАПУСТИТЬ MANS AI"); root.addView(start);
        start.setOnClickListener(v->{ MediaProjectionManager m=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE); startActivityForResult(m.createScreenCaptureIntent(),CAPTURE); });
        Button stop=button("ОСТАНОВИТЬ"); root.addView(stop);
        stop.setOnClickListener(v->stopService(new Intent(this,ScreenCaptureService.class)));
        TextView note=label("SAFE MODE: система пытается уклоняться только при обнаружении потенциальной угрозы. Первые тесты проводите в тренировочном матче. Распознавание экспериментальное и может ошибаться.",14,0xFFFFC46B);
        note.setPadding(0,22,0,0); root.addView(note);
        setContentView(root);
    }

    private TextView label(String t,int size,int color){ TextView v=new TextView(this); v.setText(t); v.setTextSize(size); v.setTextColor(color); v.setPadding(0,10,0,10); return v; }
    private TextView panel(String t){ TextView v=label(t,16,0xFFFFFFFF); v.setBackgroundColor(0xFF172235); v.setPadding(16,18,16,18); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,10,0,0); v.setLayoutParams(p); return v; }
    private Button button(String t){ Button b=new Button(this); b.setText(t); b.setTextColor(0xFFFFFFFF); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF126E69)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,10,0,0); b.setLayoutParams(p); return b; }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==CAPTURE && resultCode==RESULT_OK && data!=null){
            Intent i=new Intent(this,ScreenCaptureService.class); i.putExtra("code",resultCode); i.putExtra("data",data);
            if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i);
        }
    }
    @Override protected void onResume(){ super.onResume(); handler.post(refresh); }
    @Override protected void onPause(){ super.onPause(); handler.removeCallbacks(refresh); }
}
