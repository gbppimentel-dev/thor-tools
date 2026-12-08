package dev.gbppimentel.thortools;
import android.accessibilityservice.*;import android.os.*;import android.content.*;import android.database.ContentObserver;import android.provider.Settings;import android.hardware.display.DisplayManager;import android.view.*;import android.view.accessibility.*;import android.graphics.PixelFormat;import android.widget.TextView;import android.widget.FrameLayout;import java.util.*;
public class GuideFocusService extends AccessibilityService {
 static GuideFocusService instance;Handler handler=new Handler();WindowManager manager,borderManager;View gate,border;android.animation.ValueAnimator borderAnimation;TextView badge;boolean touchReturn=false;int lastDisplay=0,borderDisplay=-1;String status="Waiting for a guide";
 static void refresh(){if(instance!=null)instance.handler.post(()->{instance.refreshFocusBorder();instance.evaluate();});}
 ContentObserver settings=new ContentObserver(handler){public void onChange(boolean self){touchReturn=false;evaluate();}};
 ContentObserver focusChanges=new ContentObserver(handler){public void onChange(boolean self){refreshFocusBorder();}};
 final BroadcastReceiver focusCommand=new BroadcastReceiver(){public void onReceive(Context context,Intent intent){
  int display=intent.getIntExtra("display",-1);
  if(!FocusBorderTracker.supported(display))return;
  borderFocus.acceptCommand(display);updateBorder(display);
 }};
 final FocusBorderTracker borderFocus=new FocusBorderTracker();
 final java.util.concurrent.ExecutorService focusReader=java.util.concurrent.Executors.newSingleThreadExecutor();
 boolean focusReadPending=false,focusServiceDestroyed=false;long lastFocusRead=-1000;
 int observedFocusDisplay=-1;String focusReadStatus="Waiting";
 int pulseRequests=0,pulseFrames=0;String pulseStatus="Idle",pulseBounds="Unknown";long nextPulseDuration=1100;
 Runnable borderPoll=new Runnable(){public void run(){refreshFocusBorder();handler.postDelayed(this,500);}};
 void refreshFocusBorder(){
  if(focusServiceDestroyed)return;
  if(!getSharedPreferences("tools",0).getBoolean("focus_border_pulse",true)){
   borderFocus.reset();removeBorder();return;
  }
  long now=SystemClock.uptimeMillis();
  if(focusReadPending||now-lastFocusRead<150)return;
  focusReadPending=true;lastFocusRead=now;
  // Per-display AccessibilityWindowInfo.isFocused() may be true on BOTH screens.
  // Read InputDispatcher's global display instead, off the accessibility/UI thread.
  focusReader.execute(()->{
   int result=-1;String readStatus="Unavailable";
   try{
    int lock=Settings.System.getInt(getContentResolver(),"screen_focus_lock",0);
    if(lock==1||lock==2){result=lock==1?0:4;readStatus="Firmware lock";}
    else{result=FocusBorderTracker.parseFocusedDisplay(readControllerFocus());readStatus=result>=0?"InputDispatcher":"No focused display";}
   }catch(Exception e){readStatus=e.getClass().getSimpleName();}
   final int display=result;final String diagnostic=readStatus;
   handler.post(()->{
    focusReadPending=false;if(focusServiceDestroyed)return;
    observedFocusDisplay=display;focusReadStatus=diagnostic;
    if(!getSharedPreferences("tools",0).getBoolean("focus_border_pulse",true)){borderFocus.reset();removeBorder();return;}
    if(borderFocus.sample(display,SystemClock.uptimeMillis())>=0)updateBorder(display);
   });
  });
 }
 String readControllerFocus()throws Exception{
  android.os.IBinder binder=(android.os.IBinder)Class.forName("android.os.ServiceManager").getMethod("getService",String.class).invoke(null,"PServerBinder");
  if(binder==null)throw new IllegalStateException("AYN focus service unavailable");
  Parcel in=Parcel.obtain(),out=Parcel.obtain();
  try{
   // Fixed read-only query; never writes focus, launches apps or injects input.
   in.writeStringArray(new String[]{"dumpsys input | grep -m1 FocusedDisplayId","0"});
   if(!binder.transact(0,in,out,0))throw new IllegalStateException("Focus read failed");
   byte[] data=out.createByteArray();return data==null?"":new String(data,java.nio.charset.StandardCharsets.UTF_8);
  }finally{in.recycle();out.recycle();}
 }
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){
  out.println("Thor Tools focus border: enabled="+getSharedPreferences("tools",0).getBoolean("focus_border_pulse",true)+" observedDisplay="+observedFocusDisplay+" source="+focusReadStatus+" confirmedDisplay="+borderFocus.confirmedDisplay());
  out.println("Border render: requests="+pulseRequests+" frames="+pulseFrames+" lastDisplay="+borderDisplay+" bounds="+pulseBounds+" status="+pulseStatus);
  if(java.util.Arrays.asList(args).contains("--preview-border"))handler.post(()->{if(FocusBorderTracker.supported(observedFocusDisplay)){nextPulseDuration=2400;updateBorder(observedFocusDisplay);}});
  try{out.println("Global focus read-only probe="+FocusBorderTracker.parseFocusedDisplay(readControllerFocus()));}
  catch(Exception e){out.println("Global focus probe unavailable: "+e.getClass().getSimpleName());}
 }
 Runnable poll=new Runnable(){public void run(){evaluate();handler.postDelayed(this,500);}};
 protected void onServiceConnected(){
  instance=this;
  registerReceiver(focusCommand,new IntentFilter("dev.gbppimentel.thortools.FOCUS_COMMAND"),"dev.gbppimentel.thortools.permission.FOCUS_PULSE",handler,Context.RECEIVER_EXPORTED);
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
  // The focus tracker de-duplicates changes; do not suppress a later request here.
  pulseRequests++;dismissBorder();
  try{
   android.view.Display d=((DisplayManager)getSystemService(DISPLAY_SERVICE)).getDisplay(display);
   if(d==null){pulseStatus="Display unavailable";return;}
   Context c=Build.VERSION.SDK_INT>=31?createWindowContext(d,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,null):createDisplayContext(d).createWindowContext(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,null);
   borderManager=(WindowManager)c.getSystemService(WINDOW_SERVICE);
   final FocusPulseView pulse=new FocusPulseView(c);border=pulse;
   WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP;p.setFitInsetsTypes(0);p.setTitle("Controller Focus Border");
   pulseStatus="Attaching";borderDisplay=display;borderManager.addView(pulse,p);
  }catch(Exception e){pulseStatus=e.toString();android.util.Log.w("ThorFocusBorder","Border window failed",e);dismissBorder();}
 }
 class FocusPulseView extends View {
  float phase=.08f;final float density;long start=-1;final long duration=nextPulseDuration;
  final Runnable animate=new Runnable(){public void run(){
   if(border!=FocusPulseView.this||!isAttachedToWindow())return;
   if(getWidth()==0||getHeight()==0){postOnAnimation(this);return;}
   long now=SystemClock.uptimeMillis();if(start<0)start=now;
   phase=Math.min(1f,(now-start)/(float)duration);invalidate();
   if(phase<1)postOnAnimation(this);else{pulseStatus="Finished";dismissBorder();}
  }};
  protected void onAttachedToWindow(){super.onAttachedToWindow();postOnAnimation(animate);}
  protected void onDetachedFromWindow(){removeCallbacks(animate);super.onDetachedFromWindow();}
  final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);final android.graphics.Path path=new android.graphics.Path();
  final android.view.animation.OvershootInterpolator pop=new android.view.animation.OvershootInterpolator(.8f);
  FocusPulseView(Context c){super(c);nextPulseDuration=1100;density=c.getResources().getDisplayMetrics().density;setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
  void frame(android.graphics.Canvas canvas,float width,int alpha){
   if(width<=0||alpha<=0)return;
   float radius=12*density;
   WindowInsets insets=getRootWindowInsets();if(insets!=null&&android.os.Build.VERSION.SDK_INT>=31){int hardware=0;for(int i=0;i<4;i++){android.view.RoundedCorner corner=insets.getRoundedCorner(i);if(corner!=null)hardware=Math.max(hardware,corner.getRadius());}if(hardware>0)radius=Math.max(0,hardware-width);}
   path.reset();path.setFillType(android.graphics.Path.FillType.EVEN_ODD);path.addRect(0,0,getWidth(),getHeight(),android.graphics.Path.Direction.CW);
   if(getWidth()>2*width&&getHeight()>2*width)path.addRoundRect(width,width,getWidth()-width,getHeight()-width,radius,radius,android.graphics.Path.Direction.CW);
   paint.setStyle(android.graphics.Paint.Style.FILL);paint.setColor(0xff77ccff);paint.setAlpha(alpha);canvas.drawPath(path,paint);
  }
  protected void onDraw(android.graphics.Canvas canvas){
   pulseFrames++;pulseStatus="Drawing";int[] location=new int[2];getLocationOnScreen(location);pulseBounds=getWidth()+"x"+getHeight()+" at "+location[0]+","+location[1]+" display="+getDisplay().getDisplayId();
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
 public void onDestroy(){focusServiceDestroyed=true;focusReader.shutdownNow();unregisterReceiver(focusCommand);handler.removeCallbacksAndMessages(null);getContentResolver().unregisterContentObserver(settings);getContentResolver().unregisterContentObserver(focusChanges);removeGate();removeBorder();instance=null;super.onDestroy();}
}
