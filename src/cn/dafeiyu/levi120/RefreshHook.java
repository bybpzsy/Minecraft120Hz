package cn.dafeiyu.levi120;

import android.app.Activity;
import android.view.Window;
import android.view.WindowManager;
import java.lang.reflect.Method;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** App-scoped experiment. No system_server, thermal, CPU or GPU hooks. */
public final class RefreshHook implements IXposedHookLoadPackage {
 private static final String LEVI="org.levimc.launcher";
 private static final String MINECRAFT="com.mojang.minecraftpe";
 private static boolean supported(String p){return LEVI.equals(p)||MINECRAFT.equals(p);}
 private static final String TAG="[DaFeiYu120] ";
 private static volatile int modeId=0;
 private static volatile int reports=0;
 private static volatile float hz=120f;
 private static final ThreadLocal<Boolean> busy=new ThreadLocal<Boolean>();
 private static boolean game(Activity a){
  return MINECRAFT.equals(a.getPackageName()) ||
   (LEVI.equals(a.getPackageName()) && a.getClass().getName().endsWith(".MinecraftActivity"));
 }
 private static void note(String s){if(reports++<24)XposedBridge.log(TAG+s);}
 private static void attrs(Object p){
  if(!(p instanceof WindowManager.LayoutParams))return;
  try{
   // Scope is this package only. Preserve every unrelated window attribute.
   XposedHelpers.setFloatField(p,"preferredRefreshRate",hz);
   if(modeId!=0) XposedHelpers.setIntField(p,"preferredDisplayModeId",modeId);
  }catch(Throwable t){note("attributes unavailable: "+t.getClass().getSimpleName());}
 }
 private static void choose(Activity a){
  try{
   modeId=0;hz=120f;
   Object d=a.getWindowManager().getDefaultDisplay();
   Object current=XposedHelpers.callMethod(d,"getMode");
   int w=(Integer)XposedHelpers.callMethod(current,"getPhysicalWidth");
   int h=(Integer)XposedHelpers.callMethod(current,"getPhysicalHeight");
   Object[] modes=(Object[])XposedHelpers.callMethod(d,"getSupportedModes");
   float best=Float.MAX_VALUE; Object chosen=null;
   for(Object m:modes){
    if((Integer)XposedHelpers.callMethod(m,"getPhysicalWidth")!=w || (Integer)XposedHelpers.callMethod(m,"getPhysicalHeight")!=h)continue;
    float f=(Float)XposedHelpers.callMethod(m,"getRefreshRate");
    float dist=Math.abs(f-120f);
    if(f>=119f && f<=121f && dist<best){best=dist;chosen=m;}
   }
   if(chosen!=null){
    modeId=(Integer)XposedHelpers.callMethod(chosen,"getModeId");
    hz=(Float)XposedHelpers.callMethod(chosen,"getRefreshRate");
    note("supported mode selected id="+modeId+" Hz="+hz);
   }else note("no same-resolution 120Hz mode; requesting 120Hz without mode id");
  }catch(Throwable t){note("mode query: "+t.getClass().getSimpleName());}
 }
 private static void apply(final Activity a){
  if(!game(a)||Boolean.TRUE.equals(busy.get()))return;
  busy.set(Boolean.TRUE);
  try{
   choose(a);
   Window win=a.getWindow();
   WindowManager.LayoutParams p=win.getAttributes();attrs(p);win.setAttributes(p);
   note("game window request applied; OS may still override");
  }catch(Throwable t){note("window: "+t.getClass().getSimpleName());}
  finally{busy.remove();}
 }
 public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp)throws Throwable{
  if(!supported(lp.packageName))return;
  XposedBridge.log(TAG+"loaded process="+lp.processName+" v1.1.0");
  XposedBridge.hookAllMethods(Activity.class,"onResume",new XC_MethodHook(){
   protected void afterHookedMethod(MethodHookParam p){apply((Activity)p.thisObject);}
  });
  XposedBridge.hookAllMethods(Window.class,"setAttributes",new XC_MethodHook(){
   protected void beforeHookedMethod(MethodHookParam p){if(p.args.length>0)attrs(p.args[0]);}
  });
  try{
   Class<?> c=XposedHelpers.findClass("android.view.WindowManagerGlobal",null);
   XC_MethodHook hook=new XC_MethodHook(){
    protected void beforeHookedMethod(MethodHookParam p){for(Object x:p.args)attrs(x);}
   };
   XposedBridge.hookAllMethods(c,"addView",hook);
   XposedBridge.hookAllMethods(c,"updateViewLayout",hook);
  }catch(Throwable t){note("WindowManagerGlobal: "+t.getClass().getSimpleName());}
  try{
   Class<?> c=XposedHelpers.findClass("android.view.Surface",null);
   int count=0;
   for(Method m:c.getDeclaredMethods()){
    Class<?>[] types=m.getParameterTypes();
    if(!m.getName().equals("setFrameRate")||types.length==0||types[0]!=Float.TYPE)continue;
    XposedBridge.hookMethod(m,new XC_MethodHook(){
     protected void beforeHookedMethod(MethodHookParam p){
      float old=((Number)p.args[0]).floatValue();
      // A zero request clears a vote; leave it intact for lifecycle correctness.
      if(old>0f&&old<hz){p.args[0]=hz;note("Surface.setFrameRate "+old+" -> "+hz);}
     }
    });count++;
   }
   note("Surface overload hooks="+count+"; native direct calls are not covered");
  }catch(Throwable t){note("Surface: "+t.getClass().getSimpleName());}
 }
}
