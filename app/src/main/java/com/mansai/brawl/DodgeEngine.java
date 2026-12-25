package com.mansai.brawl;

public final class DodgeEngine {
    public static final class Result {
        public final String status;
        public final String direction;
        public final int threat;
        public final int dx;
        public final int dy;
        Result(String s, String d, int t, int x, int y) { status=s; direction=d; threat=t; dx=x; dy=y; }
    }

    // Safe mode: move only when a strong projectile-like color cluster is seen near the player zone.
    public Result analyze(int[] pixels, int width, int height) {
        long sx=0, sy=0, count=0;
        int step=Math.max(1, Math.min(width,height)/180);
        int cx=width/2, cy=height/2;
        for (int y=height/5; y<height*4/5; y+=step) {
            for (int x=width/8; x<width*7/8; x+=step) {
                int c=pixels[y*width+x];
                int r=(c>>16)&255, g=(c>>8)&255, b=c&255;
                boolean projectile=(r>155 && r>g*1.28 && r>b*1.18 && g>35)
                        || (r>185 && g>105 && b<95);
                if (projectile) { sx+=x; sy+=y; count++; }
            }
        }
        int threat=(int)Math.min(100, count*100/(Math.max(1,(width/step)*(height/step)/180)));
        if (count<5) return new Result("Опасность не обнаружена","ОЖИДАНИЕ",threat,0,0);
        double vx=(sx/(double)count-cx)/Math.max(1,width);
        double vy=(sy/(double)count-cy)/Math.max(1,height);
        if (Math.abs(vx)+Math.abs(vy)<0.035) return new Result("Снаряд рядом с центром","ОТХОД",threat,0,1);
        int dx=Math.abs(vx)>0.045 ? (vx>0?-1:1) : 0;
        int dy=Math.abs(vy)>0.045 ? (vy>0?-1:1) : 0;
        if (dx==0 && dy==0) dy=vy>=0?-1:1;
        String dir=(dy<0?"ВВЕРХ":dy>0?"ВНИЗ":"")+(dx!=0 && dy!=0?" · ":"")+(dx<0?"ВЛЕВО":dx>0?"ВПРАВО":"");
        return new Result("Обнаружены потенциальные снаряды",dir,threat,dx,dy);
    }
}
