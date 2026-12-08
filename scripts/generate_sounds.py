#!/usr/bin/env python3
"""Original procedural sound sketches, not recordings or AI generated. Requires numpy, scipy, ffmpeg."""
import numpy as np
from scipy.signal import butter,sosfilt
import subprocess, pathlib
R=24000; rng=np.random.default_rng(75)
out=pathlib.Path(__file__).resolve().parents[1]/'app/src/main/assets/sounds';out.mkdir(parents=True,exist_ok=True)
def noise(t,lo,hi):
 return sosfilt(butter(2,[lo,hi],fs=R,btype='bandpass',output='sos'),rng.normal(size=len(t)))
def pulse(t,at,d):
 x=np.maximum(0,(t-at)/d);return np.where(t>=at,np.exp(-x)*np.minimum(1,x*15),0)
def chirp(t,at,d,f,fall):
 x=np.clip(t-at,0,d);return np.sin(2*np.pi*(f*x+fall*x*x/(2*d)))*np.sin(np.pi*x/d)**2
for name,d in [('sea',9),('rain',8),('wind',8),('thunder',6),('gulls',6),('rigging',5),('whale',4),('steps',5)]:
 t=np.arange(R*d)/R
 if name=='sea': x=noise(t,100,3200)*(.2+.8*np.sin(2*np.pi*.17*t)**4)+noise(t,40,400)*.7
 elif name=='rain': x=noise(t,700,7000)*.6+noise(t,100,800)*.25
 elif name=='wind': x=noise(t,75,750)*(.45+.35*np.sin(2*np.pi*.29*t)+.18*np.sin(2*np.pi*.61*t))
 elif name=='thunder': x=noise(t,25,240)*sum(pulse(t,a,.9) for a in [.5,.8,1.3,2.1])
 elif name=='gulls': x=sum(chirp(t,a,.55,850,-350)+.25*chirp(t,a,.55,1700,-700) for a in [.5,1.25,3.3,4.0])+noise(t,300,1500)*.035
 elif name=='rigging': x=sum((chirp(t,a,.8,210,-85)+.3*chirp(t,a,.8,480,150))*0.3+noise(t,150,1800)*pulse(t,a,.2) for a in [.4,1.6,3.1])
 elif name=='whale': x=noise(t,350,3800)*pulse(t,.4,.45)+noise(t,60,350)*pulse(t,.4,.6)*.8
 else: x=sum((noise(t,100,1400)+.4*np.sin(2*np.pi*90*t))*pulse(t,a,.075)*(1 if j%2==0 else .6) for j,a in enumerate([.35,.86,1.65,2.16,2.95,3.46,4.25]))
 x*=np.minimum(1,t/.35)*np.minimum(1,(d-t)/.55);x=x/max(np.max(np.abs(x)),1e-8)*.65
 subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y','-f','f32le','-ar',str(R),'-ac','1','-i','-','-c:a','libvorbis','-q:a','3',str(out/(name+'.ogg'))],input=x.astype('<f4').tobytes(),check=True)
