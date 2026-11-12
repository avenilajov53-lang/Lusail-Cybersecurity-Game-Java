package qa.lusail.cybersleuth;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/** Subtle vector-based circuitry and glow; works offline on every screen size. */
public class CircuitBackgroundView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    public CircuitBackgroundView(Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        p.setShader(new LinearGradient(0,0,w,h, 0xFF050C16, 0xFF081929, Shader.TileMode.CLAMP));
        canvas.drawRect(0,0,w,h,p); p.setShader(null);
        p.setShader(new RadialGradient(w*.88f,h*.18f,w*.85f,
                new int[]{0x3522B5EE,0x10125D97,Color.TRANSPARENT}, null,Shader.TileMode.CLAMP));
        canvas.drawRect(0,0,w,h,p); p.setShader(null);
        p.setColor(0x1230AEE7); p.setStrokeWidth(1.0f);
        float s = getResources().getDisplayMetrics().density * 42;
        for (float x = 0; x < w; x += s) canvas.drawLine(x,0,x,h,p);
        for (float y = 0; y < h; y += s) canvas.drawLine(0,y,w,y,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);p.setColor(0x2244D6FF);
        canvas.drawCircle(w*.85f,h*.23f,w*.38f,p);
        canvas.drawCircle(w*.85f,h*.23f,w*.29f,p);
        canvas.drawCircle(w*.85f,h*.23f,w*.21f,p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x335AD9FF);
        for(int i=0;i<13;i++) {
            float x=(i*83.0f)%Math.max(1,w), y=(i*151.0f)%Math.max(1,h);
            canvas.drawCircle(x,y,1.6f,p);
        }
    }
}
