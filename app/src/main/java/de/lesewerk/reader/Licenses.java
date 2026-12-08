package de.lesewerk.reader;
import android.app.AlertDialog;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.*;
import java.util.*;
final class Licenses {
 final MainActivity a;
 Licenses(MainActivity a){this.a=a;}
 void show(){try{String[] names=a.getAssets().list("licenses");if(names==null||names.length==0)throw new IOException("Keine Lizenzdateien");Arrays.sort(names);new AlertDialog.Builder(a).setTitle("Open-Source-Lizenzen").setItems(names,(d,i)->open(names[i])).setNegativeButton("Schließen",null).show();}catch(IOException e){a.msg(e.getMessage());}}
 void open(String name){try(InputStream in=a.getAssets().open("licenses/"+name)){TextView text=new TextView(a);text.setPadding(24,16,24,16);text.setText(new String(Books.bytes(in,8*1024*1024),java.nio.charset.StandardCharsets.UTF_8));ScrollView scroll=new ScrollView(a);scroll.addView(text);new AlertDialog.Builder(a).setTitle(name).setView(scroll).setPositiveButton("OK",null).show();}catch(IOException e){a.msg(e.getMessage());}}
}
