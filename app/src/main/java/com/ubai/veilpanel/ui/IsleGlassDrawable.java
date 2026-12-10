// SPDX-License-Identifier: GPL-3.0-or-later
package com.ubai.veilpanel.ui;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import com.ubai.veilpanel.R;
import java.nio.charset.StandardCharsets;

/** Isle's fixed clear-glass tone, chromatic edge lens and directional rim.
 * Samples only the selected wallpaper; never the notification text or screen. */
final class IsleGlassDrawable extends Drawable {
 private static String source;
 private final View card;private final LiquidGlassBackdrop backdrop;
 private final float radius,density;
 private final Paint material=new Paint(Paint.ANTI_ALIAS_FLAG),fallback=new Paint(Paint.ANTI_ALIAS_FLAG),rim=new Paint(Paint.ANTI_ALIAS_FLAG),glow=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF shape=new RectF(),edge=new RectF();private final Matrix mapping=new Matrix();
 private final int[] location=new int[2],origin=new int[2];
 private RuntimeShader shader;private Bitmap bitmap;private BitmapShader wallpaper;
 private final Shader neutral=new LinearGradient(0,0,0,1,0xff444444,0xff444444,Shader.TileMode.CLAMP);
 private int alpha=255;
 IsleGlassDrawable(Context context,View card,LiquidGlassBackdrop backdrop){
  this(context,card,backdrop,NotificationCardSurface.radius(context));
 }
 IsleGlassDrawable(Context context,View card,LiquidGlassBackdrop backdrop,float radius){
  this.card=card;this.backdrop=backdrop;this.radius=radius;density=context.getResources().getDisplayMetrics().density;
  try{
   synchronized(IsleGlassDrawable.class){if(source==null)try(var input=context.getResources().openRawResource(R.raw.isle_glass)){source=new String(input.readAllBytes(),StandardCharsets.UTF_8);}}
   shader=new RuntimeShader(source);shader.setFloatUniform("density",density);shader.setFloatUniform("radius",radius);shader.setInputShader("wallpaper",neutral);material.setShader(shader);
  }catch(java.io.IOException|RuntimeException unavailable){shader=null;}
  rim.setStyle(Paint.Style.STROKE);rim.setStrokeWidth(Math.max(1,density));
  glow.setStyle(Paint.Style.STROKE);glow.setStrokeWidth(3*density);
 }
 @Override protected void onBoundsChange(Rect bounds){
  shape.set(bounds);edge.set(shape);edge.inset(density*.5f,density*.5f);
  if(shader!=null)shader.setFloatUniform("size",Math.max(1,bounds.width()),Math.max(1,bounds.height()));
  fallback.setShader(new LinearGradient(0,shape.top,0,shape.bottom,0xff343738,0xff282c2e,Shader.TileMode.CLAMP));
  int[] highlights={0x24ffffff,0x12ffffff,0x66ffffff,0x18ffffff,0xccffffff,0x24ffffff};
  float[] stops={0,.17f,.36f,.52f,.73f,1};
  rim.setShader(new SweepGradient(shape.centerX(),shape.centerY(),highlights,stops));
  glow.setShader(new SweepGradient(shape.centerX(),shape.centerY(),new int[]{0x08ffffff,0x04ffffff,0x25ffffff,0x08ffffff,0x40ffffff,0x08ffffff},stops));
 }
 @Override public void draw(Canvas canvas){
  if(getBounds().isEmpty())return;
  if(shader!=null&&canvas.isHardwareAccelerated()){
   Bitmap selected=backdrop==null?null:backdrop.bitmap();
   if(selected!=null&&!selected.isRecycled()&&card!=null){
    if(bitmap!=selected){bitmap=selected;wallpaper=new BitmapShader(selected,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);shader.setInputShader("wallpaper",wallpaper);}
    View root=card.getRootView();card.getLocationOnScreen(location);root.getLocationOnScreen(origin);
    LiquidGlassDrawable.wallpaperMatrix(mapping,selected.getWidth(),selected.getHeight(),Math.max(1,root.getWidth()),Math.max(1,root.getHeight()),location[0]-origin[0],location[1]-origin[1]);wallpaper.setLocalMatrix(mapping);
    // RuntimeShader retains a snapshot of a child shader's matrix.
    shader.setInputShader("wallpaper",wallpaper);
   }else{bitmap=null;wallpaper=null;shader.setInputShader("wallpaper",neutral);}
   try{material.setAlpha(alpha);canvas.drawRoundRect(shape,radius,radius,material);return;}catch(RuntimeException unavailable){shader=null;}
  }
  fallback.setAlpha(alpha);rim.setAlpha(alpha);glow.setAlpha(alpha);
  canvas.drawRoundRect(shape,radius,radius,fallback);canvas.drawRoundRect(edge,radius,radius,glow);canvas.drawRoundRect(edge,radius,radius,rim);
 }
 @Override public void setAlpha(int value){alpha=Math.max(0,Math.min(255,value));invalidateSelf();}
 @Override public void setColorFilter(ColorFilter filter){material.setColorFilter(filter);fallback.setColorFilter(filter);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
