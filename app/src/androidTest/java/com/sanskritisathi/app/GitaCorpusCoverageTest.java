package com.sanskritisathi.app;

import static org.junit.Assert.*;
import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@RunWith(AndroidJUnit4.class)
public class GitaCorpusCoverageTest {
 private String read(Context c,String path)throws Exception{
  try(InputStream in=c.getAssets().open(path);ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);
   return out.toString(StandardCharsets.UTF_8.name());
  }
 }
 @Test public void corpusHas700VersesAndHonestFieldCoverage()throws Exception{
  Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
  JSONArray verses=new JSONArray(read(c,"gita/gita_verses.json"));assertEquals(700,verses.length());
  int[] count=new int[7];String[] keys={"sa","hi","en","gu","meaning_hi","meaning_en","meaning_gu"};
  for(int i=0;i<verses.length();i++){JSONObject v=verses.getJSONObject(i);for(int k=0;k<keys.length;k++)if(!v.optString(keys[k],"").trim().isEmpty())count[k]++;}
  assertArrayEquals(new int[]{700,700,700,320,700,659,320},count);
 }
 @Test public void noVideoIntegrationInScriptureCorpus()throws Exception{
  Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
  String s=read(c,"gita/gita_verses.json").toLowerCase(java.util.Locale.ROOT);
  assertFalse(s.contains("youtube"));assertFalse(s.contains("video_url"));
 }
}