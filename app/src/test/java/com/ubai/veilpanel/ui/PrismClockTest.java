package com.ubai.veilpanel.ui;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.widget.TextView;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PrismClockTest {
 private Context context;
 @Before public void setup(){context=RuntimeEnvironment.getApplication();context.getSharedPreferences("veil_panel",0).edit().clear().commit();}
 @Test public void clockCanUsePrismWhileNotificationCardsStayPlain(){
  var prefs=context.getSharedPreferences("veil_panel",0);prefs.edit().putString("header_clock_style","prism").commit();
  ShadeView panel=new ShadeView(context,()->{});SculptedClockView clock=panel.findViewWithTag("panel_clock");
  LiquidClockMaterial material=ReflectionHelpers.getField(clock,"liquid");assertNotNull(material);assertTrue(ReflectionHelpers.<Boolean>getField(material,"prism"));
  assertSame(panel.prismBackdrop(),ReflectionHelpers.getField(material,"backdrop"));assertFalse(IsleGlassOptions.enabled(context));assertFalse(LiquidGlassOptions.enabled(context));
  assertTrue(NotificationCardSurface.create(context) instanceof android.graphics.drawable.GradientDrawable);
  panel.onShown();try{assertTrue(ReflectionHelpers.<Boolean>getField(panel.prismBackdrop(),"listening"));}finally{panel.onHidden();}
 }
 private Bitmap lettering(TextView text){
  Paint paint=new Paint(text.getPaint());paint.setShader(null);paint.clearShadowLayer();paint.setTextSize(80);paint.setColor(Color.WHITE);
  Bitmap image=Bitmap.createBitmap(400,120,Bitmap.Config.ARGB_8888);new Canvas(image).drawText("12:34",5,90,paint);return image;
 }
 private int ink(Bitmap bitmap){int count=0;for(int y=0;y<bitmap.getHeight();y++)for(int x=0;x<bitmap.getWidth();x++)if(Color.alpha(bitmap.getPixel(x,y))>64)count++;return count;}
 @Test public void clockAndDateWeightsSurviveEveryGeneralFontPassAndChangeActualGlyphs(){
  var prefs=context.getSharedPreferences("veil_panel",0);prefs.edit().putInt("header_clock_weight",100).putInt("header_date_weight",100).commit();
  ShadeView panel=new ShadeView(context,()->{});TextView clock=panel.findViewWithTag("panel_clock"),date=panel.findViewWithTag("panel_date");
  Bitmap lightClock=lettering(clock),lightDate=lettering(date);
  prefs.edit().putInt("header_clock_weight",900).putInt("header_date_weight",900).commit();PanelStyle.apply(panel);
  Bitmap boldClock=lettering(clock),boldDate=lettering(date);
  assertTrue("Clock weight must visibly change",ink(boldClock)>ink(lightClock)*1.2);assertTrue("Date weight must visibly change",ink(boldDate)>ink(lightDate)*1.2);
  PanelStyle.apply(panel);Bitmap repeated=lettering(clock);assertTrue(boldClock.sameAs(repeated));
  lightClock.recycle();lightDate.recycle();boldClock.recycle();boldDate.recycle();repeated.recycle();
 }
 @Test public void brightnessSliderIsIndependentOfCardAndLiquidGlassSettings(){
  var prefs=context.getSharedPreferences("veil_panel",0);prefs.edit().putInt("glass_opacity",62).putInt("clock_glass_frost",77).commit();
  try(var activity=Robolectric.buildActivity(com.ubai.veilpanel.MainActivity.class).setup()){
   com.google.android.material.slider.Slider slider=activity.get().getWindow().getDecorView().findViewWithTag("value:prism_clock_brightness");
   assertNotNull(slider);assertEquals(0,slider.getValueFrom(),0);assertEquals(100,slider.getValueTo(),0);assertEquals(35,slider.getValue(),0);
   slider.setValue(80);assertEquals(80,prefs.getInt("prism_clock_brightness",0));assertEquals(62,prefs.getInt("glass_opacity",0));assertEquals(77,prefs.getInt("clock_glass_frost",0));
  }
 }
 @Test public void prismShaderCompilesAndDigitMaskRefreshesWhenWeightChanges(){
  LiquidGlassBackdrop backdrop=new LiquidGlassBackdrop(new View(context),"isle_glass");Bitmap image=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888);image.eraseColor(Color.BLUE);ReflectionHelpers.setField(backdrop,"bitmap",image);
  SculptedClockView clock=new SculptedClockView(context,"prism",backdrop);clock.setTag("panel_clock");clock.setText("18:27");clock.setTextSize(80);PanelStyle.apply(clock);clock.measure(View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(180,View.MeasureSpec.EXACTLY));clock.layout(0,0,600,180);
  LiquidClockMaterial material=ReflectionHelpers.getField(clock,"liquid");RenderNode node=new RenderNode("Prism clock");node.setPosition(0,0,600,180);
  assertTrue(material.draw(node.beginRecording(600,180)));node.endRecording();Bitmap before=ReflectionHelpers.getField(material,"mask");assertNotNull(ReflectionHelpers.getField(material,"shader"));
  context.getSharedPreferences("veil_panel",0).edit().putInt("header_clock_weight",900).commit();PanelStyle.apply(clock);
  assertTrue(material.draw(node.beginRecording(600,180)));node.endRecording();Bitmap after=ReflectionHelpers.getField(material,"mask");assertNotSame(before,after);
  for(int brightness:new int[]{0,35,100}){
   context.getSharedPreferences("veil_panel",0).edit().putInt("prism_clock_brightness",brightness).commit();
   assertTrue(material.draw(node.beginRecording(600,180)));node.endRecording();assertSame("Brightness should not rebuild the digit bitmap",after,ReflectionHelpers.getField(material,"mask"));
  }
  backdrop.close();image.recycle();
 }
}
