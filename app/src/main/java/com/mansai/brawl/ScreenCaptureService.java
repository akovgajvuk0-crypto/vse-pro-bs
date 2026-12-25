package com.mansai.brawl;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.hardware.display.*;
import android.media.*;
import android.os.*;
import java.nio.ByteBuffer;

public class ScreenCaptureService extends Service {
    public static volatile String status="Ожидание запуска";
    public static volatile String direction="—";
    public static volatile int threat=0;
    public static volatile boolean running=false;

    private MediaProjection projection;
    private ImageReader reader;
    private VirtualDisplay display;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final DodgeEngine engine=new DodgeEngine();
    private long lastAnalysis=0;

    @Override public void onCreate() {
        super.onCreate();
        NotificationChannel ch=new NotificationChannel("mans_ai","MANS AI",NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    @Override public int onStartCommand(Intent intent,int flags,int startId) {
        startForeground(7,new Notification.Builder(this,"mans_ai")
                .setContentTitle("MANS AI работает").setContentText("Анализ экрана в безопасном режиме")
                .setSmallIcon(android.R.drawable.ic_media_play).build());
        if (intent==null || intent.getParcelableExtra("data")==null) { stopSelf(); return START_NOT_STICKY; }
        int code=intent.getIntExtra("code",Activity.RESULT_CANCELED);
        Intent data=intent.getParcelableExtra("data");
        MediaProjectionManager mgr=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
        projection=mgr.getMediaProjection(code,data);
        if (projection==null) { status="Не удалось получить захват экрана"; stopSelf(); return START_NOT_STICKY; }
        int w=720,h=1280,dpi=getResources().getDisplayMetrics().densityDpi;
        reader=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,2);
        reader.setOnImageAvailableListener(r->analyzeFrame(),handler);
        display=projection.createVirtualDisplay("MANS_AI",w,h,dpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,handler);
        running=true; status="Захват экрана активен";
        return START_STICKY;
    }

    private void analyzeFrame() {
        Image image=null;
        try {
            image=reader.acquireLatestImage();
            if (image==null || System.currentTimeMillis()-lastAnalysis<250) return;
            lastAnalysis=System.currentTimeMillis();
            Image.Plane plane=image.getPlanes()[0];
            ByteBuffer buffer=plane.getBuffer();
            int pixelStride=plane.getPixelStride(), rowStride=plane.getRowStride();
            int w=image.getWidth(),h=image.getHeight();
            int rowPadding=Math.max(0,rowStride-pixelStride*w);
            int paddedWidth=w+rowPadding/pixelStride;
            Bitmap padded=Bitmap.createBitmap(paddedWidth,h,Bitmap.Config.ARGB_8888);
            padded.copyPixelsFromBuffer(buffer);
            Bitmap full=Bitmap.createBitmap(padded,0,0,w,h);
            padded.recycle();
            Bitmap scaled=Bitmap.createScaledBitmap(full,180,320,false);
            int[] pixels=new int[180*320]; scaled.getPixels(pixels,0,180,0,0,180,320);
            DodgeEngine.Result result=engine.analyze(pixels,180,320);
            status=result.status; direction=result.direction; threat=result.threat;
            if (result.dx!=0 || result.dy!=0) DodgeAccessibilityService.requestMove(result.dx,result.dy);
            scaled.recycle(); full.recycle();
        } catch (Exception e) { status="Ошибка анализа: "+e.getClass().getSimpleName(); }
        finally { if(image!=null) image.close(); }
    }

    @Override public void onDestroy() {
        running=false;
        if(display!=null) display.release();
        if(reader!=null) reader.close();
        if(projection!=null) projection.stop();
        status="Остановлено"; direction="—"; threat=0;
        super.onDestroy();
    }
    @Override public android.os.IBinder onBind(Intent intent) { return null; }
}
