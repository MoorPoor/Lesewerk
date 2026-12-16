package de.lesewerk.reader;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.*;
/** Device-band controls; smooth interpolation is a visual guide, not measured response. */
final class ToneCurve extends View {
 private final int[] hz; private final SharedPreferences prefs; private final Runnable changed; private final Paint p=new Paint(3); private int active=-1;
 ToneCurve(Context c,int[] bands,SharedPreferences p,Runnable r){super(c);hz=bands.clone();prefs=p;changed=r;setContentDescription("Equalizer: Frequenzpunkte ziehen");}
 float left(){return 30*getResources().getDisplayMetrics().density;} float right(){return getWidth()-left()/2;} float top(){return 15*getResources().getDisplayMetrics().density;} float bottom(){return getHeight()-30*getResources().getDisplayMetrics().density;}
 float x(int i){return hz.length==1?(left()+right())/2:left()+(right()-left())*(float)(Math.log((double)hz[i]/hz[0])/Math.log((double)hz[hz.length-1]/hz[0]));}
 float y(float db){return top()+(12-db)*(bottom()-top())/24;}
 float db(int i){return (float)Math.max(-12,Math.min(12,PlaybackTone.gain(prefs,hz[i])));}

 @Override protected void onDraw(Canvas c){super.onDraw(c);p.setTextSize(10*getResources().getDisplayMetrics().scaledDensity);p.setStrokeWidth(1);for(int g=-12;g<=12;g+=6){p.setColor(g==0?0xff777b74:0xff363a35);c.drawLine(left(),y(g),right(),y(g),p);p.setColor(0xffb0b4aa);c.drawText(""+g,0,y(g)+4,p);}float px=x(0),py=y(db(0));p.setStrokeWidth(3*getResources().getDisplayMetrics().density);for(int i=1;i<hz.length;i++){for(int k=1;k<=24;k++){float t=k/24f, sm=t*t*(3-2*t), gain=db(i-1)+(db(i)-db(i-1))*sm;float nx=x(i-1)+(x(i)-x(i-1))*t,ny=y(gain);float red=Math.max(0,Math.min(1,(gain-4)/8));p.setColor(Color.rgb(245,(int)(155*(1-red)+45*red),(int)(80*(1-red)+45*red)));c.drawLine(px,py,nx,ny,p);px=nx;py=ny;}}for(int i=0;i<hz.length;i++){p.setColor(0xfff39a50);c.drawCircle(x(i),y(db(i)),6*getResources().getDisplayMetrics().density,p);p.setColor(0xffeae5da);String t=hz[i]>=1000?String.format(java.util.Locale.US,"%.1fk",hz[i]/1000f):""+hz[i];c.drawText(t,x(i)-p.measureText(t)/2,getHeight()-8,p);}}
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){active=0;for(int i=1;i<hz.length;i++)if(Math.abs(x(i)-e.getX())<Math.abs(x(active)-e.getX()))active=i;getParent().requestDisallowInterceptTouchEvent(true);}if(active<0)return false;if(e.getActionMasked()==MotionEvent.ACTION_DOWN||e.getActionMasked()==MotionEvent.ACTION_MOVE){float gain=12-24*(e.getY()-top())/(bottom()-top());float tilt=(float)PlaybackTone.gain(prefs,hz[active])-(prefs.getInt("toneBand."+hz[active],12)-12);int v=Math.max(0,Math.min(24,Math.round(gain-tilt)+12));prefs.edit().putInt("toneBand."+hz[active],v).apply();changed.run();invalidate();return true;}if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){active=-1;getParent().requestDisallowInterceptTouchEvent(false);performClick();return true;}return true;}
 @Override public boolean performClick(){super.performClick();return true;}
}
