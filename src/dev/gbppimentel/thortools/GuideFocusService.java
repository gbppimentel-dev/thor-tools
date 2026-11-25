package dev.gbppimentel.thortools;
import android.accessibilityservice.*;import android.os.*;import android.content.*;import android.database.ContentObserver;import android.provider.Settings;import android.hardware.display.DisplayManager;import android.view.*;import android.view.accessibility.*;import android.graphics.PixelFormat;import android.widget.TextView;import android.widget.FrameLayout;import java.util.*;
public class GuideFocusService extends AccessibilityService {
 static GuideFocusService instance;Handler handler=new Handler();WindowManager manager,borderManager;View gate,border;android.animation.ValueAnimator borderAnimation;TextView badge;boolean touchReturn=false;int lastDisplay=0,borderDisplay=-1;String status="Waiting for a guide";
 static void refresh(){if(instance!=null)instance.handler.post(()->{instance.refreshFocusBorder();instance.evaluate();});}
 ContentObserver settings=new ContentObserver(handler){public void onChange(boolean self){touchReturn=false;evaluate();}};
 ContentObserver focusChanges=new ContentObserver(handler){public void onChange(boolean self){refreshFocusBorder();}};
 Runnable borderPoll=new Runnable(){public void run(){refreshFocusBorder();handler.postDelayed(this,250);}};
 void refreshFocusBorder(){try{
  int focus=Settings.System.getInt(getContentResolver(),"screen_focus_lock",0);
  updateBorder(focus==1?0:focus==2?4:lastDisplay);
 }catch(Exception e){android.util.Log.w("ThorFocusBorder","Unable to update focus pulse",e);}}
 Runnable poll=new Runnable(){public void run(){evaluate();handler.postDelayed(this,500);}};
 protected void onServiceConnected(){
  instance=this;
  // A new, independent preference: old dot/indicator settings cannot suppress this pulse.
  android.content.SharedPreferences prefs=getSharedPreferences("tools",0);
  if(!prefs.contains("focus_border_pulse"))prefs.edit().putBoolean("focus_border_pulse",true).apply();
  getContentResolver().registerContentObserver(Settings.System.getUriFor("screen_focus_lock"),false,settings);
  getContentResolver().registerContentObserver(Settings.System.getUriFor("screen_focus_lock"),false,focusChanges);
  getContentResolver().registerContentObserver(Settings.System.getUriFor("focus_change"),false,focusChanges);
  handler.post(borderPoll);handler.post(poll);
 }

 int windowDisplay(int id){android.util.SparseArray<List<AccessibilityWindowInfo>> all=getWindowsOnAllDisplays();for(int i=0;i<all.size();i++)for(AccessibilityWindowInfo w:all.valueAt(i))if(w.getId()==id)return all.keyAt(i);return -1;}
 String topApp(int display){List<AccessibilityWindowInfo> list=getWindowsOnAllDisplays().get(display);String result="";int layer=Integer.MIN_VALUE;if(list!=null)for(AccessibilityWindowInfo w:list){if(w.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION||w.getLayer()<layer)continue;AccessibilityNodeInfo root=w.getRoot();if(root!=null){CharSequence p=root.getPackageName();if(p!=null){result=p.toString();layer=w.getLayer();}root.recycle();}}return result;}
 public void onAccessibilityEvent(AccessibilityEvent e){
  int type=e.getEventType();if(type==AccessibilityEvent.TYPE_VIEW_CLICKED||type==AccessibilityEvent.TYPE_VIEW_SCROLLED||type==AccessibilityEvent.TYPE_VIEW_FOCUSED){int d=windowDisplay(e.getWindowId());if(d>=0)lastDisplay=d;if(d==4)touchReturn=false;}
  refreshFocusBorder();handler.removeCallbacks(update);handler.postDelayed(update,120);
 }
 Runnable update=()->evaluate();
 void evaluate(){try{
  boolean enabled=getSharedPreferences("tools",0).getBoolean("auto_pause",false);int focus=Settings.System.getInt(getContentResolver(),"screen_focus_lock",0);
  AccessibilityNodeInfo active=getRootInActiveWindow();if(active!=null){if(!getPackageName().contentEquals(active.getPackageName()==null?"":active.getPackageName())){int d=windowDisplay(active.getWindowId());if(d>=0)lastDisplay=d;}active.recycle();}
  int control=touchReturn?0:focus==1?0:focus==2?4:lastDisplay;String top=topApp(0),bottom=topApp(4);
  refreshFocusBorder();
  boolean companion=bottom.startsWith("dev.gbppimentel.guide.")||bottom.equals("dev.gbppimentel.guides")||bottom.equals(getPackageName());
  boolean want=enabled&&control==4&&top.equals("com.retroarch.aarch64")&&companion;
  if(want){showGate();if(badge!=null)badge.setText(focus==2?"game paused · Home + L1 to resume":"game paused · tap here to resume");}else removeGate();
  status=want?"Guide Focus: RetroArch Paused":enabled?"Guide Pause Ready":"Guide Pause Off";
 }catch(Exception e){removeGate();status="Guide Pause Unavailable";}}
 void showGate(){if(gate!=null)return;try{
  android.view.Display d=((DisplayManager)getSystemService(DISPLAY_SERVICE)).getDisplay(0);Context c=createDisplayContext(d);manager=(WindowManager)c.getSystemService(WINDOW_SERVICE);
  FrameLayout layer=new FrameLayout(c);badge=new TextView(c);badge.setText("Guide Focus · Game Paused");badge.setTextSize(12);badge.setTextColor(0xffd9eafa);badge.setBackgroundColor(0xdd142131);badge.setGravity(Gravity.CENTER);layer.addView(badge,new FrameLayout.LayoutParams((int)(240*c.getResources().getDisplayMetrics().density),(int)(28*c.getResources().getDisplayMetrics().density),Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  layer.setOnTouchListener((v,event)->{if(event.getAction()==MotionEvent.ACTION_DOWN&&Settings.System.getInt(getContentResolver(),"screen_focus_lock",0)!=2){touchReturn=true;lastDisplay=0;removeGate();}return true;});gate=layer;
  WindowManager.LayoutParams p=new WindowManager.LayoutParams((int)(240*c.getResources().getDisplayMetrics().density),(int)(28*c.getResources().getDisplayMetrics().density),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;p.setTitle("Thor Guide Focus");manager.addView(gate,p);
 }catch(Exception e){gate=null;}}
 void removeGate(){if(gate!=null){try{manager.removeViewImmediate(gate);}catch(Exception ignored){}gate=null;}}
 void updateBorder(int display){
  boolean enabled=getSharedPreferences("tools",0).getBoolean("focus_border_pulse",true);
  if(!enabled){removeBorder();return;}
  // Remember the last focused display after removing the pulse, so polling does not replay it.
  if(borderDisplay==display)return;
  dismissBorder();
  try{
   android.view.Display d=((DisplayManager)getSystemService(DISPLAY_SERVICE)).getDisplay(display);if(d==null)return;
   Context c=createDisplayContext(d);borderManager=(WindowManager)c.getSystemService(WINDOW_SERVICE);
   final FocusPulseView pulse=new FocusPulseView(c);border=pulse;
   WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP;p.setFitInsetsTypes(0);p.setTitle("Controller Focus Border");
   borderManager.addView(pulse,p);borderDisplay=display;
   // Animate only once the window has real bounds and can render the first frame.
   pulse.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
    public void onLayoutChange(View v,int left,int top,int right,int bottom,int oldLeft,int oldTop,int oldRight,int oldBottom){
     if(right<=left||bottom<=top)return;pulse.removeOnLayoutChangeListener(this);
     if(border!=pulse)return;
     final android.animation.ValueAnimator animation=android.animation.ValueAnimator.ofFloat(0,1);borderAnimation=animation;
     animation.setDuration(1100);animation.setInterpolator(new android.view.animation.LinearInterpolator());
     animation.addUpdateListener(a->{pulse.phase=(Float)a.getAnimatedValue();pulse.invalidate();});
     animation.addListener(new android.animation.AnimatorListenerAdapter(){public void onAnimationEnd(android.animation.Animator a){if(border==pulse){borderAnimation=null;dismissBorder();}}});
     animation.start();
    }
   });

  }catch(Exception e){dismissBorder();borderDisplay=-1;}
 }
 static class FocusPulseView extends View {
  float phase;final float density;
  final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);final android.graphics.Path path=new android.graphics.Path();
  final android.view.animation.OvershootInterpolator pop=new android.view.animation.OvershootInterpolator(.8f);
  FocusPulseView(Context c){super(c);density=c.getResources().getDisplayMetrics().density;setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
  void frame(android.graphics.Canvas canvas,float width,int alpha){
   if(width<=0||alpha<=0)return;
   float radius=12*density;
   WindowInsets insets=getRootWindowInsets();if(insets!=null&&android.os.Build.VERSION.SDK_INT>=31){int hardware=0;for(int i=0;i<4;i++){android.view.RoundedCorner corner=insets.getRoundedCorner(i);if(corner!=null)hardware=Math.max(hardware,corner.getRadius());}if(hardware>0)radius=Math.max(0,hardware-width);}
   path.reset();path.setFillType(android.graphics.Path.FillType.EVEN_ODD);path.addRect(0,0,getWidth(),getHeight(),android.graphics.Path.Direction.CW);
   if(getWidth()>2*width&&getHeight()>2*width)path.addRoundRect(width,width,getWidth()-width,getHeight()-width,radius,radius,android.graphics.Path.Direction.CW);
   paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(0xff77ccff);paint.setAlpha(alpha);canvas.drawPath(path,paint);
  }
  protected void onDraw(android.graphics.Canvas canvas){
   float reveal=phase<.17f?pop.getInterpolation(phase/.17f):1,fade=phase<.46f?1:Math.max(0,(1-phase)/.54f),appear=Math.min(1,phase/.08f);
   float width=8*density*Math.max(0,reveal);frame(canvas,width+3*density,(int)(45*fade*appear));frame(canvas,width,(int)(220*fade*appear));

  }
 }

 void dismissBorder(){
  android.animation.ValueAnimator animation=borderAnimation;borderAnimation=null;
  if(animation!=null){animation.removeAllListeners();animation.cancel();}
  if(border!=null){try{borderManager.removeViewImmediate(border);}catch(Exception ignored){}border=null;}
 }

 void removeBorder(){dismissBorder();borderDisplay=-1;}
 public void onInterrupt(){removeGate();}
 public void onDestroy(){handler.removeCallbacksAndMessages(null);getContentResolver().unregisterContentObserver(settings);getContentResolver().unregisterContentObserver(focusChanges);removeGate();removeBorder();instance=null;super.onDestroy();}
}
