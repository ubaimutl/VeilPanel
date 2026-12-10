package com.ubai.veilpanel.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

/** A scroll-driven shelf of cards above the bottom shortcuts. Layout positions
 * stay untouched: scrolling back unfolds each card along the same path. */
final class NotificationStackLayout extends LinearLayout {
 interface Card {}

 private View viewport;
 private int clearHeight,depth;
 private float hinge,tail,touchLimit,viewportLeft;
 private int firstStacked,foregroundCard;
 private boolean watching;
 private final android.view.ViewTreeObserver.OnPreDrawListener refreshShelf=()->{
  if(viewport!=null){float previous=hinge;updateShelf();if(Math.abs(previous-hinge)>.01f)invalidate();}
  return true;
 };
 private void watch(){if(viewport!=null&&!watching){viewport.getViewTreeObserver().addOnPreDrawListener(refreshShelf);watching=true;}}
 private void unwatch(){if(watching&&viewport!=null&&viewport.getViewTreeObserver().isAlive())viewport.getViewTreeObserver().removeOnPreDrawListener(refreshShelf);watching=false;}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();watch();}
 @Override protected void onDetachedFromWindow(){unwatch();super.onDetachedFromWindow();}
 NotificationStackLayout(Context context){super(context);setOrientation(VERTICAL);}
 void setBottomStack(View viewport,int clearHeight,int depth){
  unwatch();this.viewport=viewport;this.clearHeight=Math.max(0,clearHeight);this.depth=Math.max(1,depth);
  setChildrenDrawingOrderEnabled(viewport!=null);watch();invalidate();
 }
 private void updateShelf(){
  // Work in layout coordinates, including the side margins outside the list.
  float x=0,y=0;
  View node=this;
  while(node!=viewport&&node.getParent() instanceof View parent){
   x+=node.getLeft()-parent.getScrollX();
   y+=node.getTop()+node.getTranslationY()-parent.getScrollY();
   node=parent;
  }
  viewportLeft=-x;
  tail=viewport.getHeight()-clearHeight-16*getResources().getDisplayMetrics().density-y;
  hinge=tail-depth;touchLimit=hinge;firstStacked=getChildCount();foregroundCard=-1;
  for(int i=0;i<getChildCount();i++){
   View child=getChildAt(i);
   if(child.getVisibility()!=VISIBLE||child.getY()+child.getHeight()<=hinge)continue;
   if(firstStacked==getChildCount()){
    firstStacked=i;
    touchLimit=Math.min(hinge,child.getY());
   }
   if(child instanceof Card){foregroundCard=i;break;}
  }
 }
 @Override protected int getChildDrawingOrder(int count,int position){return viewport==null?position:count-1-position;}
 @Override protected void dispatchDraw(Canvas canvas){
  if(viewport==null){super.dispatchDraw(canvas);return;}
  updateShelf();
  int saved=canvas.save();
  canvas.clipRect(viewportLeft,0,viewportLeft+viewport.getWidth(),Math.max(0,tail));
  super.dispatchDraw(canvas);
  canvas.restoreToCount(saved);
 }
 @Override protected boolean drawChild(Canvas canvas,View child,long drawingTime){
  if(viewport==null)return super.drawChild(canvas,child,drawingTime);
  float top=child.getY(),height=child.getHeight(),bottom=top+height;
  if(bottom<=hinge)return super.drawChild(canvas,child,drawingTime);
  int index=indexOfChild(child);
  if(index>firstStacked+2||height<=0)return false;
  float over=Math.max(0,bottom-hinge);
  float progress=1-(float)Math.exp(-over/(height+depth));
  float scale=1-.14f*progress;
  float projectedBottom=hinge+depth*(1-(float)Math.exp(-over/depth));
  float projectedTop=projectedBottom-height*scale;
  float cx=child.getX()+child.getWidth()*.5f;
  int saved=canvas.save();
  // Keep the first real card readable when a section heading leads the fold.
  // Rear rows still follow the original scaling curve as they scroll.
  if(top>=hinge&&index!=foregroundCard)canvas.clipRect(viewportLeft,hinge,viewportLeft+viewport.getWidth(),tail);
  canvas.translate(cx,projectedTop);canvas.scale(scale,scale);canvas.translate(-cx,-top);
  boolean result=super.drawChild(canvas,child,drawingTime);canvas.restoreToCount(saved);return result;
 }
 @Override public boolean dispatchTouchEvent(MotionEvent event){
  if(viewport!=null&&event.getActionMasked()==MotionEvent.ACTION_DOWN){
   updateShelf();
   if(event.getY()>=touchLimit)return false;
  }
  return super.dispatchTouchEvent(event);
 }
}
