package com.ubai.veilpanel.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(org.robolectric.RobolectricTestRunner.class) @Config(sdk=35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class NotificationStackLayoutTest {
 private static class TestCard extends View implements NotificationStackLayout.Card {
  TestCard(Context context,int color){super(context);setBackgroundColor(color);}
 }

 private static final class Fixture {
  final PanelContentViewport viewport;final NotificationStackLayout cards;final ElasticPanelScrollView scroll;final LinearLayout content;final int[] draws=new int[8];final float density;final float[][] matrices=new float[8][9];int clicks;
  int dp(float value){return Math.round(value*density);}
  Fixture(Activity host){
   density=host.getResources().getDisplayMetrics().density;viewport=new PanelContentViewport(host);scroll=new ElasticPanelScrollView(host);cards=new NotificationStackLayout(host);
   int[] colours={Color.RED,Color.GREEN,Color.BLUE,Color.YELLOW,Color.CYAN,Color.WHITE,Color.LTGRAY,Color.DKGRAY};
   for(int i=0;i<colours.length;i++){final int row=i,colour=colours[i];View child=new TestCard(host,colour){@Override protected void onDraw(Canvas canvas){draws[row]++;canvas.getMatrix().getValues(matrices[row]);}};child.setOnClickListener(v->clicks++);cards.addView(child,new LinearLayout.LayoutParams(dp(200),dp(100)));}
   content=new LinearLayout(host);
   content.setOrientation(LinearLayout.VERTICAL);
   content.setClipChildren(false);
   content.setClipToPadding(false);
   cards.setClipChildren(false);
   content.addView(cards,new LinearLayout.LayoutParams(-1,-2));
   scroll.addView(content);viewport.addView(scroll,new FrameLayout.LayoutParams(-1,-1));host.setContentView(viewport);
   viewport.measure(View.MeasureSpec.makeMeasureSpec(dp(200),View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(dp(400),View.MeasureSpec.EXACTLY));viewport.layout(0,0,dp(200),dp(400));
  }
  void stack(boolean enabled){viewport.setBottomStack(enabled?dp(80):0);cards.setBottomStack(enabled?viewport:null,dp(80),dp(72));}
  Bitmap render(){Bitmap image=Bitmap.createBitmap(dp(200),dp(400),Bitmap.Config.ARGB_8888);image.eraseColor(Color.BLACK);viewport.draw(new Canvas(image));return image;}
  int pixel(Bitmap image,int x,int y){return image.getPixel(dp(x),dp(y));}
 }
 @Test public void cardsCompressIntoOpaquePeekingLayersAndKeepButtonsClear(){
  try(var host=Robolectric.buildActivity(Activity.class).setup()){
   Fixture f=new Fixture(host.get());f.stack(true);Bitmap image=f.render();
   assertEquals(Color.RED,f.pixel(image,100,50));assertEquals(Color.YELLOW,f.pixel(image,100,280));assertEquals(Color.CYAN,f.pixel(image,100,300));
   assertEquals("Shrinking sides reveal wallpaper",Color.BLACK,f.pixel(image,2,280));assertEquals(Color.BLACK,f.pixel(image,100,310));assertEquals(Color.BLACK,f.pixel(image,100,350));
   for(int count:f.draws)assertTrue("Each card is drawn at most once",count<=1);
   image.recycle();
  }
 }
 @Test public void stackedCardsUseUniformScaleWithoutSkewOrPerspective(){
  try(var host=Robolectric.buildActivity(Activity.class).setup()){
   Fixture f=new Fixture(host.get());f.stack(true);f.render().recycle();
   assertTrue(f.matrices[2][android.graphics.Matrix.MSCALE_X]<1);
   for(int row=0;row<f.draws.length;row++)if(f.draws[row]>0){float[] m=f.matrices[row];
    assertEquals(m[android.graphics.Matrix.MSCALE_X],m[android.graphics.Matrix.MSCALE_Y],.0001f);
    assertEquals(0,m[android.graphics.Matrix.MSKEW_X],.0001f);assertEquals(0,m[android.graphics.Matrix.MSKEW_Y],.0001f);
    assertEquals(0,m[android.graphics.Matrix.MPERSP_0],0);assertEquals(0,m[android.graphics.Matrix.MPERSP_1],0);
   }
   assertEquals(0,f.draws[5]);
  }
 }
 @Test public void foregroundAndRearCardsContinueToScaleAsTheyScroll(){
  try(var host=Robolectric.buildActivity(Activity.class).setup()){
   Fixture f=new Fixture(host.get());
   f.stack(true);
   f.render().recycle();
   assertEquals(1,f.draws[2]);
   assertEquals(1,f.draws[3]);
   assertEquals(1,f.draws[4]);
   float before=f.matrices[3][android.graphics.Matrix.MSCALE_X];
   f.scroll.scrollTo(0,f.dp(35));
   f.render().recycle();
   assertTrue(f.matrices[3][android.graphics.Matrix.MSCALE_X]>before);
  }
 }
 @Test public void swipeCanMoveIntoPanelSideMarginsWhileStackingIsEnabled(){
  try(var host=Robolectric.buildActivity(Activity.class).setup()){
   Fixture f=new Fixture(host.get());
   f.content.setPadding(f.dp(20),0,f.dp(20),0);
   f.viewport.measure(View.MeasureSpec.makeMeasureSpec(f.dp(200),View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(f.dp(400),View.MeasureSpec.EXACTLY));
   f.viewport.layout(0,0,f.dp(200),f.dp(400));
   f.cards.getChildAt(0).setTranslationX(-f.dp(14));
   f.stack(true);
   Bitmap image=f.render();
   assertEquals(Color.RED,f.pixel(image,10,50));
   image.recycle();
  }
 }
 @Test public void scrollingBackReversesTheProjectionAndDisablingRestoresNormalLayout(){
  try(var host=Robolectric.buildActivity(Activity.class).setup()){
   Fixture f=new Fixture(host.get());f.stack(false);Bitmap plain=f.render();assertEquals(Color.YELLOW,f.pixel(plain,100,310));
   f.stack(true);Bitmap before=f.render();f.scroll.scrollTo(0,f.dp(200));Bitmap moved=f.render();assertEquals(Color.BLUE,f.pixel(moved,100,50));
   f.scroll.scrollTo(0,0);Bitmap returned=f.render();assertTrue(before.sameAs(returned));f.stack(false);Bitmap restored=f.render();assertTrue(plain.sameAs(restored));
   for(int i=0;i<f.cards.getChildCount();i++){View card=f.cards.getChildAt(i);assertEquals(1,card.getScaleX(),0);assertEquals(1,card.getScaleY(),0);assertEquals(0,card.getTranslationY(),0);}
   plain.recycle();before.recycle();moved.recycle();returned.recycle();restored.recycle();
  }
 }
 @Test public void scrollUpdatesShelfBeforeHardwareDisplayListRecording(){
  try(var host=Robolectric.buildActivity(Activity.class).setup()){
   Fixture f=new Fixture(host.get());f.stack(true);f.render().recycle();
   float before=org.robolectric.util.ReflectionHelpers.getField(f.cards,"hinge");
   f.scroll.scrollTo(0,f.dp(200));f.viewport.getViewTreeObserver().dispatchOnPreDraw();
   float after=org.robolectric.util.ReflectionHelpers.getField(f.cards,"hinge");assertEquals(before+f.dp(200),after,.01f);
   f.stack(false);assertFalse(org.robolectric.util.ReflectionHelpers.<Boolean>getField(f.cards,"watching"));
  }
 }
 @Test public void projectedRowsCannotActivateAnUntransformedNotificationAction(){
  try(var host=Robolectric.buildActivity(Activity.class).setup()){
   Fixture f=new Fixture(host.get());f.stack(true);f.render().recycle();
   MotionEvent event=MotionEvent.obtain(0,0,MotionEvent.ACTION_DOWN,f.dp(100),f.dp(290),0);assertFalse(f.cards.dispatchTouchEvent(event));event.recycle();assertEquals(0,f.clicks);
   for(int action:new int[]{MotionEvent.ACTION_DOWN,MotionEvent.ACTION_UP}){event=MotionEvent.obtain(0,10,action,f.dp(100),f.dp(50),0);f.cards.dispatchTouchEvent(event);event.recycle();}
   org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();assertEquals(1,f.clicks);
  }
 }
}
