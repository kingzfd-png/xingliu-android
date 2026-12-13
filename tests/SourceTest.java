package io.xingliu.player;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
final class SourceTest {
    private static List<Source> parse(String s)throws IOException{
        return Source.playlist(new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8)),2);
    }
    private static void check(boolean c){if(!c)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        List<Source> r=parse("\uFEFF#EXTM3U\r\n#EXTINF:-1 group-title=\"one,two\",Ep. 1\r\nhttps://media.example/one.m3u8\r\nhttps://media.example/one.m3u8\nhttp://bad.example/1\nfile:///etc/passwd\nhttps://user:secret@host.example/test\nhttps://media.example/ep2.mp4");
        check(r.size()==2 && r.get(0).name.equals("Ep. 1") && r.get(0).category==2 && r.get(1).name.equals("media.example"));
        check(!Source.safeUrl("https://") && !Source.safeUrl("javascript:abc") && Source.safeUrl("https://example.com/v?t=1"));
        boolean caught=false;
        try{parse("#EXTM3U\n#EXT-X-TARGETDURATION:10\nhttps://media.example/segment.ts");}catch(IOException e){caught=true;}
        check(caught);caught=false;
        try{Source.playlist(new ByteArrayInputStream(new byte[Source.MAX_BYTES+1]),0);}catch(IOException e){caught=true;}
        check(caught);
        StringBuilder big=new StringBuilder();
        for(int i=0;i<520;i++)big.append("https://example.com/").append(i).append("\n");
        check(parse(big.toString()).size()==500);
        System.out.println("Playlist tests passed");
    }
}
