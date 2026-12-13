package blusunrize.immersiveengineering.common.util.update;
import com.google.gson.stream.*;
import java.io.*;
import java.net.*;
import blusunrize.immersiveengineering.common.util.IELogger;

public final class UpdateCheckerTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static void t(JsonToken token,Object value){JsonReader.add(token,value);}
 static void field(String key,JsonToken token,Object value){t(JsonToken.NAME,key);t(token,value);}
 static void release(String tag,boolean draft,boolean pre){t(JsonToken.BEGIN_OBJECT,null);field("tag_name",JsonToken.STRING,tag);field("draft",JsonToken.BOOLEAN,draft);field("prerelease",JsonToken.BOOLEAN,pre);t(JsonToken.END_OBJECT,null);}
 static JsonReader reader(){return new JsonReader(new StringReader(""));}
 static class Fake extends HttpURLConnection {
  int status=200; boolean opened,closed; ByteArrayInputStream data=new ByteArrayInputStream(new byte[0]);
  Fake()throws Exception{super(new URL("https://example.invalid"));}
  public void connect(){} public void disconnect(){} public boolean usingProxy(){return false;}
  public int getResponseCode(){return status;}
  public InputStream getInputStream(){opened=true;return new FilterInputStream(data){public void close() throws IOException{closed=true;super.close();}};}
 }
 public static void main(String[] args)throws Exception {
  String ru="Доступна новая версия Immersive Engineering: v0.8.148 (у вас v0.8.147). Скачать: "+UpdateChecker.RELEASES_PAGE;
  String en="[Immersive Engineering] A new version is available v0.8.148 (installed v0.8.147). Download: "+UpdateChecker.RELEASES_PAGE;
  check(ru.equals(UpdateChecker.updateMessage("0.8.148","0.8.147",new java.util.Locale("ru","RU"))));
  check(("Доступна новая версия Immersive Engineering: v0.8.154 (у вас v0.8.153). Скачать: "+UpdateChecker.RELEASES_PAGE).equals(UpdateChecker.updateMessage("0.8.154","0.8.153",new java.util.Locale("ru"))));
  check(en.equals(UpdateChecker.updateMessage("v0.8.148","v0.8.147",java.util.Locale.US)));
  check(en.equals(UpdateChecker.updateMessage("0.8.148","0.8.147",null)));
  check("v0.8.143".equals(UpdateChecker.displayVersion("0.8.143")));
  check("v0.8.143".equals(UpdateChecker.displayVersion("v0.8.143")));
  check("${version}".equals(UpdateChecker.displayVersion("${version}")));
  java.util.Locale russian=new java.util.Locale("ru","RU"),english=java.util.Locale.US;
  String actual="[Immersive Engineering] Проверка обновлений: установлена актуальная версия v0.8.173 (последний релиз v0.8.173).";
  check(actual.equals(UpdateChecker.statusMessage("0.8.173","v0.8.173",russian)));
  if("ru".equals(System.getProperty("user.language")))
   check(actual.equals(UpdateChecker.statusMessage("0.8.173","0.8.173",java.util.Locale.getDefault())));
  check("[Immersive Engineering] Update check: installed version v0.8.173 is up to date (latest release v0.8.173).".equals(UpdateChecker.statusMessage("v0.8.173","0.8.173",english)));
  check(UpdateChecker.statusMessage("0.8.174","0.8.173",russian).contains("новее последнего найденного совместимого релиза v0.8.173"));
  check(UpdateChecker.statusMessage("0.8.173",null,russian).contains("совместимые релизы не найдены"));
  check(!UpdateChecker.statusMessage("0.8.173",null,russian).contains("актуальная версия"));
  check(UpdateChecker.statusMessage("0.8.173","0.12.999",russian).contains("совместимые релизы не найдены"));
  check(UpdateChecker.unavailableMessage(russian).contains("Проверка обновлений недоступна"));
  String haswell=System.getProperty("haswellcore.language");
  if("ru".equals(haswell)) {
   check("ru".equals(UpdateChecker.loggingLocale().getLanguage()));
   check(actual.equals(UpdateChecker.statusMessage("0.8.173","0.8.173",UpdateChecker.loggingLocale())));
   check(UpdateChecker.unavailableMessage(UpdateChecker.loggingLocale()).contains("Проверка обновлений недоступна"));
   check(UpdateChecker.updateMessage("0.8.174","0.8.173",UpdateChecker.loggingLocale()).startsWith("Доступна"));

  }
  if("en".equals(haswell)) {
   check("en".equals(UpdateChecker.loggingLocale().getLanguage()));
   check(UpdateChecker.statusMessage("0.8.173","0.8.173",UpdateChecker.loggingLocale()).contains("is up to date"));
  }
  if(haswell==null) check(UpdateChecker.loggingLocale().equals(java.util.Locale.getDefault()));
  try {
   System.setProperty("haswellcore.language"," RU-ru ");check("ru".equals(UpdateChecker.loggingLocale().getLanguage()));
   System.setProperty("haswellcore.language","en_US");check("en".equals(UpdateChecker.loggingLocale().getLanguage()));
   System.setProperty("haswellcore.language","unknown");check(UpdateChecker.loggingLocale().equals(java.util.Locale.getDefault()));
   System.setProperty("haswellcore.language","");check(UpdateChecker.loggingLocale().equals(java.util.Locale.getDefault()));
  } finally {if(haswell==null)System.clearProperty("haswellcore.language");else System.setProperty("haswellcore.language",haswell);}


  IELogger.level=null; IELogger.message=null;
  UpdateChecker.report("0.8.173","0.8.173",russian,true);check(IELogger.level==null && IELogger.message==null && UpdateChecker.availableVersion()==null);
  UpdateChecker.report("0.8.173","0.8.172",english,true);check(IELogger.level==null && IELogger.message==null);
  UpdateChecker.report("0.8.173",null,russian,true);check(IELogger.level==null && IELogger.message==null);
  UpdateChecker.report("0.8.173","0.12.999",russian,true);check(IELogger.level==null && IELogger.message==null);
  // Physical client: update remains available to chat, with no separate warning.
  UpdateChecker.report("0.8.173","0.8.174",english,false);
  check(IELogger.level==null && IELogger.message==null && "0.8.174".equals(UpdateChecker.availableVersion()));
  // A dedicated server has no client chat, so its localized warning remains.
  UpdateChecker.report("0.8.173","0.8.174",russian,true);
  check("WARN".equals(IELogger.level) && UpdateChecker.updateMessage("0.8.174","0.8.173",russian).equals(IELogger.message));
  IELogger.level=null;IELogger.message=null;
  UpdateChecker.report("0.8.173","0.8.174",english,true);
  check("WARN".equals(IELogger.level) && UpdateChecker.updateMessage("0.8.174","0.8.173",english).equals(IELogger.message));

  check(ReleaseVersion.parse("v0.8.143").compareTo(ReleaseVersion.parse("0.8.99"))>0);
  check(ReleaseVersion.parse("0.8.0009").compareTo(ReleaseVersion.parse("0.8.9"))==0);
  check(ReleaseVersion.parse("0.8.9999999999999999999").compareTo(ReleaseVersion.parse("0.8.10"))>0);
  for(String invalid:new String[]{"${version}","0.8.1-rc1","0.8","vv0.8.1","v0.8.1\n","0.8.123456789012345678901234567890123"}) check(ReleaseVersion.parse(invalid)==null);
  check(!ReleaseVersion.parse("0.12.1").sameLine(ReleaseVersion.parse("0.8.142")));
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);
  release("v0.8.145",false,false);release("v0.12.999",false,false);release("v0.8.999",true,false);
  release("v0.8.800",false,true);release("v0.8.150",false,false);release("v0.8.151-rc1",false,false);release("v0.8.149",false,false);
  t(JsonToken.END_ARRAY,null);check("0.8.150".equals(UpdateChecker.findLatest(reader(),"0.8.142")));
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);release("v0.8.142",false,false);t(JsonToken.END_ARRAY,null);check("0.8.142".equals(UpdateChecker.findLatest(reader(),"0.8.142")));
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);release("v0.8.9",false,false);release("v0.8.11",false,false);release("v0.8.10",false,false);t(JsonToken.END_ARRAY,null);
  check("0.8.11".equals(UpdateChecker.findLatest(reader(),"0.8.173")));
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);release("v0.12.999",false,false);release("v0.8.999",true,false);release("v0.8.888",false,true);t(JsonToken.END_ARRAY,null);
  check(UpdateChecker.findLatest(reader(),"0.8.173")==null);
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);t(JsonToken.BEGIN_OBJECT,null);field("tag_name",JsonToken.STRING,"v0.8.999");field("draft",JsonToken.BOOLEAN,false);t(JsonToken.END_OBJECT,null);t(JsonToken.END_ARRAY,null);check(UpdateChecker.findLatest(reader(),"0.8.142")==null);
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);for(int i=0;i<21;i++)release("v0.8.999",false,false);t(JsonToken.END_ARRAY,null);try{UpdateChecker.findLatest(reader(),"0.8.142");throw new AssertionError();}catch(IOException expected){}
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);release("v0.8.143",false,false);t(JsonToken.END_ARRAY,null);
  Fake f=new Fake();check("0.8.143".equals(UpdateChecker.fetch(f,"0.8.142")) && f.opened && f.closed);
  check(f.getConnectTimeout()==5000 && f.getReadTimeout()==5000 && !f.getInstanceFollowRedirects());
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);release("v0.8.173",false,false);t(JsonToken.END_ARRAY,null);
  Fake equal=new Fake();check("0.8.173".equals(UpdateChecker.fetch(equal,"0.8.173")) && equal.closed);
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);release("v0.8.172",false,false);t(JsonToken.END_ARRAY,null);
  Fake older=new Fake();check("0.8.172".equals(UpdateChecker.fetch(older,"0.8.173")));
  JsonReader.reset();t(JsonToken.BEGIN_ARRAY,null);t(JsonToken.END_ARRAY,null);
  Fake empty=new Fake();check(UpdateChecker.fetch(empty,"0.8.173")==null && empty.closed);
  Fake bad=new Fake();bad.status=403;try{UpdateChecker.fetch(bad,"0.8.142");throw new AssertionError();}catch(IOException expected){}check(!bad.opened);
  InputStream limited=new UpdateChecker.LimitedInputStream(new ByteArrayInputStream(new byte[]{1,2,3}),2);
  check(limited.read()==1 && limited.read()==2);try{limited.read();throw new AssertionError();}catch(IOException expected){}
  InputStream exact=new UpdateChecker.LimitedInputStream(new ByteArrayInputStream(new byte[]{1,2}),2);byte[] buf=new byte[4];check(exact.read(buf)==2 && exact.read(buf)==-1);
  UpdateChecker.start(false,"0.8.142",false);check("0.8.174".equals(UpdateChecker.availableVersion()));
 }
}
