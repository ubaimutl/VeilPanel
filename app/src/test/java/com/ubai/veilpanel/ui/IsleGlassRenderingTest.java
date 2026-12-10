package com.ubai.veilpanel.ui;

import static org.junit.Assert.*;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.ViewGroup;
import android.app.Notification;
import android.service.notification.StatusBarNotification;
import com.ubai.veilpanel.MainActivity;
import com.ubai.veilpanel.R;
import com.ubai.veilpanel.notifications.NotificationRepository;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class) @Config(sdk=35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class IsleGlassRenderingTest {
 private Context context;
 @Before public void setup(){context=RuntimeEnvironment.getApplication();context.getSharedPreferences("veil_panel",0).edit().clear().commit();}
 @After public void clear(){NotificationRepository.getInstance().replaceAll(new StatusBarNotification[0]);}
 @Test public void softwareFallbackIsOpaqueInsideRoundedCornersAndKeepsTheUpperHighlight(){
  IsleGlassDrawable drawable=new IsleGlassDrawable(context,null,null);drawable.setBounds(0,0,200,100);
  Bitmap output=Bitmap.createBitmap(200,100,Bitmap.Config.ARGB_8888);drawable.draw(new Canvas(output));
  assertEquals(0,Color.alpha(output.getPixel(0,0)));assertEquals(255,Color.alpha(output.getPixel(100,50)));
  assertTrue(Color.red(output.getPixel(100,50))<100);assertTrue(Color.red(output.getPixel(100,1))>Color.red(output.getPixel(100,50)));
  assertTrue(Color.red(output.getPixel(100,1))>Color.red(output.getPixel(100,98)));output.recycle();
 }
 @Test public void drawableCompilesAndRecordsWithAndWithoutWallpaper(){
  View card=new View(context);card.layout(0,0,200,100);LiquidGlassBackdrop backdrop=new LiquidGlassBackdrop(card,"isle_glass");IsleGlassDrawable drawable=new IsleGlassDrawable(context,card,backdrop);drawable.setBounds(0,0,200,100);
  assertNotNull(ReflectionHelpers.getField(drawable,"shader"));
  Bitmap image=Bitmap.createBitmap(40,60,Bitmap.Config.ARGB_8888);image.eraseColor(Color.BLUE);
  for(boolean saved:new boolean[]{false,true}){
   ReflectionHelpers.setField(backdrop,"bitmap",saved?image:null);RenderNode node=new RenderNode("Isle card");node.setPosition(0,0,200,100);drawable.draw(node.beginRecording(200,100));node.endRecording();assertTrue(node.hasDisplayList());assertNotNull(ReflectionHelpers.getField(drawable,"shader"));
  }
  backdrop.close();Bitmap fallback=Bitmap.createBitmap(200,100,Bitmap.Config.ARGB_8888);drawable.draw(new Canvas(fallback));assertEquals(255,Color.alpha(fallback.getPixel(100,50)));fallback.recycle();image.recycle();
 }
 @Test public void oneTogglePreservesThePreviousMaterialAndHasNoExtraSliders(){
  var prefs=context.getSharedPreferences("veil_panel",0);prefs.edit().putBoolean("kyant_liquid_glass",true).putInt("liquid_blur",3).putInt("card_blur",1).putInt("glass_opacity",0).commit();var before=prefs.getAll();assertFalse(IsleGlassOptions.enabled(context));
  try(var controller=Robolectric.buildActivity(MainActivity.class).setup()){
   View root=controller.get().getWindow().getDecorView();android.widget.CompoundButton toggle=root.findViewWithTag("setting:isle_glass");assertNotNull(toggle);assertFalse(toggle.isChecked());assertNull(root.findViewWithTag("value:isle_glass"));toggle.setChecked(true);
   assertTrue(NotificationCardSurface.create(context) instanceof IsleGlassDrawable);assertEquals(0xfff5f5f5,PanOSPTheme.notificationPrimaryText(context));assertTrue(prefs.getBoolean("kyant_liquid_glass",false));assertEquals(3,prefs.getInt("liquid_blur",0));assertEquals(0,prefs.getInt("glass_opacity",99));toggle.setChecked(false);
   assertTrue(NotificationCardSurface.create(context) instanceof ReferenceGlassDrawable);
   var after=new java.util.HashMap<String,Object>(prefs.getAll());after.remove("isle_glass");assertEquals(before,after);
  }
 }
 private View find(View root,String transition){if(transition.equals(root.getTransitionName()))return root;if(root instanceof ViewGroup group)for(int i=0;i<group.getChildCount();i++){View found=find(group.getChildAt(i),transition);if(found!=null)return found;}return null;}
 @Test public void isleTakesPriorityForFrontAndRearCardsWithoutChangingTheLiquidClock(){
  context.getSharedPreferences("veil_panel",0).edit().putBoolean("isle_glass",true).putBoolean("kyant_liquid_glass",true).putString("header_clock_style","liquid").commit();
  StatusBarNotification[] notifications=new StatusBarNotification[2];for(int i=0;i<2;i++)notifications[i]=new StatusBarNotification(context.getPackageName(),context.getPackageName(),i,null,10001,0,0,new Notification.Builder(context,"test").setContentTitle("Sample "+i).build(),android.os.Process.myUserHandle(),i);
  NotificationRepository.getInstance().replaceAll(notifications,context);ShadeView view=new ShadeView(context,()->{});view.onShown();try{
   ViewGroup stack=(ViewGroup)find(view,"stack:0:"+context.getPackageName());assertNotNull(stack);for(int i=0;i<stack.getChildCount();i++)assertTrue(stack.getChildAt(i).getBackground() instanceof IsleGlassDrawable);
   assertEquals("liquid",context.getSharedPreferences("veil_panel",0).getString("header_clock_style",""));
  }finally{view.onHidden();}
 }
}
