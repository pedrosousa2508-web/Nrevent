package com.pedrovoid.voidbrevent;
import java.io.*;
import java.util.concurrent.TimeUnit;
public class ShellService extends IShell.Stub {
 public ShellService() {}
 @Override public void destroy(){ android.os.Process.killProcess(android.os.Process.myPid()); }
 @Override public String run(String command) {
 if(command==null || command.length()>4096) return "Comando inválido";
 Process p=null;
 try {
 p=new ProcessBuilder("/system/bin/sh","-c",command).redirectErrorStream(true).start();
 final Process proc=p;
 ByteArrayOutputStream out=new ByteArrayOutputStream();
 Thread reader=new Thread(()->{try(InputStream in=proc.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){synchronized(out){int room=48000-out.size();if(room>0)out.write(b,0,Math.min(n,room));}}}catch(IOException ignored){}});
 reader.start();
 if(!p.waitFor(12,TimeUnit.SECONDS)){p.destroyForcibly();reader.join(1000);return "Tempo limite excedido";}
 reader.join(1000);
 synchronized(out){return "Código: "+p.exitValue()+"\n"+out.toString("UTF-8");}
 }catch(Exception e){return "Erro: "+e.getMessage();}finally{if(p!=null)p.destroy();}
 }
}