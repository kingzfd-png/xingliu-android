package io.xingliu.player;

import java.io.*;
import java.net.URI;
import java.util.*;
import java.nio.charset.StandardCharsets;

final class Source {
    static final int LIVE=0, FILM=1, SERIES=2, SHORT=3;
    static final int MAX_ITEMS=500, MAX_BYTES=1024*1024;
    final String name, url; final int category; final boolean web;
    Source(String name, String url, int category, boolean web) {
        this.name=name; this.url=url; this.category=category; this.web=web;
    }
    static boolean safeUrl(String url) {
        if (url==null || url.length()>8192) return false;
        try { URI a=new URI(url); return "https".equalsIgnoreCase(a.getScheme())
            && a.getHost()!=null && a.getUserInfo()==null; }
        catch (Exception e) { return false; }
    }
    static List<Source> playlist(InputStream in, int cat) throws IOException {
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] data=new byte[8192]; int n;
        while ((n=in.read(data))!=-1) {
            if (out.size()+n>MAX_BYTES) throw new IOException("文件超过 1 MB");
            out.write(data,0,n);
        }
        String raw=new String(out.toByteArray(), StandardCharsets.UTF_8);
        if (raw.contains("#EXT-X-")) throw new IOException("这是 HLS 播放清单，请用「添加链接」直接添加其 HTTPS 地址。");
        List<Source> result=new ArrayList<>(); Set<String> seen=new HashSet<>();
        String name="";
        for (String line : raw.split("\\r?\\n")) {
            String s=line.trim().replaceFirst("^\\uFEFF","");
            if (s.isEmpty()) continue;
            if (s.startsWith("#EXTINF:")) {
                boolean quoted=false; name="";
                for (int i=8;i<s.length();i++) {
                    char c=s.charAt(i);
                    if (c=='"') quoted=!quoted;
                    if (!quoted && c==',') {name=s.substring(i+1).trim();break;}
                }
            } else if (!s.startsWith("#")) {
                if (safeUrl(s) && seen.add(s)) {
                    String label=name.isEmpty() ? URI.create(s).getHost() : name;
                    if (label.length()>120) label=label.substring(0,120);
                    result.add(new Source(label,s,cat,false));
                    if (result.size()==MAX_ITEMS) break;
                }
                name="";
            }
        }
        return result;
    }
}
