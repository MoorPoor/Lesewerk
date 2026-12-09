package de.lesewerk.reader;
final class DramaticStyle {
 static float temperature(int base,int mood,int direction,int expression){int[] delta={0,-5,4,12,-6,16,-7,3};return Math.max(0,Math.min(.7f,(base+(mood>=0&&mood<8?delta[mood]:0)*direction*expression/10000f)/100f));}
 static void gain(float[] samples,int rate,int mood,int direction,int expression){if(mood<0||mood>=8||direction==0||expression==0)return;float[] db={0,-1,0,1.5f,-3,2,-2,-1.5f};float g=(float)Math.pow(10,db[mood]*direction*expression/200000f);int ramp=Math.max(1,rate/12);for(int i=0;i<samples.length;i++){float mix=Math.min(1f,Math.min(i,samples.length-1-i)/(float)ramp);float v=samples[i]*(1+(g-1)*mix);samples[i]=Math.max(-1f,Math.min(1f,v));}}
}
