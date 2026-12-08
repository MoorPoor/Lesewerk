package de.lesewerk.reader;
import java.util.*;
public class SoundPlanTest {public static void main(String[] args){List<String> t=new ArrayList<>(Collections.nCopies(40,"Die Möwen riefen."));int[] a=SoundPlan.build(t,1);if(a[0]!=4||a[1]!=-1||a[18]!=4||a[36]!=4)throw new AssertionError();for(int x:SoundPlan.build(t,0))if(x!=-1)throw new AssertionError();if(SoundPlan.detect("Der Wal blies eine Fontäne.")!=6||SoundPlan.detect("Er dachte nach.")!=-1)throw new AssertionError();System.out.println("SoundPlan OK");}}
